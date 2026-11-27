package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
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
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.OpenInFull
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.example.ui.components.LocalActiveDomains
import com.example.ui.components.QuickCaptureMode
import com.example.ui.components.resolveDomainDisplayName
import com.example.ui.glass.CapsuleShape
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidIconOrb
import com.example.ui.theme.AccentColor
import com.example.ui.theme.AccentSoftColor
import com.example.ui.theme.BgColor
import com.example.ui.theme.BorderRule
import com.example.ui.theme.DangerColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.LiquidAmbientBackground
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAmbientBackdrop
import com.example.ui.theme.LocalBottomDockInset
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.SurfaceColor
import com.example.ui.theme.SurfaceInset
import com.example.ui.theme.TactileKey
import com.example.ui.theme.TactilePanel
import com.example.ui.theme.TactileSurfaceState
import com.example.ui.theme.WarmHighlight
import com.example.ui.theme.liquidGlass
import com.example.ui.theme.neumorphicRaised
import com.example.ui.theme.neumorphicInset
import com.example.ui.theme.neumorphicFlat
import com.example.ui.theme.tactileBevel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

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
    onOpenReview: () -> Unit,
    onOpenQuickCapture: (QuickCaptureMode) -> Unit = {}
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
    var showTodayMindMap by rememberSaveable { mutableStateOf(false) }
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
    val documentById = remember(documents) { documents.associateBy { it.id } }
    val checkedHabitIds = remember(checkIns, today) {
        checkIns.filter { it.date == today }.mapTo(mutableSetOf()) { it.habitId }
    }
    val bottomDockInset = LocalBottomDockInset.current

    val vaultPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let(viewModel::connectVault)
    }

    LaunchedEffect(vaultMessage) {
        vaultMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearVaultMessage()
        }
    }

    AnimatedContent(
        targetState = showTodayMindMap,
        transitionSpec = {
            if (targetState) {
                (fadeIn(tween(180)) + scaleIn(initialScale = 0.965f, animationSpec = tween(260, easing = EaseInOutCubic)))
                    .togetherWith(fadeOut(tween(150)) + scaleOut(targetScale = 1.015f, animationSpec = tween(160)))
            } else {
                (fadeIn(tween(150)) + scaleIn(initialScale = 1.015f, animationSpec = tween(220, easing = EaseInOutCubic)))
                    .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.98f, animationSpec = tween(150)))
            }
        },
        label = "today-mind-map-transition"
    ) { isMindMapVisible ->
        if (isMindMapVisible) {
            TodayMindMapWorkspaceScreen(
                tasks = workspaceTasks,
                habits = workspaceHabits,
                checkedHabitIds = checkedHabitIds,
                insights = workspaceInsights,
                documents = documents,
                onToggleTaskId = { id -> tasks.firstOrNull { it.id == id }?.let(viewModel::toggleTask) },
                onToggleHabitId = { id -> habits.firstOrNull { it.id == id }?.let(viewModel::toggleHabit) },
                onBack = { showTodayMindMap = false }
            )
        } else Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(
                snackbarHostState,
                modifier = Modifier.padding(bottom = bottomDockInset)
            )
        }
    ) { padding ->
        val doneTodayCount = workspaceTasks.count { it.isCompleted } + workspaceHabits.count { it.id in checkedHabitIds }
        val totalTodayCount = workspaceTasks.size + workspaceHabits.size
        WorkspaceLazyColumn(Modifier.padding(padding), includeBottomDockInset = true) {
            item {
                val ambientBackdrop = LocalAmbientBackdrop.current
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                SimpleDateFormat("M月d日 EEEE", Locale.CHINA).format(Date()),
                                color = MutedColor,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CapsuleShape)
                                    .background(if (vaultStatus.isExternal) SignalBlue.copy(alpha = 0.14f) else AccentSoftColor)
                                    .clickable(onClick = onSettingsClick)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    if (vaultStatus.isExternal) "外部 Vault" else "本地沙盒",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (vaultStatus.isExternal) SignalBlue else AccentColor
                                )
                            }
                        }
                        Text("今日工作台", style = MaterialTheme.typography.displayMedium, color = FgColor)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        LiquidIconOrb(
                            onClick = { showTodayMindMap = true },
                            backdrop = ambientBackdrop,
                            contentDescription = "切换到思维导图",
                            size = 40.dp,
                            iconTint = AccentColor
                        ) {
                            Icon(Icons.Default.OpenInFull, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        LiquidIconOrb(
                            onClick = onSettingsClick,
                            backdrop = ambientBackdrop,
                            contentDescription = "设置",
                            size = 40.dp
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            item {
                TodayProgressSummaryCard(
                    doneCount = doneTodayCount,
                    totalCount = totalTodayCount,
                    insightCount = workspaceInsights.size,
                    dailyAdvice = dailyAdvice,
                    isGenerating = isGeneratingAdvice,
                    onGenerateAdvice = { viewModel.generateWorkspaceDailyAdvice(force = true) }
                )
            }

            item {
                TodayMindMap(
                    tasks = workspaceTasks,
                    habits = workspaceHabits,
                    insights = workspaceInsights,
                    documents = documents,
                    checkedHabitIds = checkedHabitIds,
                    onToggleTaskId = { id -> tasks.firstOrNull { it.id == id }?.let(viewModel::toggleTask) },
                    onToggleHabitId = { id -> habits.firstOrNull { it.id == id }?.let(viewModel::toggleHabit) },
                    onOpenFullscreen = { showTodayMindMap = true }
                )
            }

            item {
                SectionHeading("行动", "+ 新建") { onOpenQuickCapture(QuickCaptureMode.ACTION) }
            }
            if (workspaceTasks.isEmpty()) {
                item {
                    WorkspaceEmptyAction(
                        title = "今日工作区还没有行动",
                        body = "可直接点右上角“+ 新建”，或从“今日候选”推入。",
                        onClick = { showTodayPicker = true }
                    )
                }
            } else {
                items(workspaceTasks, key = { "today-task-${it.id}" }) { task ->
                    ActionWorkspaceCard(
                        task = task,
                        source = task.linkedDocId?.let(documentById::get),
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

            item {
                SectionHeading("习惯", "添加") { showHabitDialog = true }
            }
            if (workspaceHabits.isEmpty()) {
                item { QuietEmptyRow("还没有需要坚持的习惯", "从一个足够小、今天能做到的行为开始。") }
            } else {
                items(workspaceHabits, key = { "habit-${it.id}" }) { habit ->
                    val checked = habit.id in checkedHabitIds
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
                    val source = insight.documentId?.let(documentById::get)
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

            item { Spacer(Modifier.height(16.dp)) }
        }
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
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(
                snackbarHostState,
                modifier = Modifier.padding(bottom = LocalBottomDockInset.current)
            )
        }
    ) { scaffoldPadding ->
        Box(Modifier.fillMaxSize().padding(scaffoldPadding)) {
    if (mode >= 2) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = LocalBottomDockInset.current + 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(36.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("知识库", style = MaterialTheme.typography.displayMedium, color = FgColor)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (vaultStatus.isExternal) vaultStatus.location else "App Markdown",
                    color = MutedColor,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                PrototypeIconButton(
                    onClick = {
                        if (vaultStatus.isExternal) viewModel.usePrivateVault() else vaultPicker.launch(null)
                    },
                    contentDescription = if (vaultStatus.isExternal) "改为应用私有存储" else "连接 Markdown 文件夹"
                ) {
                    Icon(
                        if (vaultStatus.isExternal) Icons.Default.Lock else Icons.Default.Sync,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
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
                    PrototypeIconButton(onClick = {
                        if (vaultStatus.isExternal) viewModel.usePrivateVault() else vaultPicker.launch(null)
                    }, contentDescription = if (vaultStatus.isExternal) "改为应用私有存储" else "连接 Markdown 文件夹") {
                        Icon(if (vaultStatus.isExternal) Icons.Default.Lock else Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(17.dp))
                    }
                    PrototypeIconButton(onClick = if (mode == 1) onAddInsightClick else onImportClick, contentDescription = if (mode == 1) "添加认知" else "导入文档", tint = AccentColor) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            )
        }
        item {
            TactilePanel(
                modifier = Modifier.fillMaxWidth().testTag("knowledge_search"),
                state = TactileSurfaceState.Inset,
                color = SurfaceInset,
                cornerRadius = 20.dp,
                padding = PaddingValues(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Row(Modifier.fillMaxWidth().height(36.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = MutedColor, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    BasicTextField(
                        value = query,
                        onValueChange = viewModel::setSearchQuery,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = FgColor, fontSize = 12.sp),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (query.isBlank()) Text("搜索标题、正文或来源", color = MutedColor, fontSize = 12.sp)
                                inner()
                            }
                        }
                    )
                    IconButton(onClick = { showFilters = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.FilterList, contentDescription = "筛选", tint = MutedColor, modifier = Modifier.size(17.dp))
                    }
                }
            }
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
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BentoFolderTile(
                                    title = "收件箱",
                                    count = documents.count { it.isFlashNote },
                                    subtitle = "闪念与灵感",
                                    icon = Icons.Default.Folder,
                                    tint = AccentColor,
                                    modifier = Modifier.weight(1f),
                                    onClick = { folder = "收件箱" }
                                )
                                BentoFolderTile(
                                    title = "知识笔记",
                                    count = documents.count { !it.isFlashNote },
                                    subtitle = "Markdown 文档",
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    tint = SignalBlue,
                                    modifier = Modifier.weight(1f),
                                    onClick = { folder = "知识笔记" }
                                )
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BentoFolderTile(
                                    title = "人生地图",
                                    count = filteredInsights.count { it.isConfirmed },
                                    subtitle = "已确认认知",
                                    icon = Icons.Default.Hub,
                                    tint = WarmHighlight,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.selectLibraryMode(1) }
                                )
                                BentoFolderTile(
                                    title = "行动系统",
                                    count = dailyItems.count { it.itemType == "action" || it.itemType == "task" },
                                    subtitle = "任务执行页",
                                    icon = Icons.Default.TaskAlt,
                                    tint = Color(0xFF7C3AED),
                                    modifier = Modifier.weight(1f),
                                    onClick = onOpenActions
                                )
                            }
                        }
                    }
                    item { SectionHeading("最近更新") }
                } else if (folder != null) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PrototypeIconButton(onClick = { folder = null }, contentDescription = "返回目录", modifier = Modifier.padding(end = 8.dp)) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(17.dp))
                            }
                            Text(folder.orEmpty(), style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                }
                if (visibleDocs.isEmpty()) {
                    item { QuietEmptyRow("这里还没有 Markdown", "点击右下角悬浮水滴 + 号记录或导入文档。") }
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
                        text = "${if (selectedDomain == "All") "全部领域" else resolveDomainDisplayName(selectedDomain, activeDomains)} · ${filteredInsights.size} 条",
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
fun DomainManagerDialog(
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
    val bottomDockInset = LocalBottomDockInset.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .background(Color.Transparent)
            .padding(bottom = bottomDockInset)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(68.dp).background(Color.Transparent).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoachHeaderBackButton(onClick = viewModel::exitCoachingDoc)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("对话", color = MutedColor, fontSize = 9.sp)
                Text(doc.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
            PrototypeIconButton(onClick = viewModel::clearCoachingHistory, contentDescription = "重置对话") {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
            }
        }
        HorizontalDivider(color = BorderRule)

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            if (history.isEmpty()) {
                item { EvidenceNote("从一个具体问题开始", "这条记录对你现在的行动意味着什么？也可以让我找一个反例或把它变成小实验。", SignalBlue) }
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
        Column(
            modifier = Modifier.fillMaxWidth().background(Color.Transparent).padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp).widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                items(listOf("找出一个盲点", "给出一个反例", "变成10分钟行动")) { prompt ->
                    PrototypePromptChip(prompt) { viewModel.sendCoachingMessage(prompt) }
                }
            }
            TactilePanel(
                modifier = Modifier.fillMaxWidth(),
                state = TactileSurfaceState.Inset,
                color = SurfaceInset,
                cornerRadius = 20.dp,
                padding = PaddingValues(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Row(Modifier.fillMaxWidth().heightIn(min = 36.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        singleLine = false,
                        maxLines = 3,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = FgColor, fontSize = 12.sp),
                        modifier = Modifier.weight(1f).testTag("coach_input"),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (input.isBlank()) Text("说出问题、判断或正在犹豫的事", color = MutedColor, fontSize = 12.sp)
                                inner()
                            }
                        }
                    )
                    EmbeddedSendButton(
                        enabled = input.isNotBlank() && !isResponding,
                        onClick = {
                            viewModel.sendCoachingMessage(input)
                            input = ""
                        },
                        contentDescription = "发送"
                    )
                }
            }
        }
    }
}

