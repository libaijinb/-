package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DocumentEntity
import com.example.data.DailyWorkspaceItemEntity
import com.example.data.HabitEntity
import com.example.data.InsightEntity
import com.example.data.LearningTaskEntity
import com.example.data.LifeDomainDefaults
import com.example.data.LifeDomainEntity
import com.example.data.domainSelection
import com.example.data.toDomainIdList
import com.example.ui.theme.AccentColor
import com.example.ui.theme.AccentSoftColor
import com.example.ui.theme.BgColor
import com.example.ui.theme.BorderRule
import com.example.ui.theme.DangerColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.SurfaceColor
import com.example.ui.theme.SurfaceInset
import com.example.ui.theme.TactileKey
import com.example.ui.theme.TactilePanel
import com.example.ui.theme.TactileSurfaceState
import com.example.ui.theme.WarmHighlight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class DomainEditorTarget(
    val type: String,
    val id: Int,
    val title: String,
    val primaryDomainId: String,
    val secondaryDomainIds: List<String>
)

private sealed interface LibraryDeletionTarget {
    data class Document(val value: DocumentEntity) : LibraryDeletionTarget
    data class Insight(val value: InsightEntity) : LibraryDeletionTarget
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayWorkspaceScreen(
    viewModel: LifeOSViewModel,
    documents: List<DocumentEntity>,
    tasks: List<LearningTaskEntity>,
    onDocClick: (DocumentEntity) -> Unit,
    onSettingsClick: () -> Unit,
    onImportClick: () -> Unit,
    onOpenReview: () -> Unit
) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val checkIns by viewModel.habitCheckIns.collectAsStateWithLifecycle()
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val dailyItems by viewModel.dailyWorkspaceItems.collectAsStateWithLifecycle()
    val vaultStatus by viewModel.vaultStatus.collectAsStateWithLifecycle()
    val vaultMessage by viewModel.vaultMessage.collectAsStateWithLifecycle()
    val dailyAdvice by viewModel.dailyAdvice.collectAsStateWithLifecycle()
    val isGeneratingAdvice by viewModel.isGeneratingAdvice.collectAsStateWithLifecycle()
    val activeDomains by viewModel.activeLifeDomains.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var capture by rememberSaveable { mutableStateOf("") }
    var showHabitDialog by rememberSaveable { mutableStateOf(false) }
    var showTodayPicker by rememberSaveable { mutableStateOf(false) }
    var actionDetail by remember { mutableStateOf<LearningTaskEntity?>(null) }
    var domainEditorTarget by remember { mutableStateOf<DomainEditorTarget?>(null) }
    val workspaceTasks = remember(dailyItems, tasks) {
        dailyItems.filter { it.isInWorkspace && (it.itemType == "action" || it.itemType == "task") }
            .sortedBy { it.sortOrder }
            .mapNotNull { item -> tasks.firstOrNull { it.id == item.itemId } }
    }
    val workspaceHabits = remember(dailyItems, habits) {
        dailyItems.filter { it.isInWorkspace && it.itemType == "habit" }
            .sortedBy { it.sortOrder }
            .mapNotNull { item -> habits.firstOrNull { it.id == item.itemId } }
    }
    val workspaceInsights = remember(dailyItems, insights) {
        dailyItems.filter { it.isInWorkspace && it.itemType == "insight" }
            .sortedBy { it.sortOrder }
            .mapNotNull { item -> insights.firstOrNull { it.id == item.itemId } }
    }
    val todayCandidates = remember(dailyItems) { dailyItems.filterNot { it.isInWorkspace } }

