package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.api.AiApiClient
import com.example.api.ApiProvider
import com.example.api.ExtractedTerminology
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

sealed interface UploadState {
    object Idle : UploadState
    object Processing : UploadState
    data class Success(val docTitle: String) : UploadState
    data class Error(val message: String) : UploadState
}

class LifeOSViewModel(application: Application) : AndroidViewModel(application) {

    private val db = LifeOSDatabase.getDatabase(application)
    private val repository = LifeOSRepository(db.lifeOSDao())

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

    fun selectTab(tab: Int) {
        _currentTab.value = tab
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
            val matchesDomain = domain == "All" || insight.domains.contains(domain, ignoreCase = true)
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

    fun setSelectedCognitiveLevel(level: String) {
        _selectedCognitiveLevel.value = level
    }

    // Upload & Document Processing state
    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    private val _dailyAdvice = MutableStateFlow<String?>(null)
    val dailyAdvice: StateFlow<String?> = _dailyAdvice.asStateFlow()

    private val _isExtractingFlashNote = MutableStateFlow(false)
    val isExtractingFlashNote: StateFlow<Boolean> = _isExtractingFlashNote.asStateFlow()

    fun resetUploadState() {
        _uploadState.value = UploadState.Idle
    }

    fun generateDailyAdvice(force: Boolean = false) {
        if (!force && _dailyAdvice.value != null) return
        _dailyAdvice.value = null // Show loading state
        viewModelScope.launch {
            val pendingTasks = repository.allLearningTasks.first().filter { !it.isCompleted }
            val recentInsights = repository.allInsights.first().take(10)
            val flashNotes = repository.allDocuments.first().filter { it.isFlashNote }.take(10)

            val flashNotesSum = flashNotes.joinToString("; ") { it.content.take(50) }
            val pendingTasksSum = pendingTasks.joinToString("; ") { it.title }
            val insightsSum = recentInsights.joinToString("; ") { it.content.take(50) }

            _dailyAdvice.value = AiApiClient.generateDailyAdvice(
                flashNotesSum, pendingTasksSum, insightsSum, _uiLanguage.value
            )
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
                domains = "Uncategorized",
                cognitiveLevel = "FACT",
                terminologyJson = null,
                language = _uiLanguage.value,
                isFlashNote = true
            )
            repository.insertDocument(docEntity)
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
                            isFlashNote = false // upgraded
                        )
                        repository.updateDocument(updatedDoc)

                        // Insert generated learning tasks
                        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        result.learningTasks.forEach { task ->
                            val calendar = Calendar.getInstance()
                            calendar.add(Calendar.DAY_OF_YEAR, task.dueDateOffsetDays)
                            val dueDateStr = dateFormat.format(calendar.time)
                            repository.insertLearningTask(
                                LearningTaskEntity(
                                    title = task.title,
                                    description = task.description,
                                    linkedDocId = docId,
                                    dueDate = dueDateStr,
                                    isCompleted = false
                                )
                            )
                        }

                        // Insert extracted insights
                        result.keyInsights.forEach { ins ->
                            repository.insertInsight(
                                InsightEntity(
                                    documentId = docId,
                                    content = ins.content,
                                    domains = ins.domains,
                                    cognitiveLevel = ins.cognitiveLevel,
                                    confidence = ins.confidence,
                                    isConfirmed = true // Confirm upon extraction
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
    fun addDocument(title: String, content: String, language: String = "中文") {
        if (title.isBlank() || content.isBlank()) {
            _uploadState.value = UploadState.Error(if (language == "English") "Title and content cannot be empty!" else "标题与内容不能为空！")
            return
        }

        viewModelScope.launch {
            _uploadState.value = UploadState.Processing
            try {
                val result = AiApiClient.extractDocumentInfo(title, content, language)
                if (result != null) {
                    // Convert terminology to JSON string
                    val terminologyJsonStr = result.terminology?.let {
                        val type = Types.newParameterizedType(List::class.java, ExtractedTerminology::class.java)
                        val adapter = Moshi.Builder()
                            .add(KotlinJsonAdapterFactory())
                            .build()
                            .adapter<List<ExtractedTerminology>>(type)
                        adapter.toJson(it)
                    }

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
                        isFlashNote = false
                    )
                    val docId = repository.insertDocument(docEntity).toInt()

                    // 2. Insert extracted insights
                    result.keyInsights.forEach { ins ->
                        repository.insertInsight(
                            InsightEntity(
                                documentId = docId,
                                content = ins.content,
                                domains = ins.domains,
                                cognitiveLevel = ins.cognitiveLevel,
                                confidence = ins.confidence,
                                isConfirmed = false // defaults to principle candidate
                            )
                        )
                    }

                    // 3. Insert generated learning tasks
                    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    result.learningTasks.forEach { task ->
                        val calendar = Calendar.getInstance()
                        calendar.add(Calendar.DAY_OF_YEAR, task.dueDateOffsetDays)
                        val dueDateStr = dateFormat.format(calendar.time)

                        repository.insertLearningTask(
                            LearningTaskEntity(
                                title = task.title,
                                description = task.description,
                                linkedDocId = docId,
                                dueDate = dueDateStr,
                                isCompleted = false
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
            repository.insertInsight(insight)
        }
    }

    fun confirmInsight(insight: InsightEntity) {
        viewModelScope.launch {
            repository.updateInsight(insight.copy(isConfirmed = true))
        }
    }

    fun deleteInsight(insight: InsightEntity) {
        viewModelScope.launch {
            repository.deleteInsight(insight)
        }
    }

    fun deleteDocument(document: DocumentEntity) {
        viewModelScope.launch {
            repository.deleteDocument(document)
        }
    }

    // Toggle and manage tasks
    fun toggleTask(task: LearningTaskEntity) {
        viewModelScope.launch {
            repository.updateLearningTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(task: LearningTaskEntity) {
        viewModelScope.launch {
            repository.deleteLearningTask(task)
        }
    }

    // Manual inserting helpers for proactive AI Coach suggestions with user approval
    fun insertManualInsight(content: String, domains: String, cognitiveLevel: String, documentId: Int) {
        viewModelScope.launch {
            repository.insertInsight(
                InsightEntity(
                    documentId = documentId,
                    content = content,
                    domains = domains,
                    cognitiveLevel = cognitiveLevel,
                    confidence = 1.0f,
                    isConfirmed = true // Highly-curated insight suggested by coach and accepted by user is directly promoted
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

            repository.insertLearningTask(
                LearningTaskEntity(
                    title = title,
                    description = description,
                    linkedDocId = linkedDocId,
                    isCompleted = false,
                    dueDate = dueDateStr
                )
            )
        }
    }

    // Active Document for coaching session
    private val _selectedCoachingDoc = MutableStateFlow<DocumentEntity?>(null)
    val selectedCoachingDoc: StateFlow<DocumentEntity?> = _selectedCoachingDoc.asStateFlow()

    private val _coachingHistory = MutableStateFlow<List<CoachingMessageEntity>>(emptyList())
    val coachingHistory: StateFlow<List<CoachingMessageEntity>> = _coachingHistory.asStateFlow()

    private val _isCoachingResponding = MutableStateFlow(false)
    val isCoachingResponding: StateFlow<Boolean> = _isCoachingResponding.asStateFlow()

    fun selectCoachingDoc(doc: DocumentEntity) {
        _selectedCoachingDoc.value = doc
        // Load history
        viewModelScope.launch {
            repository.getCoachingMessagesForDocument(doc.id).collect { messages ->
                _coachingHistory.value = messages
            }
        }
    }

    fun exitCoachingDoc() {
        _selectedCoachingDoc.value = null
        _coachingHistory.value = emptyList()
    }

    fun sendCoachingMessage(text: String) {
        val doc = _selectedCoachingDoc.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            // 1. Insert user message to database
            val userMsg = CoachingMessageEntity(documentId = doc.id, role = "user", content = text)
            repository.insertCoachingMessage(userMsg)

            _isCoachingResponding.value = true

            // Build omniscient user context summary ("Read all of my things" requirement)
            val allDocs = documents.value
            val allInsights = insights.value
            val allTasks = learningTasks.value

            val contextBuilder = StringBuilder()
            contextBuilder.append("=== USER'S FULL COGNITIVE STATE AND ENVIRONMENT ===\n")
            contextBuilder.append("All Other Second Brain Documents:\n")
            allDocs.filter { it.id != doc.id }.forEachIndexed { index, otherDoc ->
                contextBuilder.append("- Title: \"${otherDoc.title}\" | Domains: ${otherDoc.domains} | Level: ${otherDoc.cognitiveLevel} | Summary: ${otherDoc.summary}\n")
            }
            contextBuilder.append("\nAll Active Cognitive Cards & Principles in Second Brain:\n")
            allInsights.forEachIndexed { index, ins ->
                val status = if (ins.isConfirmed) "Confirmed Principle" else "Candidate Insight"
                contextBuilder.append("- Card: \"${ins.content}\" | Level: ${ins.cognitiveLevel} | Domains: ${ins.domains} | Status: $status\n")
            }
            contextBuilder.append("\nAll Tasks and Active Daily Supervision Actions:\n")
            allTasks.forEachIndexed { index, t ->
                val status = if (t.isCompleted) "Completed" else "Pending"
                contextBuilder.append("- Task: \"${t.title}\" | Instruction: ${t.description} | Due Date: ${t.dueDate} | Status: $status\n")
            }

            val fullContext = contextBuilder.toString()

            // 2. Fetch history and query Gemini
            val response = AiApiClient.chatWithMentor(
                docTitle = doc.title,
                docContent = doc.content,
                fullContextSummary = fullContext,
                chatHistory = _coachingHistory.value,
                userMessage = text
            )

            // 3. Insert assistant response to database
            val coachMsg = CoachingMessageEntity(documentId = doc.id, role = "model", content = response)
            repository.insertCoachingMessage(coachMsg)

            _isCoachingResponding.value = false
        }
    }

    fun clearCoachingHistory() {
        val doc = _selectedCoachingDoc.value ?: return
        viewModelScope.launch {
            repository.clearCoachingMessagesForDocument(doc.id)
            _coachingHistory.value = emptyList()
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
            repository.insertDailyCheckIn(checkInEntity)
            _todayCheckIn.value = checkInEntity

            _isCheckInSubmitting.value = false
        }
    }

    init {
        // Initialize AiApiClient and load preferences
        AiApiClient.initialize(application)
        loadApiProviders()
        val sharedPref = application.getSharedPreferences("ai_api_settings", android.content.Context.MODE_PRIVATE)
        _uiLanguage.value = sharedPref.getString("ui_language", "中文") ?: "中文"
        loadManualConnections()
        loadActionedMessageIds()

        // Load today's check in
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            val checkIn = repository.getDailyCheckInForDate(todayStr)
            _todayCheckIn.value = checkIn
        }
    }
}