@Composable
fun ReviewWorkspaceScreen(
    viewModel: LifeOSViewModel,
    tasks: List<LearningTaskEntity>,
    onNewAction: () -> Unit = {}
) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val habitCheckIns by viewModel.habitCheckIns.collectAsStateWithLifecycle()
    val todayCheckIn by viewModel.todayCheckIn.collectAsStateWithLifecycle()
    val submitting by viewModel.isCheckInSubmitting.collectAsStateWithLifecycle()
    val dailyItems by viewModel.dailyWorkspaceItems.collectAsStateWithLifecycle()
    val activeDomains by viewModel.activeLifeDomains.collectAsStateWithLifecycle()
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var reflection by rememberSaveable { mutableStateOf("") }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var actionFilter by rememberSaveable { mutableIntStateOf(0) } // 0=全部, 1=待办, 2=已完成, 3=逾期
    var domainEditorTarget by remember { mutableStateOf<DomainEditorTarget?>(null) }
    val pending = tasks.filterNot { it.isCompleted }
    val completed = tasks.count { it.isCompleted }
    val overdue = pending.count { it.dueDate.isNotBlank() && it.dueDate < today }
    val checkedHabits = habitCheckIns.count { it.date == today }
    val filteredTasks = remember(tasks, actionFilter, today) {
        val base = when (actionFilter) {
            1 -> tasks.filterNot { it.isCompleted }
            2 -> tasks.filter { it.isCompleted }
            3 -> tasks.filter { !it.isCompleted && it.dueDate.isNotBlank() && it.dueDate < today }
            else -> tasks
        }
        base.sortedWith(compareBy<LearningTaskEntity> { it.isCompleted }.thenBy { it.dueDate })
    }

    WorkspaceLazyColumn {
        item {
            WorkspaceHeader("行动、习惯与执行反馈", "执行") {
                if (mode == 0) {
                    PrototypeTextButton(text = "+ 新建行动", onClick = onNewAction, accent = true)
                }
            }
        }
        item { ReviewSummary(completed = completed, habits = checkedHabits, pending = pending.size) }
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
                item {
                    val filters = listOf(
                        "全部 ${tasks.size}",
                        "待办 ${pending.size}",
                        "已完成 $completed",
                        "逾期 $overdue"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filters.size) { idx ->
                            val selected = actionFilter == idx
                            Box(
                                modifier = Modifier
                                    .clip(CapsuleShape)
                                    .background(if (selected) AccentSoftColor else Color(0x99FFFFFF))
                                    .clickable { actionFilter = idx }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    filters[idx],
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) AccentColor else Fg2Color
                                )
                            }
                        }
                    }
                }
                if (filteredTasks.isEmpty()) {
                    item { QuietEmptyRow("当前筛选下没有行动", "点击右上角“+ 新建行动”创建可执行的下一步。") }
                } else {
                    items(filteredTasks, key = { "all-task-${it.id}" }) { task ->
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
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("今天哪个行动真正改变了结果？哪个困难值得系统记住？", color = Fg2Color, fontSize = 11.5.sp, lineHeight = 17.sp)
                            TactilePanel(
                                modifier = Modifier.fillMaxWidth().testTag("reflection_input"),
                                state = TactileSurfaceState.Inset,
                                color = SurfaceInset,
                                cornerRadius = 20.dp,
                                padding = PaddingValues(12.dp)
                            ) {
                                BasicTextField(
                                    value = reflection,
                                    onValueChange = { reflection = it },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = FgColor, fontSize = 12.sp, lineHeight = 18.sp),
                                    modifier = Modifier.fillMaxWidth().height(98.dp),
                                    decorationBox = { inner ->
                                        Box(contentAlignment = Alignment.TopStart) {
                                            if (reflection.isBlank()) Text("写事实、感受和执行难点，不必先整理。", color = MutedColor, fontSize = 12.sp)
                                            inner()
                                        }
                                    }
                                )
                            }
                            PrototypeTextButton(
                                text = if (submitting) "正在保存…" else "保存回顾并获取反馈",
                                onClick = { viewModel.submitDailyCheckIn(reflection) },
                                accent = true,
                                enabled = reflection.isNotBlank() && !submitting,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
private fun VaultTopLine(
    isExternal: Boolean,
    location: String,
    onConnect: () -> Unit,
    onUsePrivate: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(26.dp).padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isExternal) Icons.Default.FolderOpen else Icons.Default.Lock,
                contentDescription = null,
                tint = SignalBlue,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (isExternal) "公共知识库" else "应用私有存储",
                color = Fg2Color,
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.sp,
                maxLines = 1
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = if (isExternal) location else "App Markdown",
                color = MutedColor,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (isExternal) "改为私有" else "连接外部",
                color = AccentColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.sp,
                modifier = Modifier
                    .clickable(onClick = if (isExternal) onUsePrivate else onConnect)
                    .padding(start = 6.dp, top = 4.dp, bottom = 4.dp)
            )
        }
        HorizontalDivider(color = BorderRule)
    }
}