    val vaultPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let(viewModel::connectVault)
    }

    LaunchedEffect(vaultMessage) {
        vaultMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearVaultMessage()
        }
    }

    Scaffold(
        containerColor = BgColor,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        WorkspaceLazyColumn(Modifier.padding(padding)) {
            item {
                WorkspaceHeader(
                    eyebrow = SimpleDateFormat("M月d日 EEEE", Locale.CHINA).format(Date()),
                    title = "今天",
                    actions = {
                        IconButton(onClick = onImportClick) {
                            Icon(Icons.Default.Add, contentDescription = "导入文档")
                        }
                        IconButton(onClick = onSettingsClick) {
                            Icon(Icons.Default.Settings, contentDescription = "设置")
                        }
                    }
                )
            }

            item {
                VaultStatusBanner(
                    isExternal = vaultStatus.isExternal,
                    location = vaultStatus.location,
                    onConnect = { vaultPicker.launch(null) },
                    onUsePrivate = viewModel::usePrivateVault
                )
            }

            item { SectionHeading("今日思维导图", "完整结构") { viewModel.openLibraryMode(2) } }
            item {
                TodayMindMap(
                    tasks = workspaceTasks,
                    habits = workspaceHabits,
                    insights = workspaceInsights,
                    documents = documents
                )
            }

            item { SectionHeading("行动", "查看全部", onOpenReview) }
            if (workspaceTasks.isEmpty()) {
                item {
                    WorkspaceEmptyAction(
                        title = "今日工作区还没有行动",
                        body = "先在“今日候选”里加入，再推入当前工作区。",
                        onClick = { showTodayPicker = true }
                    )
                }
            } else {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(end = 8.dp)
                    ) {
                        items(workspaceTasks, key = { "today-task-${it.id}" }) { task ->
                            ActionWorkspaceCard(
                                task = task,
                                source = documents.firstOrNull { it.id == task.linkedDocId },
                                onOpen = { actionDetail = task },
                                onComplete = { viewModel.toggleTask(task) },
                                onRemove = { viewModel.setInWorkspace("action", task.id, false) },
                                onEditDomains = {
                                    domainEditorTarget = DomainEditorTarget(
                                        type = "ACTION",
                                        id = task.id,
                                        title = task.title,
                                        primaryDomainId = task.primaryDomainId,
                                        secondaryDomainIds = task.secondaryDomainIds.toDomainIdList()
                                    )
                                },
                                onSource = { source -> onDocClick(source) }
                            )
                        }
                    }
                }
            }

            item {
                SectionHeading("习惯", "添加") { showHabitDialog = true }
            }
            if (workspaceHabits.isEmpty()) {
                item { QuietEmptyRow("还没有需要坚持的习惯", "从一个足够小、今天能做到的行为开始。") }
            } else {
                items(workspaceHabits, key = { "habit-${it.id}" }) { habit ->
                    val checked = checkIns.any { it.habitId == habit.id && it.date == today }
                    HabitRow(
                        habit = habit,
                        checked = checked,
                        onToggle = { viewModel.toggleHabit(habit) },
                        onRemove = { viewModel.setInWorkspace("habit", habit.id, false) },
                        onEditDomains = {
                            domainEditorTarget = DomainEditorTarget(
                                type = "HABIT",
                                id = habit.id,
                                title = habit.title,
                                primaryDomainId = habit.primaryDomainId,
                                secondaryDomainIds = habit.secondaryDomainIds.toDomainIdList()
                            )
                        }
                    )
                }
            }

            item { SectionHeading("认知", "知识库") { viewModel.selectTab(1) } }
            if (workspaceInsights.isEmpty()) {
                item { QuietEmptyRow("还没有形成认知", "记录真实经历后，AI 提炼的候选认知会出现在这里。") }
            } else {
                items(workspaceInsights, key = { "insight-${it.id}" }) { insight ->
                    val source = documents.firstOrNull { it.id == insight.documentId }
                    CognitionRow(insight, source, onClick = { viewModel.selectTab(1) }, onSource = {
                        source?.let(onDocClick)
                    }, onRemove = { viewModel.setInWorkspace("insight", insight.id, false) }, onEditDomains = {
                        domainEditorTarget = DomainEditorTarget(
                            type = "INSIGHT",
                            id = insight.id,
                            title = insight.content,
                            primaryDomainId = insight.primaryDomainId,
                            secondaryDomainIds = insight.secondaryDomainIds.toDomainIdList()
                        )
                    })
                }
            }

            item {
                TodayCandidateStrip(
                    candidates = todayCandidates,
                    tasks = tasks,
                    habits = habits,
                    insights = insights,
                    onAddToWorkspace = { item -> viewModel.setInWorkspace(item.itemType, item.itemId, true) },
                    onRemove = { item -> viewModel.removeFromToday(item.itemType, item.itemId) },
                    onOpenPicker = { showTodayPicker = true }
                )
            }

            item {
                if (dailyAdvice == null) {
                    TextButton(
                        onClick = { viewModel.generateWorkspaceDailyAdvice(force = true) },
                        enabled = !isGeneratingAdvice,
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp)
                    ) {
                        if (isGeneratingAdvice) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(if (isGeneratingAdvice) "正在整理今日判断" else "根据最近记录生成今日判断")
                    }
                } else {
                    EvidenceNote(
                        title = "今日判断",
                        body = dailyAdvice.orEmpty(),
                        color = SignalBlue,
                        expandable = true
                    )
                }
            }

            item { SectionHeading("快速记录") }
            item {
                QuickCaptureBar(
                    value = capture,
                    onValueChange = { capture = it },
                    onSave = {
                        if (capture.isNotBlank()) {
                            viewModel.addFlashNote(capture)
                            capture = ""
                        }
                    },
                    onImport = onImportClick
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showHabitDialog) {
        AddHabitDialog(
            domains = activeDomains,
            onDismiss = { showHabitDialog = false },
            onAdd = { title, note, primary, secondary ->
                viewModel.addHabit(title, note, primary, secondary)
                showHabitDialog = false
            }
        )
    }

    if (showTodayPicker) {
        TodayPickerDialog(
            currentItems = dailyItems,
            tasks = tasks,
            habits = habits,
            insights = insights,
            onDismiss = { showTodayPicker = false },
            onAdd = viewModel::addToToday,
            onRemove = viewModel::removeFromToday
        )
    }

    actionDetail?.let { task ->
        ActionDetailDialog(
            task = task,
            source = documents.firstOrNull { it.id == task.linkedDocId },
            domains = activeDomains,
            onDismiss = { actionDetail = null },
            onComplete = {
                viewModel.toggleTask(task)
                actionDetail = null
            },
            onSaveDetails = { title, description, dueDate, minutes ->
                viewModel.updateTaskDetails(task, title, description, dueDate, minutes)
                actionDetail = null
            },
            onEditDomains = {
                domainEditorTarget = DomainEditorTarget(
                    type = "ACTION",
                    id = task.id,
                    title = task.title,
                    primaryDomainId = task.primaryDomainId,
                    secondaryDomainIds = task.secondaryDomainIds.toDomainIdList()
                )
                actionDetail = null
            },
            onRemove = {
                viewModel.setInWorkspace("action", task.id, false)
                actionDetail = null
            },
            onSource = { source ->
                actionDetail = null
                onDocClick(source)
            }
        )
    }

    domainEditorTarget?.let { target ->
        DomainAssignmentDialog(
            itemTitle = target.title,
            domains = activeDomains,
            primaryDomainId = target.primaryDomainId,
            secondaryDomainIds = target.secondaryDomainIds,
            onDismiss = { domainEditorTarget = null },
            onSave = { primary, secondary ->
                viewModel.updateDomains(target.type, target.id, primary, secondary)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LibraryWorkspaceScreen(
    viewModel: LifeOSViewModel,
    onDocClick: (DocumentEntity) -> Unit,
    onImportClick: () -> Unit,
    onAddInsightClick: () -> Unit,
    onOpenActions: () -> Unit
) {
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val filteredInsights by viewModel.filteredInsights.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDomain by viewModel.selectedDomain.collectAsStateWithLifecycle()
    val activeDomains by viewModel.activeLifeDomains.collectAsStateWithLifecycle()
    val dailyItems by viewModel.dailyWorkspaceItems.collectAsStateWithLifecycle()
    val mode by viewModel.libraryMode.collectAsStateWithLifecycle()
    val vaultStatus by viewModel.vaultStatus.collectAsStateWithLifecycle()
    val vaultMessage by viewModel.vaultMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var showDomainManager by rememberSaveable { mutableStateOf(false) }
    var selectedInsight by remember { mutableStateOf<InsightEntity?>(null) }
    var domainEditorTarget by remember { mutableStateOf<DomainEditorTarget?>(null) }
    var deletionTarget by remember { mutableStateOf<LibraryDeletionTarget?>(null) }
    var folder by rememberSaveable { mutableStateOf<String?>(null) }
    val vaultPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let(viewModel::connectVault)
    }
    val visibleDocs = remember(documents, query, selectedDomain, folder) {
        documents.filter { doc ->
            val queryMatches = query.isBlank() || doc.title.contains(query, true) || doc.content.contains(query, true)
            val domainMatches = selectedDomain == "All" ||
                doc.primaryDomainId == selectedDomain ||
                doc.secondaryDomainIds.toDomainIdList().contains(selectedDomain) ||
                doc.domains.contains(selectedDomain, true)
            val folderMatches = when (folder) {
                "收件箱" -> doc.isFlashNote
                "知识笔记" -> !doc.isFlashNote
                else -> true
            }
            queryMatches && domainMatches && folderMatches
        }
    }

    LaunchedEffect(vaultMessage) {
        vaultMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearVaultMessage()
        }
    }

    Scaffold(
        containerColor = BgColor,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { scaffoldPadding ->
        Box(Modifier.fillMaxSize().padding(scaffoldPadding)) {
    if (mode >= 2) {
        Column(
            modifier = Modifier.fillMaxSize().background(BgColor).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(44.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("知识库", style = MaterialTheme.typography.headlineMedium, color = FgColor)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (vaultStatus.isExternal) vaultStatus.location else "App Markdown",
                    color = MutedColor,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (vaultStatus.isExternal) viewModel.usePrivateVault() else vaultPicker.launch(null)
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        if (vaultStatus.isExternal) Icons.Default.Lock else Icons.Default.Sync,
                        contentDescription = if (vaultStatus.isExternal) "改为应用私有存储" else "连接 Markdown 文件夹"
                    )
                }
            }
            WorkspaceModeSwitcher(
                labels = listOf("文件", "认知", "结构图", "关系图"),
                icons = listOf(Icons.Default.FolderOpen, Icons.Default.Psychology, Icons.Default.AccountTree, Icons.Default.Share),
                selected = mode,
                onSelect = viewModel::selectLibraryMode
            )
            Box(Modifier.fillMaxWidth().weight(1f).clipToBounds()) {
                if (mode == 2) {
                    StructuredMindMapScreen(viewModel = viewModel, onDocClick = onDocClick)
                } else {
                    ConceptMapScreen(viewModel = viewModel, onDocClick = onDocClick)
                }
            }
        }
    } else WorkspaceLazyColumn {
        item {
            WorkspaceHeader(
                eyebrow = if (vaultStatus.isExternal) "已连接 · ${vaultStatus.location}" else "App 私有 Markdown",
                title = "知识库",
                actions = {
                    IconButton(onClick = {
                        if (vaultStatus.isExternal) viewModel.usePrivateVault() else vaultPicker.launch(null)
                    }) {
                        Icon(
                            if (vaultStatus.isExternal) Icons.Default.Lock else Icons.Default.Sync,
                            contentDescription = if (vaultStatus.isExternal) "改为应用私有存储" else "连接 Markdown 文件夹"
                        )
                    }
                    IconButton(onClick = if (mode == 1) onAddInsightClick else onImportClick) {
                        Icon(Icons.Default.Add, contentDescription = if (mode == 1) "添加认知" else "导入文档")
                    }
                }
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::setSearchQuery,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showFilters = true }) {
                        Icon(Icons.Default.FilterList, contentDescription = "筛选")
                    }
                },
                placeholder = { Text("搜索标题、正文或来源") },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                colors = workspaceTextFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("knowledge_search")
            )
        }
        item {
            WorkspaceModeSwitcher(
                labels = listOf("文件", "认知", "结构图", "关系图"),
                icons = listOf(Icons.Default.FolderOpen, Icons.Default.Psychology, Icons.Default.AccountTree, Icons.Default.Share),
                selected = mode,
                onSelect = viewModel::selectLibraryMode
            )
        }

        when (mode) {
            0 -> {
                if (folder == null && query.isBlank()) {
                    item { SectionHeading("目录") }
                    item { FolderRow("收件箱", documents.count { it.isFlashNote }, Icons.Default.Folder) { folder = "收件箱" } }
                    item { FolderRow("知识笔记", documents.count { !it.isFlashNote }, Icons.Default.MenuBook) { folder = "知识笔记" } }
                    item { FolderRow("人生地图", filteredInsights.count { it.isConfirmed }, Icons.Default.Hub) { viewModel.selectLibraryMode(1) } }
                    item { FolderRow("行动系统", 0, Icons.Default.TaskAlt, onOpenActions) }
                    item { SectionHeading("最近更新") }
                } else if (folder != null) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { folder = null }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回目录")
                            }
                            Text(folder.orEmpty(), style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                }
                if (visibleDocs.isEmpty()) {
                    item { QuietEmptyRow("这里还没有 Markdown", "导入文档或从今日页记录一条内容。") }
                } else {
                    items(visibleDocs, key = { "doc-${it.id}" }) { doc ->
                        MarkdownRow(
                            doc = doc,
                            onClick = { onDocClick(doc) },
                            onLongClick = { deletionTarget = LibraryDeletionTarget.Document(doc) }
                        )
                    }
                }
            }
            1 -> {
                item {
                    Text(
                        text = "${if (selectedDomain == "All") "全部领域" else selectedDomain} · ${filteredInsights.size} 条",
                        color = MutedColor,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (filteredInsights.isEmpty()) {
                    item { QuietEmptyRow("没有符合条件的认知", "清除筛选，或从笔记中提炼新的事实、认知、原则和模型。") }
                } else {
                    items(filteredInsights, key = { "library-insight-${it.id}" }) { insight ->
                        val todayItem = dailyItems.todayItem("insight", insight.id)
                        CognitionRow(
                            insight = insight,
                            source = documents.firstOrNull { it.id == insight.documentId },
                            onClick = { selectedInsight = insight },
                            onSource = { documents.firstOrNull { it.id == insight.documentId }?.let(onDocClick) },
                            onEditDomains = {
                                domainEditorTarget = DomainEditorTarget(
                                    "INSIGHT", insight.id, insight.content, insight.primaryDomainId,
                                    insight.secondaryDomainIds.toDomainIdList()
                                )
                            },
                            todayItem = todayItem,
                            onToggleToday = {
                                if (todayItem == null) viewModel.addToToday("insight", insight.id)
                                else viewModel.removeFromToday("insight", insight.id)
                            },
                            onLongClick = { deletionTarget = LibraryDeletionTarget.Insight(insight) }
                        )
                    }
                }
            }
            else -> Unit
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
        }
    }

    if (showFilters) {
        ModalBottomSheet(onDismissRequest = { showFilters = false }, containerColor = SurfaceColor) {
            Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 32.dp)) {
                Text("人生领域", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(12.dp))
                activeDomains.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { domain ->
                            FilterChip(
                                selected = selectedDomain == domain.id,
                                onClick = { viewModel.setSelectedDomain(domain.id) },
                                label = { Text(domain.name) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentSoftColor)
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                TextButton(onClick = {
                    viewModel.setSelectedDomain("All")
                    viewModel.setSelectedCognitiveLevel("All")
                    showFilters = false
                }) { Text("清除筛选") }
                TextButton(onClick = {
                    showFilters = false
                    showDomainManager = true
                }) { Text("管理领域") }
            }
        }
    }

    if (showDomainManager) {
        DomainManagerDialog(
            domains = activeDomains,
            onDismiss = { showDomainManager = false },
            onAdd = viewModel::addLifeDomain,
            onRename = viewModel::renameLifeDomain,
            onDelete = viewModel::deleteLifeDomainAfterMigration
        )
    }

    selectedInsight?.let { insight ->
        InsightDetailDialog(insight, viewModel, onDismiss = { selectedInsight = null })
    }

    domainEditorTarget?.let { target ->
        DomainAssignmentDialog(
            itemTitle = target.title,
            domains = activeDomains,
            primaryDomainId = target.primaryDomainId,
            secondaryDomainIds = target.secondaryDomainIds,
            onDismiss = { domainEditorTarget = null },
            onSave = { primary, secondary ->
                viewModel.updateDomains(target.type, target.id, primary, secondary)
            }
        )
    }

    deletionTarget?.let { target ->
        DeleteLibraryContentDialog(
            target = target,
            onDismiss = { deletionTarget = null },
            onConfirm = {
                when (target) {
                    is LibraryDeletionTarget.Document -> viewModel.deleteDocument(target.value)
                    is LibraryDeletionTarget.Insight -> viewModel.deleteInsight(target.value)
                }
                selectedInsight = null
                deletionTarget = null
            }
        )
    }
}

@Composable
private fun DeleteLibraryContentDialog(
    target: LibraryDeletionTarget,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val isDocument = target is LibraryDeletionTarget.Document
    val title = when (target) {
        is LibraryDeletionTarget.Document -> target.value.title
        is LibraryDeletionTarget.Insight -> target.value.content
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isDocument) "彻底删除笔记？" else "彻底删除认知卡片？") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(title, maxLines = 3, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Text(
                    if (isDocument) {
                        "将删除这篇笔记的本地 Markdown，并清理由它提取的认知、行动、习惯、关系、对话和今日工作区引用。此操作不可恢复。"
                    } else {
                        "将删除这张认知卡片的本地 Markdown，并清理它的关系、今日工作区引用和由它生成的习惯痕迹。此操作不可恢复。"
                    },
                    color = MutedColor,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = DangerColor)
            ) { Text("彻底删除") }
        }
    )
}

