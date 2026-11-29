package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.room.withTransaction
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.api.AiApiClient
import com.example.api.ApiProvider
import com.example.api.ExtractedTerminology
import com.example.util.DocumentParser
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.example.ui.mindmap.MindNode
import com.example.ui.mindmap.MindNodeKind
import com.example.ui.mindmap.buildVaultMindTree
import com.example.ui.theme.AccentColor
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.*

sealed interface UploadState {
    object Idle : UploadState
    object Processing : UploadState
    data class Success(val docTitle: String) : UploadState
    data class Error(val message: String) : UploadState
}

sealed interface StudyGenerationState {
    data object Idle : StudyGenerationState
    data class Running(val stage: String, val progress: Int, val documentId: Int = 0) : StudyGenerationState
    data class Ready(val artifact: StudyArtifactEntity) : StudyGenerationState
    data class Error(val message: String, val documentId: Int = 0) : StudyGenerationState
}

enum class AiJobStatus { RUNNING, SUCCESS, ERROR }

data class AiBackgroundJob(
    val key: String,
    val label: String,
    val status: AiJobStatus,
    val errorMessage: String? = null,
    val partialText: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

class LifeOSViewModel(application: Application) : AndroidViewModel(application) {

    private val db = LifeOSDatabase.getDatabase(application)
    private val repository = LifeOSRepository(db.lifeOSDao())
    private val vaultManager = VaultManager(application)
    private val _studyGeneration = MutableStateFlow<StudyGenerationState>(StudyGenerationState.Idle)
    val studyGeneration: StateFlow<StudyGenerationState> = _studyGeneration.asStateFlow()
    private val _studyHtml = MutableStateFlow<String?>(null)
    val studyHtml: StateFlow<String?> = _studyHtml.asStateFlow()

    // 全局后台异步 AI 任务中心（与界面生命周期解耦，退出弹窗/切页任务继续后台执行并自动落盘）
    private val _aiJobs = MutableStateFlow<Map<String, AiBackgroundJob>>(emptyMap())
    val aiJobs: StateFlow<Map<String, AiBackgroundJob>> = _aiJobs.asStateFlow()
    private val _aiJobEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val aiJobEvents: SharedFlow<String> = _aiJobEvents.asSharedFlow()

    private fun updateAiJob(
        key: String,
        label: String,
        status: AiJobStatus,
        errorMessage: String? = null,
        partialText: String? = null
    ) {
        _aiJobs.update { it + (key to AiBackgroundJob(key, label, status, errorMessage, partialText)) }
    }

    fun clearAiJob(key: String) {
        _aiJobs.update { it - key }
    }

    /**
     * 自动读取认知卡片关联的源文件（DocumentEntity 正文 + 导图助学 Markdown），
     * 智能提取全局摘要与最高相关度的原文段落，让 AI 基于源文件真实内容展开而非凭空臆造。
     */
    private suspend fun buildInsightSourceContext(insight: InsightEntity): String = withContext(Dispatchers.IO) {
        val cleanSourceLabel = insight.sourceLabel
            ?.removePrefix("来源")
            ?.removePrefix("·")
            ?.trim()
            .orEmpty()
        val doc = (if (insight.documentId > 0) repository.getDocumentById(insight.documentId) else null)
            ?: documents.value.firstOrNull { it.id == insight.documentId }
            ?: documents.value.firstOrNull { cleanSourceLabel.isNotBlank() && (it.title == cleanSourceLabel || it.title.contains(cleanSourceLabel) || cleanSourceLabel.contains(it.title)) }
            ?: return@withContext ""

        val studyMd = repository.getStudyArtifact(doc.id)?.mindmapMarkdownPath?.let { path ->
            vaultManager.readText(path).getOrNull()
        }.orEmpty()
        val vaultDocMd = doc.mdPath?.let { path ->
            vaultManager.readText(path).getOrNull()
        }.orEmpty()

        val rawFullText = buildString {
            append(doc.content)
            if (vaultDocMd.isNotBlank() && !doc.content.contains(vaultDocMd.take(120))) {
                append("\n\n").append(vaultDocMd)
            }
            if (studyMd.isNotBlank()) {
                append("\n\n=== 源文件导图助学结构全文 ===\n").append(studyMd)
            }
        }.trim()

        // 提取卡片核心关键词（按标点切分出的 2~8 字词组 + 滑动二元词）用于给原文段落打分
        val keywords = Regex("[\\u4e00-\\u9fa5A-Za-z0-9]{2,10}")
            .findAll(insight.content)
            .map { it.value }
            .flatMap { token ->
                if (token.length <= 4) sequenceOf(token)
                else sequence {
                    yield(token.take(4))
                    for (i in 0..(token.length - 3) step 2) {
                        yield(token.substring(i, (i + 3).coerceAtMost(token.length)))
                    }
                }
            }
            .distinct()
            .toList()

        val relevantExcerpt = if (rawFullText.length <= 4500) {
            rawFullText
        } else {
            val paragraphs = rawFullText
                .split(Regex("\\n\\s*\\n|\\n(?=#)"))
                .map { it.trim() }
                .filter { it.length >= 16 }
            val scored = paragraphs.mapIndexed { idx, para ->
                val score = keywords.sumOf { kw ->
                    if (para.contains(kw, ignoreCase = true)) kw.length * 2 else 0
                }
                Triple(idx, score, para)
            }
            val topIndices = scored
                .sortedWith(compareByDescending<Triple<Int, Int, String>> { it.second }.thenBy { it.first })
                .take(14)
                .map { it.first }
                .toSet()
            // 同时带上命中段落的前后相邻段落以保持上下文连贯
            val expandedIndices = topIndices.flatMap { listOf((it - 1).coerceAtLeast(0), it, (it + 1).coerceAtMost(paragraphs.lastIndex)) }
                .distinct()
                .sorted()
            val sb = StringBuilder()
            for (idx in expandedIndices) {
                val p = paragraphs[idx]
                if (sb.length + p.length > 4200) break
                sb.append(p).append("\n\n")
            }
            sb.toString().ifBlank { rawFullText.take(4200) }
        }

        buildString {
            append("源文件标题：《${doc.title}》（领域：${doc.domains}）\n")
            if (doc.summary.isNotBlank()) {
                append("源文件核心摘要：${doc.summary}\n")
            }
            if (!doc.coreDebates.isNullOrBlank()) {
                append("源文件核心辨析与矛盾点：${doc.coreDebates}\n")
            }
            if (!doc.actionableSteps.isNullOrBlank()) {
                append("源文件原版实践指南：${doc.actionableSteps}\n")
            }
            if (relevantExcerpt.isNotBlank()) {
                append("\n源文件相关原文段落摘录：\n")
                append(relevantExcerpt)
            }
        }.trim()
    }

    /**
     * 后台异步 + SSE 流式生成认知卡片「知行合一行动指南」：自动读取源文件上下文，关闭弹窗或切页不中断，完成后自动落盘并通知。
     */
    fun generateInsightActionGuideAsync(insightId: Int) {
        val jobKey = "insight_guide_$insightId"
        if (_aiJobs.value[jobKey]?.status == AiJobStatus.RUNNING) return
        val label = "生成知行合一指南"
        updateAiJob(jobKey, label, AiJobStatus.RUNNING)
        viewModelScope.launch {
            val sourceInsight = repository.getInsightById(insightId) ?: insights.value.firstOrNull { it.id == insightId }
            if (sourceInsight == null) {
                val msg = "未找到对应认知卡片，无法生成指南。"
                updateAiJob(jobKey, label, AiJobStatus.ERROR, msg)
                _aiJobEvents.tryEmit(msg)
                return@launch
            }
            val sourceContext = buildInsightSourceContext(sourceInsight)
            val result = AiApiClient.generateInsightActionGuide(
                insightContent = sourceInsight.content,
                sourceContext = sourceContext,
                onPartial = { partial ->
                    updateAiJob(jobKey, label, AiJobStatus.RUNNING, partialText = partial)
                }
            )
            result.onSuccess { guideText ->
                val latest = repository.getInsightById(insightId)
                if (latest == null) {
                    clearAiJob(jobKey)
                    return@onSuccess
                }
                val updated = latest.copy(aiActionGuide = guideText)
                repository.updateInsight(updated)
                persistInsight(updated, repository.getDocumentById(updated.documentId))
                updateAiJob(jobKey, label, AiJobStatus.SUCCESS)
                _aiJobEvents.tryEmit("已结合源文件生成「知行合一行动指南」")
            }.onFailure { err ->
                val msg = err.message ?: "生成失败，请检查系统设置中的模型与密钥。"
                updateAiJob(jobKey, label, AiJobStatus.ERROR, msg)
                _aiJobEvents.tryEmit(msg)
            }
        }
    }

    /**
     * 后台异步 + SSE 流式微调已生成的「知行合一行动指南」：自动挂载源文件上下文，支持随时切走，完成后自动覆盖更新并落盘。
     */
    fun refineInsightActionGuideAsync(insightId: Int, customRequest: String) {
        val cleanReq = customRequest.trim()
        if (cleanReq.isBlank()) return
        val jobKey = "insight_guide_$insightId"
        if (_aiJobs.value[jobKey]?.status == AiJobStatus.RUNNING) return
        val label = "微调知行合一指南"
        updateAiJob(jobKey, label, AiJobStatus.RUNNING)
        viewModelScope.launch {
            val sourceInsight = repository.getInsightById(insightId) ?: insights.value.firstOrNull { it.id == insightId }
            if (sourceInsight == null) {
                val msg = "未找到对应认知卡片。"
                updateAiJob(jobKey, label, AiJobStatus.ERROR, msg)
                _aiJobEvents.tryEmit(msg)
                return@launch
            }
            val sourceContext = buildInsightSourceContext(sourceInsight)
            val result = AiApiClient.refineInsightActionGuide(
                insightContent = sourceInsight.content,
                currentGuide = sourceInsight.aiActionGuide.orEmpty(),
                customRequest = cleanReq,
                sourceContext = sourceContext,
                onPartial = { partial ->
                    updateAiJob(jobKey, label, AiJobStatus.RUNNING, partialText = partial)
                }
            )
            result.onSuccess { guideText ->
                val latest = repository.getInsightById(insightId)
                if (latest == null) {
                    clearAiJob(jobKey)
                    return@onSuccess
                }
                val updated = latest.copy(aiActionGuide = guideText)
                repository.updateInsight(updated)
                persistInsight(updated, repository.getDocumentById(updated.documentId))
                updateAiJob(jobKey, label, AiJobStatus.SUCCESS)
                _aiJobEvents.tryEmit("已结合源文件更新「知行合一行动指南」")
            }.onFailure { err ->
                val msg = err.message ?: "微调失败，请稍后重试。"
                updateAiJob(jobKey, label, AiJobStatus.ERROR, msg)
                _aiJobEvents.tryEmit(msg)
            }
        }
    }

    val vaultStatus: StateFlow<VaultStatus> = vaultManager.status

    // API Provider State Flows
    private val _apiProviders = MutableStateFlow<List<ApiProvider>>(emptyList())
    val apiProviders: StateFlow<List<ApiProvider>> = _apiProviders.asStateFlow()

    private val _selectedProviderId = MutableStateFlow("gemini_native")
    val selectedProviderId: StateFlow<String> = _selectedProviderId.asStateFlow()

    // UI Language Flow
    private val _uiLanguage = MutableStateFlow("中文")
    val uiLanguage: StateFlow<String> = _uiLanguage.asStateFlow()

    fun setUiLanguage(language: String) {
        _uiLanguage.value = language
        val sharedPref = getApplication<Application>().getSharedPreferences("ai_api_settings", android.content.Context.MODE_PRIVATE)
        sharedPref.edit().putString("ui_language", language).apply()
    }

    // Acted message IDs: tracking which recommendation messages have been accepted or ignored
    private val _actedMessageIds = MutableStateFlow<Set<Int>>(emptySet())
    val actedMessageIds: StateFlow<Set<Int>> = _actedMessageIds.asStateFlow()

    fun markMessageActioned(messageId: Int) {
        val current = _actedMessageIds.value.toMutableSet()
        current.add(messageId)
        _actedMessageIds.value = current
        val sharedPref = getApplication<Application>().getSharedPreferences("ai_api_settings", android.content.Context.MODE_PRIVATE)
        sharedPref.edit().putString("actioned_message_ids", current.joinToString(",")).apply()
    }

    private fun loadActionedMessageIds() {
        val sharedPref = getApplication<Application>().getSharedPreferences("ai_api_settings", android.content.Context.MODE_PRIVATE)
        val idsStr = sharedPref.getString("actioned_message_ids", "") ?: ""
        val set = mutableSetOf<Int>()
        if (idsStr.isNotEmpty()) {
            idsStr.split(",").forEach { id ->
                id.toIntOrNull()?.let { set.add(it) }
            }
        }
        _actedMessageIds.value = set
    }

    fun loadApiProviders() {
        _apiProviders.value = AiApiClient.getProviders()
        _selectedProviderId.value = AiApiClient.getSelectedProviderId()
    }

    fun selectProvider(id: String) {
        AiApiClient.setSelectedProviderId(id)
        loadApiProviders()
    }

    fun addCustomProvider(name: String, baseUrl: String, apiKey: String, model: String) {
        val providers = AiApiClient.getProviders().toMutableList()
        val newProvider = ApiProvider(
            id = UUID.randomUUID().toString(),
            name = name,
            baseUrl = baseUrl,
            apiKey = apiKey,
            model = model,
            isNativeGemini = false
        )
        providers.add(newProvider)
        AiApiClient.saveProviders(providers)
        AiApiClient.setSelectedProviderId(newProvider.id)
        loadApiProviders()
    }

    fun deleteProvider(id: String) {
        val providers = AiApiClient.getProviders().filter { it.id != id }
        AiApiClient.saveProviders(providers)
        if (AiApiClient.getSelectedProviderId() == id) {
            AiApiClient.setSelectedProviderId("gemini_native")
        }
        loadApiProviders()
    }

    fun updateProvider(updated: ApiProvider) {
        val providers = AiApiClient.getProviders().map {
            if (it.id == updated.id) updated else it
        }
        AiApiClient.saveProviders(providers)
        loadApiProviders()
    }

    suspend fun fetchAvailableModels(baseUrl: String, apiKey: String): List<String> {
        return AiApiClient.fetchAvailableModels(baseUrl, apiKey)
    }

    // UI Navigation Tab state
    private val _currentTab = MutableStateFlow(0) // 0: Dashboard, 1: Second Brain, 2: AI Coach, 3: Daily Habits
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()
    private val _libraryMode = MutableStateFlow(0)
    val libraryMode: StateFlow<Int> = _libraryMode.asStateFlow()

    fun selectTab(tab: Int) {
        _currentTab.value = tab
    }

    fun selectLibraryMode(mode: Int) {
        _libraryMode.value = mode.coerceIn(0, 3)
    }

    fun openLibraryMode(mode: Int) {
        selectLibraryMode(mode)
        selectTab(1)
    }

    // List of data from Room
    val documents: StateFlow<List<DocumentEntity>> = repository.allDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val insights: StateFlow<List<InsightEntity>> = repository.allInsights
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val learningTasks: StateFlow<List<LearningTaskEntity>> = repository.allLearningTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyCheckIns: StateFlow<List<DailyCheckInEntity>> = repository.allDailyCheckIns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<HabitEntity>> = repository.activeHabits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitCheckIns: StateFlow<List<HabitCheckInEntity>> = repository.allHabitCheckIns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val knowledgeLinks: StateFlow<List<KnowledgeLinkEntity>> = repository.allKnowledgeLinks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeLifeDomains: StateFlow<List<LifeDomainEntity>> = repository.activeLifeDomains
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LifeDomainDefaults.domains)

    private val todayDate: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    val dailyWorkspaceItems: StateFlow<List<DailyWorkspaceItemEntity>> =
        repository.getDailyWorkspaceItems(todayDate)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _vaultMarkdownFiles = MutableStateFlow<List<VaultMarkdownFile>>(emptyList())
    val vaultMarkdownFiles: StateFlow<List<VaultMarkdownFile>> = _vaultMarkdownFiles.asStateFlow()

    // 后台线程预解析并常驻缓存知识库结构导图树，彻底消除点击「结构图」时主线程卡顿
    val vaultMindTree: StateFlow<MindNode> = combine(
        _vaultMarkdownFiles,
        activeLifeDomains
    ) { files, domains ->
        if (files.isEmpty()) {
            MindNode(
                id = "vault-root",
                title = "LifeOS",
                subtitle = "0 篇笔记",
                kind = MindNodeKind.ROOT,
                accentColor = AccentColor
            )
        } else {
            buildVaultMindTree(files, domains)
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = MindNode(
                id = "vault-root",
                title = "LifeOS",
                subtitle = "加载中…",
                kind = MindNodeKind.ROOT,
                accentColor = AccentColor
            )
        )

    private val _vaultMindExpandedIds = MutableStateFlow<List<String>?>(null)
    val vaultMindExpandedIds: StateFlow<List<String>?> = _vaultMindExpandedIds.asStateFlow()

    fun setVaultMindExpandedIds(ids: List<String>) {
        _vaultMindExpandedIds.value = ids
    }

    private val _vaultMessage = MutableStateFlow<String?>(null)
    val vaultMessage: StateFlow<String?> = _vaultMessage.asStateFlow()

    fun clearVaultMessage() {
        _vaultMessage.value = null
    }

    fun connectVault(uri: Uri) {
        viewModelScope.launch {
            vaultManager.connectExternalVault(uri)
                .onSuccess { status ->
                    refreshVaultIndex(showMessage = false)
                    migrateRoomDataToMarkdown()
                    refreshVaultIndex(showMessage = false)
                    _vaultMessage.value = "知识库已连接：${status.location} · 已同步 ${_vaultMarkdownFiles.value.size} 个 Markdown 文件"
                }
                .onFailure { _vaultMessage.value = "连接失败：${it.localizedMessage}" }
        }
    }

    fun usePrivateVault() {
        viewModelScope.launch {
            _vaultMessage.value = "正在复制知识库并切换到私有存储"
            vaultManager.switchToInternalVault()
                .onSuccess {
                    refreshVaultIndex(showMessage = false)
                    _vaultMessage.value = "已切换到私有存储，新生成文件不会出现在最近文件；原外部文件仍保留"
                }
                .onFailure { _vaultMessage.value = "切换私有存储失败：${it.localizedMessage}" }
        }
    }

    fun indexVault() {
        viewModelScope.launch {
            refreshVaultIndex(showMessage = false)
            migrateRoomDataToMarkdown()
            refreshVaultIndex(showMessage = true)
        }
    }

    fun updateMarkdownMindNode(editRef: MarkdownNodeEditRef, newText: String) {
        val value = newText.trim()
        if (value.isBlank()) return
        viewModelScope.launch {
            val source = _vaultMarkdownFiles.value.firstOrNull { it.relativePath == editRef.relativePath }
            if (source == null) {
                _vaultMessage.value = "找不到对应的 Markdown 文件，请刷新后重试"
                return@launch
            }
            runCatching {
                MarkdownMindMapParser.replaceNodeText(source.content, editRef, value)
            }.fold(
                onSuccess = { markdown ->
                    vaultManager.write(editRef.relativePath, markdown)
                        .onSuccess { savedPath ->
                            val updated = VaultMarkdownFile(savedPath, markdown, MarkdownCodec.metadata(markdown))
                            updateVaultSnapshot(updated)
                            syncMarkdownFileToRoom(updated)
                            _vaultMessage.value = "已写回 Markdown"
                        }
                        .onFailure { _vaultMessage.value = "Markdown 保存失败：${it.localizedMessage}" }
                },
                onFailure = { _vaultMessage.value = it.localizedMessage ?: "节点更新失败" }
            )
        }
    }

    private suspend fun refreshVaultIndex(showMessage: Boolean) {
        vaultManager.scanMarkdown()
            .onSuccess { files ->
                _vaultMarkdownFiles.value = files.sortedBy { it.relativePath.lowercase() }
                loadDomainRegistry(files)
                loadDailyWorkspace(files)
                files.forEach { syncMarkdownFileToRoom(it) }
                if (showMessage) _vaultMessage.value = "已索引 ${files.size} 个 Markdown 文件"
            }
            .onFailure {
                if (showMessage) _vaultMessage.value = "索引失败：${it.localizedMessage}"
            }
    }

    private suspend fun loadDomainRegistry(files: List<VaultMarkdownFile>) {
        val registry = files.firstOrNull {
            it.relativePath.equals(LifeDomainRegistryCodec.relativePath, ignoreCase = true) ||
                it.metadata["type"].equals("life_domain_registry", ignoreCase = true)
        }?.let { LifeDomainRegistryCodec.decode(it.content) }.orEmpty()
        val domains = registry.ifEmpty {
            repository.getLifeDomainsOnce().ifEmpty { LifeDomainDefaults.domains }
        }
        repository.upsertLifeDomains(domains)
        AiApiClient.setDomainCatalog(domains.filter { it.isActive }.map { it.name })
        if (registry.isEmpty()) persistLifeDomainRegistry(domains)
    }

    private suspend fun loadDailyWorkspace(files: List<VaultMarkdownFile>) {
        val path = DailyWorkspaceCodec.path(todayDate)
        files.firstOrNull { it.relativePath.equals(path, ignoreCase = true) }
            ?.let { repository.upsertDailyWorkspaceItems(DailyWorkspaceCodec.decode(todayDate, it.content)) }
    }

    private suspend fun persistLifeDomainRegistry(domains: List<LifeDomainEntity>) {
        val markdown = LifeDomainRegistryCodec.encode(domains)
        vaultManager.write(LifeDomainRegistryCodec.relativePath, markdown).onSuccess { savedPath ->
            updateVaultSnapshot(VaultMarkdownFile(savedPath, markdown, MarkdownCodec.metadata(markdown)))
        }
    }

    private suspend fun syncMarkdownFileToRoom(file: VaultMarkdownFile) {
        val metadata = file.metadata
        val type = metadata["type"].orEmpty().lowercase()
        if (type == "life_domain_registry" || type == "daily_workspace") return
        // Study artifacts are derived files, not standalone knowledge documents.
        // Older builds could index the generated HTML wrapper (for example *.html.md)
        // as a duplicate document; remove that stale Room row while keeping the files.
        if (type == "study_mindmap" || file.relativePath.startsWith("04-Knowledge/Mindmaps/", ignoreCase = true)) {
            repository.getDocumentByMdPath(file.relativePath)?.let { repository.deleteDocument(it) }
            return
        }
        val title = metadata["title"]
            ?.takeIf { it.isNotBlank() && it != "null" }
            ?: file.content.lineSequence().firstOrNull { it.startsWith("# ") }?.removePrefix("# ")?.trim()
            ?: file.relativePath.substringAfterLast('/').removeSuffix(".md")
        val body = MarkdownMindMapParser.body(file.content)
        val availableDomains = repository.getLifeDomainsOnce().ifEmpty { LifeDomainDefaults.domains }
        val legacyDomains = metadata["domains"]?.trim('[', ']')?.replace("\"", "").orEmpty()
        val selection = domainSelection(
            primaryDomainId = metadata["primary_domain"].orEmpty(),
            secondaryDomainIds = metadata["secondary_domains"].orEmpty(),
            legacyDomains = legacyDomains,
            available = availableDomains
        )
        val domains = LifeDomainDefaults.displayNames(
            selection.primaryId,
            selection.secondaryIds.joinToString(","),
            availableDomains
        )
        val secondaryDomainIds = selection.secondaryIds.joinToString(",")
        val level = metadata["level"] ?: "原始记录"
        val entityId = metadata["id"]?.substringAfterLast('-')?.toIntOrNull()

        when (type) {
            "", "capture", "document", "note", "book" -> {
                val existing = repository.getDocumentByMdPath(file.relativePath)
                    ?: entityId?.let { repository.getDocumentById(it) }
                if (existing == null) {
                    repository.insertDocument(
                        DocumentEntity(
                            title = title,
                            content = body,
                            summary = "",
                            domains = domains,
                            cognitiveLevel = level,
                            isFlashNote = type == "capture",
                            mdPath = file.relativePath,
                            sourceLabel = "Markdown Vault",
                            status = metadata["status"] ?: "active",
                            primaryDomainId = selection.primaryId,
                            secondaryDomainIds = secondaryDomainIds,
                            sourceAttachmentPath = metadata["source_attachment"]?.takeUnless { it == "null" },
                            sourceMimeType = metadata["source_mime_type"]?.takeUnless { it == "null" },
                            sourceSha256 = metadata["source_sha256"]?.takeUnless { it == "null" },
                            sourceParseVersion = metadata["source_parse_version"]?.toIntOrNull() ?: 1
                        )
                    )
                } else {
                    repository.updateDocument(
                        existing.copy(
                            title = title,
                            content = body,
                            domains = domains,
                            cognitiveLevel = level,
                            isFlashNote = type == "capture",
                            mdPath = file.relativePath,
                            status = metadata["status"] ?: existing.status,
                            primaryDomainId = selection.primaryId,
                            secondaryDomainIds = secondaryDomainIds,
                            sourceAttachmentPath = metadata["source_attachment"]?.takeUnless { it == "null" } ?: existing.sourceAttachmentPath,
                            sourceMimeType = metadata["source_mime_type"]?.takeUnless { it == "null" } ?: existing.sourceMimeType,
                            sourceSha256 = metadata["source_sha256"]?.takeUnless { it == "null" } ?: existing.sourceSha256,
                            sourceParseVersion = metadata["source_parse_version"]?.toIntOrNull() ?: existing.sourceParseVersion
                        )
                    )
                }
            }

            "insight" -> {
                val existing = repository.getInsightByMdPath(file.relativePath)
                    ?: entityId?.let { repository.getInsightById(it) }
                val content = body.substringBefore("\n## 来源").trim().ifBlank { title }
                val sourceId = resolveSourceDocumentId(metadata["source"])
                if (existing == null) {
                    repository.insertInsight(
                        InsightEntity(
                            documentId = sourceId ?: 0,
                            content = content,
                            domains = domains,
                            cognitiveLevel = level,
                            isConfirmed = metadata["status"] == "confirmed",
                            confidence = metadata["confidence"]?.toFloatOrNull() ?: 1f,
                            mdPath = file.relativePath,
                            sourceLabel = "Markdown Vault",
                            primaryDomainId = selection.primaryId,
                            secondaryDomainIds = secondaryDomainIds
                        )
                    )
                } else {
                    repository.updateInsight(
                        existing.copy(
                            documentId = sourceId ?: existing.documentId,
                            content = content,
                            domains = domains,
                            cognitiveLevel = level,
                            isConfirmed = metadata["status"] == "confirmed",
                            confidence = metadata["confidence"]?.toFloatOrNull() ?: existing.confidence,
                            mdPath = file.relativePath,
                            primaryDomainId = selection.primaryId,
                            secondaryDomainIds = secondaryDomainIds
                        )
                    )
                }
            }

            "action" -> {
                val existing = repository.getLearningTaskByMdPath(file.relativePath)
                    ?: entityId?.let { repository.getLearningTaskById(it) }
                val sourceId = resolveSourceDocumentId(metadata["source"])
                val description = body.substringBefore("\n## 来源").trim()
                if (existing == null) {
                    repository.insertLearningTask(
                        LearningTaskEntity(
                            title = title,
                            description = description,
                            linkedDocId = sourceId ?: 0,
                            isCompleted = metadata["status"] == "done",
                            dueDate = metadata["due"].orEmpty(),
                            domains = domains,
                            priority = metadata["priority"]?.toIntOrNull() ?: 2,
                            estimatedMinutes = metadata["estimated_minutes"]?.toIntOrNull() ?: 10,
                            mdPath = file.relativePath,
                            primaryDomainId = selection.primaryId,
                            secondaryDomainIds = secondaryDomainIds
                        )
                    )
                } else {
                    repository.updateLearningTask(
                        existing.copy(
                            title = title,
                            description = description,
                            linkedDocId = sourceId ?: existing.linkedDocId,
                            isCompleted = metadata["status"] == "done",
                            dueDate = metadata["due"] ?: existing.dueDate,
                            domains = domains,
                            priority = metadata["priority"]?.toIntOrNull() ?: existing.priority,
                            estimatedMinutes = metadata["estimated_minutes"]?.toIntOrNull() ?: existing.estimatedMinutes,
                            mdPath = file.relativePath,
                            primaryDomainId = selection.primaryId,
                            secondaryDomainIds = secondaryDomainIds
                        )
                    )
                }
            }

            "habit" -> {
                val existing = repository.getHabitByMdPath(file.relativePath)
                    ?: entityId?.let { repository.getHabitById(it) }
                if (existing == null) {
                    repository.insertHabit(
                        HabitEntity(
                            title = title,
                            description = body,
                            domains = domains,
                            frequency = metadata["frequency"] ?: "daily",
                            targetCount = metadata["target_count"]?.toIntOrNull() ?: 1,
                            sourceDocumentId = resolveSourceDocumentId(metadata["source"]),
                            isActive = metadata["status"] != "archived",
                            mdPath = file.relativePath,
                            primaryDomainId = selection.primaryId,
                            secondaryDomainIds = secondaryDomainIds
                        )
                    )
                } else {
                    repository.updateHabit(
                        existing.copy(
                            title = title,
                            description = body,
                            domains = domains,
                            frequency = metadata["frequency"] ?: existing.frequency,
                            targetCount = metadata["target_count"]?.toIntOrNull() ?: existing.targetCount,
                            sourceDocumentId = resolveSourceDocumentId(metadata["source"]) ?: existing.sourceDocumentId,
                            isActive = metadata["status"] != "archived",
                            mdPath = file.relativePath,
                            primaryDomainId = selection.primaryId,
                            secondaryDomainIds = secondaryDomainIds
                        )
                    )
                }
            }
        }
    }

    private fun resolveSourceDocumentId(rawSource: String?): Int? {
        val sourcePath = rawSource
            ?.removePrefix("\"")
            ?.removeSuffix("\"")
            ?.removePrefix("[[")
            ?.removeSuffix("]]")
            ?.substringBefore('|')
            ?.let { if (it.endsWith(".md")) it else "$it.md" }
            ?: return null
        return documents.value.firstOrNull { it.mdPath == sourcePath }?.id
    }

    private fun updateVaultSnapshot(file: VaultMarkdownFile) {
        _vaultMarkdownFiles.update { current ->
            (current.filterNot { it.relativePath == file.relativePath } + file)
                .sortedBy { it.relativePath.lowercase() }
        }
    }

    private fun removeVaultSnapshot(path: String) {
        _vaultMarkdownFiles.update { current ->
            current.filterNot { it.relativePath.equals(path, ignoreCase = true) }
        }
    }

    /** Delete content files and rewrite system workspace files as one recoverable Vault operation. */
    private suspend fun deleteMarkdownFiles(
        paths: List<String?>,
        workspaceRefs: Set<Pair<String, Int>> = emptySet()
    ): Boolean {
        val targets = paths.filterNotNull().map { it.replace('\\', '/').trim('/') }.distinct()
        val currentFiles = _vaultMarkdownFiles.value
        val snapshots = currentFiles
            .filter { file -> targets.any { it.equals(file.relativePath.replace('\\', '/').trim('/'), ignoreCase = true) } }
        val workspaceUpdates = currentFiles.mapNotNull { file ->
            if (!file.metadata["type"].equals("daily_workspace", ignoreCase = true)) return@mapNotNull null
            val date = file.metadata["date"]?.trim('"')
                ?: file.relativePath.substringAfterLast('/').removeSuffix(".md")
            val existing = DailyWorkspaceCodec.decode(date, file.content)
            val filtered = existing.filterNot { item ->
                workspaceRefs.any { (type, id) ->
                    item.itemType.equals(type, ignoreCase = true) && item.itemId == id
                }
            }
            if (filtered.size == existing.size) null
            else file to DailyWorkspaceCodec.encode(date, filtered)
        }
        val backups = (snapshots + workspaceUpdates.map { it.first }).distinctBy { it.relativePath.lowercase() }

        suspend fun restoreBackups() {
            backups.forEach { file ->
                vaultManager.write(file.relativePath, file.content)
                updateVaultSnapshot(file)
            }
        }

        for (path in targets) {
            val result = vaultManager.delete(path)
            if (result.isFailure) {
                restoreBackups()
                _vaultMessage.value = "删除 Markdown 失败：${result.exceptionOrNull()?.localizedMessage.orEmpty()}"
                return false
            }
            removeVaultSnapshot(path)
        }
        for ((file, markdown) in workspaceUpdates) {
            val result = vaultManager.write(file.relativePath, markdown)
            if (result.isFailure) {
                restoreBackups()
                _vaultMessage.value = "清理工作区 Markdown 失败：${result.exceptionOrNull()?.localizedMessage.orEmpty()}"
                return false
            }
            updateVaultSnapshot(VaultMarkdownFile(file.relativePath, markdown, MarkdownCodec.metadata(markdown)))
        }
        return true
    }

    private suspend fun migrateRoomDataToMarkdown() {
        val indexedPaths = _vaultMarkdownFiles.value
            .mapTo(mutableSetOf()) { it.relativePath.replace('\\', '/').trim('/').lowercase() }
        fun isMissing(path: String?): Boolean = path.isNullOrBlank() ||
            path.replace('\\', '/').trim('/').lowercase() !in indexedPaths

        val storedDocuments = repository.allDocuments.first()
        val migratedDocuments = storedDocuments.associate { document ->
            document.id to if (isMissing(document.mdPath)) persistDocument(document) else document
        }

        repository.allInsights.first()
            .filter { isMissing(it.mdPath) }
            .forEach { insight ->
                persistInsight(insight, migratedDocuments[insight.documentId])
            }

        repository.allLearningTasks.first()
            .filter { isMissing(it.mdPath) }
            .forEach { task ->
                persistTask(task, migratedDocuments[task.linkedDocId])
            }

        val storedHabits = repository.activeHabits.first()
        val migratedHabits = storedHabits.associate { habit ->
            habit.id to if (isMissing(habit.mdPath)) persistHabit(habit) else habit
        }

        repository.allHabitCheckIns.first().forEach { checkIn ->
            migratedHabits[checkIn.habitId]?.let { habit ->
                persistHabitCheckIn(habit, checkIn.date, completed = true)
            }
        }

        repository.allDailyCheckIns.first()
            .filter { isMissing(it.mdPath) }
            .forEach { persistCheckIn(it) }
    }

    // Search and Filters for Second Brain
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedDomain = MutableStateFlow("All")
    val selectedDomain: StateFlow<String> = _selectedDomain.asStateFlow()

    private val _selectedCognitiveLevel = MutableStateFlow("All")
    val selectedCognitiveLevel: StateFlow<String> = _selectedCognitiveLevel.asStateFlow()

    // Filtered insights list
    val filteredInsights: StateFlow<List<InsightEntity>> = combine(
        repository.allInsights,
        _searchQuery,
        _selectedDomain,
        _selectedCognitiveLevel
    ) { insights, query, domain, level ->
        insights.filter { insight ->
            val matchesQuery = query.isEmpty() || insight.content.contains(query, ignoreCase = true)
            val matchesDomain = domain == "All" ||
                insight.primaryDomainId.equals(domain, ignoreCase = true) ||
                insight.secondaryDomainIds.toDomainIdList().any { it.equals(domain, ignoreCase = true) } ||
                insight.domains.contains(domain, ignoreCase = true)
            val matchesLevel = level == "All" || insight.cognitiveLevel.equals(level, ignoreCase = true)
            matchesQuery && matchesDomain && matchesLevel
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedDomain(domain: String) {
        _selectedDomain.value = domain
    }

    fun updateDomains(type: String, id: Int, primaryId: String, secondaryIds: List<String>) {
        viewModelScope.launch {
            updateDomainsInternal(type, id, primaryId, secondaryIds)
        }
    }

    private suspend fun updateDomainsInternal(
        type: String,
        id: Int,
        primaryId: String,
        secondaryIds: List<String>
    ) {
        val available = repository.getLifeDomainsOnce().ifEmpty { LifeDomainDefaults.domains }
        val normalizedPrimary = LifeDomainDefaults.normalizeId(primaryId, available)
        val normalizedSecondary = secondaryIds
            .map { LifeDomainDefaults.normalizeId(it, available) }
            .filterNot { it == normalizedPrimary }
            .distinct()
        val display = LifeDomainDefaults.displayNames(
            normalizedPrimary,
            normalizedSecondary.joinToString(","),
            available
        )
        when (type.uppercase(Locale.ROOT)) {
            "DOCUMENT" -> documents.value.firstOrNull { it.id == id }?.let {
                val updated = it.copy(
                    domains = display,
                    primaryDomainId = normalizedPrimary,
                    secondaryDomainIds = normalizedSecondary.joinToString(",")
                )
                repository.updateDocument(updated)
                persistDocument(updated)
            }
            "INSIGHT" -> insights.value.firstOrNull { it.id == id }?.let {
                val updated = it.copy(
                    domains = display,
                    primaryDomainId = normalizedPrimary,
                    secondaryDomainIds = normalizedSecondary.joinToString(",")
                )
                repository.updateInsight(updated)
                persistInsight(updated, repository.getDocumentById(updated.documentId))
            }
            "ACTION" -> learningTasks.value.firstOrNull { it.id == id }?.let {
                val updated = it.copy(
                    domains = display,
                    primaryDomainId = normalizedPrimary,
                    secondaryDomainIds = normalizedSecondary.joinToString(",")
                )
                repository.updateLearningTask(updated)
                persistTask(updated, repository.getDocumentById(updated.linkedDocId))
            }
            "HABIT" -> habits.value.firstOrNull { it.id == id }?.let {
                val updated = it.copy(
                    domains = display,
                    primaryDomainId = normalizedPrimary,
                    secondaryDomainIds = normalizedSecondary.joinToString(",")
                )
                repository.updateHabit(updated)
                persistHabit(updated)
            }
        }
    }

    fun addLifeDomain(name: String, aliases: String = "") {
        val clean = name.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            val id = LifeDomainDefaults.normalizeId(clean, emptyList()).let {
                if (it == LifeDomainDefaults.UNCATEGORIZED_ID) clean.lowercase(Locale.ROOT)
                    .replace(Regex("[^a-z0-9]+"), "-").trim('-')
                    .ifBlank { "domain-${System.currentTimeMillis()}" }
                else it
            }
            val nextOrder = (repository.getLifeDomainsOnce().maxOfOrNull { it.sortOrder } ?: 0) + 1
            val domain = LifeDomainEntity(id, clean, aliases.ifBlank { clean }, nextOrder)
            repository.upsertLifeDomain(domain)
            persistLifeDomainRegistry(repository.getLifeDomainsOnce())
            AiApiClient.setDomainCatalog(activeLifeDomains.value.map { it.name } + clean)
        }
    }

    fun renameLifeDomain(id: String, name: String, aliases: String = "") {
        val clean = name.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            repository.getLifeDomainsOnce().firstOrNull { it.id == id }?.let { current ->
                repository.upsertLifeDomain(current.copy(name = clean, aliases = aliases.ifBlank { clean }))
                persistLifeDomainRegistry(repository.getLifeDomainsOnce())
                AiApiClient.setDomainCatalog(repository.getLifeDomainsOnce().filter { it.isActive }.map { it.name })
            }
        }
    }

    fun deleteLifeDomainAfterMigration(id: String, replacementId: String) {
        if (id == replacementId) return
        viewModelScope.launch {
            val available = repository.getLifeDomainsOnce()
            val replacement = LifeDomainDefaults.normalizeId(replacementId, available)
            documents.value.filter { it.primaryDomainId == id || it.secondaryDomainIds.toDomainIdList().contains(id) }
                .forEach { doc ->
                    updateDomainsInternal("DOCUMENT", doc.id, if (doc.primaryDomainId == id) replacement else doc.primaryDomainId, doc.secondaryDomainIds.toDomainIdList().filterNot { it == id } + replacement)
                }
            insights.value.filter { it.primaryDomainId == id || it.secondaryDomainIds.toDomainIdList().contains(id) }
                .forEach { insight ->
                    updateDomainsInternal("INSIGHT", insight.id, if (insight.primaryDomainId == id) replacement else insight.primaryDomainId, insight.secondaryDomainIds.toDomainIdList().filterNot { it == id } + replacement)
                }
            learningTasks.value.filter { it.primaryDomainId == id || it.secondaryDomainIds.toDomainIdList().contains(id) }
                .forEach { task ->
                    updateDomainsInternal("ACTION", task.id, if (task.primaryDomainId == id) replacement else task.primaryDomainId, task.secondaryDomainIds.toDomainIdList().filterNot { it == id } + replacement)
                }
            habits.value.filter { it.primaryDomainId == id || it.secondaryDomainIds.toDomainIdList().contains(id) }
                .forEach { habit ->
                    updateDomainsInternal("HABIT", habit.id, if (habit.primaryDomainId == id) replacement else habit.primaryDomainId, habit.secondaryDomainIds.toDomainIdList().filterNot { it == id } + replacement)
                }
            repository.deleteLifeDomainById(id)
            persistLifeDomainRegistry(repository.getLifeDomainsOnce())
        }
    }

    fun addToToday(itemType: String, itemId: Int) {
        viewModelScope.launch {
            val current = repository.getDailyWorkspaceItemsOnce(todayDate)
            val existing = current.firstOrNull { it.itemType == itemType && it.itemId == itemId }
            repository.upsertDailyWorkspaceItem(
                existing?.copy(isInWorkspace = false)
                    ?: DailyWorkspaceItemEntity(todayDate, itemType.lowercase(Locale.ROOT), itemId, false, current.size)
            )
            refreshDailyWorkspaceMarkdown()
        }
    }

    fun removeFromToday(itemType: String, itemId: Int) {
        viewModelScope.launch {
            repository.deleteDailyWorkspaceItem(todayDate, itemType.lowercase(Locale.ROOT), itemId)
            refreshDailyWorkspaceMarkdown()
        }
    }

    fun setInWorkspace(itemType: String, itemId: Int, inWorkspace: Boolean) {
        viewModelScope.launch {
            val current = repository.getDailyWorkspaceItemsOnce(todayDate)
            val existing = current.firstOrNull { it.itemType == itemType.lowercase(Locale.ROOT) && it.itemId == itemId }
            val order = current.count { it.isInWorkspace && it.itemType != itemType.lowercase(Locale.ROOT) || it.isInWorkspace && it.itemId != itemId }
            repository.upsertDailyWorkspaceItem(
                existing?.copy(isInWorkspace = inWorkspace, sortOrder = if (inWorkspace) order else existing.sortOrder)
                    ?: DailyWorkspaceItemEntity(todayDate, itemType.lowercase(Locale.ROOT), itemId, inWorkspace, order)
            )
            refreshDailyWorkspaceMarkdown()
        }
    }

    fun reorderWorkspace(itemType: String, itemId: Int, newIndex: Int) {
        viewModelScope.launch {
            val current = repository.getDailyWorkspaceItemsOnce(todayDate)
            val workspace = current.filter { it.isInWorkspace }.sortedBy { it.sortOrder }.toMutableList()
            val moving = workspace.firstOrNull { it.itemType == itemType && it.itemId == itemId } ?: return@launch
            workspace.remove(moving)
            workspace.add(newIndex.coerceIn(0, workspace.size), moving)
            repository.upsertDailyWorkspaceItems(workspace.mapIndexed { index, item -> item.copy(sortOrder = index) })
            refreshDailyWorkspaceMarkdown()
        }
    }

    private suspend fun refreshDailyWorkspaceMarkdown() {
        val items = repository.getDailyWorkspaceItemsOnce(todayDate)
        val markdown = DailyWorkspaceCodec.encode(todayDate, items)
        vaultManager.write(DailyWorkspaceCodec.path(todayDate), markdown).onSuccess { savedPath ->
            updateVaultSnapshot(VaultMarkdownFile(savedPath, markdown, MarkdownCodec.metadata(markdown)))
        }
    }

    fun generateWorkspaceDailyAdvice(force: Boolean = false) {
        if (_isGeneratingAdvice.value && !force) return
        viewModelScope.launch {
            _isGeneratingAdvice.value = true
            try {
                val items = repository.getDailyWorkspaceItemsOnce(todayDate)
                val startOfToday = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .parse(todayDate)
                    ?.time
                    ?: 0L
                fun label(item: DailyWorkspaceItemEntity): String = when (item.itemType) {
                    "action", "task" -> learningTasks.value.firstOrNull { it.id == item.itemId }?.title ?: "Action ${item.itemId}"
                    "habit" -> habits.value.firstOrNull { it.id == item.itemId }?.title ?: "Habit ${item.itemId}"
                    "insight" -> insights.value.firstOrNull { it.id == item.itemId }?.content ?: "Insight ${item.itemId}"
                    else -> "${item.itemType}:${item.itemId}"
                }
                val todayNotes = documents.value
                    .filter { it.createdAt >= startOfToday }
                    .sortedByDescending { it.createdAt }
                    .take(8)
                    .joinToString("\n") { document ->
                        val kind = if (document.isFlashNote) "Quick note" else "Document"
                        "- $kind: ${document.content.ifBlank { document.title }.take(240)}"
                    }
                val todayInsights = insights.value
                    .filter { it.createdAt >= startOfToday }
                    .sortedByDescending { it.createdAt }
                    .take(8)
                    .joinToString("\n") { "- Insight: ${it.content.take(240)}" }
                val todayCreatedTasks = learningTasks.value
                    .filter { it.createdAt >= startOfToday }
                    .sortedByDescending { it.createdAt }
                    .take(8)
                    .joinToString("\n") { "- New action: ${it.title}" }
                val habitCheckIns = habitCheckIns.value
                    .filter { it.date == todayDate }
                    .mapNotNull { checkIn ->
                        habits.value.firstOrNull { it.id == checkIn.habitId }?.let { habit ->
                            "- Habit checked in: ${habit.title}${checkIn.note.takeIf { it.isNotBlank() }?.let { " (${it.take(160)})" }.orEmpty()}"
                        }
                    }
                val reflection = dailyCheckIns.value
                    .firstOrNull { it.date == todayDate }
                    ?.reflectionText
                    ?.takeIf { it.isNotBlank() }
                    ?.let { "- Daily reflection: ${it.take(500)}" }
                val todayRecords = listOf(todayNotes, todayInsights, todayCreatedTasks, habitCheckIns.joinToString("\n"), reflection.orEmpty())
                    .filter { it.isNotBlank() }
                    .joinToString("\n")
                val workspace = items.filter { it.isInWorkspace }.joinToString("\n") { "- ${label(it)}" }
                val candidates = items.joinToString("\n") { "- ${label(it)} (${if (it.isInWorkspace) "in workspace" else "not in workspace"})" }
                val completed = learningTasks.value.filter { it.isCompleted }.take(12).joinToString("\n") { "- Marked complete: ${it.title}" }
                _dailyAdvice.value = AiApiClient.generateWorkspaceDailyAdvice(
                    todayRecords.ifBlank { "(No direct record has been added today.)" },
                    candidates,
                    workspace.ifBlank { "(empty)" },
                    completed.ifBlank { "(No task is currently marked complete.)" },
                    "Recent documents: ${documents.value.sortedByDescending { it.createdAt }.take(6).joinToString("; ") { it.title }}\n" +
                        "Recent insights: ${insights.value.sortedByDescending { it.createdAt }.take(6).joinToString("; ") { it.content.take(120) }}",
                    _uiLanguage.value
                )
            } finally {
                _isGeneratingAdvice.value = false
            }
        }
    }

    fun setSelectedCognitiveLevel(level: String) {
        _selectedCognitiveLevel.value = level
    }

    // Upload & Document Processing state
    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    private val _dailyAdvice = MutableStateFlow<String?>(null)
    val dailyAdvice: StateFlow<String?> = _dailyAdvice.asStateFlow()

    private val _isGeneratingAdvice = MutableStateFlow(false)
    val isGeneratingAdvice: StateFlow<Boolean> = _isGeneratingAdvice.asStateFlow()

    private val _isExtractingFlashNote = MutableStateFlow(false)
    val isExtractingFlashNote: StateFlow<Boolean> = _isExtractingFlashNote.asStateFlow()

    fun resetUploadState() {
        _uploadState.value = UploadState.Idle
    }

    fun generateDailyAdvice(force: Boolean = false) {
        if (_isGeneratingAdvice.value) return
        if (!force && _dailyAdvice.value != null) return
        _isGeneratingAdvice.value = true
        viewModelScope.launch {
            try {
                val pendingTasks = repository.allLearningTasks.first().filter { !it.isCompleted }
                val recentInsights = repository.allInsights.first().take(10)
                val flashNotes = repository.allDocuments.first().filter { it.isFlashNote }.take(10)

                val flashNotesSum = flashNotes.joinToString("; ") { it.content.take(50) }
                val pendingTasksSum = pendingTasks.joinToString("; ") { it.title }
                val insightsSum = recentInsights.joinToString("; ") { it.content.take(50) }

                _dailyAdvice.value = AiApiClient.generateDailyAdvice(
                    flashNotesSum, pendingTasksSum, insightsSum, _uiLanguage.value
                )
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isGeneratingAdvice.value = false
            }
        }
    }

    // Add flash note directly
    fun addFlashNote(content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            val docEntity = DocumentEntity(
                title = if (content.length > 15) content.take(15) + "..." else content,
                content = content,
                summary = "",
                domains = "学习与成长",
                cognitiveLevel = "原始记录",
                terminologyJson = null,
                language = _uiLanguage.value,
                isFlashNote = true
            )
            val id = repository.insertDocument(docEntity).toInt()
            persistDocument(docEntity.copy(id = id))
        }
    }

    fun extractFlashNote(docId: Int) {
        viewModelScope.launch {
            _isExtractingFlashNote.value = true
            try {
                val doc = repository.getDocumentById(docId)
                if (doc != null && doc.isFlashNote) {
                    val result = AiApiClient.extractDocumentInfo("Flash Note", doc.content, _uiLanguage.value)
                    if (result != null) {
                        val documentDomains = aiDomainSelection(result.primaryDomain, result.secondaryDomains, result.primaryDomains)
                        val terminologyJsonStr = result.terminology?.let {
                            val type = Types.newParameterizedType(List::class.java, ExtractedTerminology::class.java)
                            val adapter = Moshi.Builder()
                                .add(KotlinJsonAdapterFactory())
                                .build()
                                .adapter<List<ExtractedTerminology>>(type)
                            adapter.toJson(it)
                        }

                        // Update the document to a formal document
                        val updatedDoc = doc.copy(
                            title = result.title ?: doc.title,
                            summary = result.summary,
                            domains = result.primaryDomains,
                            cognitiveLevel = result.cognitiveLevel,
                            coreDebates = result.coreDebates,
                            actionableSteps = result.actionableSteps,
                            terminologyJson = terminologyJsonStr,
                            isFlashNote = false, // upgraded
                            primaryDomainId = documentDomains.primaryId,
                            secondaryDomainIds = documentDomains.secondaryIds.joinToString(",")
                        )
                        repository.updateDocument(updatedDoc)
                        val persistedDocument = persistDocument(updatedDoc)

                        // Insert generated learning tasks
                        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        result.learningTasks.forEach { task ->
                            val calendar = Calendar.getInstance()
                            calendar.add(Calendar.DAY_OF_YEAR, task.dueDateOffsetDays)
                            val dueDateStr = dateFormat.format(calendar.time)
                            val action = LearningTaskEntity(
                                title = task.title,
                                description = task.description,
                                linkedDocId = docId,
                                dueDate = dueDateStr,
                                isCompleted = false,
                                domains = result.primaryDomains,
                                primaryDomainId = documentDomains.primaryId,
                                secondaryDomainIds = documentDomains.secondaryIds.joinToString(",")
                            )
                            val actionId = repository.insertLearningTask(action).toInt()
                            persistTask(action.copy(id = actionId), persistedDocument)
                            repository.insertKnowledgeLink(
                                KnowledgeLinkEntity(
                                    sourceType = "task",
                                    sourceId = actionId,
                                    targetType = "document",
                                    targetId = docId,
                                    relation = "来源于",
                                    sourcePath = persistedDocument.mdPath
                                )
                            )
                        }

                        // Insert extracted insights
                        result.keyInsights.forEach { ins ->
                            val insight = InsightEntity(
                                documentId = docId,
                                content = ins.content,
                                domains = ins.domains,
                                cognitiveLevel = ins.cognitiveLevel,
                                confidence = ins.confidence,
                                isConfirmed = true,
                                sourceLabel = persistedDocument.title,
                                primaryDomainId = aiDomainSelection(ins.primaryDomain, ins.secondaryDomains, ins.domains).primaryId,
                                secondaryDomainIds = aiDomainSelection(ins.primaryDomain, ins.secondaryDomains, ins.domains).secondaryIds.joinToString(",")
                            )
                            val insightId = repository.insertInsight(insight).toInt()
                            persistInsight(insight.copy(id = insightId), persistedDocument)
                            repository.insertKnowledgeLink(
                                KnowledgeLinkEntity(
                                    sourceType = "insight",
                                    sourceId = insightId,
                                    targetType = "document",
                                    targetId = docId,
                                    relation = "来源于",
                                    sourcePath = persistedDocument.mdPath
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isExtractingFlashNote.value = false
            }
        }
    }

    // Add document and extract key info
    fun addDocument(title: String, content: String, language: String = "中文", sourceUri: Uri? = null, sourceMimeType: String? = null) {
        if (title.isBlank() || content.isBlank()) {
            _uploadState.value = UploadState.Error(if (language == "English") "Title and content cannot be empty!" else "标题与内容不能为空！")
            return
        }

        viewModelScope.launch {
            _uploadState.value = UploadState.Processing
            try {
                val result = AiApiClient.extractDocumentInfo(title, content, language)
                if (result != null) {
                    val documentDomains = aiDomainSelection(result.primaryDomain, result.secondaryDomains, result.primaryDomains)
                    // Convert terminology to JSON string
                    val terminologyJsonStr = result.terminology?.let {
                        val type = Types.newParameterizedType(List::class.java, ExtractedTerminology::class.java)
                        val adapter = Moshi.Builder()
                            .add(KotlinJsonAdapterFactory())
                            .build()
                            .adapter<List<ExtractedTerminology>>(type)
                        adapter.toJson(it)
                    }

                    val sourceBytes = sourceUri?.let { uri ->
                        getApplication<Application>().contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    }
                    val sourceDigest = sourceBytes?.let(StudyMindMapGenerator::digest)
                    // 1. Insert Document
                    val docEntity = DocumentEntity(
                        title = title,
                        content = content,
                        summary = result.summary,
                        domains = result.primaryDomains,
                        cognitiveLevel = result.cognitiveLevel,
                        terminologyJson = terminologyJsonStr,
                        language = language,
                        coreDebates = result.coreDebates,
                        actionableSteps = result.actionableSteps,
                        isFlashNote = false,
                        primaryDomainId = documentDomains.primaryId,
                        secondaryDomainIds = documentDomains.secondaryIds.joinToString(","),
                        sourceMimeType = sourceMimeType,
                        sourceSha256 = sourceDigest
                    )
                    val docId = repository.insertDocument(docEntity).toInt()
                    val attachmentPath = sourceBytes?.let { bytes ->
                        val extension = when {
                            sourceMimeType?.contains("pdf", true) == true -> "pdf"
                            sourceMimeType?.contains("wordprocessingml", true) == true -> "docx"
                            else -> "txt"
                        }
                        vaultManager.writeBytes(
                            "00-Inbox/Attachments/$docId/original.$extension",
                            bytes,
                            sourceMimeType ?: "application/octet-stream"
                        ).getOrThrow()
                    }
                    val persistedDocument = persistDocument(
                        docEntity.copy(id = docId, sourceLabel = title, sourceAttachmentPath = attachmentPath)
                    )

                    // 2. Insert extracted insights
                    result.keyInsights.forEach { ins ->
                        val insight = InsightEntity(
                            documentId = docId,
                            content = ins.content,
                            domains = ins.domains,
                            cognitiveLevel = ins.cognitiveLevel,
                            confidence = ins.confidence,
                            isConfirmed = false,
                            sourceLabel = title,
                            primaryDomainId = aiDomainSelection(ins.primaryDomain, ins.secondaryDomains, ins.domains).primaryId,
                            secondaryDomainIds = aiDomainSelection(ins.primaryDomain, ins.secondaryDomains, ins.domains).secondaryIds.joinToString(",")
                        )
                        val insightId = repository.insertInsight(insight).toInt()
                        persistInsight(insight.copy(id = insightId), persistedDocument)
                        repository.insertKnowledgeLink(
                            KnowledgeLinkEntity(
                                sourceType = "insight",
                                sourceId = insightId,
                                targetType = "document",
                                targetId = docId,
                                relation = "来源于",
                                sourcePath = persistedDocument.mdPath
                            )
                        )
                    }

                    // 3. Insert generated learning tasks
                    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    result.learningTasks.forEach { task ->
                        val calendar = Calendar.getInstance()
                        calendar.add(Calendar.DAY_OF_YEAR, task.dueDateOffsetDays)
                        val dueDateStr = dateFormat.format(calendar.time)

                        val action = LearningTaskEntity(
                            title = task.title,
                            description = task.description,
                            linkedDocId = docId,
                            dueDate = dueDateStr,
                            isCompleted = false,
                            domains = result.primaryDomains,
                            primaryDomainId = documentDomains.primaryId,
                            secondaryDomainIds = documentDomains.secondaryIds.joinToString(",")
                        )
                        val actionId = repository.insertLearningTask(action).toInt()
                        persistTask(action.copy(id = actionId), persistedDocument)
                        repository.insertKnowledgeLink(
                            KnowledgeLinkEntity(
                                sourceType = "task",
                                sourceId = actionId,
                                targetType = "document",
                                targetId = docId,
                                relation = "来源于",
                                sourcePath = persistedDocument.mdPath
                            )
                        )
                    }

                    _uploadState.value = UploadState.Success(title)
                } else {
                    _uploadState.value = UploadState.Error(if (language == "English") "AI extraction failed, please check your settings and key." else "AI 提取失败，请检查服务设置与密钥。")
                }
            } catch (e: Exception) {
                _uploadState.value = UploadState.Error(if (language == "English") "Processing failed: ${e.localizedMessage}" else "处理失败: ${e.localizedMessage}")
            }
        }
    }

    // Confirm Principle Candidate -> Confirmed Principle
    fun manualAddInsight(content: String, domains: String, cognitiveLevel: String) {
        viewModelScope.launch {
            val insight = InsightEntity(
                documentId = -1, // Manual entry, no specific document
                content = content,
                domains = domains,
                cognitiveLevel = cognitiveLevel,
                isConfirmed = true,
                confidence = 1.0f
            )
            val id = repository.insertInsight(insight).toInt()
            persistInsight(insight.copy(id = id), null)
        }
    }

    fun observeStudyArtifact(documentId: Int): StateFlow<StudyArtifactEntity?> =
        repository.observeStudyArtifact(documentId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun generateStudyArtifact(document: DocumentEntity, forceAiEnhancement: Boolean = false) {
        val jobKey = "study_gen_${document.id}"
        if (_aiJobs.value[jobKey]?.status == AiJobStatus.RUNNING) return
        viewModelScope.launch {
            val existing = repository.getStudyArtifact(document.id)
            if (!forceAiEnhancement && existing != null && existing.status == "ready" && !existing.reviewHtmlPath.isNullOrBlank()) {
                val cachedHtml = vaultManager.readText(existing.reviewHtmlPath).getOrNull()
                if (!cachedHtml.isNullOrBlank()) {
                    _studyHtml.value = cachedHtml
                    _studyGeneration.value = StudyGenerationState.Ready(existing)
                    return@launch
                }
            }

            val attachment = document.sourceAttachmentPath ?: existing?.sourceAttachmentPath
            val expectedDigest = document.sourceSha256 ?: existing?.sourceDigest
            if (attachment.isNullOrBlank() || expectedDigest.isNullOrBlank()) {
                _studyGeneration.value = StudyGenerationState.Error("原始资料未保存，请重新导入 PDF、DOCX 或 TXT", document.id)
                return@launch
            }
            val label = if (forceAiEnhancement) "AI 深化导图助学" else "构建导图助学"
            updateAiJob(jobKey, label, AiJobStatus.RUNNING)
            try {
                if (existing?.status != "ready") {
                    _studyGeneration.value = StudyGenerationState.Running("读取原始资料", 15, document.id)
                }
                val bytes = withContext(Dispatchers.IO) { vaultManager.readBytes(attachment).getOrThrow() }
                val digest = StudyMindMapGenerator.digest(bytes)
                if (digest != expectedDigest) {
                    _studyGeneration.value = StudyGenerationState.Error("原始资料已变化，请重新生成", document.id)
                    updateAiJob(jobKey, label, AiJobStatus.ERROR, "原始资料已变化")
                    return@launch
                }
                if (existing?.status != "ready") {
                    _studyGeneration.value = StudyGenerationState.Running("解析章节与结构导图", 45, document.id)
                }
                val parsedSource = withContext(Dispatchers.Default) {
                    DocumentParser.parseBytes(bytes, document.title, document.sourceMimeType ?: "text/plain")
                }
                val mediaPaths = if (document.sourceMimeType?.contains("wordprocessingml", true) == true) {
                    withContext(Dispatchers.IO) {
                        DocumentParser.extractDocxMedia(bytes).map { (name, data) ->
                            val path = "00-Inbox/Attachments/${document.id}/media/$name"
                            val mime = if (name.endsWith(".png", true)) "image/png" else "image/jpeg"
                            vaultManager.writeBytes(path, data, mime).getOrThrow()
                        }
                    }
                } else emptyList()
                var imageIndex = 0
                val source = parsedSource.copy(
                    blocks = parsedSource.blocks.map { block ->
                        if (block.kind == "image" && imageIndex < mediaPaths.size) block.copy(assetPath = mediaPaths[imageIndex++]) else block
                    },
                    assets = mediaPaths
                )

                val month = SimpleDateFormat("yyyy/MM", Locale.ROOT).format(Date())
                val slug = document.title.replace(Regex("[^A-Za-z0-9\\u4e00-\\u9fff-]"), "-").take(48)
                val markdownPath = existing?.mindmapMarkdownPath
                    ?: "04-Knowledge/Mindmaps/$month/${document.id}-${slug}-study.md"
                val htmlPath = markdownPath.removeSuffix(".md") + ".html"

                // 第一阶段：立即使用本地确定性结构引擎秒出 100% 覆盖率导图与复习页（零等待，不卡在“AI 提取知识点”）
                val fastMarkdown = withContext(Dispatchers.Default) {
                    StudyMindMapGenerator.generateMarkdown(source, digest, document.id)
                }
                val fastCoverage = StudyMindMapGenerator.validate(fastMarkdown, source)
                val fastHtml = withContext(Dispatchers.Default) {
                    StudyExperienceHtml.render(fastMarkdown, document.title)
                }
                withContext(Dispatchers.IO) {
                    vaultManager.write(markdownPath, fastMarkdown).getOrThrow()
                    vaultManager.writeText(htmlPath, fastHtml, "text/html").getOrThrow()
                }
                _studyHtml.value = fastHtml
                val ready = StudyArtifactEntity(
                    sourceDocumentId = document.id,
                    sourceAttachmentPath = attachment,
                    sourceDigest = digest,
                    mindmapMarkdownPath = markdownPath,
                    reviewHtmlPath = htmlPath,
                    status = "ready",
                    coveragePercent = fastCoverage.coveragePercent.coerceAtLeast(100),
                    sourceIndex = source.anchors.joinToString(","),
                    updatedAt = System.currentTimeMillis()
                )
                repository.upsertStudyArtifact(ready)
                _studyGeneration.value = StudyGenerationState.Ready(ready)

                // 第二阶段：若用户主动点击刷新/AI 深化，在后台异步调用 AI 增强，完成后静默刷新并通知，绝不阻塞阅读
                if (forceAiEnhancement) {
                    val sourceText = source.blocks.joinToString("\n") { "[${it.id}] ${it.text}" }
                    val aiMarkdown = withTimeoutOrNull(35_000L) {
                        AiApiClient.generateStudyMarkdown(document.title, sourceText, source.anchors)
                    }
                    val validAiMarkdown = aiMarkdown?.takeIf { StudyMindMapGenerator.validate(it, source).isComplete }
                    if (validAiMarkdown != null) {
                        val aiHtml = withContext(Dispatchers.Default) {
                            StudyExperienceHtml.render(validAiMarkdown, document.title)
                        }
                        withContext(Dispatchers.IO) {
                            vaultManager.write(markdownPath, validAiMarkdown).getOrThrow()
                            vaultManager.writeText(htmlPath, aiHtml, "text/html").getOrThrow()
                        }
                        _studyHtml.value = aiHtml
                        repository.upsertStudyArtifact(ready.copy(updatedAt = System.currentTimeMillis()))
                    }
                    _aiJobEvents.tryEmit("已后台更新「${document.title.take(12)}」导图助学")
                }
                refreshVaultIndex(showMessage = false)
                updateAiJob(jobKey, label, AiJobStatus.SUCCESS)
                clearAiJob(jobKey)
            } catch (e: Exception) {
                val errMsg = e.localizedMessage ?: "学习产物生成失败"
                _studyGeneration.value = StudyGenerationState.Error(errMsg, document.id)
                updateAiJob(jobKey, label, AiJobStatus.ERROR, errMsg)
                _aiJobEvents.tryEmit(errMsg)
            }
        }
    }

    fun loadStudyHtml(artifact: StudyArtifactEntity) {
        viewModelScope.launch {
            // 优先直接读取已持久化的复习/导图 HTML，避免每次打开都重新 parse + upsert 触发 Room Flow 循环闪烁
            val existingHtml = withContext(Dispatchers.IO) {
                artifact.reviewHtmlPath?.let { vaultManager.readText(it).getOrNull() }
            }
            if (!existingHtml.isNullOrBlank() && !existingHtml.contains("class=\"grain\"")) {
                if (_studyHtml.value != existingHtml) {
                    _studyHtml.value = existingHtml
                }
                if (_studyGeneration.value is StudyGenerationState.Running) {
                    _studyGeneration.value = StudyGenerationState.Ready(artifact)
                }
                return@launch
            }

            val regenerated = runCatching {
                val document = repository.getDocumentById(artifact.sourceDocumentId)
                val title = document?.title ?: "Study material"
                val savedMarkdown = withContext(Dispatchers.IO) {
                    artifact.mindmapMarkdownPath
                        ?.let { vaultManager.readText(it).getOrNull() }
                        ?.takeIf { it.isNotBlank() }
                }
                val markdown = if (savedMarkdown != null && !savedMarkdown.contains("generator_version: 1")) {
                    savedMarkdown
                } else {
                    val bytes = withContext(Dispatchers.IO) {
                        vaultManager.readBytes(artifact.sourceAttachmentPath).getOrNull()
                    } ?: return@runCatching null
                    val source = withContext(Dispatchers.Default) {
                        DocumentParser.parseBytes(bytes, title, document?.sourceMimeType ?: "text/plain")
                    }
                    withContext(Dispatchers.Default) {
                        StudyMindMapGenerator.generateMarkdown(source, artifact.sourceDigest, artifact.sourceDocumentId)
                    }.also { generated ->
                        withContext(Dispatchers.IO) {
                            artifact.mindmapMarkdownPath?.let { vaultManager.write(it, generated).getOrThrow() }
                        }
                    }
                }
                val html = withContext(Dispatchers.Default) {
                    StudyExperienceHtml.render(markdown, title)
                }
                val htmlPath = artifact.reviewHtmlPath
                    ?: artifact.mindmapMarkdownPath?.removeSuffix(".md")?.plus(".html")
                withContext(Dispatchers.IO) {
                    htmlPath?.let { vaultManager.writeText(it, html, "text/html").getOrThrow() }
                }
                if (artifact.status != "ready" || artifact.reviewHtmlPath != htmlPath) {
                    repository.upsertStudyArtifact(
                        artifact.copy(
                            reviewHtmlPath = htmlPath,
                            status = "ready",
                            coveragePercent = artifact.coveragePercent.coerceAtLeast(100),
                            errorMessage = null,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
                html
            }.getOrNull()
            val finalHtml = regenerated ?: existingHtml
            if (_studyHtml.value != finalHtml) {
                _studyHtml.value = finalHtml
            }
            if (_studyGeneration.value is StudyGenerationState.Running) {
                _studyGeneration.value = StudyGenerationState.Ready(artifact)
            }
        }
    }

    fun clearStudyHtml() { _studyHtml.value = null }

    fun confirmInsight(insight: InsightEntity) {
        viewModelScope.launch {
            val confirmed = insight.copy(isConfirmed = true)
            repository.updateInsight(confirmed)
            persistInsight(confirmed, repository.getDocumentById(confirmed.documentId))
        }
    }

    fun updateInsight(insight: InsightEntity) {
        viewModelScope.launch {
            repository.updateInsight(insight)
            persistInsight(insight, repository.getDocumentById(insight.documentId))
        }
    }

    fun renameKnowledgeNode(type: String, id: Int, title: String) {
        val value = title.trim()
        if (value.isBlank()) return
        viewModelScope.launch {
            when (type.uppercase()) {
                "DOCUMENT" -> documents.value.firstOrNull { it.id == id }?.let { document ->
                    val updated = document.copy(title = value)
                    repository.updateDocument(updated)
                    persistDocument(updated)
                }
                "INSIGHT" -> insights.value.firstOrNull { it.id == id }?.let { insight ->
                    val updated = insight.copy(content = value)
                    repository.updateInsight(updated)
                    persistInsight(updated, repository.getDocumentById(updated.documentId))
                }
                "ACTION" -> learningTasks.value.firstOrNull { it.id == id }?.let { task ->
                    val updated = task.copy(title = value)
                    repository.updateLearningTask(updated)
                    persistTask(updated, repository.getDocumentById(updated.linkedDocId))
                }
                "HABIT" -> habits.value.firstOrNull { it.id == id }?.let { habit ->
                    val updated = habit.copy(title = value)
                    repository.updateHabit(updated)
                    persistHabit(updated)
                }
            }
        }
    }

    fun deleteInsight(insight: InsightEntity) {
        viewModelScope.launch {
            val derivedHabits = repository.getHabitsForInsight(insight.id)
            val workspaceRefs = setOf("insight" to insight.id) + derivedHabits.map { "habit" to it.id }
            if (!deleteMarkdownFiles(listOf(insight.mdPath) + derivedHabits.map { it.mdPath }, workspaceRefs)) return@launch
            db.withTransaction {
                repository.deleteKnowledgeLinksForEntity("insight", insight.id)
                repository.deleteDailyWorkspaceItemsForEntity("insight", insight.id)
                derivedHabits.forEach { habit ->
                    repository.deleteKnowledgeLinksForEntity("habit", habit.id)
                    repository.deleteDailyWorkspaceItemsForEntity("habit", habit.id)
                    repository.deleteHabitCheckInsForHabit(habit.id)
                    repository.deleteHabit(habit)
                }
                repository.deleteInsight(insight)
            }
            refreshVaultIndex(showMessage = false)
            _vaultMessage.value = "已彻底删除认知卡片及其 Markdown、关系和工作区痕迹"
        }
    }

    fun deleteDocument(document: DocumentEntity) {
        viewModelScope.launch {
            val insightsToDelete = repository.getInsightsForDocumentOnce(document.id)
            val tasksToDelete = repository.getLearningTasksForDocument(document.id)
            val habitsToDelete = (repository.getHabitsForDocument(document.id) +
                insightsToDelete.flatMap { repository.getHabitsForInsight(it.id) }).distinctBy { it.id }
            val coachingMessageIds = repository.getCoachingMessageIdsForDocument(document.id).toSet()
            val markdownPaths = listOf(document.mdPath) +
                insightsToDelete.map { it.mdPath } +
                tasksToDelete.map { it.mdPath } +
                habitsToDelete.map { it.mdPath }
            val studyArtifact = repository.getStudyArtifact(document.id)
            val artifactPaths = listOf(
                studyArtifact?.mindmapMarkdownPath,
                studyArtifact?.reviewHtmlPath,
                document.sourceAttachmentPath
            )
            val workspaceRefs = buildSet {
                add("document" to document.id)
                insightsToDelete.forEach { add("insight" to it.id) }
                tasksToDelete.forEach { add("action" to it.id) }
                habitsToDelete.forEach { add("habit" to it.id) }
            }
            if (!deleteMarkdownFiles(markdownPaths + artifactPaths, workspaceRefs)) return@launch

            db.withTransaction {
                repository.clearCoachingMessagesForDocument(document.id)
                repository.deleteKnowledgeLinksForEntity("document", document.id)
                repository.deleteDailyWorkspaceItemsForEntity("document", document.id)
                insightsToDelete.forEach { insight ->
                    repository.deleteKnowledgeLinksForEntity("insight", insight.id)
                    repository.deleteDailyWorkspaceItemsForEntity("insight", insight.id)
                    repository.deleteInsight(insight)
                }
                tasksToDelete.forEach { task ->
                    repository.deleteKnowledgeLinksForEntity("action", task.id)
                    repository.deleteDailyWorkspaceItemsForEntity("action", task.id)
                    repository.deleteLearningTask(task)
                }
                habitsToDelete.forEach { habit ->
                    repository.deleteKnowledgeLinksForEntity("habit", habit.id)
                    repository.deleteDailyWorkspaceItemsForEntity("habit", habit.id)
                    repository.deleteHabitCheckInsForHabit(habit.id)
                    repository.deleteHabit(habit)
                }
                repository.deleteDocument(document)
                repository.deleteStudyArtifact(document.id)
            }
            saveManualConnections(_manualConnections.value.filterNot { it.first == document.id || it.second == document.id }.toSet())
            if (coachingMessageIds.isNotEmpty()) {
                val remainingActedIds = _actedMessageIds.value - coachingMessageIds
                _actedMessageIds.value = remainingActedIds
                getApplication<Application>().getSharedPreferences("ai_api_settings", android.content.Context.MODE_PRIVATE)
                    .edit().putString("actioned_message_ids", remainingActedIds.joinToString(",")).apply()
            }
            if (_selectedCoachingDoc.value?.id == document.id) exitCoachingDoc()
            refreshVaultIndex(showMessage = false)
            _vaultMessage.value = "已彻底删除笔记及其 Markdown、提取内容、关系和工作区痕迹"
        }
    }

    // Toggle and manage tasks
    fun toggleTask(task: LearningTaskEntity) {
        viewModelScope.launch {
            val updated = task.copy(isCompleted = !task.isCompleted)
            repository.updateLearningTask(updated)
            persistTask(updated, repository.getDocumentById(updated.linkedDocId))
        }
    }

    fun updateTaskDetails(task: LearningTaskEntity, title: String, description: String, dueDate: String, estimatedMinutes: Int) {
        viewModelScope.launch {
            val updated = task.copy(
                title = title,
                description = description,
                dueDate = dueDate,
                estimatedMinutes = estimatedMinutes
            )
            repository.updateLearningTask(updated)
            persistTask(updated, repository.getDocumentById(updated.linkedDocId))
        }
    }

    fun deleteTask(task: LearningTaskEntity) {
        viewModelScope.launch {
            val workspaceRefs = setOf("action" to task.id, "task" to task.id)
            deleteMarkdownFiles(listOfNotNull(task.mdPath), workspaceRefs)
            db.withTransaction {
                repository.deleteKnowledgeLinksForEntity("action", task.id)
                repository.deleteKnowledgeLinksForEntity("task", task.id)
                repository.deleteDailyWorkspaceItemsForEntity("action", task.id)
                repository.deleteDailyWorkspaceItemsForEntity("task", task.id)
                repository.deleteLearningTask(task)
            }
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            val workspaceRefs = setOf("habit" to habit.id)
            deleteMarkdownFiles(listOfNotNull(habit.mdPath), workspaceRefs)
            db.withTransaction {
                repository.deleteKnowledgeLinksForEntity("habit", habit.id)
                repository.deleteDailyWorkspaceItemsForEntity("habit", habit.id)
                repository.deleteHabitCheckInsForHabit(habit.id)
                repository.deleteHabit(habit)
            }
        }
    }

    // Manual inserting helpers for proactive AI Coach suggestions with user approval
    fun insertManualInsight(content: String, domains: String, cognitiveLevel: String, documentId: Int) {
        viewModelScope.launch {
            val source = repository.getDocumentById(documentId)
            val insight = InsightEntity(
                documentId = documentId,
                content = content,
                domains = domains,
                cognitiveLevel = cognitiveLevel,
                confidence = 1.0f,
                isConfirmed = true,
                sourceLabel = source?.title
            )
            val id = repository.insertInsight(insight).toInt()
            persistInsight(insight.copy(id = id), source)
            if (source != null) repository.insertKnowledgeLink(
                KnowledgeLinkEntity(
                    sourceType = "insight",
                    sourceId = id,
                    targetType = "document",
                    targetId = documentId,
                    relation = "来源于",
                    sourcePath = source.mdPath
                )
            )
        }
    }

    fun insertManualLearningTask(title: String, description: String, linkedDocId: Int, dueDateOffsetDays: Int) {
        viewModelScope.launch {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, dueDateOffsetDays)
            val dueDateStr = dateFormat.format(calendar.time)

            val source = repository.getDocumentById(linkedDocId)
            val task = LearningTaskEntity(
                title = title,
                description = description,
                linkedDocId = linkedDocId,
                isCompleted = false,
                dueDate = dueDateStr,
                domains = source?.domains.orEmpty()
            )
            val id = repository.insertLearningTask(task).toInt()
            persistTask(task.copy(id = id), source)
            if (source != null) repository.insertKnowledgeLink(
                KnowledgeLinkEntity(
                    sourceType = "task",
                    sourceId = id,
                    targetType = "document",
                    targetId = linkedDocId,
                    relation = "来源于",
                    sourcePath = source.mdPath
                )
            )
        }
    }

    fun createQuickAction(
        title: String,
        description: String = "",
        primaryDomainId: String = "personal-growth",
        estimatedMinutes: Int = 15,
        dueDateOffsetDays: Int = 0,
        addToTodayWorkspace: Boolean = true
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return
        viewModelScope.launch {
            val available = repository.getLifeDomainsOnce().filter { it.isActive }.ifEmpty { LifeDomainDefaults.domains }
            val selection = domainSelection(
                primaryDomainId = primaryDomainId,
                secondaryDomainIds = "",
                legacyDomains = "",
                available = available
            )
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, dueDateOffsetDays)
            val dueDateStr = dateFormat.format(calendar.time)

            val task = LearningTaskEntity(
                title = cleanTitle,
                description = description.trim(),
                linkedDocId = -1,
                isCompleted = false,
                dueDate = dueDateStr,
                domains = LifeDomainDefaults.displayNames(selection.primaryId, "", available),
                estimatedMinutes = estimatedMinutes.coerceIn(5, 240),
                primaryDomainId = selection.primaryId
            )
            val id = repository.insertLearningTask(task).toInt()
            persistTask(task.copy(id = id), null)
            if (addToTodayWorkspace) {
                val current = repository.getDailyWorkspaceItemsOnce(todayDate)
                val order = current.count { it.isInWorkspace }
                repository.upsertDailyWorkspaceItem(
                    DailyWorkspaceItemEntity(todayDate, "action", id, isInWorkspace = true, sortOrder = order)
                )
                refreshDailyWorkspaceMarkdown()
            }
        }
    }

    fun addHabit(
        title: String,
        description: String = "",
        primaryDomainId: String = "personal-growth",
        secondaryDomainIds: List<String> = emptyList()
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val available = repository.getLifeDomainsOnce().filter { it.isActive }.ifEmpty { LifeDomainDefaults.domains }
            val selection = domainSelection(
                primaryDomainId = primaryDomainId,
                secondaryDomainIds = secondaryDomainIds.joinToString(","),
                legacyDomains = "",
                available = available
            )
            val habit = HabitEntity(
                title = title.trim(),
                description = description.trim(),
                domains = LifeDomainDefaults.displayNames(
                    selection.primaryId,
                    selection.secondaryIds.joinToString(","),
                    available
                ),
                primaryDomainId = selection.primaryId,
                secondaryDomainIds = selection.secondaryIds.joinToString(",")
            )
            val id = repository.insertHabit(habit).toInt()
            persistHabit(habit.copy(id = id))
            val current = repository.getDailyWorkspaceItemsOnce(todayDate)
            val order = current.count { it.isInWorkspace }
            repository.upsertDailyWorkspaceItem(
                DailyWorkspaceItemEntity(todayDate, "habit", id, isInWorkspace = true, sortOrder = order)
            )
            refreshDailyWorkspaceMarkdown()
        }
    }

    fun toggleHabit(habit: HabitEntity) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            val existing = repository.getHabitCheckIn(habit.id, today)
            if (existing == null) {
                repository.insertHabitCheckIn(HabitCheckInEntity(habitId = habit.id, date = today))
                persistHabitCheckIn(habit, today, true)
            } else {
                repository.deleteHabitCheckIn(existing)
                persistHabitCheckIn(habit, today, false)
            }
            persistHabit(habit)
        }
    }

    fun archiveHabit(habit: HabitEntity) {
        viewModelScope.launch {
            val archived = habit.copy(isActive = false)
            repository.updateHabit(archived)
            persistHabit(archived)
        }
    }

    // Active Document for coaching session
    private val _selectedCoachingDoc = MutableStateFlow<DocumentEntity?>(null)
    val selectedCoachingDoc: StateFlow<DocumentEntity?> = _selectedCoachingDoc.asStateFlow()

    private val _coachingHistory = MutableStateFlow<List<CoachingMessageEntity>>(emptyList())
    val coachingHistory: StateFlow<List<CoachingMessageEntity>> = _coachingHistory.asStateFlow()

    private var coachingHistoryJob: Job? = null
    private val _respondingCoachingDocumentIds = MutableStateFlow<Set<Int>>(emptySet())
    private val _streamingCoachingResponses = MutableStateFlow<Map<Int, String>>(emptyMap())
    val isCoachingResponding: StateFlow<Boolean> = combine(
        _selectedCoachingDoc,
        _respondingCoachingDocumentIds
    ) { selectedDocument, respondingDocumentIds ->
        selectedDocument?.id?.let { it in respondingDocumentIds } ?: false
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val streamingCoachingResponse: StateFlow<String?> = combine(
        _selectedCoachingDoc,
        _streamingCoachingResponses
    ) { selectedDocument, streamingMap ->
        selectedDocument?.id?.let { streamingMap[it] }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun selectCoachingDoc(doc: DocumentEntity) {
        coachingHistoryJob?.cancel()
        _selectedCoachingDoc.value = doc
        _coachingHistory.value = emptyList()
        coachingHistoryJob = viewModelScope.launch {
            repository.getCoachingMessagesForDocument(doc.id).collect { messages ->
                // A previous document's Room observer can emit after a fast switch.
                // Only the selected document is allowed to update the visible conversation.
                if (_selectedCoachingDoc.value?.id == doc.id) {
                    _coachingHistory.value = messages
                }
            }
        }
    }

    fun exitCoachingDoc() {
        coachingHistoryJob?.cancel()
        coachingHistoryJob = null
        _selectedCoachingDoc.value = null
        _coachingHistory.value = emptyList()
    }

    fun sendCoachingMessage(text: String) {
        val doc = _selectedCoachingDoc.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            try {
                // Snapshot this document's history before appending the current message.
                // The mentor client adds userMessage itself, and must never receive another document's history.
                val historyBeforeMessage = repository.getCoachingMessagesForDocument(doc.id).first()
                repository.insertCoachingMessage(
                    CoachingMessageEntity(documentId = doc.id, role = "user", content = text)
                )
                _respondingCoachingDocumentIds.update { it + doc.id }

                // Build omniscient user context summary ("Read all of my things" requirement)
                val allDocs = documents.value
                val allInsights = insights.value
                val allTasks = learningTasks.value

                val contextBuilder = StringBuilder()
                contextBuilder.append("=== USER'S FULL COGNITIVE STATE AND ENVIRONMENT ===\n")
                contextBuilder.append("All Other Second Brain Documents:\n")
                allDocs.filter { it.id != doc.id }.forEach { otherDoc ->
                    contextBuilder.append("- Title: \"${otherDoc.title}\" | Domains: ${otherDoc.domains} | Level: ${otherDoc.cognitiveLevel} | Summary: ${otherDoc.summary}\n")
                }
                contextBuilder.append("\nAll Active Cognitive Cards & Principles in Second Brain:\n")
                allInsights.forEach { insight ->
                    val status = if (insight.isConfirmed) "Confirmed Principle" else "Candidate Insight"
                    contextBuilder.append("- Card: \"${insight.content}\" | Level: ${insight.cognitiveLevel} | Domains: ${insight.domains} | Status: $status\n")
                }
                contextBuilder.append("\nAll Tasks and Active Daily Supervision Actions:\n")
                allTasks.forEach { task ->
                    val status = if (task.isCompleted) "Completed" else "Pending"
                    contextBuilder.append("- Task: \"${task.title}\" | Instruction: ${task.description} | Due Date: ${task.dueDate} | Status: $status\n")
                }

                val fullContext = contextBuilder.toString()
                val studyContext = repository.getStudyArtifact(doc.id)?.let { artifact ->
                    artifact.mindmapMarkdownPath?.let { path -> vaultManager.readText(path).getOrNull() }
                }
                val coachDocumentContent = buildString {
                    append(doc.content)
                    if (!studyContext.isNullOrBlank()) {
                        append("\n\n=== COMPLETE STUDY MARKDOWN ===\n")
                        append(studyContext)
                    }
                }

                val jobKey = "coach_chat_${doc.id}"
                val jobLabel = "AI 导师对话回复"
                updateAiJob(jobKey, jobLabel, AiJobStatus.RUNNING)
                val response = AiApiClient.chatWithMentor(
                    docTitle = doc.title,
                    docContent = coachDocumentContent,
                    fullContextSummary = fullContext,
                    chatHistory = historyBeforeMessage,
                    userMessage = text,
                    onPartial = { partial ->
                        _streamingCoachingResponses.update { it + (doc.id to partial) }
                        updateAiJob(jobKey, jobLabel, AiJobStatus.RUNNING, partialText = partial)
                    }
                )
                repository.insertCoachingMessage(
                    CoachingMessageEntity(documentId = doc.id, role = "model", content = response)
                )
                updateAiJob(jobKey, jobLabel, AiJobStatus.SUCCESS)
                clearAiJob(jobKey)
            } finally {
                _streamingCoachingResponses.update { it - doc.id }
                _respondingCoachingDocumentIds.update { it - doc.id }
            }
        }
    }

    fun clearCoachingHistory() {
        val doc = _selectedCoachingDoc.value ?: return
        viewModelScope.launch {
            repository.clearCoachingMessagesForDocument(doc.id)
            if (_selectedCoachingDoc.value?.id == doc.id) {
                _coachingHistory.value = emptyList()
            }
        }
    }

    // Daily reflection and supervision
    private val _todayCheckIn = MutableStateFlow<DailyCheckInEntity?>(null)
    val todayCheckIn: StateFlow<DailyCheckInEntity?> = _todayCheckIn.asStateFlow()

    private val _isCheckInSubmitting = MutableStateFlow(false)
    val isCheckInSubmitting: StateFlow<Boolean> = _isCheckInSubmitting.asStateFlow()

    // ==========================================
    // MANUAL DOCUMENT CONNECTIONS (CONCEPT MAP)
    // ==========================================
    private val _manualConnections = MutableStateFlow<Set<Pair<Int, Int>>>(emptySet())
    val manualConnections: StateFlow<Set<Pair<Int, Int>>> = _manualConnections.asStateFlow()

    private fun loadManualConnections() {
        val sharedPref = getApplication<Application>().getSharedPreferences("ai_api_settings", android.content.Context.MODE_PRIVATE)
        val connStr = sharedPref.getString("manual_doc_connections", "") ?: ""
        val set = mutableSetOf<Pair<Int, Int>>()
        if (connStr.isNotEmpty()) {
            connStr.split(",").forEach { pairStr ->
                val parts = pairStr.split("-")
                if (parts.size == 2) {
                    val id1 = parts[0].toIntOrNull()
                    val id2 = parts[1].toIntOrNull()
                    if (id1 != null && id2 != null) {
                        set.add(Pair(id1, id2))
                    }
                }
            }
        }
        _manualConnections.value = set
    }

    fun addDocumentConnection(id1: Int, id2: Int) {
        val current = _manualConnections.value.toMutableSet()
        val minId = minOf(id1, id2)
        val maxId = maxOf(id1, id2)
        current.add(Pair(minId, maxId))
        saveManualConnections(current)
    }

    fun removeDocumentConnection(id1: Int, id2: Int) {
        val current = _manualConnections.value.toMutableSet()
        val minId = minOf(id1, id2)
        val maxId = maxOf(id1, id2)
        current.remove(Pair(minId, maxId))
        saveManualConnections(current)
    }

    private fun saveManualConnections(set: Set<Pair<Int, Int>>) {
        _manualConnections.value = set
        val connStr = set.joinToString(",") { "${it.first}-${it.second}" }
        val sharedPref = getApplication<Application>().getSharedPreferences("ai_api_settings", android.content.Context.MODE_PRIVATE)
        sharedPref.edit().putString("manual_doc_connections", connStr).apply()
    }

    fun submitDailyCheckIn(reflection: String) {
        if (reflection.isBlank()) return
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        viewModelScope.launch {
            _isCheckInSubmitting.value = true

            // Generate daily tasks summary
            val completedCount = learningTasks.value.filter { it.isCompleted }.size
            val pendingCount = learningTasks.value.filter { !it.isCompleted }.size
            val tasksSummary = "今日已完成学习任务：$completedCount 项，待完成：$pendingCount 项。"

            // Request feedback from AI coach
            val feedback = AiApiClient.reviewDailyCheckIn(reflection, tasksSummary)

            val checkInEntity = DailyCheckInEntity(
                date = todayStr,
                reflectionText = reflection,
                coachFeedback = feedback,
                isCompleted = true
            )
            val id = repository.insertDailyCheckIn(checkInEntity).toInt()
            val persisted = persistCheckIn(checkInEntity.copy(id = id))
            _todayCheckIn.value = persisted

            _isCheckInSubmitting.value = false
        }
    }

    private suspend fun persistDocument(document: DocumentEntity): DocumentEntity {
        val folder = if (document.isFlashNote) "00-Inbox/Captures" else "04-Knowledge/Notes"
        val path = document.mdPath ?: vaultManager.suggestedPath(folder, document.title, document.id, document.createdAt)
        val markdown = MarkdownCodec.encode(
            metadata = mapOf(
                "id" to "document-${document.id}",
                "title" to document.title,
                "type" to if (document.isFlashNote) "capture" else "document",
                "level" to document.cognitiveLevel,
                "primary_domain" to document.primaryDomainId,
                "secondary_domains" to document.secondaryDomainIds.toDomainIdList(),
                "domains" to domainList(document.domains),
                "status" to document.status,
                "source" to document.sourceLabel,
                "source_attachment" to document.sourceAttachmentPath,
                "source_mime_type" to document.sourceMimeType,
                "source_sha256" to document.sourceSha256,
                "source_parse_version" to document.sourceParseVersion,
                "created_at" to isoTime(document.createdAt),
                "ai_generated" to false
            ),
            title = document.title,
            body = document.content
        )
        return vaultManager.write(path, markdown).fold(
            onSuccess = { savedPath ->
                updateVaultSnapshot(VaultMarkdownFile(savedPath, markdown, MarkdownCodec.metadata(markdown)))
                document.copy(mdPath = savedPath).also { repository.updateDocument(it) }
            },
            onFailure = {
                _vaultMessage.value = "Markdown 保存失败：${it.localizedMessage}"
                document
            }
        )
    }

    private suspend fun persistInsight(insight: InsightEntity, source: DocumentEntity?): InsightEntity {
        val title = insight.content.lineSequence().firstOrNull().orEmpty().take(36).ifBlank { "认知" }
        val folder = if (insight.cognitiveLevel.equals("PRINCIPLE", true) || insight.cognitiveLevel == "原则") {
            "04-Knowledge/Principles"
        } else {
            "04-Knowledge/Notes"
        }
        val path = insight.mdPath ?: vaultManager.suggestedPath(folder, title, insight.id, insight.createdAt)
        val sourceLink = source?.mdPath?.let { "[[${it.removeSuffix(".md")}]]" }
        val markdown = MarkdownCodec.encode(
            metadata = mapOf(
                "id" to "insight-${insight.id}",
                "title" to title,
                "type" to "insight",
                "level" to insight.cognitiveLevel,
                "primary_domain" to insight.primaryDomainId,
                "secondary_domains" to insight.secondaryDomainIds.toDomainIdList(),
                "domains" to domainList(insight.domains),
                "status" to if (insight.isConfirmed) "confirmed" else "candidate",
                "confidence" to insight.confidence,
                "source" to sourceLink,
                "created_at" to isoTime(insight.createdAt),
                "ai_generated" to true,
                "user_confirmed" to insight.isConfirmed
            ),
            title = title,
            body = buildString {
                appendLine(insight.content)
                sourceLink?.let { appendLine("\n## 来源\n\n- $it") }
            }
        )
        return vaultManager.write(path, markdown).fold(
            onSuccess = { savedPath ->
                updateVaultSnapshot(VaultMarkdownFile(savedPath, markdown, MarkdownCodec.metadata(markdown)))
                insight.copy(mdPath = savedPath).also { repository.updateInsight(it) }
            },
            onFailure = {
                _vaultMessage.value = "认知 Markdown 保存失败：${it.localizedMessage}"
                insight
            }
        )
    }

    private suspend fun persistTask(task: LearningTaskEntity, source: DocumentEntity?): LearningTaskEntity {
        val path = task.mdPath ?: vaultManager.suggestedPath("02-Actions", task.title, task.id, task.createdAt)
        val sourceLink = source?.mdPath?.let { "[[${it.removeSuffix(".md")}]]" }
        val markdown = MarkdownCodec.encode(
            metadata = mapOf(
                "id" to "action-${task.id}",
                "title" to task.title,
                "type" to "action",
                "level" to "行动",
                "primary_domain" to task.primaryDomainId,
                "secondary_domains" to task.secondaryDomainIds.toDomainIdList(),
                "domains" to domainList(task.domains.ifBlank { source?.domains.orEmpty() }),
                "status" to if (task.isCompleted) "done" else "active",
                "due" to task.dueDate,
                "priority" to task.priority,
                "estimated_minutes" to task.estimatedMinutes,
                "source" to sourceLink,
                "created_at" to isoTime(task.createdAt),
                "ai_generated" to true
            ),
            title = task.title,
            body = buildString {
                appendLine(task.description)
                sourceLink?.let { appendLine("\n## 来源\n\n- $it") }
            }
        )
        return vaultManager.write(path, markdown).fold(
            onSuccess = { savedPath ->
                updateVaultSnapshot(VaultMarkdownFile(savedPath, markdown, MarkdownCodec.metadata(markdown)))
                task.copy(mdPath = savedPath).also { repository.updateLearningTask(it) }
            },
            onFailure = {
                _vaultMessage.value = "行动 Markdown 保存失败：${it.localizedMessage}"
                task
            }
        )
    }

    private suspend fun persistHabit(habit: HabitEntity): HabitEntity {
        val path = habit.mdPath ?: vaultManager.suggestedPath("03-Habits", habit.title, habit.id, habit.createdAt)
        val sourceDocument = habit.sourceDocumentId?.let { repository.getDocumentById(it) }
        val sourceLink = sourceDocument?.mdPath?.let { "[[${it.removeSuffix(".md")}]]" }
        val markdown = MarkdownCodec.encode(
            metadata = mapOf(
                "id" to "habit-${habit.id}",
                "title" to habit.title,
                "type" to "habit",
                "level" to "习惯",
                "primary_domain" to habit.primaryDomainId,
                "secondary_domains" to habit.secondaryDomainIds.toDomainIdList(),
                "domains" to domainList(habit.domains),
                "status" to if (habit.isActive) "active" else "archived",
                "frequency" to habit.frequency,
                "target_count" to habit.targetCount,
                "source" to sourceLink,
                "created_at" to isoTime(habit.createdAt)
            ),
            title = habit.title,
            body = habit.description
        )
        return vaultManager.write(path, markdown).fold(
            onSuccess = { savedPath ->
                updateVaultSnapshot(VaultMarkdownFile(savedPath, markdown, MarkdownCodec.metadata(markdown)))
                habit.copy(mdPath = savedPath).also { repository.updateHabit(it) }
            },
            onFailure = {
                _vaultMessage.value = "习惯 Markdown 保存失败：${it.localizedMessage}"
                habit
            }
        )
    }

    private suspend fun persistHabitCheckIn(habit: HabitEntity, date: String, completed: Boolean) {
        val path = "03-Habits/Check-ins/${date.take(7).replace('-', '/')}/$date-${habit.id}.md"
        val markdown = MarkdownCodec.encode(
            metadata = mapOf(
                "id" to "habit-check-${habit.id}-$date",
                "title" to "${habit.title} · $date",
                "type" to "habit_check_in",
                "level" to "复盘",
                "primary_domain" to habit.primaryDomainId,
                "secondary_domains" to habit.secondaryDomainIds.toDomainIdList(),
                "domains" to domainList(habit.domains),
                "status" to if (completed) "done" else "undone",
                "date" to date,
                "habit" to habit.mdPath?.let { "[[${it.removeSuffix(".md")}]]" }
            ),
            title = "${habit.title} · $date",
            body = if (completed) "- [x] 今日已完成" else "- [ ] 今日已撤销"
        )
        vaultManager.write(path, markdown)
            .onSuccess { savedPath ->
                updateVaultSnapshot(VaultMarkdownFile(savedPath, markdown, MarkdownCodec.metadata(markdown)))
            }
            .onFailure {
                _vaultMessage.value = "习惯打卡保存失败：${it.localizedMessage}"
            }
    }

    private suspend fun persistCheckIn(checkIn: DailyCheckInEntity): DailyCheckInEntity {
        val path = checkIn.mdPath ?: "01-Daily/${checkIn.date.take(7).replace('-', '/')}/${checkIn.date}.md"
        val markdown = MarkdownCodec.encode(
            metadata = mapOf(
                "id" to "review-${checkIn.id}",
                "title" to "${checkIn.date} 每日回顾",
                "type" to "review",
                "level" to "复盘",
                "domains" to emptyList<String>(),
                "status" to "complete",
                "date" to checkIn.date,
                "ai_generated" to false,
                "created_at" to isoTime(checkIn.createdAt)
            ),
            title = "${checkIn.date} 每日回顾",
            body = "## 我的记录\n\n${checkIn.reflectionText}\n\n## AI 教练反馈\n\n> AI 生成内容\n\n${checkIn.coachFeedback}"
        )
        return vaultManager.write(path, markdown).fold(
            onSuccess = { savedPath ->
                updateVaultSnapshot(VaultMarkdownFile(savedPath, markdown, MarkdownCodec.metadata(markdown)))
                checkIn.copy(mdPath = savedPath).also { repository.insertDailyCheckIn(it) }
            },
            onFailure = {
                _vaultMessage.value = "每日回顾保存失败：${it.localizedMessage}"
                checkIn
            }
        )
    }

    private fun domainList(domains: String): List<String> = domains
        .split(',', '，')
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .ifEmpty { listOf("学习与成长") }

    private fun aiDomainSelection(primary: String?, secondary: String?, legacy: String): DomainSelection =
        domainSelection(
            primaryDomainId = primary.orEmpty(),
            secondaryDomainIds = secondary.orEmpty(),
            legacyDomains = legacy,
            available = activeLifeDomains.value.ifEmpty { LifeDomainDefaults.domains }
        )

    private fun isoTime(timestamp: Long): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault()).format(Date(timestamp))

    init {
        // Initialize AiApiClient and load preferences
        AiApiClient.initialize(application)
        loadApiProviders()
        val sharedPref = application.getSharedPreferences("ai_api_settings", android.content.Context.MODE_PRIVATE)
        _uiLanguage.value = sharedPref.getString("ui_language", "中文") ?: "中文"
        loadManualConnections()
        loadActionedMessageIds()

        viewModelScope.launch {
            refreshVaultIndex(showMessage = false)
            migrateRoomDataToMarkdown()
            refreshVaultIndex(showMessage = false)
        }

        // Load today's check in
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            val checkIn = repository.getDailyCheckInForDate(todayStr)
            _todayCheckIn.value = checkIn
        }
    }
}
