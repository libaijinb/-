package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.components.displayCognitiveLevel
import com.example.ui.components.formatDocumentSubtitle
import com.example.ui.components.resolveDomainDisplayName
import com.example.ui.components.sanitizeDocumentTitle
import com.example.ui.glass.AnimatedStrikethroughText
import com.example.ui.glass.CapsuleShape
import com.example.ui.glass.LiquidBottomSheet
import com.example.ui.glass.LiquidButton
import com.example.ui.glass.LiquidCheckBox
import com.example.ui.glass.LiquidDialogShell
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidGroupedDivider
import com.example.ui.glass.LiquidIconOrb
import com.example.ui.glass.LiquidInsetGroupedSection
import com.example.ui.glass.LiquidPushContainer
import com.example.ui.glass.LiquidSecondaryBackdropSurface
import com.example.ui.glass.LiquidSegmentedControl
import com.example.ui.glass.LiquidSelectionChip
import com.example.ui.glass.LiquidTextField
import com.example.ui.glass.LocalGlassPrefs
import com.example.ui.glass.LocalLiquidToast
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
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
import com.example.ui.theme.SurfaceInset
import com.example.ui.theme.WarmHighlight
import com.example.ui.theme.liquidGlass
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    onOpenQuickCapture: (QuickCaptureMode) -> Unit = {},
    onMindMapVisibilityChange: (Boolean) -> Unit = {}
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
    val showToast = LocalLiquidToast.current
    val snackbarHostState = remember { SnackbarHostState() }
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var capture by rememberSaveable { mutableStateOf("") }
    var showHabitDialog by rememberSaveable { mutableStateOf(false) }
    var showTodayPicker by rememberSaveable { mutableStateOf(false) }
    var showTodayMindMap by rememberSaveable { mutableStateOf(false) }
    var actionDetail by remember { mutableStateOf<LearningTaskEntity?>(null) }
    var domainEditorTarget by remember { mutableStateOf<DomainEditorTarget?>(null) }
    LaunchedEffect(showTodayMindMap) {
        onMindMapVisibilityChange(showTodayMindMap)
    }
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

    var mindMapPushProgress by remember { mutableFloatStateOf(0f) }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (mindMapPushProgress > 0.001f) {
                        translationX = -0.18f * mindMapPushProgress * size.width
                    }
                }
        ) {
            Scaffold(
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
                    val todayDisplayDate = remember(today) {
                        SimpleDateFormat("M月d日 EEEE", Locale.CHINA).format(Date())
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            todayDisplayDate,
                            color = MutedColor,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                        Text("今日工作台", style = MaterialTheme.typography.displayMedium, color = FgColor)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        LiquidIconOrb(
                            onClick = { showTodayMindMap = true },
                            backdrop = ambientBackdrop,
                            contentDescription = "切换到思维导图",
                            size = 44.dp,
                            iconTint = AccentColor
                        ) {
                            Icon(Icons.Default.Hub, contentDescription = null, modifier = Modifier.size(20.dp))
                        }
                        LiquidIconOrb(
                            onClick = onSettingsClick,
                            backdrop = ambientBackdrop,
                            contentDescription = "设置",
                            size = 44.dp
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(20.dp))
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

            if (workspaceTasks.isEmpty()) {
                item {
                    SectionHeading("今日首要行动", "+ 新建") { onOpenQuickCapture(QuickCaptureMode.ACTION) }
                }
                item {
                    WorkspaceEmptyAction(
                        title = "今日工作区还没有行动",
                        body = "点击右上角“+ 新建”立即创建，或从下方“今日候选队列”挑选推入。",
                        onClick = { showTodayPicker = true }
                    )
                }
            } else {
                item {
                    LiquidInsetGroupedSection(
                        title = "今日首要行动",
                        trailingAction = {
                            Text(
                                text = "+ 新建",
                                color = AccentColor,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                modifier = Modifier
                                    .clickable { onOpenQuickCapture(QuickCaptureMode.ACTION) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    ) {
                        workspaceTasks.forEachIndexed { index, task ->
                            ActionWorkspaceCard(
                                task = task,
                                source = task.linkedDocId?.let(documentById::get),
                                onOpen = { actionDetail = task },
                                onComplete = {
                                    viewModel.toggleTask(task)
                                    showToast(if (task.isCompleted) "已恢复为待办" else "已完成行动「${task.title}」")
                                },
                                onRemove = {
                                    viewModel.setInWorkspace("action", task.id, false)
                                    showToast("已移出今日工作区")
                                },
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
                            if (index < workspaceTasks.lastIndex) {
                                LiquidGroupedDivider(startIndent = 56.dp)
                            }
                        }
                    }
                }
            }

            item {
                SectionHeading("微习惯打卡", "添加") { showHabitDialog = true }
            }
            if (workspaceHabits.isEmpty()) {
                item { QuietEmptyRow("还没有需要坚持的习惯", "从一个足够小、今天能做到的行为开始。") }
            } else {
                items(workspaceHabits.chunked(2), key = { pair -> "habit-pair-${pair.joinToString("-") { it.id.toString() }}" }) { rowHabits ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowHabits.forEach { habit ->
                            val checked = habit.id in checkedHabitIds
                            TodayHabitCard(
                                habit = habit,
                                checked = checked,
                                streakCount = checkIns.count { it.habitId == habit.id },
                                onToggle = {
                                    viewModel.toggleHabit(habit)
                                    showToast(if (checked) "已取消今日打卡" else "习惯「${habit.title}」今日打卡 +1")
                                },
                                onRemove = {
                                    viewModel.setInWorkspace("habit", habit.id, false)
                                    showToast("已移出今日工作区")
                                },
                                onEditDomains = {
                                    domainEditorTarget = DomainEditorTarget(
                                        type = "HABIT",
                                        id = habit.id,
                                        title = habit.title,
                                        primaryDomainId = habit.primaryDomainId,
                                        secondaryDomainIds = habit.secondaryDomainIds.toDomainIdList()
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowHabits.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            if (workspaceInsights.isEmpty()) {
                item { SectionHeading("今日认知提醒", "知识库") { viewModel.selectTab(1) } }
                item { QuietEmptyRow("还没有形成认知", "记录真实经历后，AI 提炼的候选认知会出现在这里。") }
            } else {
                item {
                    LiquidInsetGroupedSection(
                        title = "今日认知提醒",
                        trailingAction = {
                            Text(
                                text = "知识库",
                                color = AccentColor,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                modifier = Modifier
                                    .clickable { viewModel.selectTab(1) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    ) {
                        workspaceInsights.forEachIndexed { index, insight ->
                            val source = insight.documentId?.let(documentById::get)
                            CognitionRow(
                                insight = insight,
                                source = source,
                                onClick = { viewModel.selectTab(1) },
                                onSource = { source?.let(onDocClick) },
                                onRemove = { viewModel.setInWorkspace("insight", insight.id, false) },
                                onEditDomains = {
                                    domainEditorTarget = DomainEditorTarget(
                                        type = "INSIGHT",
                                        id = insight.id,
                                        title = insight.content,
                                        primaryDomainId = insight.primaryDomainId,
                                        secondaryDomainIds = insight.secondaryDomainIds.toDomainIdList()
                                    )
                                }
                            )
                            if (index < workspaceInsights.lastIndex) {
                                LiquidGroupedDivider(startIndent = 16.dp)
                            }
                        }
                    }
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
            if (mindMapPushProgress > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0A1426).copy(alpha = 0.14f * mindMapPushProgress))
                )
            }
        }

        LiquidPushContainer(
            visible = showTodayMindMap,
            onDismiss = { showTodayMindMap = false },
            onProgressChange = { mindMapPushProgress = it }
        ) {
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
            Column(Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WorkspaceHeader(
                        eyebrow = if (vaultStatus.isExternal) "已连接外部目录 · ${vaultStatus.location}" else "本地私有知识库 · ${documents.size} 篇笔记",
                        title = "知识库",
                        actions = {
                            PrototypeIconButton(
                                onClick = {
                                    if (vaultStatus.isExternal) viewModel.usePrivateVault() else vaultPicker.launch(null)
                                },
                                contentDescription = if (vaultStatus.isExternal) "改为应用私有存储" else "连接 Markdown 文件夹"
                            ) {
                                Icon(
                                    if (vaultStatus.isExternal) Icons.Default.Lock else Icons.Default.Sync,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            PrototypeIconButton(
                                onClick = if (mode == 1) onAddInsightClick else onImportClick,
                                contentDescription = if (mode == 1) "添加认知" else "导入文档",
                                tint = AccentColor
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(19.dp))
                            }
                        }
                    )
                    WorkspaceModeSwitcher(
                        labels = listOf("文件", "认知", "结构图", "关系图"),
                        icons = listOf(Icons.Default.FolderOpen, Icons.Default.Psychology, Icons.Default.AccountTree, Icons.Default.Share),
                        selected = mode,
                        onSelect = viewModel::selectLibraryMode
                    )
                }

                if (mode >= 2) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(start = 16.dp, end = 16.dp, bottom = LocalBottomDockInset.current + 8.dp)
                            .clipToBounds()
                    ) {
                        if (mode == 2) {
                            StructuredMindMapScreen(viewModel = viewModel, onDocClick = onDocClick)
                        } else {
                            ConceptMapScreen(viewModel = viewModel, onDocClick = onDocClick)
                        }
                    }
                } else {
                    WorkspaceLazyColumn(Modifier.weight(1f), topPadding = 4.dp) {
                        item {
                            LiquidGlassSurface(
                                modifier = Modifier.fillMaxWidth().testTag("knowledge_search"),
                                cornerRadius = 22.dp,
                                padding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                tintColor = Color(0xB8FFFFFF),
                                enableLiveRefraction = true
                            ) {
                                Row(Modifier.fillMaxWidth().heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = MutedColor, modifier = Modifier.size(19.dp))
                                    Spacer(Modifier.width(10.dp))
                                    BasicTextField(
                                        value = query,
                                        onValueChange = viewModel::setSearchQuery,
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = FgColor, fontSize = 14.sp),
                                        modifier = Modifier.weight(1f),
                                        decorationBox = { inner ->
                                            Box(contentAlignment = Alignment.CenterStart) {
                                                if (query.isBlank()) Text("搜索笔记、认知或关系…", color = MutedColor, fontSize = 14.sp)
                                                inner()
                                            }
                                        }
                                    )
                                    IconButton(onClick = { showFilters = true }, modifier = Modifier.size(38.dp)) {
                                        Icon(
                                            Icons.Default.FilterList,
                                            contentDescription = "筛选",
                                            tint = if (selectedDomain != "All") AccentColor else MutedColor,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }

                        when (mode) {
                            0 -> {
                                if (folder == null && query.isBlank()) {
                                    item {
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
                                    }
                                } else if (folder != null) {
                                    item {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            PrototypeIconButton(onClick = { folder = null }, contentDescription = "返回目录", modifier = Modifier.padding(end = 10.dp)) {
                                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                                            }
                                            Text(folder.orEmpty(), style = MaterialTheme.typography.headlineMedium, color = FgColor)
                                        }
                                    }
                                }
                                if (visibleDocs.isEmpty()) {
                                    item { QuietEmptyRow("这里还没有 Markdown", "点击右下角悬浮 + 按钮快速记录或导入文档。") }
                                } else {
                                    item {
                                        LiquidInsetGroupedSection(
                                            title = if (folder == null) "最近更新" else null,
                                            trailingAction = if (folder == null) {
                                                {
                                                    Text(
                                                        text = "${visibleDocs.size} 篇",
                                                        color = MutedColor,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                            } else {
                                                null
                                            }
                                        ) {
                                            visibleDocs.forEachIndexed { index, doc ->
                                                MarkdownRow(
                                                    doc = doc,
                                                    onClick = { onDocClick(doc) },
                                                    onLongClick = { deletionTarget = LibraryDeletionTarget.Document(doc) }
                                                )
                                                if (index < visibleDocs.lastIndex) {
                                                    LiquidGroupedDivider(startIndent = 64.dp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            1 -> {
                                if (filteredInsights.isEmpty()) {
                                    item { QuietEmptyRow("没有符合条件的认知", "清除筛选，或从笔记中提炼新的事实、认知、原则和模型。") }
                                } else {
                                    item {
                                        LiquidInsetGroupedSection(
                                            title = if (selectedDomain == "All") "全部认知" else resolveDomainDisplayName(selectedDomain, activeDomains),
                                            trailingAction = {
                                                Text(
                                                    text = "${filteredInsights.size} 条",
                                                    color = MutedColor,
                                                    fontSize = 13.sp
                                                )
                                            }
                                        ) {
                                            filteredInsights.forEachIndexed { index, insight ->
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
                                                if (index < filteredInsights.lastIndex) {
                                                    LiquidGroupedDivider(startIndent = 16.dp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            else -> Unit
                        }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }

    if (showFilters) {
        @OptIn(ExperimentalLayoutApi::class)
        LiquidBottomSheet(
            onDismissRequest = { showFilters = false },
            title = "筛选人生领域",
            subtitle = "按领域浏览归档笔记与提炼认知",
            scrollable = true,
            footer = {
                LiquidButton(
                    onClick = {
                        viewModel.setSelectedDomain("All")
                        viewModel.setSelectedCognitiveLevel("All")
                        showFilters = false
                    },
                    height = 42.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("清除筛选", fontSize = 13.5.sp)
                }
                LiquidButton(
                    onClick = {
                        showFilters = false
                        showDomainManager = true
                    },
                    height = 42.dp,
                    tint = AccentColor,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("管理领域", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activeDomains.forEach { domain ->
                    LiquidSelectionChip(
                        label = resolveDomainDisplayName(domain.id, activeDomains),
                        selected = selectedDomain == domain.id,
                        onClick = {
                            viewModel.setSelectedDomain(if (selectedDomain == domain.id) "All" else domain.id)
                        },
                        showCheckWhenSelected = true
                    )
                }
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
        is LibraryDeletionTarget.Document -> sanitizeDocumentTitle(target.value.title, target.value.content)
        is LibraryDeletionTarget.Insight -> target.value.content
    }
    LiquidDialogShell(
        onDismissRequest = onDismiss,
        title = if (isDocument) "彻底删除笔记？" else "彻底删除认知卡片？",
        subtitle = "此操作不可恢复，将同步清理本地关联记录",
        footer = {
            LiquidButton(onClick = onDismiss, height = 38.dp, horizontalPadding = 16.dp) {
                Text("取消", fontSize = 12.5.sp)
            }
            LiquidButton(onClick = onConfirm, height = 38.dp, horizontalPadding = 16.dp, tint = DangerColor) {
                Text("彻底删除", fontSize = 12.5.sp, color = Color.White)
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, maxLines = 3, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, color = FgColor)
            Text(
                if (isDocument) {
                    "将删除这篇笔记的本地 Markdown，并清理由它提取的认知、行动、习惯、关系、对话和今日工作区引用。"
                } else {
                    "将删除这张认知卡片的本地 Markdown，并清理它的关系、今日工作区引用和由它生成的习惯痕迹。"
                },
                color = MutedColor,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
    LiquidBottomSheet(
        onDismissRequest = onDismiss,
        title = "管理人生领域",
        subtitle = "主领域在导图中展开完整内容，删除前需迁移归属",
        scrollable = true,
        footer = {
            LiquidButton(onClick = onDismiss, height = 42.dp, horizontalPadding = 22.dp, tint = AccentColor) {
                Text("完成", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LiquidTextField(
                value = newName,
                onValueChange = { newName = it },
                placeholder = "新增自定义领域名称…",
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            LiquidButton(
                onClick = {
                    onAdd(newName, newName)
                    newName = ""
                },
                height = 42.dp,
                horizontalPadding = 16.dp,
                tint = AccentColor,
                enabled = newName.isNotBlank()
            ) {
                Text("添加", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        LiquidInsetGroupedSection(tintColor = Color(0xCCFFFFFF)) {
            val editableDomains = domains.filter { it.id != "uncategorized" }
            editableDomains.forEachIndexed { index, domain ->
                val displayName = resolveDomainDisplayName(domain.id, domains)
                if (editingId == domain.id) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiquidTextField(
                            value = editingName,
                            onValueChange = { editingName = it },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        LiquidButton(
                            onClick = {
                                onRename(domain.id, editingName, editingName)
                                editingId = null
                            },
                            height = 38.dp,
                            horizontalPadding = 14.dp,
                            tint = AccentColor,
                            enabled = editingName.isNotBlank()
                        ) {
                            Text("保存", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(displayName, Modifier.weight(1f), fontWeight = FontWeight.Medium, color = FgColor, fontSize = 14.5.sp)
                        TextButton(onClick = {
                            editingId = domain.id
                            editingName = displayName
                        }) { Text("修改", color = SignalBlue, fontSize = 13.sp) }
                        TextButton(onClick = { deletingId = domain.id }) { Text("删除", color = DangerColor, fontSize = 13.sp) }
                    }
                }
                if (index < editableDomains.lastIndex) {
                    LiquidGroupedDivider(startIndent = 16.dp)
                }
            }
        }
        deletingId?.let { id ->
            var replacement by remember(id) { mutableStateOf(domains.firstOrNull { it.id != id }?.id.orEmpty()) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(tier = LiquidGlassTier.Card, cornerRadius = 18.dp)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("选择替代领域后迁移所有内容：", color = DangerColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    domains.filter { it.id != id }.forEach { candidate ->
                        LiquidSelectionChip(
                            label = resolveDomainDisplayName(candidate.id, domains),
                            selected = replacement == candidate.id,
                            onClick = { replacement = candidate.id },
                            showCheckWhenSelected = true
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), modifier = Modifier.fillMaxWidth()) {
                    LiquidButton(onClick = { deletingId = null }, height = 38.dp, horizontalPadding = 14.dp) {
                        Text("取消", fontSize = 12.5.sp)
                    }
                    LiquidButton(
                        onClick = {
                            onDelete(id, replacement)
                            deletingId = null
                        },
                        height = 38.dp,
                        horizontalPadding = 14.dp,
                        tint = DangerColor,
                        enabled = replacement.isNotBlank()
                    ) {
                        Text("迁移并删除", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun FocusedCoachScreen(viewModel: LifeOSViewModel) {
    val selectedDoc by viewModel.selectedCoachingDoc.collectAsStateWithLifecycle()
    val history by viewModel.coachingHistory.collectAsStateWithLifecycle()
    val isResponding by viewModel.isCoachingResponding.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingCoachingResponse.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val actedIds by viewModel.actedMessageIds.collectAsStateWithLifecycle()
    var input by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    var lastCoachDoc by remember { mutableStateOf<DocumentEntity?>(null) }
    var coachPushProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(selectedDoc) {
        if (selectedDoc != null) lastCoachDoc = selectedDoc
    }

    LaunchedEffect(history.size, isResponding, streamingReply?.length) {
        val last = history.size - 1 + if (isResponding) 1 else 0
        if (last >= 0) listState.animateScrollToItem(last)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 底层：对话文档选择列表（受推入进度驱动 -18% 视差与暗幕）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (coachPushProgress > 0.001f) {
                        translationX = -0.18f * coachPushProgress * size.width
                    }
                }
        ) {
            WorkspaceLazyColumn {
                item { WorkspaceHeader("带着上下文思考", "对话") }
                item {
                    Text(
                        text = "选择一条笔记作为上下文，回答会结合你的记录、行动与已确认认知。",
                        color = MutedColor,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp
                    )
                }
                if (documents.isEmpty()) {
                    item { QuietEmptyRow("还没有可讨论的内容", "先在今日页记录，或向知识库导入文档。") }
                } else {
                    item {
                        val recentDocs = documents.take(12)
                        LiquidInsetGroupedSection(title = "最近内容") {
                            recentDocs.forEachIndexed { index, doc ->
                                MarkdownRow(doc = doc, onClick = { viewModel.selectCoachingDoc(doc) })
                                if (index < recentDocs.lastIndex) {
                                    LiquidGroupedDivider(startIndent = 64.dp)
                                }
                            }
                        }
                    }
                }
            }
            if (coachPushProgress > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0A1426).copy(alpha = 0.14f * coachPushProgress))
                )
            }
        }

        // 上层：iOS 弹性推入对话页（支持左侧边缘跟手滑返 + 全页真毛玻璃背透 + 上下双悬浮毛玻璃折射）
        LiquidPushContainer(
            visible = selectedDoc != null,
            onDismiss = viewModel::exitCoachingDoc,
            onProgressChange = { coachPushProgress = it }
        ) {
            val doc = selectedDoc ?: lastCoachDoc
            if (doc != null) {
                val bottomDockInset = LocalBottomDockInset.current
                val glassPrefs = LocalGlassPrefs.current

                LiquidSecondaryBackdropSurface(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .padding(bottom = bottomDockInset),
                    overlay = { chatContentBackdrop ->
                        // 上层顶部：贴顶悬浮毛玻璃标题栏（无缝遮蔽滚动上沿，折射下方滚动的消息）
                        LiquidGlassSurface(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                            padding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            tintColor = Color(0xFFF4F8FE).copy(alpha = glassPrefs.secondaryBarSurfaceOpacity()),
                            blurRadius = glassPrefs.secondaryBlurDp().dp,
                            backdrop = chatContentBackdrop
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 720.dp)
                                    .align(Alignment.Center),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CoachHeaderBackButton(onClick = viewModel::exitCoachingDoc)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text("正在基于笔记对话", color = AccentColor, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                    Text(sanitizeDocumentTitle(doc.title, doc.content), maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = FgColor)
                                }
                                PrototypeIconButton(onClick = viewModel::clearCoachingHistory, contentDescription = "重置对话") {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        // 上层底部：悬浮毛玻璃快捷提示与输入栏（折射下方消息）
                        LiquidGlassSurface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                            padding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 12.dp),
                            tintColor = Color(0xFFF4F8FE).copy(alpha = glassPrefs.secondaryBarSurfaceOpacity()),
                            blurRadius = glassPrefs.secondaryBlurDp().dp,
                            backdrop = chatContentBackdrop
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 720.dp)
                                    .align(Alignment.Center)
                                    .navigationBarsPadding(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(horizontal = 2.dp)) {
                                    items(listOf("找出一个盲点", "给出一个反例", "变成10分钟行动")) { prompt ->
                                        PrototypePromptChip(prompt) { viewModel.sendCoachingMessage(prompt) }
                                    }
                                }
                                LiquidGlassSurface(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 26.dp,
                                    padding = PaddingValues(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                                    tintColor = Color.White.copy(alpha = glassPrefs.cardSurfaceAlpha(0.76f)),
                                    blurRadius = glassPrefs.secondaryBlurDp(0.7f).dp,
                                    backdrop = chatContentBackdrop
                                ) {
                                    Row(Modifier.fillMaxWidth().heightIn(min = 42.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        BasicTextField(
                                            value = input,
                                            onValueChange = { input = it },
                                            singleLine = false,
                                            maxLines = 3,
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = FgColor, fontSize = 14.5.sp, lineHeight = 20.sp),
                                            modifier = Modifier.weight(1f).testTag("coach_input"),
                                            decorationBox = { inner ->
                                                Box(contentAlignment = Alignment.CenterStart) {
                                                    if (input.isBlank()) Text("说出问题、判断或正在犹豫的事…", color = MutedColor, fontSize = 14.sp)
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
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                            .align(Alignment.TopCenter),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 86.dp, bottom = 148.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            item(key = "streaming-coach-reply") {
                                val liveText = streamingReply?.let { parseWorkspaceCoachMessage(it).cleanContent }.orEmpty()
                                if (liveText.isNotBlank()) {
                                    CoachMessageBubble(isUser = false, content = liveText)
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = AccentColor)
                                        Spacer(Modifier.width(10.dp))
                                        Text("正在结合你的知识库思考…", color = MutedColor, fontSize = 13.5.sp)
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
fun ReviewWorkspaceScreen(
    viewModel: LifeOSViewModel,
    tasks: List<LearningTaskEntity>,
    onNewAction: () -> Unit = {},
    onNewHabit: () -> Unit = {}
) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val habitCheckIns by viewModel.habitCheckIns.collectAsStateWithLifecycle()
    val todayCheckIn by viewModel.todayCheckIn.collectAsStateWithLifecycle()
    val submitting by viewModel.isCheckInSubmitting.collectAsStateWithLifecycle()
    val dailyItems by viewModel.dailyWorkspaceItems.collectAsStateWithLifecycle()
    val activeDomains by viewModel.activeLifeDomains.collectAsStateWithLifecycle()
    val showToast = LocalLiquidToast.current
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var reflection by rememberSaveable { mutableStateOf("") }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var actionFilter by rememberSaveable { mutableIntStateOf(0) } // 0=全部, 1=待办, 2=已完成, 3=逾期
    var domainEditorTarget by remember { mutableStateOf<DomainEditorTarget?>(null) }
    var longPressTask by remember { mutableStateOf<LearningTaskEntity?>(null) }
    var pendingDeleteTask by remember { mutableStateOf<LearningTaskEntity?>(null) }
    var longPressHabit by remember { mutableStateOf<HabitEntity?>(null) }
    var pendingDeleteHabit by remember { mutableStateOf<HabitEntity?>(null) }
    // iOS 提醒事项级勾选延时态：taskId -> false(打勾+划线停留中) / true(平滑淡出折叠中)
    val completingTasks = remember { mutableStateMapOf<Int, Boolean>() }
    val actionScope = rememberCoroutineScope()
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
                when (mode) {
                    0 -> PrototypeTextButton(text = "+ 新建行动", onClick = onNewAction, accent = true)
                    1 -> PrototypeTextButton(text = "+ 新建习惯", onClick = onNewHabit, accent = true)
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
                            LiquidSelectionChip(
                                label = filters[idx],
                                selected = actionFilter == idx,
                                onClick = { actionFilter = idx }
                            )
                        }
                    }
                }
                if (filteredTasks.isEmpty()) {
                    item { QuietEmptyRow("当前筛选下没有行动", "点击右上角“+ 新建行动”创建可执行的下一步。") }
                } else {
                    item {
                        LiquidInsetGroupedSection {
                            filteredTasks.forEachIndexed { index, task ->
                                key(task.id) {
                                    val todayItem = dailyItems.todayItem("action", task.id)
                                    val completingStage = completingTasks[task.id]
                                    val visuallyCompleted = task.isCompleted || completingStage != null
                                    val shouldCollapseOnComplete = actionFilter != 0
                                    AnimatedVisibility(
                                        visible = !(shouldCollapseOnComplete && completingStage == true),
                                        exit = fadeOut(tween(240)) + shrinkVertically(
                                            animationSpec = spring(dampingRatio = 0.88f, stiffness = 360f)
                                        )
                                    ) {
                                        Column {
                                            ActionRow(
                                                task = task,
                                                visuallyCompleted = visuallyCompleted,
                                                onToggle = {
                                                    if (task.isCompleted) {
                                                        viewModel.toggleTask(task)
                                                        showToast("已恢复为待办")
                                                    } else if (task.id !in completingTasks) {
                                                        completingTasks[task.id] = false
                                                        actionScope.launch {
                                                            var committed = false
                                                            try {
                                                                delay(460)
                                                                if (shouldCollapseOnComplete) {
                                                                    completingTasks[task.id] = true
                                                                    delay(260)
                                                                }
                                                                viewModel.toggleTask(task)
                                                                committed = true
                                                                showToast("已完成行动「${task.title}」")
                                                            } finally {
                                                                if (!committed) {
                                                                    viewModel.toggleTask(task)
                                                                }
                                                                completingTasks.remove(task.id)
                                                            }
                                                        }
                                                    }
                                                },
                                                todayItem = todayItem,
                                                onToggleToday = {
                                                    if (todayItem == null) {
                                                        viewModel.addToToday("action", task.id)
                                                        showToast("已加入今日工作区")
                                                    } else {
                                                        viewModel.removeFromToday("action", task.id)
                                                        showToast("已移出今日工作区")
                                                    }
                                                },
                                                onEditDomains = {
                                                    domainEditorTarget = DomainEditorTarget(
                                                        "ACTION", task.id, task.title, task.primaryDomainId,
                                                        task.secondaryDomainIds.toDomainIdList()
                                                    )
                                                },
                                                onLongClick = { longPressTask = task },
                                                onDelete = { pendingDeleteTask = task }
                                            )
                                            if (index < filteredTasks.lastIndex) {
                                                LiquidGroupedDivider(startIndent = 52.dp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (todayCheckIn == null) {
                    item {
                        LiquidGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { mode = 2 },
                            cornerRadius = 22.dp,
                            padding = PaddingValues(14.dp),
                            tintColor = Color(0x9CFFFFFF)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(AccentSoftColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AccentColor, modifier = Modifier.size(18.dp))
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("今日复盘引导", fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = FgColor)
                                    Text("记录今天真正改变结果的推进与卡点", fontSize = 12.5.sp, color = MutedColor)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CapsuleShape)
                                        .background(AccentSoftColor)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("开始", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = AccentColor)
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                if (habits.isEmpty()) {
                    item { SectionHeading("全部习惯", "${habits.size} 项") }
                    item { QuietEmptyRow("暂无习惯", "点击右上角“+ 新建习惯”添加一个小而稳定的日常行为。") }
                } else {
                    item {
                        LiquidInsetGroupedSection(
                            title = "全部习惯",
                            trailingAction = {
                                Text(
                                    text = "${habits.size} 项",
                                    color = MutedColor,
                                    fontSize = 13.sp
                                )
                            }
                        ) {
                            habits.forEachIndexed { index, habit ->
                                val todayItem = dailyItems.todayItem("habit", habit.id)
                                val isHabitDoneToday = habitCheckIns.any { it.habitId == habit.id && it.date == today }
                                HabitRow(
                                    habit = habit,
                                    checked = isHabitDoneToday,
                                    streakCount = habitCheckIns.count { it.habitId == habit.id },
                                    onToggle = {
                                        viewModel.toggleHabit(habit)
                                        showToast(if (isHabitDoneToday) "已取消今日打卡" else "习惯「${habit.title}」今日打卡 +1")
                                    },
                                    onEditDomains = {
                                        domainEditorTarget = DomainEditorTarget(
                                            "HABIT", habit.id, habit.title, habit.primaryDomainId,
                                            habit.secondaryDomainIds.toDomainIdList()
                                        )
                                    },
                                    todayItem = todayItem,
                                    onToggleToday = {
                                        if (todayItem == null) {
                                            viewModel.addToToday("habit", habit.id)
                                            showToast("已加入今日工作区")
                                        } else {
                                            viewModel.removeFromToday("habit", habit.id)
                                            showToast("已移出今日工作区")
                                        }
                                    },
                                    onLongClick = { longPressHabit = habit },
                                    onDelete = { pendingDeleteHabit = habit }
                                )
                                if (index < habits.lastIndex) {
                                    LiquidGroupedDivider(startIndent = 52.dp)
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                item { SectionHeading("每日反思") }
                item {
                    if (todayCheckIn == null) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("今天哪个行动真正改变了结果？哪个困难值得系统记住？", color = Fg2Color, fontSize = 14.sp, lineHeight = 20.sp)
                            LiquidTextField(
                                value = reflection,
                                onValueChange = { reflection = it },
                                placeholder = "写事实、感受和执行难点，不必先整理…",
                                singleLine = false,
                                minLines = 4,
                                maxLines = 8,
                                inputTestTag = "reflection_input",
                                modifier = Modifier.fillMaxWidth()
                            )
                            PrototypeTextButton(
                                text = if (submitting) "正在保存…" else "保存回顾并获取反馈",
                                onClick = { viewModel.submitDailyCheckIn(reflection) },
                                accent = true,
                                enabled = reflection.isNotBlank() && !submitting,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        LiquidInsetGroupedSection(tintColor = Color(0xC6FFFFFF)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("我的记录", color = AccentColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    todayCheckIn?.reflectionText.orEmpty(),
                                    color = Fg2Color,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp
                                )
                            }
                            LiquidGroupedDivider(startIndent = 16.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("AI 教练反馈", color = SignalBlue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                MarkdownText(
                                    markdown = todayCheckIn?.coachFeedback.orEmpty(),
                                    textColor = Fg2Color,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    longPressTask?.let { task ->
        val inToday = dailyItems.todayItem("action", task.id) != null
        val domainName = resolveDomainDisplayName(
            task.primaryDomainId.ifBlank { task.domains.substringBefore(',') },
            activeDomains
        )
        LiquidBottomSheet(
            onDismissRequest = { longPressTask = null },
            title = task.title,
            subtitle = "$domainName · ${if (task.isCompleted) "已完成" else "待推进"} · ${task.estimatedMinutes} 分钟"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidButton(
                    onClick = {
                        if (inToday) {
                            viewModel.removeFromToday("action", task.id)
                            showToast("已移出今日工作区")
                        } else {
                            viewModel.addToToday("action", task.id)
                            showToast("已加入今日工作区")
                        }
                        longPressTask = null
                    },
                    height = 44.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (inToday) "移出今日工作区" else "加入今日工作区", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                LiquidButton(
                    onClick = {
                        longPressTask = null
                        domainEditorTarget = DomainEditorTarget(
                            "ACTION", task.id, task.title, task.primaryDomainId,
                            task.secondaryDomainIds.toDomainIdList()
                        )
                    },
                    height = 44.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("编辑所属领域", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                LiquidButton(
                    onClick = {
                        viewModel.toggleTask(task)
                        showToast(if (task.isCompleted) "已恢复为待办" else "已完成行动「${task.title}」")
                        longPressTask = null
                    },
                    height = 44.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (task.isCompleted) "恢复为待办" else "标记为已完成", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                LiquidButton(
                    onClick = {
                        longPressTask = null
                        pendingDeleteTask = task
                    },
                    height = 44.dp,
                    tint = DangerColor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("彻底删除行动", fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    longPressHabit?.let { habit ->
        val inToday = dailyItems.todayItem("habit", habit.id) != null
        val isHabitDoneToday = habitCheckIns.any { it.habitId == habit.id && it.date == today }
        val domainName = resolveDomainDisplayName(
            habit.primaryDomainId.ifBlank { habit.domains.substringBefore(',') },
            activeDomains
        )
        LiquidBottomSheet(
            onDismissRequest = { longPressHabit = null },
            title = habit.title,
            subtitle = "$domainName · ${if (habit.frequency == "daily") "每天" else habit.frequency}"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidButton(
                    onClick = {
                        if (inToday) {
                            viewModel.removeFromToday("habit", habit.id)
                            showToast("已移出今日工作区")
                        } else {
                            viewModel.addToToday("habit", habit.id)
                            showToast("已加入今日工作区")
                        }
                        longPressHabit = null
                    },
                    height = 44.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (inToday) "移出今日工作区" else "加入今日工作区", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                LiquidButton(
                    onClick = {
                        longPressHabit = null
                        domainEditorTarget = DomainEditorTarget(
                            "HABIT", habit.id, habit.title, habit.primaryDomainId,
                            habit.secondaryDomainIds.toDomainIdList()
                        )
                    },
                    height = 44.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("编辑所属领域", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                LiquidButton(
                    onClick = {
                        viewModel.toggleHabit(habit)
                        showToast(if (isHabitDoneToday) "已取消今日打卡" else "习惯「${habit.title}」今日打卡 +1")
                        longPressHabit = null
                    },
                    height = 44.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isHabitDoneToday) "取消今日打卡" else "完成今日打卡", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                LiquidButton(
                    onClick = {
                        longPressHabit = null
                        pendingDeleteHabit = habit
                    },
                    height = 44.dp,
                    tint = DangerColor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("彻底删除习惯", fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    pendingDeleteTask?.let { task ->
        LiquidDialogShell(
            onDismissRequest = { pendingDeleteTask = null },
            title = "删除行动？",
            subtitle = "此操作不可恢复",
            footer = {
                LiquidButton(
                    onClick = { pendingDeleteTask = null },
                    height = 40.dp,
                    horizontalPadding = 16.dp
                ) {
                    Text("取消", fontSize = 13.sp)
                }
                LiquidButton(
                    onClick = {
                        viewModel.deleteTask(task)
                        pendingDeleteTask = null
                        showToast("已删除行动「${task.title}」")
                    },
                    height = 40.dp,
                    horizontalPadding = 18.dp,
                    tint = DangerColor
                ) {
                    Text("彻底删除", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        ) {
            Text(
                text = "将永久删除行动「${task.title}」，并同步移出今日工作区与本地知识库关联。",
                color = MutedColor,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }

    pendingDeleteHabit?.let { habit ->
        LiquidDialogShell(
            onDismissRequest = { pendingDeleteHabit = null },
            title = "删除习惯？",
            subtitle = "此操作不可恢复",
            footer = {
                LiquidButton(
                    onClick = { pendingDeleteHabit = null },
                    height = 40.dp,
                    horizontalPadding = 16.dp
                ) {
                    Text("取消", fontSize = 13.sp)
                }
                LiquidButton(
                    onClick = {
                        viewModel.deleteHabit(habit)
                        pendingDeleteHabit = null
                        showToast("已删除习惯「${habit.title}」")
                    },
                    height = 40.dp,
                    horizontalPadding = 18.dp,
                    tint = DangerColor
                ) {
                    Text("彻底删除", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        ) {
            Text(
                text = "将永久删除习惯「${habit.title}」及其历史打卡记录，并同步移出今日工作区。",
                color = MutedColor,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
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
private fun PrototypeIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    tint: Color = Fg2Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    LiquidIconOrb(
        onClick = onClick,
        contentDescription = contentDescription,
        size = 38.dp,
        iconTint = tint,
        modifier = modifier
    ) {
        content()
    }
}

@Composable
private fun CoachHeaderBackButton(onClick: () -> Unit) {
    LiquidIconOrb(
        onClick = onClick,
        contentDescription = "退出当前对话",
        size = 40.dp,
        iconTint = Fg2Color
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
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
    LiquidButton(
        onClick = onClick,
        enabled = enabled,
        height = 36.dp,
        horizontalPadding = 16.dp,
        tint = if (enabled) AccentColor else Color.Unspecified,
        modifier = Modifier.semantics { this.contentDescription = contentDescription }
    ) {
        Icon(
            Icons.AutoMirrored.Filled.Send,
            contentDescription = null,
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
    LiquidCheckBox(
        checked = checked,
        onCheckedChange = onClick,
        contentDescription = contentDescription,
        modifier = modifier
    )
}

@Composable
private fun PrototypeTextButton(
    text: String,
    onClick: () -> Unit,
    accent: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    LiquidButton(
        onClick = onClick,
        backdrop = LocalAmbientBackdrop.current,
        modifier = modifier,
        height = 36.dp,
        horizontalPadding = 14.dp,
        tint = if (accent) AccentColor else Color.Unspecified,
        enabled = enabled
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun PrototypePromptChip(text: String, onClick: () -> Unit) {
    LiquidSelectionChip(
        label = text,
        selected = false,
        onClick = onClick
    )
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
            transparentCanvasBackground = false,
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
    val statusHeadline = when {
        totalCount == 0 -> "开启今日最重要的一步"
        doneCount >= totalCount -> "今日核心推进已全部达成"
        else -> "今日推进稳步进行中"
    }
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        padding = PaddingValues(14.dp),
        tintColor = Color(0xA8FFFFFF),
        enableLiveRefraction = true
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 4.5.dp.toPx()
                        drawArc(
                            color = Color(0x2864748B),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        if (ratio > 0f) {
                            drawArc(
                                color = AccentColor,
                                startAngle = -90f,
                                sweepAngle = 360f * ratio,
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Text(
                        text = "$doneCount/$totalCount",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = FgColor
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(statusHeadline, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = FgColor)
                    Text(
                        when {
                            totalCount == 0 && insightCount == 0 -> "待加入今日行动或微习惯"
                            totalCount == 0 -> "待加入行动或微习惯 · $insightCount 条认知"
                            insightCount == 0 -> "已完成 $doneCount / $totalCount 项 · 保持专注推进"
                            else -> "已完成 $doneCount / $totalCount 项 · $insightCount 条认知"
                        },
                        fontSize = 12.sp,
                        color = MutedColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 38.dp)
                        .clip(CapsuleShape)
                        .background(Color(0x9AEFF4FC))
                        .clickable(enabled = !isGenerating, onClick = {
                            onGenerateAdvice()
                            expandedAdvice = true
                        })
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SignalBlue, modifier = Modifier.size(14.dp))
                    Text(
                        when {
                            isGenerating -> "梳理中…"
                            dailyAdvice == null -> "AI 简评"
                            else -> "刷新"
                        },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SignalBlue
                    )
                }
            }
            if (!dailyAdvice.isNullOrBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x88F4F8FE))
                        .clickable { expandedAdvice = !expandedAdvice }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (expandedAdvice) {
                        MarkdownText(
                            markdown = dailyAdvice,
                            textColor = Fg2Color,
                            fontSize = 13.5.sp
                        )
                    } else {
                        Text(
                            dailyAdvice.replace(Regex("[#*_`>]"), "").trim(),
                            color = Fg2Color,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        if (expandedAdvice) "收起简评" else "展开导师简评",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SignalBlue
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
        tintColor = Color(0xA4FFFFFF),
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
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
                }
                Text(
                    "$count",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = tint
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = FgColor)
                Text(subtitle, fontSize = 12.sp, color = MutedColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun WorkspaceLazyColumn(
    modifier: Modifier = Modifier,
    includeBottomDockInset: Boolean = true,
    topPadding: Dp = 12.dp,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    val bottomDockInset = if (includeBottomDockInset) LocalBottomDockInset.current else 0.dp
    BoxWithConstraints(modifier.fillMaxSize().background(Color.Transparent)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = if (maxWidth >= 600.dp) 24.dp else 16.dp,
                end = if (maxWidth >= 600.dp) 24.dp else 16.dp,
                top = topPadding,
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
        Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                eyebrow,
                color = MutedColor,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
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
        modifier = Modifier.fillMaxWidth().heightIn(min = 38.dp).padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = FgColor,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        )
        if (action != null) {
            Text(
                text = action,
                color = if (onAction == null) MutedColor else AccentColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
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
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
        cornerRadius = 20.dp,
        padding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        tintColor = Color(0x9CFFFFFF)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(if (isExternal) Icons.Default.FolderOpen else Icons.Default.Lock, contentDescription = null, tint = SignalBlue)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (isExternal) "外部知识库" else "应用私有存储",
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    if (isExternal) "$location · 新文件会出现在系统最近文件" else "新文件仅安全存储在应用私有目录",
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
                Text(if (isExternal) "改为私有" else "连接外部", fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun TodayHabitCard(
    habit: HabitEntity,
    checked: Boolean,
    streakCount: Int,
    onToggle: () -> Unit,
    onRemove: () -> Unit,
    onEditDomains: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val domainLabel = resolveDomainDisplayName(
        habit.primaryDomainId.ifBlank { habit.domains.substringBefore(',') },
        LocalActiveDomains.current
    )
    LiquidGlassSurface(
        modifier = modifier.clickable(onClick = onToggle),
        cornerRadius = 22.dp,
        padding = PaddingValues(14.dp),
        tintColor = if (checked) Color(0xBCE9FBF3) else Color(0xA4FFFFFF),
        enableLiveRefraction = true
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PrototypeCheckButton(
                    checked = checked,
                    onClick = onToggle,
                    contentDescription = if (checked) "取消今日习惯" else "完成今日习惯",
                    modifier = Modifier.testTag("habit_check_${habit.id}")
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(CapsuleShape)
                            .background(if (checked) AccentSoftColor else Color(0x88E5EDF8))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (streakCount > 0) "连续 ${streakCount} 天" else "每天",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (checked) AccentColor else Fg2Color
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                Icons.Default.MoreHoriz,
                                contentDescription = "习惯操作",
                                tint = MutedColor,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.background(Color(0xF8F7FAFF))
                        ) {
                            DropdownMenuItem(
                                text = { Text("编辑所属领域", color = FgColor, fontSize = 13.5.sp) },
                                onClick = {
                                    menuExpanded = false
                                    onEditDomains()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("移出今日工作区", color = DangerColor, fontSize = 13.5.sp) },
                                onClick = {
                                    menuExpanded = false
                                    onRemove()
                                }
                            )
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = habit.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = if (checked) MutedColor else FgColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (checked) "今日已打卡 · $domainLabel" else domainLabel,
                    fontSize = 12.sp,
                    color = if (checked) AccentColor else MutedColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HabitRow(
    habit: HabitEntity,
    checked: Boolean,
    streakCount: Int = 0,
    onToggle: () -> Unit,
    onRemove: (() -> Unit)? = null,
    onEditDomains: (() -> Unit)? = null,
    todayItem: DailyWorkspaceItemEntity? = null,
    onToggleToday: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val domainLabel = resolveDomainDisplayName(
        habit.primaryDomainId.ifBlank { habit.domains.substringBefore(',') },
        LocalActiveDomains.current
    )
    val freqLabel = if (habit.frequency == "daily") "每天" else habit.frequency
    val metaLine = buildString {
        append(domainLabel)
        append(" · ")
        append(freqLabel)
        if (streakCount > 0) append(" · 已打卡 $streakCount 次")
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onToggle,
                onLongClick = if (onLongClick != null) {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                } else null
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PrototypeCheckButton(
            checked = checked,
            onClick = onToggle,
            contentDescription = if (checked) "取消今日习惯" else "完成今日习惯",
            modifier = Modifier.testTag("habit_check_${habit.id}")
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            AnimatedStrikethroughText(
                text = habit.title,
                struck = checked,
                color = FgColor,
                struckColor = MutedColor,
                fontSize = 15.5.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2
            )
            if (habit.description.isNotBlank()) {
                Text(
                    habit.description,
                    color = Fg2Color,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = metaLine,
                color = MutedColor,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (onToggleToday != null) {
            Spacer(Modifier.width(6.dp))
            TodayMembershipButton(todayItem = todayItem, onClick = onToggleToday)
        }
        if (onEditDomains != null || onRemove != null || onDelete != null) {
            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "习惯操作", tint = MutedColor, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Color(0xF8F7FAFF))
                ) {
                    if (onEditDomains != null) {
                        DropdownMenuItem(
                            text = { Text("编辑领域", color = FgColor, fontSize = 13.5.sp) },
                            onClick = {
                                menuExpanded = false
                                onEditDomains()
                            }
                        )
                    }
                    if (onRemove != null) {
                        DropdownMenuItem(
                            text = { Text("移出工作区", color = DangerColor, fontSize = 13.5.sp) },
                            onClick = {
                                menuExpanded = false
                                onRemove()
                            }
                        )
                    }
                    if (onDelete != null) {
                        DropdownMenuItem(
                            text = { Text("删除习惯", color = DangerColor, fontSize = 13.5.sp) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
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
    var menuExpanded by remember { mutableStateOf(false) }
    val domainName = resolveDomainDisplayName(
        insight.primaryDomainId.ifBlank { insight.domains.substringBefore(',') },
        LocalActiveDomains.current
    )
    val levelName = displayCognitiveLevel(insight.cognitiveLevel)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                insight.content,
                color = FgColor,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$levelName · $domainName",
                color = if (insight.isConfirmed) SignalBlue else MutedColor,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (source != null) {
                Text(
                    text = "来源 · ${sanitizeDocumentTitle(source.title, source.content)}",
                    color = AccentColor,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(onClick = onSource)
                )
            }
        }
        if (onToggleToday != null) {
            Spacer(Modifier.width(6.dp))
            TodayMembershipButton(todayItem = todayItem, onClick = onToggleToday)
        }
        if (onEditDomains != null || onRemove != null || onLongClick != null) {
            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "认知操作", tint = MutedColor, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Color(0xF8F7FAFF))
                ) {
                    if (onEditDomains != null) {
                        DropdownMenuItem(
                            text = { Text("编辑领域", color = FgColor, fontSize = 13.5.sp) },
                            onClick = {
                                menuExpanded = false
                                onEditDomains()
                            }
                        )
                    }
                    if (onRemove != null) {
                        DropdownMenuItem(
                            text = { Text("移出今日", color = DangerColor, fontSize = 13.5.sp) },
                            onClick = {
                                menuExpanded = false
                                onRemove()
                            }
                        )
                    }
                    if (onLongClick != null) {
                        DropdownMenuItem(
                            text = { Text("删除认知", color = DangerColor, fontSize = 13.5.sp) },
                            onClick = {
                                menuExpanded = false
                                onLongClick()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkspaceEmptyAction(title: String, body: String, onClick: () -> Unit) {
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        padding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        tintColor = Color(0x9CFFFFFF)
    ) {
        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, color = FgColor, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(body, color = MutedColor, fontSize = 13.sp, lineHeight = 19.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                PrototypeTextButton("挑选候选加入", onClick = onClick, accent = true)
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
    val domainName = resolveDomainDisplayName(
        task.primaryDomainId.ifBlank { task.domains.substringBefore(',') },
        LocalActiveDomains.current
    )
    var menuExpanded by remember { mutableStateOf(false) }

    val rowAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.62f else 1f,
        animationSpec = tween(220),
        label = "action-workspace-alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PrototypeCheckButton(
            checked = task.isCompleted,
            onClick = onComplete,
            contentDescription = if (task.isCompleted) "恢复行动" else "完成行动"
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            AnimatedStrikethroughText(
                text = task.title,
                struck = task.isCompleted,
                color = FgColor,
                struckColor = MutedColor,
                fontSize = 15.5.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2
            )
            Text(
                text = buildString {
                    append(domainName)
                    append(" · ")
                    append("${task.estimatedMinutes} 分钟")
                    if (isOverdue) append(" · 已逾期")
                },
                color = if (isOverdue) DangerColor else MutedColor,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (source != null) {
                Text(
                    text = "来源 · ${sanitizeDocumentTitle(source.title, source.content)}",
                    color = SignalBlue,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { onSource(source) }
                )
            }
        }
        Spacer(Modifier.width(4.dp))
        Box {
            IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.MoreHoriz, contentDescription = "行动操作", tint = MutedColor, modifier = Modifier.size(18.dp))
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier.background(Color(0xF8F7FAFF))
            ) {
                DropdownMenuItem(
                    text = { Text("查看详情", color = FgColor, fontSize = 13.5.sp) },
                    onClick = {
                        menuExpanded = false
                        onOpen()
                    }
                )
                DropdownMenuItem(
                    text = { Text("编辑领域", color = FgColor, fontSize = 13.5.sp) },
                    onClick = {
                        menuExpanded = false
                        onEditDomains()
                    }
                )
                DropdownMenuItem(
                    text = { Text("移出今日", color = DangerColor, fontSize = 13.5.sp) },
                    onClick = {
                        menuExpanded = false
                        onRemove()
                    }
                )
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
    val primaryName = resolveDomainDisplayName(selection.primaryId, available)
    val secondaryNames = selection.secondaryIds.map { resolveDomainDisplayName(it, available) }

    var editTitle by rememberSaveable(task.title) { mutableStateOf(task.title) }
    var editDescription by rememberSaveable(task.description) { mutableStateOf(task.description) }
    var editDueDate by rememberSaveable(task.dueDate) { mutableStateOf(task.dueDate) }
    var editMinutes by rememberSaveable(task.estimatedMinutes.toString()) { mutableStateOf(task.estimatedMinutes.toString()) }
    var isEditing by rememberSaveable { mutableStateOf(false) }

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    val isOverdue = !task.isCompleted && task.dueDate.isNotBlank() && task.dueDate < todayStr

    @OptIn(ExperimentalLayoutApi::class)
    LiquidBottomSheet(
        onDismissRequest = onDismiss,
        title = "行动详情",
        subtitle = when {
            task.isCompleted -> "状态 · 已完成"
            isOverdue -> "状态 · 已逾期 · ${task.dueDate}"
            else -> "状态 · 进行中"
        },
        scrollable = true,
        footer = if (isEditing) {
            {
                LiquidButton(
                    onClick = { isEditing = false },
                    height = 42.dp,
                    modifier = Modifier.weight(1f)
                ) { Text("取消编辑", fontSize = 13.sp) }
                LiquidButton(
                    onClick = {
                        val mins = editMinutes.toIntOrNull() ?: task.estimatedMinutes
                        onSaveDetails(editTitle, editDescription, editDueDate, mins)
                        isEditing = false
                    },
                    height = 42.dp,
                    tint = AccentColor,
                    modifier = Modifier.weight(1f)
                ) { Text("保存修改", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            }
        } else {
            {
                LiquidButton(
                    onClick = onRemove,
                    height = 42.dp,
                    tint = DangerColor,
                    modifier = Modifier.weight(0.9f)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("移出今日", fontSize = 13.sp)
                }
                LiquidButton(
                    onClick = onComplete,
                    height = 42.dp,
                    tint = if (task.isCompleted) Color.Unspecified else AccentColor,
                    modifier = Modifier.weight(1.1f)
                ) {
                    Icon(
                        if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(if (task.isCompleted) "恢复待办" else "标记完成", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) {
        if (isEditing) {
            LiquidTextField(
                value = editTitle,
                onValueChange = { editTitle = it },
                label = "行动标题",
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            LiquidTextField(
                value = editDescription,
                onValueChange = { editDescription = it },
                label = "完成标准",
                placeholder = "填写清晰的完成标准…",
                singleLine = false,
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                LiquidTextField(
                    value = editDueDate,
                    onValueChange = { editDueDate = it },
                    label = "截止日期",
                    placeholder = "YYYY-MM-DD",
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                LiquidTextField(
                    value = editMinutes,
                    onValueChange = { editMinutes = it.filter { c -> c.isDigit() } },
                    label = "时长(分钟)",
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Text(task.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = FgColor)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(tier = LiquidGlassTier.Inset, cornerRadius = 16.dp)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("完成标准", color = MutedColor, style = MaterialTheme.typography.labelMedium)
                Text(
                    task.description.ifBlank { "未设置完成标准" },
                    color = Fg2Color,
                    style = MaterialTheme.typography.bodyMedium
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
                Text("人生领域", color = MutedColor, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetadataLabel("主要 · $primaryName", AccentColor)
                    secondaryNames.forEach { secName ->
                        MetadataLabel(secName, SignalBlue)
                    }
                }
            }

            if (source != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(tier = LiquidGlassTier.Inset, cornerRadius = 14.dp)
                        .clickable { onSource(source) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Link, contentDescription = null, tint = SignalBlue)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("来源笔记", color = MutedColor, style = MaterialTheme.typography.labelSmall)
                        Text(sanitizeDocumentTitle(source.title, source.content), color = SignalBlue, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SignalBlue)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidButton(
                    onClick = onEditDomains,
                    height = 40.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("编辑领域", fontSize = 12.5.sp)
                }
                LiquidButton(
                    onClick = { isEditing = true },
                    height = 40.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("详情/时间", fontSize = 12.5.sp)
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
            .liquidGlass(tier = LiquidGlassTier.Inset, cornerRadius = 14.dp)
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
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (candidates.isEmpty()) onOpenPicker() else expanded = !expanded
                },
            cornerRadius = 20.dp,
            padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            tintColor = Color(0x9CFFFFFF)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (candidates.isEmpty()) MutedColor else SignalBlue)
                )
                Text(
                    text = if (candidates.isEmpty()) "今日候选队列（暂无待推入）" else "今日候选队列（${candidates.size} 项待推入）",
                    color = FgColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "挑选",
                    color = AccentColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable(onClick = onOpenPicker)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
                if (candidates.isNotEmpty()) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "收起候选" else "展开候选",
                        tint = MutedColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        AnimatedVisibility(visible = expanded && candidates.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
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
                    LiquidGlassSurface(
                        modifier = Modifier.width(204.dp),
                        cornerRadius = 20.dp,
                        padding = PaddingValues(13.dp),
                        tintColor = Color(0xA6FFFFFF)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetadataLabel(kind, AccentColor)
                            Text(
                                title,
                                color = FgColor,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.heightIn(min = 42.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                PrototypeTextButton("加入工作区", onClick = { onAddToWorkspace(item) }, accent = true, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onRemove(item) }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "移出今日", tint = MutedColor, modifier = Modifier.size(18.dp))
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
    LiquidBottomSheet(
        onDismissRequest = onDismiss,
        title = "选择加入今天",
        subtitle = "勾选待加入今日专注工作区的行动、习惯或认知",
        footer = {
            LiquidButton(onClick = onDismiss, height = 42.dp, horizontalPadding = 18.dp) {
                Text("取消", fontSize = 13.5.sp)
            }
            LiquidButton(
                onClick = {
                    val existing = currentItems.map { it.itemType to it.itemId }.toSet()
                    allItems.forEach { item ->
                        when {
                            item in selected && item !in existing -> onAdd(item.first, item.second)
                            item !in selected && item in existing -> onRemove(item.first, item.second)
                        }
                    }
                    onDismiss()
                },
                height = 42.dp,
                horizontalPadding = 20.dp,
                tint = AccentColor
            ) {
                Text("保存", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    ) {
        LazyColumn(
            modifier = Modifier.heightIn(max = 440.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(allItems, key = { "${it.first}-${it.second}" }) { item ->
                val title = when (item.first) {
                    "action" -> tasks.firstOrNull { it.id == item.second }?.title
                    "habit" -> habits.firstOrNull { it.id == item.second }?.title
                    else -> insights.firstOrNull { it.id == item.second }?.content
                }.orEmpty()
                val typeLabel = when (item.first) {
                    "action" -> "行动"
                    "habit" -> "习惯"
                    else -> "认知"
                }
                val isChecked = item in selected
                val toggleItem = {
                    selected = selected.toMutableSet().apply {
                        if (!add(item)) remove(item)
                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .liquidGlass(tier = LiquidGlassTier.Card, cornerRadius = 16.dp)
                        .clickable { toggleItem() }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidCheckBox(
                        checked = isChecked,
                        onCheckedChange = toggleItem,
                        contentDescription = title
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(typeLabel, color = AccentColor, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                        Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis, color = FgColor, fontSize = 13.5.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickCaptureBar(value: String, onValueChange: (String) -> Unit, onSave: () -> Unit, onImport: () -> Unit) {
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        padding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        tintColor = Color(0xB8FFFFFF)
    ) {
        Row(Modifier.fillMaxWidth().heightIn(min = 36.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = onImport, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.Add, contentDescription = "导入附件", tint = MutedColor, modifier = Modifier.size(18.dp))
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = FgColor, fontSize = 14.sp),
                modifier = Modifier.weight(1f).testTag("quick_capture"),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isBlank()) Text("快速记录…", color = MutedColor, fontSize = 14.sp)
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
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        padding = PaddingValues(horizontal = 15.dp, vertical = 14.dp),
        tintColor = Color(0xA4FFFFFF)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
            Box(
                Modifier.padding(top = 6.dp).size(8.dp).background(color, CircleShape)
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (action != null && onAction != null) {
                        Text(
                            text = action,
                            color = AccentColor,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            modifier = Modifier.clickable(onClick = onAction).padding(start = 8.dp, top = 3.dp, bottom = 3.dp)
                        )
                    }
                }
                if (markdownBody) {
                    MarkdownText(
                        markdown = body,
                        textColor = Fg2Color,
                        fontSize = 14.sp
                    )
                } else {
                    Text(
                        body,
                        color = Fg2Color,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        maxLines = if (expanded || !expandable) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (expandable && body.length > 120) {
                    Text(
                        text = if (expanded) "收起" else "展开",
                        color = AccentColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        modifier = Modifier.clickable { expanded = !expanded }.padding(top = 2.dp, bottom = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuietEmptyRow(title: String, body: String) {
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        padding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        tintColor = Color(0x98FFFFFF)
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, color = FgColor, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, textAlign = TextAlign.Center)
            Text(body, color = MutedColor, fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun PrototypeFolderIcon(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AccentSoftColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = AccentColor, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun FolderRow(title: String, count: Int, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        cornerRadius = 22.dp,
        padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        tintColor = Color(0xA4FFFFFF)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PrototypeFolderIcon(icon)
            Spacer(Modifier.width(12.dp))
            Text(title, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
            if (count > 0) Text(count.toString(), fontFamily = FontFamily.Monospace, color = MutedColor, fontSize = 12.5.sp)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedColor, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun MarkdownRow(doc: DocumentEntity, onClick: () -> Unit, onLongClick: (() -> Unit)? = null) {
    var menuExpanded by remember { mutableStateOf(false) }
    val domainName = resolveDomainDisplayName(
        doc.primaryDomainId.ifBlank { doc.domains.substringBefore(',') },
        LocalActiveDomains.current
    )
    val baseMeta = formatDocumentSubtitle(doc.mdPath, doc.createdAt, doc.isFlashNote)
        .replace(" · 本地知识库", "")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PrototypeFolderIcon(if (doc.isFlashNote) Icons.Default.Description else Icons.Default.Book)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                sanitizeDocumentTitle(doc.title, doc.content),
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.5.sp,
                color = FgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$domainName · $baseMeta",
                color = MutedColor,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (onLongClick != null) {
            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "更多操作", tint = MutedColor, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Color(0xF8F7FAFF))
                ) {
                    DropdownMenuItem(
                        text = { Text("查看详情", color = FgColor, fontSize = 13.5.sp) },
                        onClick = {
                            menuExpanded = false
                            onClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("删除笔记", color = DangerColor, fontSize = 13.5.sp) },
                        onClick = {
                            menuExpanded = false
                            onLongClick()
                        }
                    )
                }
            }
        } else {
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedColor, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun WorkspaceModeSwitcher(labels: List<String>, icons: List<androidx.compose.ui.graphics.vector.ImageVector>, selected: Int, onSelect: (Int) -> Unit) {
    LiquidSegmentedControl(
        labels = labels,
        selectedIndex = selected,
        onSelected = onSelect,
        icons = icons
    )
}

@Composable
private fun CoachMessageBubble(isUser: Boolean, content: String) {
    val glassPrefs = LocalGlassPrefs.current
    val shape = if (isUser) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 6.dp, bottomStart = 20.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp)
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(if (isUser) 0.84f else 0.92f),
            shape = shape,
            padding = PaddingValues(horizontal = 15.dp, vertical = 12.dp),
            tintColor = if (isUser) {
                Color(0xFFDFF2FE).copy(alpha = glassPrefs.cardSurfaceAlpha(0.76f))
            } else {
                Color.White.copy(alpha = glassPrefs.cardSurfaceAlpha(0.72f))
            },
            blurRadius = glassPrefs.secondaryBlurDp(0.70f).dp
        ) {
            if (isUser) Text(content, color = FgColor, fontSize = 14.5.sp, lineHeight = 21.sp)
            else MarkdownText(content, textColor = FgColor, fontSize = 14.5.sp)
        }
    }
}

@Composable
private fun SuggestionPreview(parsed: ParsedCoachingMessage, onAccept: () -> Unit, onIgnore: () -> Unit) {
    val glassPrefs = LocalGlassPrefs.current
    val totalCount = parsed.cards.size + parsed.tasks.size
    var expanded by remember { mutableStateOf(false) }
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(0.92f),
        cornerRadius = 22.dp,
        padding = PaddingValues(14.dp),
        tintColor = Color.White.copy(alpha = glassPrefs.cardSurfaceAlpha(0.80f)),
        blurRadius = glassPrefs.secondaryBlurDp(0.70f).dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("导师提炼 · $totalCount 项", color = FgColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            parsed.cards.forEach { card ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x9AEFF4FC))
                        .clickable { expanded = !expanded }
                        .padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "认知 · ${displayCognitiveLevel(card.cognitiveLevel)}",
                            color = SignalBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (card.content.length > 56) {
                            Text(
                                if (expanded) "收起" else "展开全文",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = SignalBlue
                            )
                        }
                    }
                    Text(
                        card.content,
                        color = FgColor,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        maxLines = if (expanded) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            parsed.tasks.forEach { task ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x9AE9F9F2))
                        .padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("建议行动", color = AccentColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        task.title,
                        color = FgColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (task.description.isNotBlank()) {
                        Text(
                            task.description,
                            color = Fg2Color,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidButton(
                    onClick = onAccept,
                    height = 42.dp,
                    tint = AccentColor,
                    modifier = Modifier.weight(1.3f)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("一键采纳到系统", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                LiquidButton(
                    onClick = onIgnore,
                    height = 42.dp,
                    modifier = Modifier.weight(0.7f)
                ) {
                    Text("暂不采纳", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun ReviewSummary(completed: Int, habits: Int, pending: Int) {
    LiquidGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        padding = PaddingValues(vertical = 14.dp, horizontal = 8.dp),
        tintColor = Color(0xA8FFFFFF),
        enableLiveRefraction = true
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryMetric(completed.toString(), "已完成", AccentColor)
            Box(Modifier.width(1.dp).height(34.dp).background(BorderRule))
            SummaryMetric(habits.toString(), "今日打卡", SignalBlue)
            Box(Modifier.width(1.dp).height(34.dp).background(BorderRule))
            SummaryMetric(pending.toString(), "待推进", FgColor)
        }
    }
}

@Composable
private fun RowScope.SummaryMetric(value: String, label: String, valueColor: Color = AccentColor) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, fontFamily = FontFamily.Monospace, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = valueColor)
        Text(label, color = MutedColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun ActionRow(
    task: LearningTaskEntity,
    onToggle: () -> Unit,
    visuallyCompleted: Boolean = task.isCompleted,
    todayItem: DailyWorkspaceItemEntity? = null,
    onToggleToday: (() -> Unit)? = null,
    onEditDomains: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    val isOverdue = !visuallyCompleted && task.dueDate.isNotBlank() && task.dueDate < todayStr
    val domainName = resolveDomainDisplayName(
        task.primaryDomainId.ifBlank { task.domains.substringBefore(',') },
        LocalActiveDomains.current
    )
    var menuExpanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val rowAlpha by animateFloatAsState(
        targetValue = if (visuallyCompleted) 0.62f else 1f,
        animationSpec = tween(220),
        label = "action-row-alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .combinedClickable(
                onClick = onToggle,
                onLongClick = if (onLongClick != null) {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                } else null
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PrototypeCheckButton(
            checked = visuallyCompleted,
            onClick = onToggle,
            contentDescription = if (visuallyCompleted) "恢复行动" else "完成行动"
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AnimatedStrikethroughText(
                text = task.title,
                struck = visuallyCompleted,
                color = FgColor,
                struckColor = MutedColor,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = domainName,
                    color = Fg2Color,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false
                )
                if (isOverdue) {
                    Text(
                        text = "逾期",
                        color = DangerColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                if (task.dueDate.isNotBlank()) {
                    Text(
                        task.dueDate,
                        color = if (isOverdue) DangerColor else MutedColor,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(
                    "${task.estimatedMinutes} 分钟",
                    color = MutedColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        if (onToggleToday != null) {
            Spacer(Modifier.width(6.dp))
            TodayMembershipButton(todayItem = todayItem, onClick = onToggleToday)
        }
        if (onEditDomains != null || onDelete != null) {
            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "行动操作", tint = MutedColor, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Color(0xF8F7FAFF))
                ) {
                    if (onEditDomains != null) {
                        DropdownMenuItem(
                            text = { Text("编辑领域", color = FgColor, fontSize = 13.5.sp) },
                            onClick = {
                                menuExpanded = false
                                onEditDomains()
                            }
                        )
                    }
                    if (onDelete != null) {
                        DropdownMenuItem(
                            text = { Text("删除行动", color = DangerColor, fontSize = 13.5.sp) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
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
    val inToday = todayItem != null
    val description = when {
        todayItem?.isInWorkspace == true -> "工作区"
        inToday -> "已加入"
        else -> "加入今日"
    }
    LiquidButton(
        onClick = onClick,
        height = 30.dp,
        horizontalPadding = 10.dp,
        tint = if (inToday) SignalBlue else Color.Unspecified,
        modifier = Modifier
            .testTag("today_membership_${todayItem?.itemType ?: "new"}_${todayItem?.itemId ?: 0}")
            .semantics { this.contentDescription = description }
    ) {
        Icon(
            imageVector = if (inToday) Icons.Default.CheckCircle else Icons.Default.Add,
            contentDescription = null,
            modifier = Modifier.size(13.dp),
            tint = if (inToday) Color.White else Fg2Color
        )
        Text(
            text = if (inToday) "已在今日" else "加入今日",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (inToday) Color.White else Fg2Color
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
        SignalBlue -> SignalBlue.copy(alpha = 0.14f)
        Color(0xFF7C3AED) -> Color(0xFF7C3AED).copy(alpha = 0.13f)
        else -> SurfaceInset
    }
    Text(
        text = text.ifBlank { "未分类" },
        color = color,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        modifier = Modifier.background(background, RoundedCornerShape(999.dp)).padding(horizontal = 9.dp, vertical = 3.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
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
    LiquidBottomSheet(
        onDismissRequest = onDismiss,
        title = "建立习惯",
        subtitle = "定义一个微习惯并绑定到今天的工作区",
        scrollable = true,
        footer = {
            LiquidButton(onClick = onDismiss, height = 42.dp, horizontalPadding = 18.dp) {
                Text("取消", fontSize = 13.5.sp)
            }
            LiquidButton(
                onClick = { onAdd(title.trim(), note.trim(), primary, secondary.filterNot { it == primary }.distinct()) },
                height = 42.dp,
                horizontalPadding = 20.dp,
                tint = AccentColor,
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("habit_add_confirm")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("添加到今天", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    ) {
        LiquidTextField(
            value = title,
            onValueChange = { title = it },
            label = "习惯名称",
            placeholder = "例如：晚饭后散步",
            singleLine = true,
            inputTestTag = "habit_title_input",
            modifier = Modifier.fillMaxWidth()
        )
        LiquidTextField(
            value = note,
            onValueChange = { note = it },
            label = "完成标准（可选）",
            placeholder = "例如：连续步行 20 分钟",
            singleLine = false,
            minLines = 2,
            maxLines = 4,
            inputTestTag = "habit_standard_input",
            modifier = Modifier.fillMaxWidth()
        )
        Text("主要领域", style = MaterialTheme.typography.labelLarge, color = Fg2Color)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            available.forEach { domain ->
                LiquidSelectionChip(
                    label = resolveDomainDisplayName(domain.id, available),
                    selected = primary == domain.id,
                    onClick = {
                        primary = domain.id
                        secondary = secondary.filterNot { it == domain.id }
                    },
                    showCheckWhenSelected = true
                )
            }
        }
        Text("辅助领域（可多选）", style = MaterialTheme.typography.labelLarge, color = Fg2Color)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            available.filterNot { it.id == primary }.forEach { domain ->
                LiquidSelectionChip(
                    label = resolveDomainDisplayName(domain.id, available),
                    selected = domain.id in secondary,
                    onClick = {
                        secondary = if (domain.id in secondary) secondary - domain.id else secondary + domain.id
                    },
                    accentColor = SignalBlue,
                    showCheckWhenSelected = true
                )
            }
        }
    }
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
