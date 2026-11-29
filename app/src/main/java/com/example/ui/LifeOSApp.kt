package com.example.ui

import android.net.Uri
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.api.ApiProvider
import com.example.data.DocumentEntity
import com.example.data.LifeDomainDefaults
import com.example.ui.components.LocalActiveDomains
import com.example.ui.components.QuickCaptureMode
import com.example.ui.components.QuickCaptureSheet
import com.example.ui.components.displayCognitiveLevel
import com.example.ui.components.resolveDomainDisplayName
import com.example.ui.components.sanitizeDocumentTitle
import com.example.ui.glass.LiquidBottomSheet
import com.example.ui.glass.LiquidBottomTab
import com.example.ui.glass.LiquidBottomTabs
import com.example.ui.glass.LiquidButton
import com.example.ui.glass.LiquidFeedbackToast
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidGroupedDivider
import com.example.ui.glass.LiquidIconOrb
import com.example.ui.glass.LiquidInsetGroupedSection
import com.example.ui.glass.LiquidOverlayHost
import com.example.ui.glass.LiquidOverlayHostState
import com.example.ui.glass.LiquidPushContainer
import com.example.ui.glass.LiquidSecondaryBackdropSurface
import com.example.ui.glass.LiquidSegmentedControl
import com.example.ui.glass.LiquidSelectionChip
import com.example.ui.glass.LiquidTextField
import com.example.ui.glass.LiquidToastMessage
import com.example.ui.glass.LiquidTopNavBar
import com.example.ui.glass.LocalBakedAmbientGlass
import com.example.ui.glass.LocalGlassPrefs
import com.example.ui.glass.LocalLiquidOverlayHost
import com.example.ui.glass.LocalLiquidToast
import com.example.ui.glass.rememberBakedAmbientGlass
import com.example.ui.glass.rememberLiquidGlassPrefsController
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.AccentColor
import com.example.ui.theme.BgColor
import com.example.ui.theme.DangerColor
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.LiquidAmbientBackground
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAmbientBackdrop
import com.example.ui.theme.LocalBottomDockInset
import com.example.ui.theme.LocalContentBackdrop
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.liquidGlass
import com.example.util.DocumentParser
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun t(zh: String, en: String, viewModel: LifeOSViewModel): String {
    val lang by viewModel.uiLanguage.collectAsStateWithLifecycle()
    return if (lang == "English") en else zh
}

data class ParsedCoachingMessage(
    val cleanContent: String,
    val cards: List<RecommendedCardItem>,
    val tasks: List<RecommendedTaskItem>
)

data class RecommendedCardItem(
    val type: String,
    val content: String,
    val cognitiveLevel: String,
    val domains: String
)

data class RecommendedTaskItem(
    val title: String,
    val description: String,
    val dueDateOffsetDays: Int
)

fun extractRecommendationField(json: String, field: String): String? {
    val quotedPattern = Regex("\"$field\"\\s*:\\s*\"([^\"]*)\"")
    val unquotedPattern = Regex("\"$field\"\\s*:\\s*([^\\s,}]*)")
    quotedPattern.find(json)?.let { return it.groupValues[1] }
    unquotedPattern.find(json)?.let { return it.groupValues[1] }
    return null
}