@Composable
private fun DomainManagerDialog(
    domains: List<com.example.data.LifeDomainEntity>,
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit,
    onRename: (String, String, String) -> Unit,
    onDelete: (String, String) -> Unit
) {
    var newName by rememberSaveable { mutableStateOf("") }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingName by rememberSaveable { mutableStateOf("") }
    var deletingId by rememberSaveable { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("人生领域") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("主领域会展开完整内容，次要领域只显示引用。删除前必须迁移。", color = MutedColor, style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("新增领域") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            onAdd(newName, newName)
                            newName = ""
                        },
                        enabled = newName.isNotBlank()
                    ) { Text("添加") }
                }
                domains.filter { it.id != "uncategorized" }.forEach { domain ->
                    if (editingId == domain.id) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = editingName,
                                onValueChange = { editingName = it },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                onRename(domain.id, editingName, editingName)
                                editingId = null
                            }) { Text("保存") }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(domain.name, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                            TextButton(onClick = {
                                editingId = domain.id
                                editingName = domain.name
                            }) { Text("修改") }
                            TextButton(onClick = { deletingId = domain.id }) { Text("删除") }
                        }
                    }
                }
                deletingId?.let { id ->
                    var replacement by remember(id) { mutableStateOf(domains.firstOrNull { it.id != id }?.id.orEmpty()) }
                    Text("选择替代领域后迁移所有内容：", color = DangerColor, style = MaterialTheme.typography.bodySmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(domains.filter { it.id != id }, key = { it.id }) { candidate ->
                            FilterChip(
                                selected = replacement == candidate.id,
                                onClick = { replacement = candidate.id },
                                label = { Text(candidate.name) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { deletingId = null }) { Text("取消") }
                        TextButton(
                            onClick = {
                                onDelete(id, replacement)
                                deletingId = null
                            },
                            enabled = replacement.isNotBlank()
                        ) { Text("迁移并删除") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("完成") } }
    )
}

@Composable
fun FocusedCoachScreen(viewModel: LifeOSViewModel) {
    val selectedDoc by viewModel.selectedCoachingDoc.collectAsStateWithLifecycle()
    val history by viewModel.coachingHistory.collectAsStateWithLifecycle()
    val isResponding by viewModel.isCoachingResponding.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val actedIds by viewModel.actedMessageIds.collectAsStateWithLifecycle()
    var input by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(history.size, isResponding) {
        val last = history.size - 1 + if (isResponding) 1 else 0
        if (last >= 0) listState.animateScrollToItem(last)
    }

    if (selectedDoc == null) {
        WorkspaceLazyColumn {
            item { WorkspaceHeader("带着上下文思考", "对话") }
            item { EvidenceNote("教练不会从零开始", "选择一条笔记作为上下文。回答会引用你的记录、当前行动和已确认认知。", AccentColor) }
            item { SectionHeading("最近内容") }
            if (documents.isEmpty()) {
                item { QuietEmptyRow("还没有可讨论的内容", "先在今日页记录，或向知识库导入文档。") }
            } else {
                items(documents.take(12), key = { "coach-doc-${it.id}" }) { doc ->
                    MarkdownRow(doc = doc, onClick = { viewModel.selectCoachingDoc(doc) })
                }
            }
        }
        return
    }

    val doc = selectedDoc ?: return
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().imePadding().background(BgColor)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(SurfaceColor).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = viewModel::exitCoachingDoc) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "退出当前对话")
            }
            Column(Modifier.weight(1f)) {
                Text("对话", style = MaterialTheme.typography.labelLarge, color = MutedColor)
                Text(doc.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
            }
            IconButton(onClick = viewModel::clearCoachingHistory) {
                Icon(Icons.Default.Refresh, contentDescription = "重置对话")
            }
        }
        HorizontalDivider(color = BorderRule)

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (history.isEmpty()) {
                item { EvidenceNote("从一个具体问题开始", "这条记录对你现在的行动意味着什么？也可以让我找一个反例或把它变成小实验。", SignalBlue) }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("找出一个盲点", "给出一个反例", "变成10分钟行动")) { prompt ->
                            AssistChip(onClick = { viewModel.sendCoachingMessage(prompt) }, label = { Text(prompt) })
                        }
                    }
                }
            }
            items(history, key = { "message-${it.id}" }) { message ->
                val parsed = remember(message.content) { parseWorkspaceCoachMessage(message.content) }
                CoachMessageBubble(isUser = message.role == "user", content = parsed.cleanContent)
                if (message.role != "user" && message.id !in actedIds && (parsed.cards.isNotEmpty() || parsed.tasks.isNotEmpty())) {
                    SuggestionPreview(
                        parsed = parsed,
                        onAccept = {
                            parsed.cards.forEach { card ->
                                viewModel.insertManualInsight(card.content, card.domains, card.cognitiveLevel, message.documentId)
                            }
                            parsed.tasks.forEach { task ->
                                viewModel.insertManualLearningTask(task.title, task.description, message.documentId, task.dueDateOffsetDays)
                            }
                            viewModel.markMessageActioned(message.id)
                        },
                        onIgnore = { viewModel.markMessageActioned(message.id) }
                    )
                }
            }
            if (isResponding) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("正在结合你的知识库思考", color = MutedColor)
                    }
                }
            }
        }

        HorizontalDivider(color = BorderRule)
        Row(
            modifier = Modifier.fillMaxWidth().background(SurfaceColor).padding(12.dp).widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("说出问题、判断或正在犹豫的事") },
                maxLines = 4,
                shape = RoundedCornerShape(8.dp),
                colors = workspaceTextFieldColors(),
                modifier = Modifier.weight(1f).testTag("coach_input")
            )
            IconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        viewModel.sendCoachingMessage(input)
                        input = ""
                    }
                },
                enabled = input.isNotBlank() && !isResponding,
                modifier = Modifier.size(48.dp).background(if (input.isNotBlank()) AccentColor else SurfaceInset, RoundedCornerShape(8.dp))
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "发送", tint = if (input.isNotBlank()) Color.White else MutedColor)
            }
        }
    }
}