@Composable
private fun PrototypeIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    tint: Color = Fg2Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(38.dp)
            .liquidGlass(tier = LiquidGlassTier.Pill, cornerRadius = 14.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides tint
        ) {
            content()
        }
    }
}

@Composable
private fun CoachHeaderBackButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .size(40.dp)
            .liquidGlass(tier = LiquidGlassTier.Pill, cornerRadius = 14.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "退出当前对话",
            tint = Fg2Color,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun EmbeddedSendButton(
    enabled: Boolean,
    onClick: () -> Unit,
    contentDescription: String
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .width(52.dp)
            .height(36.dp)
            .liquidGlass(
                tier = if (enabled) LiquidGlassTier.Pill else LiquidGlassTier.Inset,
                cornerRadius = 18.dp,
                tintOverride = if (enabled) AccentColor.copy(alpha = 0.94f) else SurfaceInset.copy(alpha = 0.7f)
            )
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.AutoMirrored.Filled.Send,
            contentDescription = contentDescription,
            tint = if (enabled) Color.White else MutedColor,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun PrototypeCheckButton(
    checked: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var initialized by remember { mutableStateOf(false) }
    var showCompletionPulse by remember { mutableStateOf(false) }

    LaunchedEffect(checked) {
        if (initialized && checked) {
            showCompletionPulse = true
            delay(260)
            showCompletionPulse = false
        }
        initialized = true
    }

    val containerColor by animateColorAsState(
        targetValue = if (checked) AccentColor else SurfaceInset,
        animationSpec = tween(150),
        label = "check-container"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "check-press"
    )
    val pulseScale by animateFloatAsState(
        targetValue = if (showCompletionPulse) 1.55f else 0.72f,
        animationSpec = tween(240),
        label = "check-completion-pulse-scale"
    )
    val pulseAlpha by animateFloatAsState(
        targetValue = if (showCompletionPulse) 0.42f else 0f,
        animationSpec = tween(240),
        label = "check-completion-pulse-alpha"
    )

    Box(
        modifier = modifier
            .size(32.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                    alpha = pulseAlpha
                }
                .background(AccentSoftColor, CircleShape)
        )
        Box(
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .liquidGlass(
                    tier = when {
                        pressed -> LiquidGlassTier.Pill
                        checked -> LiquidGlassTier.Pill
                        else -> LiquidGlassTier.Inset
                    },
                    cornerRadius = 9.dp,
                    tintOverride = if (checked) containerColor.copy(alpha = 0.94f) else null
                )
                .clip(RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = checked,
                enter = fadeIn(tween(90)) + scaleIn(
                    initialScale = 0.45f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                ),
                exit = fadeOut(tween(80)) + scaleOut(targetScale = 0.45f, animationSpec = tween(80))
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun PrototypeTextButton(
    text: String,
    onClick: () -> Unit,
    accent: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(34.dp)
            .liquidGlass(
                tier = if (accent && enabled) LiquidGlassTier.Pill else LiquidGlassTier.Card,
                cornerRadius = 14.dp,
                tintOverride = if (accent && enabled) AccentColor.copy(alpha = 0.92f) else null
            ),
        color = Color.Transparent,
        contentColor = when {
            !enabled -> MutedColor
            accent -> Color.White
            else -> FgColor
        },
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Text(text, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun PrototypePromptChip(text: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.height(28.dp),
        contentPadding = PaddingValues(horizontal = 7.dp, vertical = 0.dp)
    ) {
        Text(text, color = Fg2Color, fontSize = 9.5.sp, maxLines = 1)
    }
}

@Composable
private fun TodayMindMapWorkspaceScreen(
    tasks: List<LearningTaskEntity>,
    habits: List<HabitEntity>,
    checkedHabitIds: Set<Int>,
    insights: List<InsightEntity>,
    documents: List<DocumentEntity>,
    onToggleTaskId: (Int) -> Unit,
    onToggleHabitId: (Int) -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = LocalBottomDockInset.current)
    ) {
        TodayMindMap(
            tasks = tasks,
            habits = habits,
            insights = insights,
            documents = documents,
            full = true,
            checkedHabitIds = checkedHabitIds,
            onToggleTaskId = onToggleTaskId,
            onToggleHabitId = onToggleHabitId,
            onBack = onBack,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun TodayProgressSummaryCard(
    doneCount: Int,
    totalCount: Int,
    insightCount: Int,
    dailyAdvice: String?,
    isGenerating: Boolean,
    onGenerateAdvice: () -> Unit
) {
    var expandedAdvice by rememberSaveable { mutableStateOf(false) }
    val ratio = if (totalCount == 0) 0f else (doneCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        padding = PaddingValues(16.dp),
        tintColor = Color(0x88FFFFFF),
        enableLiveRefraction = true
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("今日推进节拍", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = FgColor)
                    Text(
                        if (totalCount == 0) "待加入行动或习惯" else "已完成 $doneCount / $totalCount 项 · $insightCount 条认知",
                        fontSize = 11.5.sp,
                        color = MutedColor
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CapsuleShape)
                        .background(AccentSoftColor)
                        .clickable(enabled = !isGenerating, onClick = {
                            onGenerateAdvice()
                            expandedAdvice = true
                        })
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        when {
                            isGenerating -> "梳理中…"
                            dailyAdvice == null -> "AI 总结"
                            else -> "刷新总结"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentColor
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CapsuleShape)
                    .background(Color(0x3D64748B))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio.coerceAtLeast(if (totalCount > 0) 0.04f else 0f))
                        .height(7.dp)
                        .clip(CapsuleShape)
                        .background(AccentColor)
                )
            }
            if (!dailyAdvice.isNullOrBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x70FFFFFF))
                        .clickable { expandedAdvice = !expandedAdvice }
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        dailyAdvice,
                        color = Fg2Color,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        maxLines = if (expandedAdvice) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (expandedAdvice) "收起总结" else "展开全文",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoFolderTile(
    title: String,
    count: Int,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LiquidGlassSurface(
        modifier = modifier.clickable(onClick = onClick),
        cornerRadius = 22.dp,
        padding = PaddingValues(14.dp),
        tintColor = Color(0x88FFFFFF),
        enableLiveRefraction = true
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                }
                Text(
                    "$count",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = tint
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = FgColor)
                Text(subtitle, fontSize = 11.sp, color = MutedColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun WorkspaceLazyColumn(
    modifier: Modifier = Modifier,
    includeBottomDockInset: Boolean = true,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    val bottomDockInset = if (includeBottomDockInset) LocalBottomDockInset.current else 0.dp
    BoxWithConstraints(modifier.fillMaxSize().background(Color.Transparent)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = if (maxWidth >= 600.dp) 24.dp else 16.dp,
                end = if (maxWidth >= 600.dp) 24.dp else 16.dp,
                top = 12.dp,
                bottom = 24.dp + bottomDockInset
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
    Row(
        Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                eyebrow.uppercase(Locale.getDefault()),
                color = MutedColor,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(title, style = MaterialTheme.typography.displayMedium, color = FgColor)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), content = actions)
    }
}

@Composable
private fun SectionHeading(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().height(34.dp).padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = Fg2Color,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp
        )
        if (action != null) {
            Text(
                text = action,
                color = if (onAction == null) MutedColor else AccentColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
                modifier = if (onAction == null) Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                else Modifier.clickable(onClick = onAction).padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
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
    TactilePanel(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
        cornerRadius = 20.dp,
        padding = PaddingValues(horizontal = 11.dp, vertical = 10.dp)
    ) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        PrototypeCheckButton(
            checked = checked,
            onClick = onToggle,
            contentDescription = if (checked) "取消今日习惯" else "完成今日习惯",
            modifier = Modifier.testTag("habit_check_${habit.id}")
        )
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                habit.title,
                fontWeight = FontWeight.SemiBold,
                color = if (checked) MutedColor else FgColor,
                style = MaterialTheme.typography.titleMedium
            )
            if (habit.description.isNotBlank()) {
                Text(
                    habit.description,
                    color = Fg2Color,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                MetadataLabel(resolveDomainDisplayName(habit.primaryDomainId.ifBlank { habit.domains.substringBefore(',') }, LocalActiveDomains.current), AccentColor)
                Text(if (habit.frequency == "daily") "每天" else habit.frequency, color = MutedColor, fontSize = 10.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onEditDomains != null) {
                PrototypeIconButton(onClick = onEditDomains, contentDescription = "编辑领域", tint = MutedColor) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                }
            }
            if (onToggleToday != null) {
                TodayMembershipButton(todayItem = todayItem, onClick = onToggleToday)
            }
            if (onRemove != null) {
                PrototypeIconButton(onClick = onRemove, contentDescription = "移出工作区", tint = MutedColor) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(17.dp))
                }
            }
        }
      }
    }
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
    TactilePanel(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        cornerRadius = 20.dp,
        padding = PaddingValues(horizontal = 11.dp, vertical = 10.dp)
    ) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(3.dp).height(42.dp).background(if (insight.isConfirmed) AccentColor else WarmHighlight))
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    insight.content,
                    color = FgColor,
                    fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    MetadataLabel(insight.cognitiveLevel, if (insight.isConfirmed) AccentColor else WarmHighlight)
                    MetadataLabel(resolveDomainDisplayName(insight.primaryDomainId.ifBlank { insight.domains.substringBefore(',') }, LocalActiveDomains.current), Fg2Color)
                }
                if (source != null) {
                    Text(
                        text = "来源 · ${source.title}",
                        color = SignalBlue,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable(onClick = onSource)
                    )
                }
            }
            if (source != null) {
                Spacer(Modifier.width(2.dp))
            }
            if (onEditDomains != null) {
                PrototypeIconButton(onClick = onEditDomains, contentDescription = "编辑领域", tint = MutedColor) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                }
            }
            if (onToggleToday != null) {
                TodayMembershipButton(todayItem = todayItem, onClick = onToggleToday)
            }
            if (onRemove != null) {
                PrototypeIconButton(onClick = onRemove, contentDescription = "移出工作区", tint = MutedColor) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(17.dp))
                }
            }
      }
    }
}