@Composable
fun LifeOSApp(viewModel: LifeOSViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val tasks by viewModel.learningTasks.collectAsStateWithLifecycle()
    val activeDomains by viewModel.activeLifeDomains.collectAsStateWithLifecycle()
    val selectedCoachingDoc by viewModel.selectedCoachingDoc.collectAsStateWithLifecycle()
    val uiLanguage by viewModel.uiLanguage.collectAsStateWithLifecycle()
    val libraryMode by viewModel.libraryMode.collectAsStateWithLifecycle()

    var showUploadDialog by remember { mutableStateOf(false) }
    var showSettingsScreen by remember { mutableStateOf(false) }
    var showApiSettingsDialog by remember { mutableStateOf(false) }
    var showDomainManagerDialog by remember { mutableStateOf(false) }
    var showQuickCapture by remember { mutableStateOf(false) }
    var quickCaptureMode by remember { mutableStateOf(QuickCaptureMode.FLASH_NOTE) }
    var selectedDocForDetail by remember { mutableStateOf<DocumentEntity?>(null) }
    var studyDoc by remember { mutableStateOf<DocumentEntity?>(null) }
    var studyInitialTab by remember { mutableIntStateOf(0) }
    var showAddInsightDialog by remember { mutableStateOf(false) }
    var isTodayMindMapVisible by rememberSaveable { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<LiquidToastMessage?>(null) }
    val showToast: (String) -> Unit = remember {
        { text -> toastMessage = LiquidToastMessage(System.nanoTime(), text) }
    }
    LaunchedEffect(toastMessage?.id) {
        if (toastMessage != null) {
            delay(1800)
            toastMessage = null
        }
    }
    val aiJobs by viewModel.aiJobs.collectAsStateWithLifecycle()
    val runningAiJob = remember(aiJobs) {
        aiJobs.values.firstOrNull { it.status == AiJobStatus.RUNNING }
    }
    LaunchedEffect(viewModel) {
        viewModel.aiJobEvents.collect { eventMsg ->
            showToast(eventMsg)
        }
    }

    val context = LocalContext.current
    val glassPrefsController = rememberLiquidGlassPrefsController(context)
    val vaultPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let(viewModel::connectVault)
    }

    val contentBackdrop = rememberLayerBackdrop()
    val windowBackdrop = rememberLayerBackdrop()
    val overlayHostState = remember { LiquidOverlayHostState() }
    var rootSize by remember { mutableStateOf(IntSize(1080, 2340)) }
    val bakedAmbientGlass = rememberBakedAmbientGlass(
        showAmbientOrbs = glassPrefsController.state.ambientGlow,
        blurRadiusDp = glassPrefsController.state.secondaryBlurRadiusDp,
        rootSize = rootSize
    )
    val hasActiveOverlay = overlayHostState.entries.isNotEmpty()
    val pagerScope = rememberCoroutineScope()
    val tabs = listOf(
        Triple(Icons.Default.Today, t("今日", "Today", viewModel), "Today"),
        Triple(Icons.Default.FolderOpen, t("知识库", "Library", viewModel), "Library"),
        Triple(Icons.Default.Forum, t("对话", "Coach", viewModel), "Coach"),
        Triple(Icons.Default.History, t("执行", "Execute", viewModel), "Execute")
    )
    val pagerState = rememberPagerState(
        initialPage = currentTab.coerceIn(0, tabs.lastIndex),
        pageCount = { tabs.size }
    )
    LaunchedEffect(currentTab) {
        val target = currentTab.coerceIn(0, tabs.lastIndex)
        if (pagerState.currentPage != target && !pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage(
                page = target,
                animationSpec = spring(dampingRatio = 0.86f, stiffness = 340f)
            )
        }
    }
    LaunchedEffect(pagerState.settledPage) {
        if (pagerState.settledPage != currentTab) {
            viewModel.selectTab(pagerState.settledPage)
        }
    }

    var readerPushProgress by remember { mutableFloatStateOf(0f) }
    var studyPushProgress by remember { mutableFloatStateOf(0f) }
    var settingsPushProgress by remember { mutableFloatStateOf(0f) }
    val rootParallaxProgress = maxOf(readerPushProgress, studyPushProgress, settingsPushProgress)
    var cachedReaderDoc by remember { mutableStateOf<DocumentEntity?>(null) }
    LaunchedEffect(selectedDocForDetail) { if (selectedDocForDetail != null) cachedReaderDoc = selectedDocForDetail }
    var cachedStudyDoc by remember { mutableStateOf<DocumentEntity?>(null) }
    LaunchedEffect(studyDoc) { if (studyDoc != null) cachedStudyDoc = studyDoc }

    val hideFloatingDock = showSettingsScreen ||
        selectedDocForDetail != null ||
        studyDoc != null ||
        (currentTab == 0 && isTodayMindMapVisible) ||
        (currentTab == 2 && selectedCoachingDoc != null)

    val pagerScrollEnabled = !hideFloatingDock && !(currentTab == 1 && libraryMode >= 2)

    CompositionLocalProvider(
        LocalBakedAmbientGlass provides bakedAmbientGlass,
        LocalContentBackdrop provides contentBackdrop,
        LocalBottomDockInset provides if (hideFloatingDock) 0.dp else 88.dp,
        LocalGlassPrefs provides glassPrefsController.state,
        LocalActiveDomains provides activeDomains,
        LocalLiquidToast provides showToast,
        LocalLiquidOverlayHost provides overlayHostState
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { if (it.width > 0 && it.height > 0) rootSize = it }
        ) {
            // 兄弟 1：主应用窗口；仅当存在浮窗/弹窗时才开启 windowBackdrop 全屏离屏录制，平时 0 全屏录制开销
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (hasActiveOverlay) Modifier.layerBackdrop(windowBackdrop) else Modifier)
            ) {
                LiquidAmbientBackground(modifier = Modifier.fillMaxSize())

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (rootParallaxProgress > 0.001f) {
                                translationX = -0.18f * rootParallaxProgress * size.width
                            }
                        }
                        .statusBarsPadding()
                        .then(if (!hideFloatingDock) Modifier.layerBackdrop(contentBackdrop) else Modifier)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 0,
                        userScrollEnabled = pagerScrollEnabled,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                            when (page) {
                                0 -> TodayWorkspaceScreen(
                                    viewModel = viewModel,
                                    documents = documents,
                                    tasks = tasks,
                                    onDocClick = { doc -> selectedDocForDetail = doc },
                                    onSettingsClick = { showSettingsScreen = true },
                                    onImportClick = { showUploadDialog = true },
                                    onOpenReview = { viewModel.selectTab(3) },
                                    onOpenQuickCapture = { mode ->
                                        quickCaptureMode = mode
                                        showQuickCapture = true
                                    },
                                    onMindMapVisibilityChange = { isTodayMindMapVisible = it }
                                )
                                1 -> LibraryWorkspaceScreen(
                                    viewModel = viewModel,
                                    onDocClick = { doc -> selectedDocForDetail = doc },
                                    onImportClick = { showUploadDialog = true },
                                    onAddInsightClick = { showAddInsightDialog = true },
                                    onOpenActions = { viewModel.selectTab(3) }
                                )
                                2 -> FocusedCoachScreen(viewModel = viewModel)
                                3 -> ReviewWorkspaceScreen(
                                    viewModel = viewModel,
                                    tasks = tasks,
                                    onNewAction = {
                                        quickCaptureMode = QuickCaptureMode.ACTION
                                        showQuickCapture = true
                                    },
                                    onNewHabit = {
                                        quickCaptureMode = QuickCaptureMode.HABIT
                                        showQuickCapture = true
                                    }
                                )
                            }
                        }
                    }

                    if (rootParallaxProgress > 0.005f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF0A1426).copy(alpha = 0.12f * rootParallaxProgress))
                        )
                    }

                    // 全屏推入二级页：笔记沉浸阅读器（纯净底板 + 上下悬浮毛玻璃折射本页内容）
                    LiquidPushContainer(
                        visible = selectedDocForDetail != null,
                        onDismiss = { selectedDocForDetail = null },
                        onProgressChange = { readerPushProgress = it }
                    ) {
                        (selectedDocForDetail ?: cachedReaderDoc)?.let { doc ->
                            DocumentReaderScreen(
                                doc = doc,
                                viewModel = viewModel,
                                onDismiss = { selectedDocForDetail = null },
                                onStartCoaching = {
                                    viewModel.selectCoachingDoc(doc)
                                    viewModel.selectTab(2)
                                    selectedDocForDetail = null
                                },
                                onGenerateStudy = { target ->
                                    studyInitialTab = 0
                                    studyDoc = target
                                    viewModel.generateStudyArtifact(target, forceAiEnhancement = false)
                                },
                                onOpenReview = { target ->
                                    studyInitialTab = 1
                                    studyDoc = target
                                    viewModel.generateStudyArtifact(target, forceAiEnhancement = false)
                                }
                            )
                        }
                    }

                    // 全屏推入二级页：原资料导图助学页
                    LiquidPushContainer(
                        visible = studyDoc != null,
                        onDismiss = {
                            studyDoc = null
                            viewModel.clearStudyHtml()
                        },
                        onProgressChange = { studyPushProgress = it }
                    ) {
                        (studyDoc ?: cachedStudyDoc)?.let { doc ->
                            StudyLearningScreen(
                                document = doc,
                                viewModel = viewModel,
                                initialTab = studyInitialTab,
                                onDismiss = {
                                    studyDoc = null
                                    viewModel.clearStudyHtml()
                                }
                            )
                        }
                    }

                    // 全屏推入二级页：系统设置中心（局部订阅设置所需流，避免拖累根树重组）
                    LiquidPushContainer(
                        visible = showSettingsScreen,
                        onDismiss = { showSettingsScreen = false },
                        onProgressChange = { settingsPushProgress = it }
                    ) {
                        val habits by viewModel.habits.collectAsStateWithLifecycle()
                        val insights by viewModel.insights.collectAsStateWithLifecycle()
                        val vaultStatus by viewModel.vaultStatus.collectAsStateWithLifecycle()
                        val apiProviders by viewModel.apiProviders.collectAsStateWithLifecycle()
                        val selectedProviderId by viewModel.selectedProviderId.collectAsStateWithLifecycle()
                        val activeProvider = remember(apiProviders, selectedProviderId) {
                            apiProviders.firstOrNull { it.id == selectedProviderId } ?: apiProviders.firstOrNull()
                        }
                        SettingsScreen(
                            uiLanguage = uiLanguage,
                            activeProviderName = activeProvider?.name ?: "默认模型",
                            activeModelName = activeProvider?.model ?: "gemini-2.5-flash",
                            vaultExternal = vaultStatus.isExternal,
                            vaultLocation = vaultStatus.location,
                            documentCount = documents.size,
                            actionCount = tasks.size,
                            habitCount = habits.size,
                            insightCount = insights.size,
                            domainCount = activeDomains.size,
                            glassPrefs = glassPrefsController.state,
                            onToggleEnhancedRefraction = glassPrefsController::setEnhancedRefraction,
                            onToggleAmbientGlow = glassPrefsController::setAmbientGlow,
                            onToggleMindMapRadialDefault = glassPrefsController::setMindMapRadialDefault,
                            onUpdateGlassTransparency = { value, persist ->
                                glassPrefsController.setSecondaryGlassTransparency(value, persist)
                            },
                            onUpdateGlassBlurRadius = { value, persist ->
                                glassPrefsController.setSecondaryBlurRadiusDp(value, persist)
                            },
                            onApplyGlassPreset = glassPrefsController::applyGlassPreset,
                            onResetGlassAppearance = glassPrefsController::resetGlassAppearance,
                            onSelectLanguage = viewModel::setUiLanguage,
                            onOpenAiSettings = { showApiSettingsDialog = true },
                            onConnectExternalVault = { vaultPicker.launch(null) },
                            onUsePrivateVault = {
                                viewModel.usePrivateVault()
                                showToast("已切换至应用私有沙盒存储")
                            },
                            onReindexVault = {
                                viewModel.indexVault()
                                showToast("正在重建知识库 Markdown 索引")
                            },
                            onOpenDomainManager = { showDomainManagerDialog = true },
                            onBack = { showSettingsScreen = false }
                        )
                    }

                    // 底部柔和渐隐保护带
                    if (!hideFloatingDock) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(126.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            BgColor.copy(alpha = 0.72f),
                                            BgColor.copy(alpha = 0.94f)
                                        )
                                    )
                                )
                        )
                    }

                    // iOS 26 悬浮 4-Tab 水滴底栏 + 独立蓝色 `+` 捕捉球（与 HorizontalPager 1:1 跟手联动）
                    AnimatedVisibility(
                        visible = !hideFloatingDock,
                        enter = fadeIn(tween(200)) + slideInVertically { it },
                        exit = fadeOut(tween(150)) + slideOutVertically { it },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LiquidBottomTabs(
                                selectedTabIndex = { currentTab },
                                onTabSelected = { index ->
                                    viewModel.selectTab(index)
                                    pagerScope.launch {
                                        pagerState.animateScrollToPage(
                                            page = index,
                                            animationSpec = spring(dampingRatio = 0.86f, stiffness = 340f)
                                        )
                                    }
                                },
                                backdrop = contentBackdrop,
                                tabsCount = tabs.size,
                                accentColor = AccentColor,
                                externalPageFraction = {
                                    (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                        .coerceIn(0f, (tabs.size - 1).toFloat())
                                },
                                isExternalScrollActive = { pagerState.isScrollInProgress },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("bottom_nav_dock")
                            ) {
                                tabs.forEachIndexed { index, (icon, label, description) ->
                                    val selected = currentTab == index
                                    LiquidBottomTab(
                                        onClick = {
                                            viewModel.selectTab(index)
                                            pagerScope.launch {
                                                pagerState.animateScrollToPage(
                                                    page = index,
                                                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 340f)
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(
                                            icon,
                                            contentDescription = description,
                                            tint = if (selected) AccentColor else Fg2Color.copy(alpha = 0.84f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            label,
                                            color = if (selected) AccentColor else Fg2Color.copy(alpha = 0.88f),
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 10.5.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            LiquidIconOrb(
                                onClick = {
                                    quickCaptureMode = when (currentTab) {
                                        3 -> QuickCaptureMode.ACTION
                                        else -> QuickCaptureMode.FLASH_NOTE
                                    }
                                    showQuickCapture = true
                                },
                                backdrop = contentBackdrop,
                                contentDescription = "快速捕捉",
                                size = 58.dp,
                                tint = SignalBlue,
                                iconTint = Color.White,
                                modifier = Modifier.testTag("quick_capture_fab")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(26.dp))
                            }
                        }
                    }

                    // 全局后台 AI 任务运行态轻胶囊（不挡操作，提示任务正在后台异步推进）
                    AnimatedVisibility(
                        visible = runningAiJob != null && toastMessage == null,
                        enter = fadeIn(tween(180)) + slideInVertically { -it },
                        exit = fadeOut(tween(150)) + slideOutVertically { -it },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 2.dp)
                    ) {
                        LiquidGlassSurface(
                            cornerRadius = 999.dp,
                            padding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                            tintColor = Color(0xF0F4F9FF),
                            enableLiveRefraction = false,
                            modifier = Modifier.widthIn(max = 232.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    color = AccentColor,
                                    strokeWidth = 1.8.dp
                                )
                                Text(
                                    text = "后台处理：${runningAiJob?.label.orEmpty()}",
                                    color = FgColor,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    LiquidFeedbackToast(
                        message = toastMessage,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }

                // 兄弟 2：同窗口真毛玻璃浮窗宿主（位于 windowBackdrop 之外，无递归采样）
                LiquidOverlayHost(
                    state = overlayHostState,
                    windowBackdrop = windowBackdrop
                )
        }

        if (showQuickCapture) {
            QuickCaptureSheet(
                initialMode = quickCaptureMode,
                domains = activeDomains,
                onDismiss = { showQuickCapture = false },
                onSaveFlashNote = { text ->
                    viewModel.addFlashNote(text)
                    showToast("已保存至知识收件箱")
                },
                onCreateAction = { title, desc, domainId, mins, offsetDays ->
                    viewModel.createQuickAction(
                        title = title,
                        description = desc,
                        primaryDomainId = domainId,
                        estimatedMinutes = mins,
                        dueDateOffsetDays = offsetDays,
                        addToTodayWorkspace = true
                    )
                    showToast("行动已加入今日工作区")
                },
                onCreateHabit = { title, note, domainId ->
                    viewModel.addHabit(
                        title = title,
                        description = note,
                        primaryDomainId = domainId,
                        secondaryDomainIds = emptyList()
                    )
                    showToast("微习惯已创建")
                },
                onImportDocument = { showUploadDialog = true }
            )
        }

        if (showDomainManagerDialog) {
            DomainManagerDialog(
                domains = activeDomains,
                onDismiss = { showDomainManagerDialog = false },
                onAdd = viewModel::addLifeDomain,
                onRename = viewModel::renameLifeDomain,
                onDelete = viewModel::deleteLifeDomainAfterMigration
            )
        }

        if (showUploadDialog) {
            UploadDocumentDialog(
                viewModel = viewModel,
                onDismiss = {
                    showUploadDialog = false
                    viewModel.resetUploadState()
                }
            )
        }

        if (showApiSettingsDialog) {
            ApiSettingsDialog(
                viewModel = viewModel,
                onDismiss = { showApiSettingsDialog = false }
            )
        }

        if (showAddInsightDialog) {
            ManualAddInsightDialog(
                viewModel = viewModel,
                onDismiss = { showAddInsightDialog = false }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManualAddInsightDialog(
    viewModel: LifeOSViewModel,
    onDismiss: () -> Unit
) {
    val activeDomains by viewModel.activeLifeDomains.collectAsStateWithLifecycle()
    val available = remember(activeDomains) {
        activeDomains.filter { it.isActive }.ifEmpty { LifeDomainDefaults.domains }
    }
    var content by remember { mutableStateOf("") }
    var selectedDomainId by remember(available) {
        mutableStateOf(available.firstOrNull { it.id == "personal-growth" }?.id ?: available.first().id)
    }
    var cognitiveLevel by remember { mutableStateOf("PRINCIPLE") }

    LiquidBottomSheet(
        onDismissRequest = onDismiss,
        title = t("手动创建认知卡片", "Create Insight Card Manually", viewModel),
        subtitle = t("记录核心原则、模型或洞察并纳入知识图谱", "Capture a core insight or principle", viewModel),
        scrollable = true,
        footer = {
            LiquidButton(onClick = onDismiss, height = 42.dp, horizontalPadding = 16.dp) {
                Text(t("取消", "Cancel", viewModel), fontSize = 13.5.sp)
            }
            LiquidButton(
                onClick = {
                    if (content.isNotBlank()) {
                        viewModel.manualAddInsight(content, selectedDomainId, cognitiveLevel)
                        onDismiss()
                    }
                },
                height = 42.dp,
                horizontalPadding = 20.dp,
                tint = AccentColor,
                enabled = content.isNotBlank()
            ) {
                Text(t("保存", "Save", viewModel), fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    ) {
        LiquidTextField(
            value = content,
            onValueChange = { content = it },
            label = t("卡片内容", "Card Content", viewModel),
            placeholder = t("写下一条值得长期坚持的原则、认知或思维模型…", "Write a clear insight or principle…", viewModel),
            singleLine = false,
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(t("所属领域", "Life Domain", viewModel), color = Fg2Color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                available.forEach { domain ->
                    LiquidSelectionChip(
                        label = resolveDomainDisplayName(domain.id, available),
                        selected = selectedDomainId == domain.id,
                        onClick = { selectedDomainId = domain.id },
                        showCheckWhenSelected = true
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(t("认知层级", "Cognitive Level", viewModel), color = Fg2Color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("FACT", "INSIGHT", "PRINCIPLE", "MODEL").forEach { level ->
                    LiquidSelectionChip(
                        label = displayCognitiveLevel(level),
                        selected = cognitiveLevel == level,
                        onClick = { cognitiveLevel = level },
                        accentColor = SignalBlue
                    )
                }
            }
        }
    }
}

@Composable
fun UploadDocumentDialog(
    viewModel: LifeOSViewModel,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var docLanguage by remember { mutableStateOf("中文") }
    var sourceUri by remember { mutableStateOf<Uri?>(null) }
    var sourceMimeType by remember { mutableStateOf<String?>(null) }
    val state by viewModel.uploadState.collectAsStateWithLifecycle()

    LiquidBottomSheet(
        onDismissRequest = { if (state !is UploadState.Processing) onDismiss() },
        dismissible = state !is UploadState.Processing,
        title = t("导入并提炼知识", "Import & Distill Knowledge", viewModel),
        subtitle = t("支持 PDF、Word (.docx) 与 TXT，自动提取四层认知", "Auto-distill PDF, DOCX, TXT into 4-layer insights", viewModel),
        scrollable = true,
        footer = if (state is UploadState.Processing) null else {
            {
                LiquidButton(onClick = onDismiss, height = 42.dp, horizontalPadding = 16.dp) {
                    Text(t("取消", "Cancel", viewModel), fontSize = 13.5.sp)
                }
                LiquidButton(
                    onClick = {
                        viewModel.addDocument(title, content, language = docLanguage, sourceUri = sourceUri, sourceMimeType = sourceMimeType)
                    },
                    height = 42.dp,
                    horizontalPadding = 20.dp,
                    tint = AccentColor,
                    enabled = content.isNotBlank() || title.isNotBlank(),
                    modifier = Modifier.testTag("submit_doc_button")
                ) {
                    Text(t("开始 AI 提炼", "Start AI Extraction", viewModel), fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) {
        if (state is UploadState.Processing) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = AccentColor, modifier = Modifier.size(44.dp))
                Text(t("AI 正在分析、提取四层认知架构…", "AI is analyzing and extracting cognitive architecture…", viewModel), color = FgColor, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                Text(t("通常需要 10–20 秒", "This usually takes 10–20 seconds", viewModel), color = MutedColor, fontSize = 12.5.sp)
            }
        } else {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            var isExtracting by remember { mutableStateOf(false) }
            var extractionError by remember { mutableStateOf("") }
            var extractionSuccess by remember { mutableStateOf("") }

            val filePickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri: Uri? ->
                uri?.let { selectedUri ->
                    scope.launch {
                        isExtracting = true
                        extractionError = ""
                        extractionSuccess = ""
                        try {
                            val fileName = DocumentParser.getFileName(context, selectedUri)
                            title = fileName
                            val contentResolver = context.contentResolver
                            val mimeType = contentResolver.getType(selectedUri) ?: ""
                            sourceUri = selectedUri
                            sourceMimeType = mimeType
                            val uriString = selectedUri.toString().lowercase()
                            val extractedText = when {
                                uriString.endsWith(".pdf") || mimeType.contains("pdf") ->
                                    DocumentParser.extractTextFromPdf(context, selectedUri)
                                uriString.endsWith(".docx") || mimeType.contains("officedocument.wordprocessingml") ->
                                    DocumentParser.extractTextFromDocx(context, selectedUri)
                                uriString.endsWith(".txt") || mimeType.contains("text/plain") ->
                                    contentResolver.openInputStream(selectedUri)?.use { it.bufferedReader().readText() } ?: ""
                                else -> {
                                    try {
                                        contentResolver.openInputStream(selectedUri)?.use { it.bufferedReader().readText() } ?: ""
                                    } catch (_: Exception) {
                                        throw Exception(if (viewModel.uiLanguage.value == "English") "Unsupported format. Please import PDF, Word (.docx) or TXT files." else "不支持的文件格式。请导入 PDF、Word (.docx) 或 TXT 文本文件。")
                                    }
                                }
                            }
                            if (extractedText.isBlank()) {
                                throw Exception(if (viewModel.uiLanguage.value == "English") "Could not extract any text from this file." else "未能从该文件中提取到任何文字。")
                            }
                            content = extractedText
                            extractionSuccess = if (viewModel.uiLanguage.value == "English") "File [$fileName] parsed successfully!" else "文件 [$fileName] 提取成功，已填充标题与正文。"
                        } catch (e: Exception) {
                            extractionError = e.localizedMessage ?: "File parse error"
                        } finally {
                            isExtracting = false
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(tier = LiquidGlassTier.Inset, cornerRadius = 18.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = !isExtracting) { filePickerLauncher.launch("*/*") }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (isExtracting) {
                        CircularProgressIndicator(color = AccentColor, modifier = Modifier.size(24.dp))
                        Text(t("正在识别文档内容…", "Extracting document content…", viewModel), color = Fg2Color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    } else {
                        Icon(Icons.Default.CloudUpload, contentDescription = "Upload Document", tint = SignalBlue, modifier = Modifier.size(26.dp))
                        Text(t("选取 PDF / Word (.docx) / TXT 文档", "Choose PDF / Word (.docx) / TXT", viewModel), color = FgColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(t("自动识别标题并提取全文", "Auto-extracts text from selected document", viewModel), color = MutedColor, fontSize = 12.sp)
                    }
                }
            }

            if (extractionError.isNotEmpty()) {
                Text(extractionError, color = DangerColor, fontSize = 12.5.sp)
            }
            if (extractionSuccess.isNotEmpty()) {
                Text(extractionSuccess, color = AccentColor, fontSize = 12.5.sp)
            }

            LiquidTextField(
                value = title,
                onValueChange = { title = it },
                label = t("文档标题", "Document Title", viewModel),
                placeholder = t("例如：机器学习核心原理", "E.g. Feynman Technique", viewModel),
                singleLine = true,
                inputTestTag = "add_doc_title",
                modifier = Modifier.fillMaxWidth()
            )

            LiquidTextField(
                value = content,
                onValueChange = { content = it },
                label = t("文档内容", "Document Content", viewModel),
                placeholder = t("直接粘贴或输入正文…", "Paste or write text…", viewModel),
                singleLine = false,
                minLines = 5,
                maxLines = 8,
                inputTestTag = "add_doc_content",
                modifier = Modifier.fillMaxWidth()
            )

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = t("提炼语言", "Distill Language", viewModel),
                    color = Fg2Color,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("中文", "English").forEach { lang ->
                        LiquidSelectionChip(
                            label = lang,
                            selected = docLanguage == lang,
                            onClick = { docLanguage = lang },
                            showCheckWhenSelected = true
                        )
                    }
                }
            }

            if (state is UploadState.Error) {
                Text((state as UploadState.Error).message, color = DangerColor, fontSize = 12.5.sp)
            } else if (state is UploadState.Success) {
                Text(t("提取成功，已录入知识库与今日实操。", "Extraction successful!", viewModel), color = AccentColor, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun StudyLearningScreen(
    document: DocumentEntity,
    viewModel: LifeOSViewModel,
    initialTab: Int = 0,
    onDismiss: () -> Unit
) {
    val artifactFlow = remember(document.id) { viewModel.observeStudyArtifact(document.id) }
    val artifact by artifactFlow.collectAsStateWithLifecycle()
    val generation by viewModel.studyGeneration.collectAsStateWithLifecycle()
    val aiJobs by viewModel.aiJobs.collectAsStateWithLifecycle()
    val isStudyJobRunning = aiJobs["study_gen_${document.id}"]?.status == AiJobStatus.RUNNING
    val html by viewModel.studyHtml.collectAsStateWithLifecycle()
    var tab by rememberSaveable(document.id) { mutableIntStateOf(initialTab) }
    LaunchedEffect(document.id, initialTab) {
        tab = initialTab
    }
    var studyWebView by remember(document.id) { mutableStateOf<WebView?>(null) }
    val sourcePath = document.sourceAttachmentPath ?: artifact?.sourceAttachmentPath
    val glassPrefs = LocalGlassPrefs.current
    val cleanTitle = remember(document.title, document.content) {
        sanitizeDocumentTitle(document.title, document.content)
    }

    LaunchedEffect(document.id, artifact?.status, artifact?.reviewHtmlPath) {
        val currentArtifact = artifact
        if (currentArtifact != null) {
            viewModel.loadStudyHtml(currentArtifact)
        } else if (sourcePath != null) {
            viewModel.generateStudyArtifact(document, forceAiEnhancement = false)
        }
    }

    // 使用 overlay = null 的 LiquidSecondaryBackdropSurface，既保留纯净冰雾底板，又不对硬件加速 WebView 启用 layerBackdrop 实时录制
    LiquidSecondaryBackdropSurface(overlay = null) {
        val studyBackdrop = LocalAmbientBackdrop.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 114.dp)
        ) {
            val isThisDocRunning = (generation as? StudyGenerationState.Running)?.let {
                (it.documentId == 0 || it.documentId == document.id) && artifact?.status != "ready"
            } == true
            when {
                sourcePath == null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    LiquidInsetGroupedSection {
                        Box(Modifier.padding(20.dp)) {
                            Text("原始资料未保存，请重新导入后生成。", color = DangerColor, fontSize = 14.5.sp)
                        }
                    }
                }
                isThisDocRunning && html == null -> {
                    val state = generation as StudyGenerationState.Running
                    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                        LinearProgressIndicator(progress = { state.progress / 100f }, modifier = Modifier.fillMaxWidth())
                        Text(state.stage, modifier = Modifier.padding(top = 12.dp), color = Fg2Color, fontSize = 14.sp)
                    }
                }
                html == null -> Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AccentColor, strokeWidth = 2.2.dp)
                    Spacer(Modifier.height(12.dp))
                    Text("正在加载导图与复习页面…", color = MutedColor, fontSize = 14.sp)
                }
                tab <= 1 -> AndroidView(
                    factory = { context ->
                        WebView(context).apply {
                            studyWebView = this
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = false
                            settings.allowFileAccess = true
                            settings.allowContentAccess = false
                            settings.allowFileAccessFromFileURLs = true
                            settings.allowUniversalAccessFromFileURLs = false
                            settings.blockNetworkLoads = true
                            settings.setSupportZoom(false)
                            settings.builtInZoomControls = false
                            settings.displayZoomControls = false
                            settings.cacheMode = WebSettings.LOAD_NO_CACHE
                            setBackgroundColor(android.graphics.Color.parseColor("#F7F1E6"))
                            webViewClient = object : android.webkit.WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    val mode = if (tab == 0) "map" else "review"
                                    view?.evaluateJavascript("if(window.setMode){setMode('$mode')}", null)
                                }
                            }
                        }
                    },
                    update = { webView ->
                        val content = html.orEmpty()
                        val contentHash = content.hashCode()
                        val mode = if (tab == 0) "map" else "review"
                        val lastState = webView.tag as? Pair<*, *>
                        val lastHash = lastState?.first as? Int
                        val lastMode = lastState?.second as? String
                        if (lastHash != contentHash) {
                            webView.tag = contentHash to mode
                            webView.loadDataWithBaseURL("file:///android_asset/study/", content, "text/html", "utf-8", null)
                        } else if (lastMode != mode) {
                            webView.tag = contentHash to mode
                            webView.evaluateJavascript("if(window.setMode){setMode('$mode')}", null)
                        }
                    },
                    onRelease = { webView ->
                        webView.stopLoading()
                        webView.loadUrl("about:blank")
                        webView.removeAllViews()
                        webView.destroy()
                    },
                    modifier = Modifier.fillMaxSize()
                )
                else -> {
                    val source = remember(html) {
                        Regex("const md=`(.*?)`;", RegexOption.DOT_MATCHES_ALL)
                            .find(html.orEmpty())?.groupValues?.getOrNull(1).orEmpty()
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        MarkdownText(
                            markdown = source.ifBlank { document.content },
                            textColor = FgColor,
                            fontSize = 15.sp,
                            selectable = true
                        )
                    }
                }
            }
        }

        // 上层：悬浮半透明毛玻璃顶栏 + 分段栏（使用冰雾基底，不触发 WebView 录制闪烁）
        LiquidGlassSurface(
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            tintColor = Color(0xFFF4F8FE).copy(alpha = glassPrefs.secondaryBarSurfaceOpacity()),
            blurRadius = glassPrefs.secondaryBlurDp().dp,
            backdrop = null,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(bottom = 10.dp)
            ) {
                LiquidTopNavBar(
                    title = cleanTitle,
                    subtitle = artifact?.let {
                        if (it.status == "ready") "原资料助学 · 覆盖率 ${it.coveragePercent}%" else "结构校验异常"
                    } ?: "原资料驱动学习页",
                    onBack = onDismiss,
                    backdrop = null,
                    trailingActions = {
                        LiquidIconOrb(
                            onClick = {
                                if (!isStudyJobRunning) {
                                    viewModel.generateStudyArtifact(document, forceAiEnhancement = true)
                                }
                            },
                            backdrop = null,
                            contentDescription = "AI 深化思维导图",
                            size = 40.dp,
                            iconTint = if (isStudyJobRunning) MutedColor else FgColor
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                )

                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                    LiquidSegmentedControl(
                        labels = listOf("思维导图", "复习页面", "来源"),
                        selectedIndex = tab,
                        onSelected = { tab = it }
                    )
                }
            }
        }
    }
}

@Composable
fun ApiSettingsDialog(
    viewModel: LifeOSViewModel,
    onDismiss: () -> Unit
) {
    val providers by viewModel.apiProviders.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedProviderId.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var providerToEdit by remember { mutableStateOf<ApiProvider?>(null) }

    LiquidBottomSheet(
        onDismissRequest = onDismiss,
        title = t("AI 接口与模型配置", "AI Connection & Model Config", viewModel),
        subtitle = t("支持 OpenAI 通用协议与自定义代理端点", "OpenAI-compatible providers & custom proxies", viewModel),
        scrollable = true,
        footer = {
            LiquidButton(
                onClick = { showAddDialog = true },
                height = 46.dp,
                tint = AccentColor,
                modifier = Modifier.fillMaxWidth().testTag("add_custom_provider_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                Text("添加自定义 API 提供商", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    ) {
        LiquidInsetGroupedSection(tintColor = Color(0xFFFFFFFF)) {
            providers.forEachIndexed { idx, provider ->
                if (idx > 0) LiquidGroupedDivider()
                val isSelected = provider.id == selectedId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectProvider(provider.id) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = if (isSelected) "当前已选用" else null,
                        tint = if (isSelected) AccentColor else Color.Transparent,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = provider.name,
                            fontWeight = FontWeight.SemiBold,
                            color = FgColor,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = provider.model,
                            color = MutedColor,
                            fontSize = 12.5.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (provider.baseUrl.isNotBlank()) {
                            Text(
                                text = provider.baseUrl,
                                color = MutedColor.copy(alpha = 0.8f),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(onClick = { providerToEdit = provider }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑", tint = SignalBlue, modifier = Modifier.size(18.dp))
                    }
                    if (!provider.isNativeGemini) {
                        IconButton(onClick = { viewModel.deleteProvider(provider.id) }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "删除", tint = DangerColor, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddOrEditProviderDialog(
            viewModel = viewModel,
            provider = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, baseUrl, apiKey, model ->
                viewModel.addCustomProvider(name, baseUrl, apiKey, model)
                showAddDialog = false
            }
        )
    }

    providerToEdit?.let { provider ->
        AddOrEditProviderDialog(
            viewModel = viewModel,
            provider = provider,
            onDismiss = { providerToEdit = null },
            onSave = { name, baseUrl, apiKey, model ->
                viewModel.updateProvider(
                    provider.copy(
                        name = name,
                        baseUrl = baseUrl,
                        apiKey = apiKey,
                        model = model
                    )
                )
                providerToEdit = null
            }
        )
    }
}

@Composable
fun AddOrEditProviderDialog(
    viewModel: LifeOSViewModel,
    provider: ApiProvider?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(provider?.name ?: "") }
    var baseUrl by remember { mutableStateOf(provider?.baseUrl ?: "") }
    var apiKey by remember { mutableStateOf(provider?.apiKey ?: "") }
    var model by remember { mutableStateOf(provider?.model ?: "") }
    var errorText by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    var isFetchingModels by remember { mutableStateOf(false) }
    var fetchedModels by remember { mutableStateOf<List<String>>(emptyList()) }
    var modelDropdownExpanded by remember { mutableStateOf(false) }
    var modelFetchStatus by remember { mutableStateOf("") }

    fun loadModels(url: String, key: String) {
        if (!url.startsWith("http")) return
        scope.launch {
            isFetchingModels = true
            modelFetchStatus = "正在自动加载模型列表…"
            try {
                val models = viewModel.fetchAvailableModels(url, key)
                if (models.isNotEmpty()) {
                    fetchedModels = models
                    modelFetchStatus = "已找到 ${models.size} 个可选模型"
                } else {
                    fetchedModels = emptyList()
                    modelFetchStatus = "未找到可用模型，请检查密钥或手动填写模型名。"
                }
            } catch (_: Exception) {
                fetchedModels = emptyList()
                modelFetchStatus = "模型加载失败，请检查地址与密钥。"
            } finally {
                isFetchingModels = false
            }
        }
    }

    LaunchedEffect(baseUrl, apiKey) {
        if (provider?.isNativeGemini == true) {
            fetchedModels = listOf("gemini-2.5-flash", "gemini-2.5-pro", "gemini-1.5-flash", "gemini-1.5-pro")
            modelFetchStatus = "内置 Gemini 模型列表"
        } else if (baseUrl.isNotBlank() && baseUrl.startsWith("http") && baseUrl.length > 12) {
            delay(1000)
            loadModels(baseUrl, apiKey)
        }
    }

    LiquidBottomSheet(
        onDismissRequest = onDismiss,
        title = if (provider == null) "添加 API 提供商" else "编辑 API 提供商",
        subtitle = "配置端点地址、密钥与目标模型名称",
        scrollable = true,
        footer = {
            LiquidButton(onClick = onDismiss, height = 42.dp, horizontalPadding = 16.dp) {
                Text("取消", fontSize = 13.5.sp)
            }
            LiquidButton(
                onClick = {
                    if (name.isBlank() || baseUrl.isBlank() || model.isBlank()) {
                        errorText = "请填写完整配置字段"
                    } else {
                        onSave(name, baseUrl, apiKey, model)
                    }
                },
                height = 42.dp,
                horizontalPadding = 20.dp,
                tint = AccentColor
            ) {
                Text("保存", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    ) {
        LiquidTextField(
            value = name,
            onValueChange = { name = it },
            label = "服务商名称",
            placeholder = "DeepSeek Chat",
            singleLine = true,
            inputTestTag = "provider_name_input",
            modifier = Modifier.fillMaxWidth()
        )
        LiquidTextField(
            value = baseUrl,
            onValueChange = { baseUrl = it },
            label = "API 基础 URL",
            placeholder = "https://api.deepseek.com/v1/",
            enabled = provider?.isNativeGemini != true,
            singleLine = true,
            inputTestTag = "provider_url_input",
            modifier = Modifier.fillMaxWidth()
        )
        LiquidTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = "API 密钥",
            placeholder = "sk-...",
            singleLine = true,
            inputTestTag = "provider_key_input",
            modifier = Modifier.fillMaxWidth()
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            LiquidTextField(
                value = model,
                onValueChange = {
                    model = it
                    modelDropdownExpanded = false
                },
                label = "模型名称",
                placeholder = "deepseek-chat",
                singleLine = true,
                inputTestTag = "provider_model_input",
                modifier = Modifier.fillMaxWidth(),
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isFetchingModels) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = AccentColor, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        IconButton(
                            onClick = {
                                if (fetchedModels.isNotEmpty()) modelDropdownExpanded = !modelDropdownExpanded
                                else loadModels(baseUrl, apiKey)
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (modelDropdownExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                contentDescription = "选择模型",
                                tint = SignalBlue
                            )
                        }
                    }
                }
            )
            DropdownMenu(
                expanded = modelDropdownExpanded,
                onDismissRequest = { modelDropdownExpanded = false },
                modifier = Modifier.fillMaxWidth(0.75f).background(Color(0xF8F7FAFF))
            ) {
                fetchedModels.forEach { modelId ->
                    DropdownMenuItem(
                        text = { Text(modelId, color = FgColor, fontSize = 13.5.sp) },
                        onClick = {
                            model = modelId
                            modelDropdownExpanded = false
                        }
                    )
                }
            }
        }

        if (modelFetchStatus.isNotEmpty()) {
            Text(
                text = modelFetchStatus,
                color = if (modelFetchStatus.contains("失败")) DangerColor else AccentColor,
                fontSize = 12.sp
            )
        }
        if (errorText.isNotEmpty()) {
            Text(errorText, color = DangerColor, fontSize = 12.5.sp)
        }
    }
}