@Composable
fun ReviewWorkspaceScreen(viewModel: LifeOSViewModel, tasks: List<LearningTaskEntity>) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val habitCheckIns by viewModel.habitCheckIns.collectAsStateWithLifecycle()
    val todayCheckIn by viewModel.todayCheckIn.collectAsStateWithLifecycle()
    val submitting by viewModel.isCheckInSubmitting.collectAsStateWithLifecycle()
    val dailyItems by viewModel.dailyWorkspaceItems.collectAsStateWithLifecycle()
    val activeDomains by viewModel.activeLifeDomains.collectAsStateWithLifecycle()
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var reflection by rememberSaveable { mutableStateOf("") }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var domainEditorTarget by remember { mutableStateOf<DomainEditorTarget?>(null) }
    val pending = tasks.filterNot { it.isCompleted }
    val completed = tasks.count { it.isCompleted }
    val checkedHabits = habitCheckIns.count { it.date == today }

    WorkspaceLazyColumn {
        item { WorkspaceHeader("行动、习惯与执行反馈", "执行") }
        item {
            WorkspaceModeSwitcher(
                labels = listOf("行动", "习惯", "回顾"),
                icons = listOf(Icons.Default.TaskAlt, Icons.Default.DoneAll, Icons.Default.History),
                selected = mode,
                onSelect = { mode = it }
            )
        }
        when (mode) {
            0 -> {
                item { SectionHeading("全部行动", "${tasks.size} 项") }
                if (tasks.isEmpty()) {
                    item { QuietEmptyRow("还没有行动", "从知识、认知或对话中创建一个可以执行的下一步。") }
                } else {
                    items(tasks.sortedWith(compareBy<LearningTaskEntity> { it.isCompleted }.thenBy { it.dueDate }), key = { "all-task-${it.id}" }) { task ->
                        val todayItem = dailyItems.todayItem("action", task.id)
                        ActionRow(
                            task = task,
                            onToggle = { viewModel.toggleTask(task) },
                            todayItem = todayItem,
                            onToggleToday = {
                                if (todayItem == null) viewModel.addToToday("action", task.id)
                                else viewModel.removeFromToday("action", task.id)
                            },
                            onEditDomains = {
                                domainEditorTarget = DomainEditorTarget(
                                    "ACTION", task.id, task.title, task.primaryDomainId,
                                    task.secondaryDomainIds.toDomainIdList()
                                )
                            }
                        )
                    }
                }
            }
            1 -> {
                item { SectionHeading("全部习惯", "${habits.size} 项") }
                if (habits.isEmpty()) {
                    item { QuietEmptyRow("暂无习惯", "从今日页添加一个小而稳定的行为。") }
                } else {
                    items(habits, key = { "all-habit-${it.id}" }) { habit ->
                        val todayItem = dailyItems.todayItem("habit", habit.id)
                        HabitRow(
                            habit = habit,
                            checked = habitCheckIns.any { it.habitId == habit.id && it.date == today },
                            onToggle = { viewModel.toggleHabit(habit) },
                            onEditDomains = {
                                domainEditorTarget = DomainEditorTarget(
                                    "HABIT", habit.id, habit.title, habit.primaryDomainId,
                                    habit.secondaryDomainIds.toDomainIdList()
                                )
                            },
                            todayItem = todayItem,
                            onToggleToday = {
                                if (todayItem == null) viewModel.addToToday("habit", habit.id)
                                else viewModel.removeFromToday("habit", habit.id)
                            }
                        )
                    }
                }
            }
            else -> {
                item { ReviewSummary(completed = completed, habits = checkedHabits, pending = pending.size) }
                item { SectionHeading("每日反思") }
                item {
                    if (todayCheckIn == null) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("今天哪个行动真正改变了结果？哪个困难值得系统记住？", color = Fg2Color)
                    OutlinedTextField(
                        value = reflection,
                        onValueChange = { reflection = it },
                        minLines = 4,
                        label = { Text("我的记录") },
                        placeholder = { Text("写事实、感受和执行难点，不必先整理。") },
                        colors = workspaceTextFieldColors(),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("reflection_input")
                    )
                    Button(
                        onClick = { viewModel.submitDailyCheckIn(reflection) },
                        enabled = reflection.isNotBlank() && !submitting,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (submitting) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        else Text("保存回顾并获取反馈")
                    }
                }
                    } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    EvidenceNote("我的记录", todayCheckIn?.reflectionText.orEmpty(), AccentColor)
                    EvidenceNote("AI 教练反馈", todayCheckIn?.coachFeedback.orEmpty(), SignalBlue)
                }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    domainEditorTarget?.let { target ->
        DomainAssignmentDialog(
            itemTitle = target.title,
            domains = activeDomains,
            primaryDomainId = target.primaryDomainId,
            secondaryDomainIds = target.secondaryDomainIds,
            onDismiss = { domainEditorTarget = null },
            onSave = { primary, secondary ->
                viewModel.updateDomains(target.type, target.id, primary, secondary)
            }
        )
    }
}