@Composable
private fun WorkspaceEmptyAction(title: String, body: String, onClick: () -> Unit) {
    TactilePanel(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        padding = PaddingValues(horizontal = 14.dp, vertical = 18.dp)
    ) {
        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, color = FgColor, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(body, color = MutedColor, fontSize = 10.5.sp, lineHeight = 15.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                PrototypeTextButton("选择候选", onClick = onClick, accent = true)
            }
        }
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

    TactilePanel(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        cornerRadius = 20.dp,
        padding = PaddingValues(horizontal = 11.dp, vertical = 10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PrototypeCheckButton(
                checked = task.isCompleted,
                onClick = onComplete,
                contentDescription = if (task.isCompleted) "恢复行动" else "完成行动"
            )
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    task.title,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (task.isCompleted) MutedColor else FgColor,
                    style = MaterialTheme.typography.titleMedium
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    MetadataLabel(resolveDomainDisplayName(task.primaryDomainId.ifBlank { task.domains.substringBefore(',') }, LocalActiveDomains.current), Fg2Color)
                    if (isOverdue) MetadataLabel("逾期", DangerColor)
                    Text("${task.estimatedMinutes}min", color = MutedColor, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                }
                if (source != null) {
                    Text(
                        text = "依据 · ${source.title}",
                        color = SignalBlue,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { onSource(source) }
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PrototypeIconButton(onClick = onEditDomains, contentDescription = "编辑领域", tint = MutedColor) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                }
                PrototypeIconButton(onClick = onRemove, contentDescription = "移出工作区", tint = MutedColor) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(17.dp))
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
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        SectionHeading("今日候选", "选择内容", onOpenPicker)
        if (candidates.isEmpty()) {
            QuietEmptyRow("还没有今日候选", "从行动、习惯或认知的详情里加入今天。")
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 3.dp)
            ) {
                items(candidates, key = { "candidate-${it.itemType}-${it.itemId}" }) { item ->
                    val title = when (item.itemType) {
                        "action", "task" -> tasks.firstOrNull { it.id == item.itemId }?.title
                        "habit" -> habits.firstOrNull { it.id == item.itemId }?.title
                        "insight" -> insights.firstOrNull { it.id == item.itemId }?.content
                        else -> null
                    } ?: "${item.itemType}:${item.itemId}"
                    val kind = when (item.itemType) {
                        "action", "task" -> "行动"
                        "habit" -> "习惯"
                        else -> "认知"
                    }
                    TactilePanel(
                        modifier = Modifier.width(190.dp),
                        cornerRadius = 20.dp,
                        padding = PaddingValues(11.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetadataLabel(kind, AccentColor)
                            Text(
                                title,
                                color = FgColor,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.heightIn(min = 36.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                                PrototypeTextButton("加入工作区", onClick = { onAddToWorkspace(item) }, accent = true)
                                PrototypeIconButton(onClick = { onRemove(item) }, contentDescription = "移出今日", tint = MutedColor) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(17.dp))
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
    TactilePanel(
        modifier = Modifier.fillMaxWidth(),
        state = TactileSurfaceState.Inset,
        color = SurfaceInset,
        cornerRadius = 20.dp,
        padding = PaddingValues(horizontal = 9.dp, vertical = 6.dp)
    ) {
        Row(Modifier.fillMaxWidth().heightIn(min = 30.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(onClick = onImport, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.Add, contentDescription = "导入附件", tint = MutedColor, modifier = Modifier.size(17.dp))
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = FgColor, fontSize = 12.sp),
                modifier = Modifier.weight(1f).testTag("quick_capture"),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isBlank()) Text("快速记录…", color = MutedColor, fontSize = 12.sp)
                        innerTextField()
                    }
                }
            )
            EmbeddedSendButton(
                enabled = value.isNotBlank(),
                onClick = onSave,
                contentDescription = "保存到 Markdown"
            )
        }
    }
}

@Composable
private fun EvidenceNote(
    title: String,
    body: String,
    color: Color,
    expandable: Boolean = false,
    markdownBody: Boolean = false,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    var expanded by rememberSaveable(body) { mutableStateOf(false) }
    TactilePanel(
        modifier = Modifier.fillMaxWidth(),
        state = TactileSurfaceState.Inset,
        color = SurfaceInset,
        cornerRadius = 20.dp,
        padding = PaddingValues(horizontal = 12.dp, vertical = 11.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
            Box(
                Modifier.padding(top = 4.dp).size(8.dp).background(color, CircleShape)
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (action != null && onAction != null) {
                        Text(
                            text = action,
                            color = AccentColor,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp,
                            modifier = Modifier.clickable(onClick = onAction).padding(start = 7.dp, top = 3.dp, bottom = 3.dp)
                        )
                    }
                }
                if (markdownBody) {
                    MarkdownText(
                        markdown = body,
                        textColor = Fg2Color,
                        fontSize = 11.5.sp
                    )
                } else {
                    Text(
                        body,
                        color = Fg2Color,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                        maxLines = if (expanded || !expandable) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (expandable && body.length > 120) {
                    Text(
                        text = if (expanded) "收起" else "展开",
                        color = AccentColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        modifier = Modifier.clickable { expanded = !expanded }.padding(top = 2.dp, bottom = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuietEmptyRow(title: String, body: String) {
    TactilePanel(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        padding = PaddingValues(horizontal = 14.dp, vertical = 18.dp)
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(title, color = FgColor, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, textAlign = TextAlign.Center)
            Text(body, color = MutedColor, fontSize = 10.5.sp, lineHeight = 15.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun PrototypeFolderIcon(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        modifier = Modifier.size(34.dp).tactileBevel(TactileSurfaceState.Flat, 11.dp),
        color = AccentSoftColor,
        contentColor = AccentColor,
        shape = RoundedCornerShape(11.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
private fun FolderRow(title: String, count: Int, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    TactilePanel(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        cornerRadius = 20.dp,
        padding = PaddingValues(horizontal = 11.dp, vertical = 9.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PrototypeFolderIcon(icon)
            Spacer(Modifier.width(11.dp))
            Text(title, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
            if (count > 0) Text(count.toString(), fontFamily = FontFamily.Monospace, color = MutedColor, fontSize = 10.sp)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedColor, modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun MarkdownRow(doc: DocumentEntity, onClick: () -> Unit, onLongClick: (() -> Unit)? = null) {
    TactilePanel(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        cornerRadius = 20.dp,
        padding = PaddingValues(horizontal = 11.dp, vertical = 9.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PrototypeFolderIcon(if (doc.isFlashNote) Icons.Default.Description else Icons.Default.Book)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(doc.title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    MetadataLabel(resolveDomainDisplayName(doc.primaryDomainId.ifBlank { doc.domains.substringBefore(',') }, LocalActiveDomains.current), Fg2Color)
                    MetadataLabel(if (doc.isFlashNote) "闪念" else "Markdown", if (doc.isFlashNote) AccentColor else Fg2Color)
                }
                Text(doc.mdPath ?: "尚未同步 Markdown", color = MutedColor, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (onLongClick != null) {
                PrototypeIconButton(onClick = onLongClick, contentDescription = "删除文档", tint = DangerColor) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(17.dp))
                }
            } else {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedColor, modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun WorkspaceModeSwitcher(labels: List<String>, icons: List<androidx.compose.ui.graphics.vector.ImageVector>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(tier = LiquidGlassTier.Inset, cornerRadius = 16.dp)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val active = selected == index
            Surface(
                onClick = { onSelect(index) },
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .then(
                        if (active) {
                            Modifier.liquidGlass(tier = LiquidGlassTier.Pill, cornerRadius = 13.dp)
                        } else {
                            Modifier
                        }
                    ),
                color = Color.Transparent,
                contentColor = if (active) AccentColor else Fg2Color.copy(alpha = 0.8f),
                shape = RoundedCornerShape(13.dp),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icons[index], contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(label, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, fontSize = 11.5.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun CoachMessageBubble(isUser: Boolean, content: String) {
    val shape = if (isUser) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 6.dp, bottomStart = 18.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 6.dp)
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
        Box(
            modifier = Modifier
                .fillMaxWidth(if (isUser) 0.82f else 0.88f)
                .then(
                    if (isUser) Modifier.background(AccentColor, shape)
                    else Modifier.liquidGlass(tier = LiquidGlassTier.Card, cornerRadius = 18.dp)
                )
                .clip(shape)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            if (isUser) Text(content, color = Color.White, fontSize = 13.sp, lineHeight = 19.sp)
            else MarkdownText(content, textColor = FgColor, fontSize = 13.sp)
        }
    }
}

@Composable
private fun SuggestionPreview(parsed: ParsedCoachingMessage, onAccept: () -> Unit, onIgnore: () -> Unit) {
    TactilePanel(
        modifier = Modifier.fillMaxWidth(0.88f),
        cornerRadius = 20.dp,
        padding = PaddingValues(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("AI 教练捕获的成长建议", color = AccentColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            parsed.cards.forEach {
                Surface(color = SurfaceInset, shape = RoundedCornerShape(9.dp)) {
                    Text("认知卡片\n${it.content}", color = Fg2Color, fontSize = 10.5.sp, lineHeight = 15.sp, maxLines = 4, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(7.dp))
                }
            }
            parsed.tasks.forEach {
                Surface(color = SurfaceInset, shape = RoundedCornerShape(9.dp)) {
                    Text("行动任务\n${it.title}", color = Fg2Color, fontSize = 10.5.sp, lineHeight = 15.sp, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(7.dp))
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PrototypeTextButton("采纳并添加", onClick = onAccept, accent = true)
                Spacer(Modifier.weight(1f))
                PrototypeTextButton("忽略建议", onClick = onIgnore)
            }
        }
    }
}

@Composable
private fun ReviewSummary(completed: Int, habits: Int, pending: Int) {
    TactilePanel(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        padding = PaddingValues(12.dp)
    ) {
        Row(Modifier.fillMaxWidth()) {
            SummaryMetric(completed.toString(), "已完成")
            SummaryMetric(habits.toString(), "习惯打卡")
            SummaryMetric(pending.toString(), "待收口")
        }
    }
}

@Composable
private fun RowScope.SummaryMetric(value: String, label: String) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontFamily = FontFamily.Monospace, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = AccentColor)
        Text(label, color = MutedColor, fontSize = 9.sp)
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
    TactilePanel(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        padding = PaddingValues(horizontal = 11.dp, vertical = 10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PrototypeCheckButton(
                checked = task.isCompleted,
                onClick = onToggle,
                contentDescription = if (task.isCompleted) "恢复行动" else "完成行动"
            )
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(task.title, fontWeight = FontWeight.SemiBold, color = if (task.isCompleted) MutedColor else FgColor, style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    MetadataLabel(resolveDomainDisplayName(task.primaryDomainId.ifBlank { task.domains.substringBefore(',') }, LocalActiveDomains.current), Fg2Color)
                    Text(task.dueDate, color = MutedColor, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    Text("${task.estimatedMinutes}min", color = MutedColor, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                }
            }
            if (onEditDomains != null || onToggleToday != null) {
                Spacer(Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (onEditDomains != null) {
                        PrototypeIconButton(onClick = onEditDomains, contentDescription = "编辑领域", tint = MutedColor) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                        }
                    }
                    if (onToggleToday != null) {
                        TodayMembershipButton(todayItem = todayItem, onClick = onToggleToday)
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayMembershipButton(
    todayItem: DailyWorkspaceItemEntity?,
    onClick: () -> Unit
) {
    val inWorkspace = todayItem?.isInWorkspace == true
    val description = when {
        inWorkspace -> "工作区"
        todayItem != null -> "已加入"
        else -> "加入今日"
    }
    PrototypeIconButton(
        onClick = onClick,
        contentDescription = description,
        tint = if (todayItem == null) SignalBlue else AccentColor,
        modifier = Modifier.testTag("today_membership_${todayItem?.itemType ?: "new"}_${todayItem?.itemId ?: 0}")
    ) {
        Icon(
            imageVector = if (todayItem == null) Icons.Default.Today else Icons.Default.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(17.dp),
            tint = if (todayItem == null) SignalBlue else AccentColor
        )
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
    val background = when (color) {
        AccentColor -> AccentSoftColor
        DangerColor -> DangerColor.copy(alpha = 0.14f)
        WarmHighlight -> WarmHighlight.copy(alpha = 0.16f)
        else -> SurfaceInset
    }
    Text(
        text = text.ifBlank { "未分类" },
        color = color,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        modifier = Modifier.background(background, RoundedCornerShape(999.dp)).padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun workspaceTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentColor.copy(alpha = 0.58f),
    unfocusedBorderColor = Color.Transparent,
    focusedContainerColor = SurfaceInset.copy(alpha = 0.62f),
    unfocusedContainerColor = SurfaceInset.copy(alpha = 0.58f),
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