@Composable
private fun WorkspaceLazyColumn(
    modifier: Modifier = Modifier,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    BoxWithConstraints(modifier.fillMaxSize().background(BgColor)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = if (maxWidth >= 600.dp) 24.dp else 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun WorkspaceHeader(
    eyebrow: String,
    title: String,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.displayMedium, color = FgColor)
            Spacer(Modifier.width(8.dp))
            Text(eyebrow, color = MutedColor, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Row(content = actions)
    }
}

@Composable
private fun SectionHeading(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = FgColor)
        if (action != null && onAction != null) TextButton(onClick = onAction) { Text(action) }
    }
}

@Composable
private fun VaultStatusBanner(
    isExternal: Boolean,
    location: String,
    onConnect: () -> Unit,
    onUsePrivate: () -> Unit
) {
    TactilePanel(
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        padding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
        Icon(if (isExternal) Icons.Default.FolderOpen else Icons.Default.Lock, contentDescription = null, tint = SignalBlue)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (isExternal) "公共知识库" else "应用私有存储",
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                if (isExternal) "$location · 新文件会出现在系统最近文件" else "新文件不会出现在系统最近文件",
                color = MutedColor,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        TextButton(
            onClick = if (isExternal) onUsePrivate else onConnect,
            modifier = Modifier.testTag(if (isExternal) "vault_use_private" else "vault_connect")
        ) {
            Text(if (isExternal) "改为私有" else "连接外部")
            }
        }
    }
}

@Composable
private fun FocusActionPanel(
    task: LearningTaskEntity?,
    source: DocumentEntity?,
    onComplete: () -> Unit,
    onAdjust: () -> Unit,
    onNext: () -> Unit,
    onSource: (DocumentEntity) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().background(SurfaceColor, RoundedCornerShape(8.dp)).border(1.dp, BorderRule, RoundedCornerShape(8.dp)),
    ) {
        Box(Modifier.width(4.dp).heightIn(min = 164.dp).background(AccentColor))
        Column(Modifier.weight(1f).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("此刻最值得做", color = AccentColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            if (task == null) {
                Text("先留下一个真实片段", style = MaterialTheme.typography.headlineMedium)
                Text("系统需要从今天正在发生的事情开始，才能形成可靠的行动和认知。", color = Fg2Color)
            } else {
                Text(task.title, style = MaterialTheme.typography.headlineMedium)
                if (task.description.isNotBlank()) {
                    Text("完成标准", color = MutedColor, style = MaterialTheme.typography.labelSmall)
                    Text(task.description, color = Fg2Color, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = MutedColor)
                    Spacer(Modifier.width(6.dp))
                    Text("约 ${task.estimatedMinutes} 分钟 · ${task.dueDate}", color = MutedColor, style = MaterialTheme.typography.bodySmall)
                }
                if (source != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onSource(source) }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp), tint = SignalBlue)
                        Spacer(Modifier.width(6.dp))
                        Text("依据：${source.title}", color = SignalBlue, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp), tint = SignalBlue)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onComplete, shape = RoundedCornerShape(8.dp), modifier = Modifier.height(48.dp).testTag("today_action_complete")) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("完成")
                    }
                    TextButton(onClick = onAdjust, modifier = Modifier.height(48.dp)) { Text("调整") }
                    TextButton(onClick = onNext, modifier = Modifier.height(48.dp)) { Text("稍后") }
                }
            }
        }
    }
}

@Composable
private fun HabitRow(
    habit: HabitEntity,
    checked: Boolean,
    onToggle: () -> Unit,
    onRemove: (() -> Unit)? = null,
    onEditDomains: (() -> Unit)? = null,
    todayItem: DailyWorkspaceItemEntity? = null,
    onToggleToday: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth().background(SurfaceColor).clickable(onClick = onToggle).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = AccentColor),
            modifier = Modifier.testTag("habit_check_${habit.id}")
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(habit.title, fontWeight = FontWeight.SemiBold, color = if (checked) MutedColor else FgColor)
            if (habit.description.isNotBlank()) {
                Text(
                    habit.description,
                    color = Fg2Color,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text("${habit.domains} · ${if (habit.frequency == "daily") "每天" else habit.frequency}", color = MutedColor, style = MaterialTheme.typography.bodySmall)
        }
        if (checked) Icon(Icons.Default.CheckCircle, contentDescription = "今天已完成", tint = AccentColor)
        if (onEditDomains != null) {
            IconButton(onClick = onEditDomains) {
                Icon(Icons.Default.Edit, contentDescription = "编辑主要和次要领域", tint = SignalBlue)
            }
        }
        if (onToggleToday != null) {
            TodayMembershipButton(todayItem = todayItem, onClick = onToggleToday)
        }
        if (onRemove != null) {
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Close, contentDescription = "移出今日工作区", tint = MutedColor)
            }
        }
    }
    HorizontalDivider(color = BorderRule)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CognitionRow(
    insight: InsightEntity,
    source: DocumentEntity?,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onSource: () -> Unit,
    onRemove: (() -> Unit)? = null,
    onEditDomains: (() -> Unit)? = null,
    todayItem: DailyWorkspaceItemEntity? = null,
    onToggleToday: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceColor)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(3.dp).height(42.dp).background(if (insight.isConfirmed) AccentColor else WarmHighlight))
            Spacer(Modifier.width(10.dp))
            Text(insight.content, color = FgColor, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            MetadataLabel(insight.cognitiveLevel, if (insight.isConfirmed) AccentColor else WarmHighlight)
            Spacer(Modifier.width(6.dp))
            MetadataLabel(insight.domains.substringBefore(','), SignalBlue)
            Spacer(Modifier.weight(1f))
            if (source != null) {
                TextButton(onClick = onSource, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                    Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("来源", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (onEditDomains != null) {
                IconButton(onClick = onEditDomains) {
                    Icon(Icons.Default.Edit, contentDescription = "编辑主要和次要领域", tint = SignalBlue)
                }
            }
            if (onToggleToday != null) {
                TodayMembershipButton(todayItem = todayItem, onClick = onToggleToday)
            }
            if (onRemove != null) {
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.Close, contentDescription = "移出今日工作区", tint = MutedColor)
                }
            }
        }
    }
    HorizontalDivider(color = BorderRule)
}

@Composable
private fun WorkspaceEmptyAction(title: String, body: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(SurfaceColor, RoundedCornerShape(8.dp))
            .border(1.dp, BorderRule, RoundedCornerShape(8.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(body, color = MutedColor, style = MaterialTheme.typography.bodySmall)
        }
        TextButton(onClick = onClick) { Text("加入候选") }
    }
}

@Composable
private fun ActionWorkspaceCard(
    task: LearningTaskEntity,
    source: DocumentEntity?,
    onOpen: () -> Unit,
    onComplete: () -> Unit,
    onRemove: () -> Unit,
    onEditDomains: () -> Unit,
    onSource: (DocumentEntity) -> Unit
) {
    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    val isOverdue = !task.isCompleted && task.dueDate.isNotBlank() && task.dueDate < todayStr
    val accentColor = if (isOverdue) WarmHighlight else AccentColor

    TactilePanel(
        modifier = Modifier.width(270.dp),
        padding = PaddingValues(0.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    task.title,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (isOverdue) WarmHighlight else FgColor
                )
                if (isOverdue) {
                    Box(
                        modifier = Modifier
                            .background(DangerColor.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text("逾期", color = DangerColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(4.dp))
                }
                IconButton(onClick = onEditDomains, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "编辑主要和次要领域", tint = SignalBlue)
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "移出工作区", tint = MutedColor)
                }
            }
            if (task.description.isNotBlank()) Text(task.description, color = Fg2Color, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(15.dp), tint = if (isOverdue) DangerColor else MutedColor)
                Spacer(Modifier.width(5.dp))
                Text(
                    "${task.estimatedMinutes} 分钟 · ${task.dueDate}",
                    color = if (isOverdue) DangerColor else MutedColor,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (source != null) {
                TextButton(onClick = { onSource(source) }, contentPadding = PaddingValues(0.dp)) {
                    Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(source.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            TactileKey(
                onClick = onComplete,
                selected = task.isCompleted,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (task.isCompleted) AccentColor else SurfaceColor
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (task.isCompleted) "已完成"
                        else if (isOverdue) "标记完成"
                        else "完成行动",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionDetailDialog(
    task: LearningTaskEntity,
    source: DocumentEntity?,
    domains: List<LifeDomainEntity>,
    onDismiss: () -> Unit,
    onComplete: () -> Unit,
    onSaveDetails: (String, String, String, Int) -> Unit = { _, _, _, _ -> },
    onEditDomains: () -> Unit,
    onRemove: () -> Unit,
    onSource: (DocumentEntity) -> Unit
) {
    val available = remember(domains) {
        domains.filter { it.isActive }.ifEmpty { LifeDomainDefaults.domains }
    }
    val selection = remember(task.primaryDomainId, task.secondaryDomainIds, task.domains, available) {
        domainSelection(
            primaryDomainId = task.primaryDomainId,
            secondaryDomainIds = task.secondaryDomainIds,
            legacyDomains = task.domains,
            available = available
        )
    }
    val domainNames = remember(selection, available) { available.associateBy { it.id } }
    val primaryName = domainNames[selection.primaryId]?.name ?: "未分类"
    val secondaryNames = selection.secondaryIds.mapNotNull { domainNames[it]?.name }

    var editTitle by rememberSaveable(task.title) { mutableStateOf(task.title) }
    var editDescription by rememberSaveable(task.description) { mutableStateOf(task.description) }
    var editDueDate by rememberSaveable(task.dueDate) { mutableStateOf(task.dueDate) }
    var editMinutes by rememberSaveable(task.estimatedMinutes.toString()) { mutableStateOf(task.estimatedMinutes.toString()) }
    var isEditing by rememberSaveable { mutableStateOf(false) }

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    val isOverdue = !task.isCompleted && task.dueDate.isNotBlank() && task.dueDate < todayStr

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                shape = RoundedCornerShape(8.dp),
                color = SurfaceColor,
                tonalElevation = 6.dp,
                shadowElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier.heightIn(max = 720.dp).verticalScroll(rememberScrollState())
                ) {
                    Box(Modifier.fillMaxWidth().height(4.dp).background(
                        when {
                            task.isCompleted -> MutedColor
                            isOverdue -> DangerColor
                            else -> AccentColor
                        }
                    ))
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(44.dp).background(AccentSoftColor, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.TaskAlt,
                                    contentDescription = null,
                                    tint = if (isOverdue) DangerColor else AccentColor
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("行动详情", color = if (isOverdue) DangerColor else AccentColor, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    if (task.isCompleted) "已完成"
                                    else if (isOverdue) "已逾期 · ${task.dueDate}"
                                    else "进行中",
                                    color = MutedColor,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "关闭行动详情")
                            }
                        }

                        if (isEditing) {
                            // --- Editable fields ---
                            OutlinedTextField(
                                value = editTitle,
                                onValueChange = { editTitle = it },
                                label = { Text("行动标题") },
                                singleLine = true,
                                colors = workspaceTextFieldColors(),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = editDescription,
                                onValueChange = { editDescription = it },
                                label = { Text("完成标准") },
                                minLines = 2,
                                maxLines = 4,
                                colors = workspaceTextFieldColors(),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = editDueDate,
                                    onValueChange = { editDueDate = it },
                                    label = { Text("截止日期") },
                                    placeholder = { Text("YYYY-MM-DD") },
                                    singleLine = true,
                                    colors = workspaceTextFieldColors(),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = editMinutes,
                                    onValueChange = { editMinutes = it.filter { c -> c.isDigit() } },
                                    label = { Text("时长(分钟)") },
                                    singleLine = true,
                                    colors = workspaceTextFieldColors(),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                TactileKey(
                                    onClick = { isEditing = false },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) { Text("取消编辑") }
                                TactileKey(
                                    onClick = {
                                        val mins = editMinutes.toIntOrNull() ?: task.estimatedMinutes
                                        onSaveDetails(editTitle, editDescription, editDueDate, mins)
                                        isEditing = false
                                    },
                                    selected = true,
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) { Text("保存修改") }
                            }
                        } else {
                            // --- Display mode ---
                            Text(task.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("完成标准", color = MutedColor, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    task.description.ifBlank { "未设置完成标准" },
                                    color = Fg2Color,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ActionDetailMetric(
                                    icon = Icons.Default.Schedule,
                                    label = "预计时长",
                                    value = "${task.estimatedMinutes} 分钟",
                                    modifier = Modifier.weight(1f)
                                )
                                ActionDetailMetric(
                                    icon = Icons.Default.Today,
                                    label = "截止日期",
                                    value = task.dueDate.ifBlank { "未设置" },
                                    modifier = Modifier.weight(1f),
                                    labelColor = if (isOverdue) DangerColor else MutedColor,
                                    valueColor = if (isOverdue) DangerColor else FgColor
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("人生领域", color = MutedColor, style = MaterialTheme.typography.labelLarge)
                                Text("主要 · $primaryName", color = FgColor, fontWeight = FontWeight.Medium)
                                if (secondaryNames.isNotEmpty()) {
                                    Text("辅助 · ${secondaryNames.joinToString(" · ")}", color = Fg2Color)
                                }
                            }

                            if (source != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SurfaceInset, RoundedCornerShape(8.dp))
                                        .clickable { onSource(source) }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Link, contentDescription = null, tint = SignalBlue)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text("来源", color = MutedColor, style = MaterialTheme.typography.labelSmall)
                                        Text(source.title, color = SignalBlue, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SignalBlue)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TactileKey(
                                    onClick = onEditDomains,
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("标签")
                                    }
                                }
                                TactileKey(
                                    onClick = { isEditing = true },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                        Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("截止时间")
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TactileKey(
                                    onClick = onComplete,
                                    selected = task.isCompleted,
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                        Icon(
                                            if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (task.isCompleted) "恢复" else "完成")
                                    }
                                }
                                TactileKey(
                                    onClick = onRemove,
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp), tint = DangerColor)
                                        Spacer(Modifier.width(6.dp))
                                        Text("移出", color = DangerColor)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionDetailMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    labelColor: Color = MutedColor,
    valueColor: Color = FgColor
) {
    Row(
        modifier = modifier
            .heightIn(min = 70.dp)
            .background(SurfaceInset, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = AccentColor, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = labelColor, style = MaterialTheme.typography.labelSmall)
            Text(value, color = valueColor, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
        }
    }
}

@Composable
private fun TodayCandidateStrip(
    candidates: List<com.example.data.DailyWorkspaceItemEntity>,
    tasks: List<LearningTaskEntity>,
    habits: List<HabitEntity>,
    insights: List<InsightEntity>,
    onAddToWorkspace: (com.example.data.DailyWorkspaceItemEntity) -> Unit,
    onRemove: (com.example.data.DailyWorkspaceItemEntity) -> Unit,
    onOpenPicker: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeading("今日候选", "选择内容", onOpenPicker)
        if (candidates.isEmpty()) {
            QuietEmptyRow("还没有今日候选", "从行动、习惯或认知的详情里加入今天。")
        } else {
            candidates.forEach { item ->
                val title = when (item.itemType) {
                    "action", "task" -> tasks.firstOrNull { it.id == item.itemId }?.title
                    "habit" -> habits.firstOrNull { it.id == item.itemId }?.title
                    "insight" -> insights.firstOrNull { it.id == item.itemId }?.content
                    else -> null
                } ?: "${item.itemType}:${item.itemId}"
                Row(
                    Modifier.fillMaxWidth().background(SurfaceColor).padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.itemType.replaceFirstChar { it.uppercase() }, color = MutedColor, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.width(8.dp))
                    Text(title, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    TextButton(onClick = { onAddToWorkspace(item) }) { Text("加入工作区") }
                    IconButton(onClick = { onRemove(item) }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "移除候选", tint = MutedColor)
                    }
                }
                HorizontalDivider(color = BorderRule)
            }
        }
    }
}

@Composable
private fun TodayPickerDialog(
    currentItems: List<com.example.data.DailyWorkspaceItemEntity>,
    tasks: List<LearningTaskEntity>,
    habits: List<HabitEntity>,
    insights: List<InsightEntity>,
    onDismiss: () -> Unit,
    onAdd: (String, Int) -> Unit,
    onRemove: (String, Int) -> Unit
) {
    val allItems = buildList {
        tasks.filterNot { it.isCompleted }.forEach { add("action" to it.id) }
        habits.forEach { add("habit" to it.id) }
        insights.forEach { add("insight" to it.id) }
    }
    var selected by remember(currentItems) {
        mutableStateOf(currentItems.map { it.itemType to it.itemId }.toSet())
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择加入今天") },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(allItems, key = { "${it.first}-${it.second}" }) { item ->
                    val title = when (item.first) {
                        "action" -> tasks.firstOrNull { it.id == item.second }?.title
                        "habit" -> habits.firstOrNull { it.id == item.second }?.title
                        else -> insights.firstOrNull { it.id == item.second }?.content
                    }.orEmpty()
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            selected = selected.toMutableSet().apply {
                                if (!add(item)) remove(item)
                            }
                        }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item in selected,
                            onCheckedChange = {
                                selected = selected.toMutableSet().apply {
                                    if (!add(item)) remove(item)
                                }
                            }
                        )
                        Column(Modifier.weight(1f)) {
                            Text(item.first.replaceFirstChar { it.uppercase() }, color = MutedColor, style = MaterialTheme.typography.labelSmall)
                            Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val existing = currentItems.map { it.itemType to it.itemId }.toSet()
                allItems.forEach { item ->
                    when {
                        item in selected && item !in existing -> onAdd(item.first, item.second)
                        item !in selected && item in existing -> onRemove(item.first, item.second)
                    }
                }
                onDismiss()
            }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun QuickCaptureBar(value: String, onValueChange: (String) -> Unit, onSave: () -> Unit, onImport: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("发生了什么？") },
            placeholder = { Text("写一句事实、感受、灵感或问题") },
            minLines = 1,
            maxLines = 3,
            leadingIcon = {
                IconButton(onClick = onImport, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "导入附件", modifier = Modifier.size(20.dp))
                }
            },
            colors = workspaceTextFieldColors(),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.weight(1f).testTag("quick_capture")
        )
        IconButton(
            onClick = onSave,
            enabled = value.isNotBlank(),
            modifier = Modifier.size(44.dp).background(if (value.isNotBlank()) AccentColor else SurfaceInset, RoundedCornerShape(7.dp))
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "保存到 Markdown", tint = if (value.isNotBlank()) Color.White else MutedColor)
        }
    }
}

@Composable
private fun EvidenceNote(
    title: String,
    body: String,
    color: Color,
    expandable: Boolean = false
) {
    var expanded by rememberSaveable(body) { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().background(color.copy(alpha = 0.055f), RoundedCornerShape(6.dp))) {
        Box(Modifier.width(3.dp).heightIn(min = 64.dp).background(color))
        Column(Modifier.padding(horizontal = 10.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = color, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Text(
                body,
                color = Fg2Color,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (expanded || !expandable) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis
            )
            if (expandable && body.length > 120) {
                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text(if (expanded) "收起" else "展开全文", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun QuietEmptyRow(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = FgColor, fontWeight = FontWeight.Medium)
        Text(body, color = MutedColor, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun FolderRow(title: String, count: Int, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(SurfaceColor).clickable(onClick = onClick).padding(vertical = 13.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = SignalBlue)
        Spacer(Modifier.width(12.dp))
        Text(title, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
        if (count > 0) Text(count.toString(), fontFamily = FontFamily.Monospace, color = MutedColor)
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedColor)
    }
    HorizontalDivider(color = BorderRule)
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun MarkdownRow(doc: DocumentEntity, onClick: () -> Unit, onLongClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceColor)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(if (doc.isFlashNote) Icons.Default.Description else Icons.Default.Book, contentDescription = null, tint = if (doc.isFlashNote) WarmHighlight else SignalBlue)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(doc.title, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(doc.mdPath ?: "尚未同步 Markdown", color = MutedColor, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedColor)
    }
    HorizontalDivider(color = BorderRule)
}

@Composable
private fun WorkspaceModeSwitcher(labels: List<String>, icons: List<androidx.compose.ui.graphics.vector.ImageVector>, selected: Int, onSelect: (Int) -> Unit) {
    TactilePanel(
        modifier = Modifier.fillMaxWidth(),
        state = TactileSurfaceState.Raised,
        padding = PaddingValues(2.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            labels.forEachIndexed { index, label ->
                TactileKey(
                    onClick = { onSelect(index) },
                    selected = selected == index,
                    modifier = Modifier.weight(1f).height(48.dp),
                    contentPadding = PaddingValues(horizontal = 3.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icons[index], contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(label, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun CoachMessageBubble(isUser: Boolean, content: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
        Box(
            modifier = Modifier.fillMaxWidth(if (isUser) 0.84f else 0.94f)
                .background(if (isUser) AccentSoftColor else SurfaceColor, RoundedCornerShape(8.dp))
                .border(1.dp, if (isUser) AccentColor.copy(alpha = 0.25f) else BorderRule, RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            if (isUser) Text(content, color = FgColor)
            else MarkdownText(content, textColor = Fg2Color, fontSize = 14.sp)
        }
    }
}

@Composable
private fun SuggestionPreview(parsed: ParsedCoachingMessage, onAccept: () -> Unit, onIgnore: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().background(SurfaceColor, RoundedCornerShape(8.dp)).border(1.dp, WarmHighlight.copy(alpha = 0.5f), RoundedCornerShape(8.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("建议预览", color = WarmHighlight, fontWeight = FontWeight.SemiBold)
        parsed.cards.forEach { Text("认知 · ${it.content}", color = Fg2Color, maxLines = 3, overflow = TextOverflow.Ellipsis) }
        parsed.tasks.forEach { Text("行动 · ${it.title}", color = Fg2Color) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAccept, shape = RoundedCornerShape(8.dp)) { Text("接受") }
            TextButton(onClick = onIgnore) { Text("拒绝", color = MutedColor) }
        }
    }
}

@Composable
private fun ReviewSummary(completed: Int, habits: Int, pending: Int) {
    Row(Modifier.fillMaxWidth().background(SurfaceColor, RoundedCornerShape(8.dp)).border(1.dp, BorderRule, RoundedCornerShape(8.dp)).padding(16.dp)) {
        SummaryMetric(completed.toString(), "已完成")
        SummaryMetric(habits.toString(), "习惯打卡")
        SummaryMetric(pending.toString(), "待收口")
    }
}

@Composable
private fun RowScope.SummaryMetric(value: String, label: String) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontFamily = FontFamily.Monospace, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = FgColor)
        Text(label, color = MutedColor, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ActionRow(
    task: LearningTaskEntity,
    onToggle: () -> Unit,
    todayItem: DailyWorkspaceItemEntity? = null,
    onToggleToday: (() -> Unit)? = null,
    onEditDomains: (() -> Unit)? = null
) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(task.isCompleted, onCheckedChange = { onToggle() }, colors = CheckboxDefaults.colors(checkedColor = AccentColor))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(task.title, fontWeight = FontWeight.Medium)
            Text("${task.dueDate} · 约 ${task.estimatedMinutes} 分钟", color = MutedColor, style = MaterialTheme.typography.bodySmall)
        }
        if (onEditDomains != null) {
            IconButton(onClick = onEditDomains) {
                Icon(Icons.Default.Edit, contentDescription = "编辑主要和次要领域", tint = SignalBlue)
            }
        }
        if (onToggleToday != null) {
            TodayMembershipButton(todayItem = todayItem, onClick = onToggleToday)
        }
    }
    HorizontalDivider(color = BorderRule)
}

@Composable
private fun TodayMembershipButton(
    todayItem: DailyWorkspaceItemEntity?,
    onClick: () -> Unit
) {
    val inWorkspace = todayItem?.isInWorkspace == true
    val label = when {
        inWorkspace -> "工作区"
        todayItem != null -> "已加入"
        else -> "加入今日"
    }
    TextButton(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp).testTag("today_membership_${todayItem?.itemType ?: "new"}_${todayItem?.itemId ?: 0}"),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = if (todayItem == null) Icons.Default.Today else Icons.Default.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(17.dp),
            tint = if (todayItem == null) SignalBlue else AccentColor
        )
        Spacer(Modifier.width(4.dp))
        Text(label, maxLines = 1, fontSize = 12.sp)
    }
}

private fun List<DailyWorkspaceItemEntity>.todayItem(type: String, id: Int): DailyWorkspaceItemEntity? {
    val normalized = type.lowercase(Locale.ROOT)
    return firstOrNull { item ->
        item.itemId == id && when (normalized) {
            "action", "task" -> item.itemType == "action" || item.itemType == "task"
            else -> item.itemType == normalized
        }
    }
}

@Composable
private fun MetadataLabel(text: String, color: Color) {
    Text(
        text = text.ifBlank { "未分类" },
        color = color,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.background(color.copy(alpha = 0.1f), RoundedCornerShape(4.dp)).padding(horizontal = 7.dp, vertical = 3.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun workspaceTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentColor,
    unfocusedBorderColor = BorderRule,
    focusedContainerColor = SurfaceColor,
    unfocusedContainerColor = SurfaceColor,
    focusedTextColor = FgColor,
    unfocusedTextColor = FgColor
)

@Composable
private fun AddHabitDialog(
    domains: List<LifeDomainEntity>,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, List<String>) -> Unit
) {
    val available = remember(domains) {
        domains.filter { it.isActive }.ifEmpty { LifeDomainDefaults.domains }
    }
    val defaultPrimary = remember(available) {
        available.firstOrNull { it.id == "personal-growth" }?.id
            ?: available.firstOrNull()?.id
            ?: LifeDomainDefaults.UNCATEGORIZED_ID
    }
    var title by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var primary by rememberSaveable(defaultPrimary) { mutableStateOf(defaultPrimary) }
    var secondary by rememberSaveable(defaultPrimary) { mutableStateOf(emptyList<String>()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.DoneAll, contentDescription = null, tint = AccentColor)
                Text("建立习惯")
            }
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("习惯名称") },
                    placeholder = { Text("例如：晚饭后散步") },
                    leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
                    singleLine = true,
                    colors = workspaceTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("habit_title_input")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("完成标准（可选）") },
                    placeholder = { Text("例如：连续步行 20 分钟") },
                    leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                    minLines = 2,
                    maxLines = 4,
                    colors = workspaceTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("habit_standard_input")
                )
                Text("主要标签", style = MaterialTheme.typography.labelLarge)
                available.chunked(2).forEach { rowDomains ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowDomains.forEach { domain ->
                            FilterChip(
                                selected = primary == domain.id,
                                onClick = {
                                    primary = domain.id
                                    secondary = secondary.filterNot { it == domain.id }
                                },
                                label = { Text(domain.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentSoftColor)
                            )
                        }
                        if (rowDomains.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Text("辅助标签（可多选）", style = MaterialTheme.typography.labelLarge)
                available.filterNot { it.id == primary }.chunked(2).forEach { rowDomains ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowDomains.forEach { domain ->
                            FilterChip(
                                selected = domain.id in secondary,
                                onClick = {
                                    secondary = if (domain.id in secondary) secondary - domain.id else secondary + domain.id
                                },
                                label = { Text(domain.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentSoftColor)
                            )
                        }
                        if (rowDomains.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(title.trim(), note.trim(), primary, secondary.filterNot { it == primary }.distinct()) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("habit_add_confirm")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("添加到今天")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

private fun parseWorkspaceCoachMessage(content: String): ParsedCoachingMessage {
    val clean = content
        .replace(Regex("<recommend_card>[\\s\\S]*?</recommend_card>"), "")
        .replace(Regex("<recommend_task>[\\s\\S]*?</recommend_task>"), "")
        .trim()
    val cards = Regex("<recommend_card>([\\s\\S]*?)</recommend_card>").findAll(content).mapNotNull { match ->
        val json = match.groupValues[1].trim()
        val cardContent = extractRecommendationField(json, "content") ?: return@mapNotNull null
        RecommendedCardItem(
            type = extractRecommendationField(json, "type") ?: "INSIGHT",
            content = cardContent,
            cognitiveLevel = extractRecommendationField(json, "cognitiveLevel") ?: "INSIGHT",
            domains = extractRecommendationField(json, "domains") ?: "学习与成长"
        )
    }.toList()
    val tasks = Regex("<recommend_task>([\\s\\S]*?)</recommend_task>").findAll(content).mapNotNull { match ->
        val json = match.groupValues[1].trim()
        val title = extractRecommendationField(json, "title") ?: return@mapNotNull null
        RecommendedTaskItem(
            title = title,
            description = extractRecommendationField(json, "description") ?: "",
            dueDateOffsetDays = extractRecommendationField(json, "dueDateOffsetDays")?.toIntOrNull() ?: 1
        )
    }.toList()
    return ParsedCoachingMessage(clean, cards, tasks)
}
