package com.example.ui

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll


import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontFamily
import android.net.Uri
import com.example.util.DocumentParser
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.webkit.WebSettings
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.LocalActiveDomains
import com.example.ui.components.QuickCaptureMode
import com.example.ui.components.QuickCaptureSheet
import com.example.ui.glass.LiquidBottomTab
import com.example.ui.glass.LiquidBottomTabs
import com.example.ui.glass.LiquidIconOrb
import com.example.ui.glass.LocalGlassPrefs
import com.example.ui.glass.rememberLiquidGlassPrefsController
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.*
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import java.util.*


@Composable
fun t(zh: String, en: String, viewModel: LifeOSViewModel): String {
    val lang by viewModel.uiLanguage.collectAsStateWithLifecycle()
    return if (lang == "English") en else zh
}

@Composable
fun LifeOSApp(viewModel: LifeOSViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val tasks by viewModel.learningTasks.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val activeDomains by viewModel.activeLifeDomains.collectAsStateWithLifecycle()
    val selectedCoachingDoc by viewModel.selectedCoachingDoc.collectAsStateWithLifecycle()
    val uiLanguage by viewModel.uiLanguage.collectAsStateWithLifecycle()
    val vaultStatus by viewModel.vaultStatus.collectAsStateWithLifecycle()
    val apiProviders by viewModel.apiProviders.collectAsStateWithLifecycle()
    val selectedProviderId by viewModel.selectedProviderId.collectAsStateWithLifecycle()

    var showUploadDialog by remember { mutableStateOf(false) }
    var showSettingsScreen by remember { mutableStateOf(false) }
    var showApiSettingsDialog by remember { mutableStateOf(false) }
    var showDomainManagerDialog by remember { mutableStateOf(false) }
    var showQuickCapture by remember { mutableStateOf(false) }
    var quickCaptureMode by remember { mutableStateOf(QuickCaptureMode.FLASH_NOTE) }
    var selectedDocForDetail by remember { mutableStateOf<DocumentEntity?>(null) }
    var studyDoc by remember { mutableStateOf<DocumentEntity?>(null) }
    var showAddInsightDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val glassPrefsController = rememberLiquidGlassPrefsController(context)
    val vaultPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let(viewModel::connectVault)
    }

    val ambientBackdrop = rememberLayerBackdrop()
    val contentBackdrop = rememberLayerBackdrop()
    val tabs = listOf(
        Triple(Icons.Default.Today, t("今日", "Today", viewModel), "Today"),
        Triple(Icons.Default.FolderOpen, t("知识库", "Library", viewModel), "Library"),
        Triple(Icons.Default.Forum, t("对话", "Coach", viewModel), "Coach"),
        Triple(Icons.Default.History, t("执行", "Execute", viewModel), "Execute")
    )
    val hideFloatingDock = showSettingsScreen || (currentTab == 2 && selectedCoachingDoc != null)

    CompositionLocalProvider(
        LocalAmbientBackdrop provides ambientBackdrop,
        LocalContentBackdrop provides contentBackdrop,
        LocalBottomDockInset provides if (hideFloatingDock) 0.dp else 88.dp,
        LocalGlassPrefs provides glassPrefsController.state,
        LocalActiveDomains provides activeDomains
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LiquidAmbientBackground(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(ambientBackdrop)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .layerBackdrop(contentBackdrop)
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally(animationSpec = tween(260, easing = EaseInOutCubic)) { it } + fadeIn(animationSpec = tween(260)))
                                .togetherWith(slideOutHorizontally(animationSpec = tween(260, easing = EaseInOutCubic)) { -it } + fadeOut(animationSpec = tween(220)))
                        } else {
                            (slideInHorizontally(animationSpec = tween(260, easing = EaseInOutCubic)) { -it } + fadeIn(animationSpec = tween(260)))
                                .togetherWith(slideOutHorizontally(animationSpec = tween(260, easing = EaseInOutCubic)) { it } + fadeOut(animationSpec = tween(220)))
                        }
                    },
                    label = "TabTransition"
                ) { targetTab ->
                    when (targetTab) {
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
                            }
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

            // 独立全屏设置中心（使用独立不透明渐变背景层彻底遮挡下方主页并保留玻璃折射）
            AnimatedVisibility(
                visible = showSettingsScreen,
                enter = slideInHorizontally(animationSpec = tween(280, easing = EaseInOutCubic)) { it } + fadeIn(tween(220)),
                exit = slideOutHorizontally(animationSpec = tween(240, easing = EaseInOutCubic)) { it } + fadeOut(tween(180))
            ) {
                val activeProvider = remember(apiProviders, selectedProviderId) {
                    apiProviders.firstOrNull { it.id == selectedProviderId } ?: apiProviders.firstOrNull()
                }
                val settingsBackdrop = rememberLayerBackdrop()
                val blockerInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = blockerInteraction,
                            indication = null,
                            onClick = {}
                        )
                ) {
                    // 纯底层不透明流光渐变层（作为兄弟节点供上层设置卡片安全折射，避免自引用递归）
                    LiquidAmbientBackground(
                        modifier = Modifier
                            .fillMaxSize()
                            .layerBackdrop(settingsBackdrop)
                    )
                    CompositionLocalProvider(LocalAmbientBackdrop provides settingsBackdrop) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                        ) {
                            SettingsScreen(
                                uiLanguage = uiLanguage,
                                activeProviderName = activeProvider?.name ?: "默认",
                                activeModelName = activeProvider?.model ?: "未配置",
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
                                onSelectLanguage = viewModel::setUiLanguage,
                                onOpenAiSettings = { showApiSettingsDialog = true },
                                onConnectExternalVault = { vaultPicker.launch(null) },
                                onUsePrivateVault = viewModel::usePrivateVault,
                                onReindexVault = viewModel::indexVault,
                                onOpenDomainManager = { showDomainManagerDialog = true },
                                onBack = { showSettingsScreen = false }
                            )
                        }
                    }
                }
            }

            // iOS 26 风格单行底部悬浮布局：左侧可手指拖拽水滴底栏 + 右侧独立圆形液态 `+` 捕捉球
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
                        onTabSelected = { index -> viewModel.selectTab(index) },
                        backdrop = contentBackdrop,
                        tabsCount = tabs.size,
                        accentColor = AccentColor,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bottom_nav_dock")
                    ) {
                        tabs.forEachIndexed { index, (icon, label, description) ->
                            val selected = currentTab == index
                            LiquidBottomTab(
                                onClick = { viewModel.selectTab(index) }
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
                        tint = Color(0xCC0A84FF),
                        iconTint = Color.White,
                        modifier = Modifier.testTag("quick_capture_fab")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(26.dp))
                    }
                }
            }
        }
    }

    if (showQuickCapture) {
        QuickCaptureSheet(
            initialMode = quickCaptureMode,
            domains = activeDomains,
            onDismiss = { showQuickCapture = false },
            onSaveFlashNote = { text -> viewModel.addFlashNote(text) },
            onCreateAction = { title, note, domainId, minutes, dueOffsetDays ->
                viewModel.createQuickAction(title, note, domainId, minutes, dueOffsetDays, addToTodayWorkspace = true)
            },
            onCreateHabit = { title, note, domainId ->
                viewModel.addHabit(title, note, domainId)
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

    // Upload & Extract Dialog
    if (showUploadDialog) {
        UploadDocumentDialog(
            viewModel = viewModel,
            onDismiss = {
                showUploadDialog = false
                viewModel.resetUploadState()
            }
        )
    }

    // AI Settings Dialog
    if (showApiSettingsDialog) {
        ApiSettingsDialog(
            viewModel = viewModel,
            onDismiss = { showApiSettingsDialog = false }
        )
    }

    // Document Detailed View Overlay
    selectedDocForDetail?.let { doc ->
        DocumentDetailDialog(
            doc = doc,
            viewModel = viewModel,
            onDismiss = { selectedDocForDetail = null },
            onStartCoaching = {
                viewModel.selectCoachingDoc(doc)
                viewModel.selectTab(2)
                selectedDocForDetail = null
            },
            onGenerateStudy = { studyDoc = it; viewModel.generateStudyArtifact(it) },
            onOpenReview = { studyDoc = it }
        )
    }

    studyDoc?.let { doc ->
        StudyLearningScreen(
            document = doc,
            viewModel = viewModel,
            onDismiss = { studyDoc = null; viewModel.clearStudyHtml() }
        )
    }

    if (showAddInsightDialog) {
        ManualAddInsightDialog(
            viewModel = viewModel,
            onDismiss = { showAddInsightDialog = false }
        )
    }
}

// ==========================================
// MANUAL ADD INSIGHT DIALOG
// ==========================================
@Composable
fun ManualAddInsightDialog(
    viewModel: LifeOSViewModel,
    onDismiss: () -> Unit
) {
    var content by remember { mutableStateOf("") }
    var domain by remember { mutableStateOf("Personal Growth") }
    var cognitiveLevel by remember { mutableStateOf("PRINCIPLE") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceInset),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(t("手动创建认知卡片", "Create Insight Card Manually", viewModel), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = com.example.ui.theme.FgColor)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(t("卡片内容", "Card Content", viewModel), color = com.example.ui.theme.MutedColor) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentColor,
                        unfocusedBorderColor = com.example.ui.theme.MutedColor,
                        focusedTextColor = com.example.ui.theme.FgColor,
                        unfocusedTextColor = com.example.ui.theme.FgColor,
                    ),
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(12.dp)

                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = domain,
                    onValueChange = { domain = it },
                    label = { Text(t("领域 (如 Career, Programming)", "Domain", viewModel), color = com.example.ui.theme.MutedColor) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentColor,
                        unfocusedBorderColor = com.example.ui.theme.MutedColor,
                        focusedTextColor = com.example.ui.theme.FgColor,
                        unfocusedTextColor = com.example.ui.theme.FgColor,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)

                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(t("认知层级", "Cognitive Level", viewModel), color = com.example.ui.theme.Fg2Color, fontSize = 14.sp)
                val levels = listOf("FACT", "INSIGHT", "PRINCIPLE", "MODEL")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    items(levels) { level ->
                        FilterChip(
                            selected = cognitiveLevel == level,
                            onClick = { cognitiveLevel = level },
                            label = { Text(level) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentColor,
                                selectedLabelColor = com.example.ui.theme.FgColor,
                                labelColor = com.example.ui.theme.MutedColor
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(t("取消", "Cancel", viewModel), color = com.example.ui.theme.MutedColor)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Button(
                        onClick = {
                            if (content.isNotBlank() && domain.isNotBlank()) {
                                viewModel.manualAddInsight(content, domain, cognitiveLevel)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentColor, contentColor = com.example.ui.theme.SurfaceColor)
                    ) {
                        Text(t("保存", "Save", viewModel), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 1. DASHBOARD / INBOX (00-INBOX)
// ==========================================
@Composable
fun DashboardScreen(
    viewModel: LifeOSViewModel,
    documents: List<DocumentEntity>,
    onDocClick: (DocumentEntity) -> Unit,
    onSettingsClick: () -> Unit
) {
    val dailyAdvice by viewModel.dailyAdvice.collectAsStateWithLifecycle()
    val isGeneratingAdvice by viewModel.isGeneratingAdvice.collectAsStateWithLifecycle()
    var quickNoteText by remember { mutableStateOf("") }
    var isAdviceExpanded by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Futuristic Gradient Header -> Daily Advisor Panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .neumorphicRaised(20.dp)
                .background(SurfaceColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Dashboard,
                            contentDescription = "Logo",
                            tint = AccentColor,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = t("智能心智顾问", "Mindful Daily Advisor", viewModel),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = com.example.ui.theme.FgColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { viewModel.generateDailyAdvice(force = true) },
                            enabled = !isGeneratingAdvice,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = if (isGeneratingAdvice) com.example.ui.theme.MutedColor else com.example.ui.theme.Fg2Color)
                        }
                        IconButton(
                            onClick = { isAdviceExpanded = !isAdviceExpanded },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                if (isAdviceExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, 
                                contentDescription = "Toggle", 
                                tint = com.example.ui.theme.Fg2Color
                            )
                        }
                        val currentLang by viewModel.uiLanguage.collectAsStateWithLifecycle()
                        IconButton(
                            onClick = {
                                val nextLang = if (currentLang == "English") "中文" else "English"
                                viewModel.setUiLanguage(nextLang)
                            },
                            modifier = Modifier.testTag("language_quick_toggle").size(36.dp)
                        ) {
                            Text(
                                text = if (currentLang == "English") "🇺🇸" else "🇨🇳",
                                fontSize = 18.sp
                            )
                        }
                        IconButton(
                            onClick = onSettingsClick,
                            modifier = Modifier.testTag("api_settings_button").size(36.dp)
                        ) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = AccentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
                
                AnimatedVisibility(visible = isAdviceExpanded) {
                    Column {
                        Spacer(modifier = Modifier.height(10.dp))
                        if (isGeneratingAdvice) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = AccentColor)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = t("心智顾问正在生成建议与思考...", "Daily Advisor is synthesizing advice...", viewModel),
                                    fontSize = 14.sp,
                                    color = com.example.ui.theme.Fg2Color,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        } else if (dailyAdvice != null) {
                            MarkdownText(
                                markdown = dailyAdvice!!,
                                textColor = com.example.ui.theme.Fg2Color,
                                fontSize = 13.sp
                            )
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = t("点击下方按钮，顾问将根据您的第二大脑和近期知识，手动生成专属的心智训练建议。", "Click below and our AI advisor will analyze your Second Brain and recent insights to manually generate your mindful training recommendations.", viewModel),
                                    fontSize = 13.sp,
                                    color = com.example.ui.theme.MutedColor,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { viewModel.generateDailyAdvice(force = true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentColor),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Icon(Icons.Default.Psychology, contentDescription = "Brain", modifier = Modifier.size(18.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = t("生成今日心智建议", "Generate Mindful Advice", viewModel), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Note / Flash Note Input
        OutlinedTextField(
            value = quickNoteText,
            onValueChange = { quickNoteText = it },
            placeholder = { Text(t("记录闪念、灵感或想法...", "Quick note or flash thought...", viewModel), color = com.example.ui.theme.MutedColor) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentColor,
                unfocusedBorderColor = com.example.ui.theme.MutedColor.copy(alpha = 0.5f),
                focusedTextColor = com.example.ui.theme.FgColor,
                unfocusedTextColor = com.example.ui.theme.FgColor,
            ),
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                IconButton(onClick = {
                    if (quickNoteText.isNotBlank()) {
                        viewModel.addFlashNote(quickNoteText)
                        quickNoteText = ""
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Save Quick Note", tint = AccentColor)
                }
            }

        )
        Text(
            text = "${t("收件箱与文档", "Inbox & Documents", viewModel)} (${documents.size})",
            color = com.example.ui.theme.FgColor,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(vertical = 12.dp)

        )
        if (documents.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        Icons.Default.Book,
                        contentDescription = "Empty",
                        tint = com.example.ui.theme.MutedColor,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = t("暂无导入文档", "No Imported Documents", viewModel),
                        color = com.example.ui.theme.MutedColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = t("点击右下角的 '+' 按钮，粘贴或上传您的第一个学习文档开始导师计划吧！", "Click the '+' button in the bottom-right corner to upload your first study document to start your mentoring plan!", viewModel),
                        color = com.example.ui.theme.MutedColor.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(documents) { doc ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDocClick(doc) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = doc.title,
                                    color = com.example.ui.theme.FgColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                BadgeContainer(
                                    text = if (doc.isFlashNote) t("闪念", "Flash Note", viewModel) else doc.cognitiveLevel,
                                    color = if (doc.isFlashNote) com.example.ui.theme.MutedColor else when (doc.cognitiveLevel.uppercase()) {
                                        "FACT" -> Color(0xFF29B6F6)
                                        "INSIGHT" -> AccentColor
                                        "PRINCIPLE" -> AccentColor
                                        "MODEL" -> EmeraldAccent
                                        else -> AccentColor
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (doc.isFlashNote) doc.content else doc.summary,
                                color = com.example.ui.theme.MutedColor,
                                fontSize = 13.sp,
                                maxLines = if (doc.isFlashNote) 4 else 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 18.sp

                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (doc.isFlashNote) {
                                    val isExtracting by viewModel.isExtractingFlashNote.collectAsStateWithLifecycle()
                                    Button(
                                        onClick = { viewModel.extractFlashNote(doc.id) },
                                        enabled = !isExtracting,
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentColor),
                                        modifier = Modifier.height(36.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isExtracting) t("提炼中...", "Extracting...", viewModel) else t("AI 提炼", "AI Extract", viewModel), fontSize = 12.sp)
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .clickable {
                                                viewModel.selectCoachingDoc(doc)
                                                viewModel.selectTab(2)
                                            }
                                            .background(AccentColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                    Icon(Icons.Default.School, contentDescription = "Coaching", tint = AccentColor, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = t("💬 AI导师辅导", "💬 AI Coach", viewModel),
                                        color = AccentColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                }
                                Text(
                                    text = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(doc.createdAt)),
                                    fontSize = 11.sp,
                                    color = com.example.ui.theme.MutedColor.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeContainer(text: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
.padding(horizontal = 8.dp, vertical = 2.dp)
) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun DomainTag(name: String) {
    Box(
        modifier = Modifier
            .background(com.example.ui.theme.FgColor.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
.padding(horizontal = 6.dp, vertical = 2.dp)
) {
        Text(
            text = name,
            color = com.example.ui.theme.Fg2Color,
            fontSize = 11.sp
        )
    }
}

// ==========================================
// DOCUMENT UPLOAD / EXTRACTION DIALOG
// ==========================================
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

    Dialog(onDismissRequest = { if (state !is UploadState.Processing) onDismiss() }) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceInset),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = t("导入并提炼知识", "Import & Distill Knowledge", viewModel),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = com.example.ui.theme.FgColor,
                    modifier = Modifier.padding(bottom = 16.dp)

                )
                if (state is UploadState.Processing) {
                    CircularProgressIndicator(color = AccentColor, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(t("AI正在分析、提取四层认知架构...", "AI is analyzing and extracting cognitive architecture...", viewModel), color = com.example.ui.theme.FgColor, fontSize = 14.sp)
                    Text(t("这通常需要10-20秒时间", "This usually takes 10-20 seconds", viewModel), color = com.example.ui.theme.MutedColor, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                } else {
                    // Document File Picker Section
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val scope = rememberCoroutineScope()
                    var isExtracting by remember { mutableStateOf(false) }
                    var extractionError by remember { mutableStateOf("") }
                    var extractionSuccess by remember { mutableStateOf("") }

                    val filePickerLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.GetContent()
                    )
                    { uri: Uri? ->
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
                                        uriString.endsWith(".pdf") || mimeType.contains("pdf") -> {
                                            DocumentParser.extractTextFromPdf(context, selectedUri)
                                        }
                                        uriString.endsWith(".docx") || mimeType.contains("officedocument.wordprocessingml") -> {
                                            DocumentParser.extractTextFromDocx(context, selectedUri)
                                        }
                                        uriString.endsWith(".txt") || mimeType.contains("text/plain") -> {
                                            contentResolver.openInputStream(selectedUri)?.use { it.bufferedReader().readText() } ?: ""
                                        }
                                        else -> {
                                            // Try reading as text as fallback, or parsing docx/pdf if named similarly
                                            try {
                                                contentResolver.openInputStream(selectedUri)?.use { it.bufferedReader().readText() } ?: ""
                                            } catch (e: Exception) {
                                                throw Exception(if (viewModel.uiLanguage.value == "English") "Unsupported format. Please import PDF, Word (.docx) or TXT files." else "不支持的文件格式。请导入 PDF, Word (.docx) 或 TXT 文本文件。")
                                            }
                                        }
                                    }
                                    
                                    if (extractedText.isBlank()) {
                                        throw Exception(if (viewModel.uiLanguage.value == "English") "Could not extract any text from this file." else "未能从该文件中提取到任何文字。")
                                    }
                                    
                                    content = extractedText
                                    extractionSuccess = if (viewModel.uiLanguage.value == "English") "File [${fileName}] parsed successfully!" else "文件 [${fileName}] 提取成功！已自动填充标题与正文。"
                                } catch (e: Exception) {
                                    extractionError = e.localizedMessage ?: "File parse error"
                                } finally {
                                    isExtracting = false
                                }
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .clickable(enabled = !isExtracting) {
                                filePickerLauncher.launch("*/*")
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (isExtracting) {
                                CircularProgressIndicator(
                                    color = AccentColor,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = t("正在智能提取文档内容...", "Extracting document content...", viewModel),
                                    color = com.example.ui.theme.Fg2Color,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = "Upload Document",
                                    tint = AccentColor,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = t("📥 导入 PDF / Word (.docx) / TXT 文档", "📥 Import PDF / Word (.docx) / TXT Document", viewModel),
                                    color = com.example.ui.theme.FgColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = t("支持自动识别标题并提取全文，可省去手动输入", "Auto-extracts text, saving manual copy-pasting", viewModel),
                                    color = com.example.ui.theme.MutedColor,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }

                    // Display status / message from file extraction
                    if (extractionError.isNotEmpty()) {
                        Text(
                            text = extractionError,
                            color = Color.Red,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                    if (extractionSuccess.isNotEmpty()) {
                        Text(
                            text = extractionSuccess,
                            color = Color.Green,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(t("文档标题 (e.g. 机器学习核心原理)", "Document Title (e.g. Feynman Technique)", viewModel)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentColor,
                            unfocusedBorderColor = com.example.ui.theme.MutedColor,
                            focusedLabelColor = AccentColor,
                            unfocusedLabelColor = com.example.ui.theme.MutedColor,
                            focusedTextColor = com.example.ui.theme.FgColor,
                            unfocusedTextColor = com.example.ui.theme.FgColor,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("add_doc_title")

                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text(t("文档内容 (直接粘贴或输入正文)", "Document Content (Paste or write text)", viewModel)) },
                        minLines = 6,
                        maxLines = 8,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentColor,
                            unfocusedBorderColor = com.example.ui.theme.MutedColor,
                            focusedLabelColor = AccentColor,
                            unfocusedLabelColor = com.example.ui.theme.MutedColor,
                            focusedTextColor = com.example.ui.theme.FgColor,
                            unfocusedTextColor = com.example.ui.theme.FgColor,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("add_doc_content")

                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Document/Note Language Picker Column
                    Text(
                        text = t("选择文档或笔记提炼语言 (默认不填为中文):", "Distill Document in Language (Defaults to Chinese):", viewModel),
                        color = com.example.ui.theme.Fg2Color,
                        fontSize = 11.sp,
                        modifier = Modifier.align(Alignment.Start).padding(bottom = 4.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        listOf("中文", "English").forEach { lang ->
                            val isSelected = docLanguage == lang
                            FilterChip(
                                selected = isSelected,
                                onClick = { docLanguage = lang },
                                label = { Text(lang, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentColor,
                                    selectedLabelColor = com.example.ui.theme.SurfaceColor,
                                    containerColor = SurfaceColor,
                                    labelColor = com.example.ui.theme.MutedColor
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    if (state is UploadState.Error) {
                        Text(
                            text = (state as UploadState.Error).message,
                            color = Color.Red,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    } else if (state is UploadState.Success) {
                        Text(
                            text = t("提取成功！已录入大脑和每日实操。", "Extraction successful! Registered into Second Brain and reviews.", viewModel),
                            color = Color.Green,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = com.example.ui.theme.MutedColor)) {
                            Text(t("取消", "Cancel", viewModel))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.addDocument(title, content, language = docLanguage, sourceUri = sourceUri, sourceMimeType = sourceMimeType)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentColor, contentColor = com.example.ui.theme.SurfaceColor),
                            modifier = Modifier.testTag("submit_doc_button")
                        ) {
                            Text(t("开始AI提炼", "Start AI Extraction", viewModel), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// DOCUMENT DETAIL AND KEY CARDS DIALOG
// ==========================================
@Composable
fun DocumentDetailDialog(
    doc: DocumentEntity,
    viewModel: LifeOSViewModel,
    onDismiss: () -> Unit,
    onStartCoaching: () -> Unit,
    onGenerateStudy: (DocumentEntity) -> Unit,
    onOpenReview: (DocumentEntity) -> Unit
) {
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val activeDomains by viewModel.activeLifeDomains.collectAsStateWithLifecycle()
    val studyState by viewModel.studyGeneration.collectAsStateWithLifecycle()
    val studyArtifact by viewModel.observeStudyArtifact(doc.id).collectAsStateWithLifecycle()
    val latestDoc = remember(documents, doc) { documents.firstOrNull { it.id == doc.id } ?: doc }
    val effectiveDoc = remember(latestDoc, studyArtifact) {
        val artifact = studyArtifact
        if (latestDoc.sourceAttachmentPath != null || artifact == null) latestDoc
        else latestDoc.copy(
            sourceAttachmentPath = artifact.sourceAttachmentPath,
            sourceMimeType = latestDoc.sourceMimeType ?: "application/octet-stream",
            sourceSha256 = latestDoc.sourceSha256 ?: artifact.sourceDigest
        )
    }
    val docInsights = insights.filter { it.documentId == doc.id }
    var showDomainEditor by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    val docTerms = remember(doc.terminologyJson) {
        if (doc.terminologyJson.isNullOrBlank()) {
            emptyList<com.example.api.ExtractedTerminology>()
        } else {
            try {
                val type = com.squareup.moshi.Types.newParameterizedType(List::class.java, com.example.api.ExtractedTerminology::class.java)
                val adapter = com.squareup.moshi.Moshi.Builder()
                    .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
                    .build()
                    .adapter<List<com.example.api.ExtractedTerminology>>(type)
                adapter.fromJson(doc.terminologyJson) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceInset),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxSize()
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = com.example.ui.theme.FgColor)
                    }
                    Text(
                        text = t("文档精要与卡片", "Document Essentials & Cards", viewModel),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.Fg2Color
                    )
                    IconButton(onClick = {
                        showDeleteConfirmation = true
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.8f))
                    }
                }

                Divider(color = com.example.ui.theme.FgColor.copy(alpha = 0.06f), modifier = Modifier.padding(vertical = 8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        Text(text = latestDoc.title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = com.example.ui.theme.FgColor)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BadgeContainer(text = latestDoc.cognitiveLevel, color = AccentColor)
                            latestDoc.domains.split(",").forEach { domain ->
                                if (domain.trim().isNotEmpty()) {
                                    DomainTag(name = domain.trim())
                                }
                            }
                            IconButton(
                                onClick = { showDomainEditor = true },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "编辑主要和次要领域",
                                    tint = AccentColor
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(t("💡 AI提炼摘要", "💡 AI Extracted Summary", viewModel), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentColor)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = latestDoc.summary, fontSize = 13.sp, color = com.example.ui.theme.Fg2Color, lineHeight = 18.sp)
                                
                                if (!doc.coreDebates.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(t("⚔️ 核心冲突点", "⚔️ Core Debates", viewModel), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFA726))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = doc.coreDebates, fontSize = 13.sp, color = com.example.ui.theme.Fg2Color, lineHeight = 18.sp)
                                }
                                
                                if (!doc.actionableSteps.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(t("🚀 行动指南", "🚀 Actionable Steps", viewModel), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF66BB6A))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = doc.actionableSteps, fontSize = 13.sp, color = com.example.ui.theme.Fg2Color, lineHeight = 18.sp)
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "${t("已提取的认知卡片", "Extracted Cognitive Cards", viewModel)} (${docInsights.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.FgColor,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    if (docInsights.isEmpty()) {
                        item {
                            Text(t("未提取到子卡片", "No sub-cards extracted", viewModel), color = com.example.ui.theme.MutedColor, fontSize = 12.sp)
                        }
                    } else {
                        items(docInsights) { insight ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            BadgeContainer(
                                                text = insight.cognitiveLevel,
                                                color = when (insight.cognitiveLevel.uppercase()) {
                                                    "FACT" -> Color(0xFF29B6F6)
                                                    "INSIGHT" -> AccentColor
                                                    "PRINCIPLE" -> AccentColor
                                                    "MODEL" -> EmeraldAccent
                                                    else -> AccentColor
                                                 }
                                            )
                                            if (insight.isConfirmed) {
                                                BadgeContainer(text = t("正式原则", "Official Principle", viewModel), color = EmeraldAccent)
                                            } else {
                                                BadgeContainer(text = t("候选认知", "Candidate Cognitive", viewModel), color = com.example.ui.theme.MutedColor)
                                            }
                                        }
                                        Text(
                                            text = "${t("置信度: ", "Confidence: ", viewModel)}${(insight.confidence * 100).toInt()}%",
                                            fontSize = 11.sp,
                                            color = com.example.ui.theme.Fg2Color.copy(alpha = 0.8f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(text = insight.content, fontSize = 13.sp, color = com.example.ui.theme.FgColor, lineHeight = 18.sp)

                                    if (!insight.isConfirmed && insight.cognitiveLevel.uppercase() == "PRINCIPLE") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = { viewModel.confirmInsight(insight) },
                                            colors = ButtonDefaults.buttonColors(containerColor = AccentColor),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            modifier = Modifier.align(Alignment.End).height(32.dp)
                                        ) {
                                            Text(t("晋升为正式原则", "Promote to Principle", viewModel), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (docTerms.isNotEmpty()) {
                        item {
                            Text(
                                text = "${t("📖 提炼核心术语词典", "📖 Core Terminology Glossary", viewModel)} (${docTerms.size})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = com.example.ui.theme.FgColor,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }

                        items(docTerms) { term ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = term.term,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentColor
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = term.definition,
                                        fontSize = 13.sp,
                                        color = com.example.ui.theme.Fg2Color,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = t("原始备份正文", "Original Raw Backup Content", viewModel),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.FgColor,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = doc.content,
                                fontSize = 12.sp,
                                color = com.example.ui.theme.MutedColor,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onStartCoaching,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentColor, contentColor = com.example.ui.theme.SurfaceColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.School, contentDescription = "Coach", tint = com.example.ui.theme.SurfaceColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(t("开始AI导师对话实操训练", "Start AI Mentor Dialogue Practice", viewModel), fontWeight = FontWeight.ExtraBold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onGenerateStudy(effectiveDoc) },
                        enabled = effectiveDoc.sourceAttachmentPath != null && studyState !is StudyGenerationState.Running,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                    ) {
                        Icon(Icons.Default.AccountTree, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("生成思维导图助学", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { onOpenReview(effectiveDoc) },
                        enabled = effectiveDoc.sourceAttachmentPath != null,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("打开复习页面", fontSize = 12.sp)
                    }
                }
                if (effectiveDoc.sourceAttachmentPath == null) {
                    Text(
                        "原始资料未保存，请重新导入 PDF、DOCX 或 TXT 后生成完整助学内容。现有摘要不会冒充原资料。",
                        color = DangerColor,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                when (val state = studyState) {
                    is StudyGenerationState.Running -> {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(progress = { state.progress / 100f }, modifier = Modifier.fillMaxWidth())
                        Text(state.stage, color = MutedColor, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                    is StudyGenerationState.Error -> Text(state.message, color = DangerColor, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                    else -> Unit
                }
            }
        }
    }

    if (showDomainEditor) {
        DomainAssignmentDialog(
            itemTitle = latestDoc.title,
            domains = activeDomains,
            primaryDomainId = latestDoc.primaryDomainId,
            secondaryDomainIds = latestDoc.secondaryDomainIds.toDomainIdList(),
            onDismiss = { showDomainEditor = false },
            onSave = { primary, secondary ->
                viewModel.updateDomains("DOCUMENT", latestDoc.id, primary, secondary)
            }
        )
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text(t("彻底删除笔记？", "Permanently delete note?", viewModel)) },
            text = {
                Text(
                    t(
                        "将删除本地 Markdown，以及由此笔记提取的认知、行动、习惯、关系、对话和工作区引用。此操作不可恢复。",
                        "This deletes the local Markdown and all extracted insights, actions, habits, links, chats, and workspace references. This cannot be undone.",
                        viewModel
                    ),
                    color = MutedColor
                )
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text(t("取消", "Cancel", viewModel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteDocument(doc)
                        showDeleteConfirmation = false
                        onDismiss()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = DangerColor)
                ) { Text(t("彻底删除", "Delete permanently", viewModel)) }
            }
        )
    }
}

@Composable
private fun StudyLearningScreen(
    document: DocumentEntity,
    viewModel: LifeOSViewModel,
    onDismiss: () -> Unit
) {
    val artifactFlow = remember(document.id) { viewModel.observeStudyArtifact(document.id) }
    val artifact by artifactFlow.collectAsStateWithLifecycle()
    val generation by viewModel.studyGeneration.collectAsStateWithLifecycle()
    val html by viewModel.studyHtml.collectAsStateWithLifecycle()
    var tab by rememberSaveable(document.id) { mutableIntStateOf(0) }
    var studyWebView by remember(document.id) { mutableStateOf<WebView?>(null) }
    val sourcePath = document.sourceAttachmentPath ?: artifact?.sourceAttachmentPath

    LaunchedEffect(artifact?.status, artifact?.mindmapMarkdownPath, artifact?.reviewHtmlPath) {
        artifact?.let(viewModel::loadStudyHtml)
    }

    LaunchedEffect(tab, html, studyWebView) {
        if (tab <= 1 && html != null) {
            delay(220)
            val mode = if (tab == 0) "map" else "review"
            studyWebView?.evaluateJavascript("if(window.setMode){setMode('$mode')}", null)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = SurfaceInset) {
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回") }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(document.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("原资料驱动学习页", color = MutedColor, fontSize = 10.sp)
                    }
                    artifact?.let {
                        val isReady = it.status == "ready"
                        Text(
                            if (isReady) "覆盖率 ${it.coveragePercent}%" else "结构校验失败",
                            color = if (isReady && it.coveragePercent == 100) EmeraldAccent else DangerColor,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(
                        onClick = { viewModel.generateStudyArtifact(document) },
                        enabled = generation !is StudyGenerationState.Running
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "重新生成思维导图")
                    }
                }
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                    listOf("思维导图", "复习页面", "来源").forEachIndexed { index, label ->
                        SegmentedButton(selected = tab == index, onClick = { tab = index }, shape = SegmentedButtonDefaults.itemShape(index, 3)) { Text(label, fontSize = 11.sp) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                when {
                    sourcePath == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("原始资料未保存，请重新导入后生成", color = DangerColor)
                    }
                    generation is StudyGenerationState.Running && artifact?.status != "ready" -> {
                        val state = generation as StudyGenerationState.Running
                        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                            LinearProgressIndicator(progress = { state.progress / 100f }, modifier = Modifier.fillMaxWidth())
                            Text(state.stage, modifier = Modifier.padding(top = 12.dp), color = Fg2Color)
                        }
                    }
                    html == null -> Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("尚未生成完整学习产物", color = MutedColor)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { viewModel.generateStudyArtifact(document) }) { Text("生成思维导图助学") }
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
                                   setBackgroundColor(android.graphics.Color.TRANSPARENT)
                            }
                        },
                          update = { webView ->
                              val content = html.orEmpty()
                              if (webView.tag != content.hashCode()) {
                                   webView.tag = content.hashCode()
                                   webView.loadDataWithBaseURL("file:///android_asset/study/", content, "text/html", "utf-8", null)
                               }
                               webView.postDelayed({
                                 val mode = if (tab == 0) "map" else "review"
                                 webView.evaluateJavascript("if(window.setMode){setMode('$mode')}", null)
                             }, 180)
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
                        val source = remember(html) { Regex("const md=`(.*?)`;", RegexOption.DOT_MATCHES_ALL).find(html.orEmpty())?.groupValues?.getOrNull(1).orEmpty() }
                        SelectionContainer { Text(source, modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), fontFamily = FontFamily.Monospace, fontSize = 11.sp) }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. SECOND BRAIN (KNOWLEDGE KNOWLEDGE-HUB)
// ==========================================
@Composable
fun SecondBrainScreen(
    viewModel: LifeOSViewModel,
    onDocClick: (DocumentEntity) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDomain by viewModel.selectedDomain.collectAsStateWithLifecycle()
    val selectedCognitiveLevel by viewModel.selectedCognitiveLevel.collectAsStateWithLifecycle()
    val filteredInsights by viewModel.filteredInsights.collectAsStateWithLifecycle()

    val documents by viewModel.documents.collectAsStateWithLifecycle()

    val domains = listOf("All", "Programming", "Career", "Wealth", "Emotional", "Health", "Fitness", "Relations", "Personal Growth")
    val levels = listOf("All", "FACT", "INSIGHT", "PRINCIPLE", "MODEL")

    var showGraphView by remember { mutableStateOf(false) }
    var showInsightDialog by remember { mutableStateOf<com.example.data.InsightEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t("第二大脑知识系统", "Second Brain Knowledge Hub", viewModel),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = com.example.ui.theme.FgColor,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = t("多维筛选、索引和检索从文档中自动提炼的核心认知与原则体系。", "Retrieve and filter key insights, core concepts, and models extracted from your files.", viewModel),
                    fontSize = 12.sp,
                    color = com.example.ui.theme.MutedColor,
                )
            }
            if (!showGraphView) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text(t("搜索...", "Search...", viewModel), color = com.example.ui.theme.MutedColor, fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = com.example.ui.theme.MutedColor, modifier = Modifier.size(16.dp)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentColor,
                        unfocusedBorderColor = com.example.ui.theme.FgColor.copy(alpha = 0.1f),
                        focusedTextColor = com.example.ui.theme.FgColor,
                        unfocusedTextColor = com.example.ui.theme.FgColor,
                        focusedContainerColor = SurfaceColor,
                        unfocusedContainerColor = SurfaceColor,
                    ),
                    textStyle = TextStyle(fontSize = 12.sp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .width(130.dp)
                        .height(50.dp)
                        .padding(start = 8.dp)
                        .testTag("search_input")
                )
            }
        }

        // Switch Tab row (List View vs Concept Map Graph View)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .background(SurfaceColor)
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = { showGraphView = false },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!showGraphView) AccentColor else Color.Transparent,
                    contentColor = if (!showGraphView) com.example.ui.theme.FgColor else com.example.ui.theme.MutedColor,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(36.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.FilterNone, contentDescription = "List", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(t("认知卡片", "Cognitive Cards", viewModel), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Button(
                onClick = { showGraphView = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (showGraphView) AccentColor else Color.Transparent,
                    contentColor = if (showGraphView) com.example.ui.theme.FgColor else com.example.ui.theme.MutedColor,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(36.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Hub, contentDescription = "Graph", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(t("知识概念图谱", "Concept Map Graph", viewModel), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (showGraphView) {
            ConceptMapScreen(
                viewModel = viewModel,
                onDocClick = onDocClick
            )
        } else {
        // Domain Filters
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
        ) {
            Text(t("领域 Domain:", "Domain:", viewModel), color = com.example.ui.theme.Fg2Color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(domains) { dom ->
                    FilterChip(
                        selected = selectedDomain == dom,
                        onClick = { viewModel.setSelectedDomain(dom) },
                        label = { Text(dom, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentColor,
                            selectedLabelColor = com.example.ui.theme.SurfaceColor,
                            containerColor = SurfaceColor,
                            labelColor = com.example.ui.theme.MutedColor
                        ),
                        border = null,
                        modifier = Modifier.height(28.dp)
                    )
                }
            }
        }

        // Cognitive Level Filters
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
        ) {
            Text(t("层级 Level:", "Level:", viewModel), color = com.example.ui.theme.Fg2Color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(levels) { lvl ->
                    FilterChip(
                        selected = selectedCognitiveLevel == lvl,
                        onClick = { viewModel.setSelectedCognitiveLevel(lvl) },
                        label = { Text(lvl, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentColor,
                            selectedLabelColor = com.example.ui.theme.FgColor,
                            containerColor = SurfaceColor,
                            labelColor = com.example.ui.theme.MutedColor
                        ),
                        border = null,
                        modifier = Modifier.height(28.dp)
                    )
                }
            }
        }

        // Insights list
        Text(
            text = "${t("已筛选提取卡片", "Filtered Cards", viewModel)} (${filteredInsights.size})",
            color = com.example.ui.theme.FgColor,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 6.dp)

        )
        if (filteredInsights.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(t("未找到匹配的卡片", "No matching cards found", viewModel), color = com.example.ui.theme.MutedColor, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredInsights) { card ->
                    val parentDoc = remember(card.documentId, documents) { documents.find { it.id == card.documentId } }
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BadgeContainer(
                                        text = card.cognitiveLevel,
                                        color = when (card.cognitiveLevel.uppercase()) {
                                            "FACT" -> Color(0xFF29B6F6)
                                            "INSIGHT" -> AccentColor
                                            "PRINCIPLE" -> AccentColor
                                            "MODEL" -> EmeraldAccent
                                            else -> AccentColor
                                        }
                                    )
                                    if (card.isConfirmed) {
                                        BadgeContainer(text = t("正式原则", "Official Principle", viewModel), color = EmeraldAccent)
                                    } else {
                                        BadgeContainer(text = t("认知候选", "Candidate Insight", viewModel), color = com.example.ui.theme.MutedColor)
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.deleteInsight(card) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = com.example.ui.theme.MutedColor, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = card.content,
                                color = com.example.ui.theme.FgColor,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.clickable { showInsightDialog = card }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                card.domains.split(",").forEach { dom ->
                                    if (dom.trim().isNotEmpty()) {
                                        DomainTag(name = dom.trim())
                                    }
                                }
                            }

                            if (parentDoc != null || (!card.isConfirmed && card.cognitiveLevel.uppercase() == "PRINCIPLE")) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (parentDoc != null) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${t("来自文档: ", "From Doc: ", viewModel)}《${parentDoc.title}》",
                                                color = com.example.ui.theme.MutedColor,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(
                                                modifier = Modifier
                                                    .clickable {
                                                        viewModel.selectCoachingDoc(parentDoc)
                                                        viewModel.selectTab(2)
                                                    }
                                                    .background(AccentColor.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.School, contentDescription = "Coach", tint = AccentColor, modifier = Modifier.size(10.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(t("💬 AI导师辅导", "💬 AI Mentor Chat", viewModel), fontSize = 10.sp, color = AccentColor, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    if (!card.isConfirmed && card.cognitiveLevel.uppercase() == "PRINCIPLE") {
                                        Button(
                                            onClick = { viewModel.confirmInsight(card) },
                                            colors = ButtonDefaults.buttonColors(containerColor = AccentColor),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                            modifier = Modifier.height(30.dp)
                                        ) {
                                            Text(t("晋升为正式原则", "Promote to Principle", viewModel), fontSize = 11.sp)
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
    }
    
    showInsightDialog?.let { insight ->
        InsightDetailDialog(
            insight = insight,
            viewModel = viewModel,
            onDismiss = { showInsightDialog = null }
        )
    }
}

// ==========================================
// 3. AI COACH & PRACTICE (04-COACHING-SYSTEM)
// ==========================================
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
fun CoachAvatar(modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 40.dp) {
    Box(
        modifier = modifier
            .size(size)
            .background(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(AccentColor, EmeraldAccent)
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.SupportAgent,
            contentDescription = "AI Coach Avatar",
            tint = Color.White,
            modifier = Modifier.fillMaxSize(0.6f)
        )
    }
}

@Composable
fun CoachingScreen(viewModel: LifeOSViewModel) {
    val selectedDoc by viewModel.selectedCoachingDoc.collectAsStateWithLifecycle()
    val chatHistory by viewModel.coachingHistory.collectAsStateWithLifecycle()
    val isResponding by viewModel.isCoachingResponding.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()

    var textInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (selectedDoc == null) {
            Text(
                text = t("AI导师指导与实操训练", "AI Coach Guidance & Practice", viewModel),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = com.example.ui.theme.FgColor,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        Icons.Default.School,
                        contentDescription = "Coach",
                        tint = AccentColor,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = t("选择一个课题开启导师辅导", "Select a Topic to Start Mentoring", viewModel),
                        color = com.example.ui.theme.FgColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = t("请先在收件箱中点击某个文档，并选择 '开始AI导师对话实操训练'。或者，直接从下方已导入课题中选择一个开始：", "Please click a document in the inbox and select 'Start AI Mentor Dialogue Practice', or directly select a topic from the imported list below to begin:", viewModel),
                        color = com.example.ui.theme.MutedColor,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center

                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) {
                        items(documents) { doc ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectCoachingDoc(doc) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(doc.title, color = com.example.ui.theme.FgColor, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Icon(Icons.Default.School, contentDescription = "Go", tint = AccentColor, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val doc = selectedDoc!!
            val otherDocs = documents.filter { it.id != doc.id }

            // Header for Coach
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    CoachAvatar(
                        modifier = Modifier.neumorphicInset(100.dp),
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = t("AI 教练", "AI Coach", viewModel),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FgColor
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(AccentColor, CircleShape))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Online",
                                fontSize = 11.sp,
                                color = MutedColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { viewModel.clearCoachingHistory() },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.Red.copy(alpha = 0.8f)),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(t("重置对话", "Reset Chat", viewModel), fontSize = 11.sp)
                    }

                    // 退出当前文档 (Exit Session)
                    Button(
                        onClick = { viewModel.exitCoachingDoc() },
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceColor),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(t("退出文档", "Exit Session", viewModel), fontSize = 11.sp, color = com.example.ui.theme.FgColor)
                    }
                }
            }

            // Extremely compact, clean banner for active topic
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .background(AccentColor.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.MenuBook, contentDescription = "Book", tint = AccentColor, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${t("当前辅导课题：", "Topic: ", viewModel)}${doc.title}",
                    color = FgColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            if (otherDocs.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    items(otherDocs) { other ->
                        Box(
                            modifier = Modifier
                                .background(com.example.ui.theme.FgColor.copy(alpha = 0.04f), RoundedCornerShape(6.dp))
                                .clickable { viewModel.selectCoachingDoc(other) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = other.title, color = Fg2Color, fontSize = 10.sp)
                        }
                    }
                }
            }

            Divider(color = com.example.ui.theme.FgColor.copy(alpha = 0.05f))

            val listState = rememberLazyListState()

            LaunchedEffect(chatHistory.size, isResponding) {
                if (chatHistory.isNotEmpty()) {
                    val targetIndex = chatHistory.size - 1 + if (isResponding) 1 else 0
                    if (targetIndex >= 0) {
                        listState.animateScrollToItem(targetIndex)
                    }
                }
            }

            // Chat Messages area
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (chatHistory.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = AccentColor.copy(alpha = 0.15f)),
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = t("🧙‍♂️ 导师寄语:", "🧙‍♂️ Mentor's Greeting:", viewModel),
                                    fontWeight = FontWeight.Bold,
                                    color = AccentColor,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = t(
                                        "你好！我已经完全消化了这一篇文档《${doc.title}》。作为你的专属成长导师，我将指导你进行深度吸收、破除认知死角，并开始实操测验。你可以向我提问，或者直接点击下方 [主动实操考核] 按钮，我将给你出一道考题！",
                                        "Hello! I have completely digested the document 《${doc.title}》. As your dedicated growth mentor, I will guide you to deeply absorb it, break through cognitive blind spots, and test your practical application. You can ask me questions, or click [Active Recall Practice] below to request a challenge question!",
                                        viewModel
                                    ),
                                    color = com.example.ui.theme.FgColor,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }

                items(chatHistory) { msg ->
                    val isUser = msg.role == "user"
                    
                    // Parse recommendation blocks
                    val parsed = remember(msg.content) {
                        val cleanText = msg.content
                            .replace(Regex("<recommend_card>[\\s\\S]*?</recommend_card>"), "")
                            .replace(Regex("<recommend_task>[\\s\\S]*?</recommend_task>"), "")
                            .trim()

                        // Extract recommend_card
                        val cardRegex = Regex("<recommend_card>([\\s\\S]*?)</recommend_card>")
                        val cards = cardRegex.findAll(msg.content).mapNotNull { matchResult ->
                            val json = matchResult.groupValues[1].trim()
                            try {
                                val type = extractRecommendationField(json, "type") ?: "INSIGHT"
                                val content = extractRecommendationField(json, "content")
                                val cognitiveLevel = extractRecommendationField(json, "cognitiveLevel") ?: "INSIGHT"
                                val domains = extractRecommendationField(json, "domains") ?: "Personal Growth"
                                
                                if (content != null) {
                                    RecommendedCardItem(type, content, cognitiveLevel, domains)
                                } else null
                            } catch (e: Exception) {
                                null
                            }
                        }.toList()

                        // Extract recommend_task
                        val taskRegex = Regex("<recommend_task>([\\s\\S]*?)</recommend_task>")
                        val tasks = taskRegex.findAll(msg.content).mapNotNull { matchResult ->
                            val json = matchResult.groupValues[1].trim()
                            try {
                                val title = extractRecommendationField(json, "title")
                                val description = extractRecommendationField(json, "description") ?: ""
                                val offsetStr = extractRecommendationField(json, "dueDateOffsetDays") ?: "1"
                                val offset = offsetStr.toIntOrNull() ?: 1
                                if (title != null) {
                                    RecommendedTaskItem(title, description, offset)
                                } else null
                            } catch (e: Exception) {
                                null
                            }
                        }.toList()

                        ParsedCoachingMessage(cleanText, cards, tasks)
                    }

                    val actedMessageIds by viewModel.actedMessageIds.collectAsStateWithLifecycle()
                    val hasActioned = actedMessageIds.contains(msg.id)

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(0.85f),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            if (!isUser) {
                                CoachAvatar(
                                    modifier = Modifier.neumorphicFlat(100.dp),
                                    size = 32.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            
                            val shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isUser) 16.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 16.dp
                            
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .then(if (isUser) Modifier.neumorphicInset(12.dp) else Modifier.neumorphicRaised(12.dp))
                                    .background(SurfaceColor, shape)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    if (isUser) {
                                        Text(
                                            text = parsed.cleanContent,
                                            color = FgColor,
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp
                                        )
                                    } else {
                                        MarkdownText(
                                            markdown = parsed.cleanContent,
                                            textColor = Fg2Color,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Render active suggestion cards if this message contains recommendations and hasn't been actioned yet
                        if (!isUser && !hasActioned && (parsed.cards.isNotEmpty() || parsed.tasks.isNotEmpty())) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .padding(start = 8.dp, end = 8.dp)
                                    .background(SurfaceColor.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.School, contentDescription = "Sugg", tint = AccentColor, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(t("🎯 AI教练捕获的成长建议", "🎯 AI Coaching Recommendation", viewModel), color = AccentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                // Show Cards suggestions
                                parsed.cards.forEach { card ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(com.example.ui.theme.FgColor.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
.padding(8.dp)
) {
                                        Text(
                                            text = "【${t("第二大脑卡片", "Cognitive Card", viewModel)}】[${card.cognitiveLevel}]",
                                            color = AccentColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(card.content, color = com.example.ui.theme.FgColor, fontSize = 12.sp, lineHeight = 16.sp)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text("${t("生活领域: ", "Domains: ", viewModel)}${card.domains}", color = com.example.ui.theme.MutedColor, fontSize = 10.sp)
                                    }
                                }

                                // Show Task suggestions
                                parsed.tasks.forEach { task ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(com.example.ui.theme.FgColor.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
.padding(8.dp)
) {
                                        Text(
                                            text = "【${t("监督行动任务", "Supervision Task", viewModel)}】",
                                            color = AccentColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(task.title, color = com.example.ui.theme.FgColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        if (task.description.isNotEmpty()) {
                                            Text(task.description, color = com.example.ui.theme.Fg2Color, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp))
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text("${t("计划在 ", "Scheduled in ", viewModel)}${task.dueDateOffsetDays}${t(" 天后开始", " days offset", viewModel)}", color = com.example.ui.theme.MutedColor, fontSize = 10.sp)
                                    }
                                }

                                // Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            // Confirm & Add all captured elements
                                            parsed.cards.forEach { card ->
                                                viewModel.insertManualInsight(
                                                    content = card.content,
                                                    domains = card.domains,
                                                    cognitiveLevel = card.cognitiveLevel,
                                                    documentId = msg.documentId
                                                )
                                            }
                                            parsed.tasks.forEach { task ->
                                                viewModel.insertManualLearningTask(
                                                    title = task.title,
                                                    description = task.description,
                                                    linkedDocId = msg.documentId,
                                                    dueDateOffsetDays = task.dueDateOffsetDays
                                                )
                                            }
                                            viewModel.markMessageActioned(msg.id)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentColor),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1.3f).height(32.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text(t("采纳并添加", "Accept & Add", viewModel), fontSize = 11.sp, color = com.example.ui.theme.FgColor, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.markMessageActioned(msg.id)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(32.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text(t("忽略建议", "Ignore", viewModel), fontSize = 11.sp, color = com.example.ui.theme.Fg2Color)
                                    }
                                }
                            }
                        } else if (!isUser && hasActioned && (parsed.cards.isNotEmpty() || parsed.tasks.isNotEmpty())) {
                            // Show a small feedback badge if the suggestions have been processed
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.padding(start = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Done", tint = AccentColor, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(t("已处理该AI捕获的行动建议", "Action suggestion processed", viewModel), color = com.example.ui.theme.MutedColor, fontSize = 10.sp)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                if (isResponding) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(color = AccentColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(t("导师正在阅读你提交的信息并撰写反馈...", "Mentor is reading your message and writing feedback...", viewModel), color = com.example.ui.theme.MutedColor, fontSize = 11.sp)
                        }
                    }
                }
            }


            Spacer(modifier = Modifier.height(10.dp))

            // Chat input box
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .neumorphicInset(24.dp)
                        .background(BgColor)
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {}, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Add", tint = MutedColor)
                        }
                        
                        TextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            placeholder = { Text(t("Type a message...", "Type a message...", viewModel), color = MutedColor, fontSize = 14.5.sp) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            modifier = Modifier.weight(1f),
                            maxLines = 4
                        
                        )
                        IconButton(onClick = {}, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.Mic, contentDescription = "Mic", tint = MutedColor)
                        }
                    }
                }
                
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .neumorphicRaised(24.dp)
                        .background(AccentColor, CircleShape)
                        .clickable {
                            if (textInput.isNotBlank()) {
                                viewModel.sendCoachingMessage(textInput)
                                textInput = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}

// ==========================================
// 4. DAILY SUPERVISION & TASKS (ACTION SYSTEM)
// ==========================================
@Composable
fun DailyTasksScreen(
    viewModel: LifeOSViewModel,
    tasks: List<LearningTaskEntity>
) {
    val checkIn by viewModel.todayCheckIn.collectAsStateWithLifecycle()
    val isCheckInSubmitting by viewModel.isCheckInSubmitting.collectAsStateWithLifecycle()

    var reflectionInput by remember { mutableStateOf("") }

    val completedCount = tasks.filter { it.isCompleted }.size
    val totalCount = tasks.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0.0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Goal Progress Banner
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = t("今日监督与任务实操进度", "Today's Supervision & Practice Progress", viewModel),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = com.example.ui.theme.FgColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = t("将知识转化为实践！每天AI导师都将对你提炼的行动任务进行习惯监督。", "Turn knowledge into practice! Every day, your AI mentor monitors your habits based on your extracted actionable tasks.", viewModel),
                        fontSize = 11.sp,
                        color = com.example.ui.theme.MutedColor

                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${t("任务完成度: ", "Task Completion: ", viewModel)}$completedCount / $totalCount ${t("项", "items", viewModel)}",
                            color = com.example.ui.theme.Fg2Color,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            color = AccentColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = progress,
                        color = AccentColor,
                        trackColor = com.example.ui.theme.FgColor.copy(alpha = 0.1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )
                }
            }
        }

        // Active Tasks section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = t("待办实操学习任务清单", "Pending Practical Learning Tasks", viewModel),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = com.example.ui.theme.FgColor
                )
                BadgeContainer(text = t("每日监督", "Daily Supervision", viewModel), color = AccentColor)
            }
        }

        if (tasks.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                        Text(t("暂无生成的学习任务，导入新文档以产生考核。", "No learning tasks generated yet. Import a new document to generate assessments.", viewModel), color = com.example.ui.theme.MutedColor, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(tasks) { task ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (task.isCompleted) SurfaceColor.copy(alpha = 0.6f) else SurfaceColor,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (task.isCompleted) com.example.ui.theme.FgColor.copy(alpha = 0.02f) else AccentColor.copy(alpha = 0.1f),
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.isCompleted,
                            onCheckedChange = { viewModel.toggleTask(task) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = AccentColor,
                                uncheckedColor = com.example.ui.theme.MutedColor,
                            ),
                            modifier = Modifier.testTag("task_checkbox")

                        )
                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                color = if (task.isCompleted) com.example.ui.theme.MutedColor else com.example.ui.theme.FgColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = task.description,
                                color = if (task.isCompleted) com.example.ui.theme.MutedColor.copy(alpha = 0.7f) else com.example.ui.theme.Fg2Color,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = "Due", tint = EmeraldAccent, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${t("截止时间: ", "Due Date: ", viewModel)}${task.dueDate}",
                                    fontSize = 11.sp,
                                    color = com.example.ui.theme.MutedColor
                                )
                            }
                        }

                        IconButton(onClick = { viewModel.deleteTask(task) }) {
                            Icon(Icons.Default.Close, contentDescription = "Delete", tint = com.example.ui.theme.MutedColor.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Daily reflection / AI Supervision Card
        item {
            Text(
                text = t("每日反思与导师评价监督", "Daily Reflection & Mentor Evaluation", viewModel),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = com.example.ui.theme.FgColor,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceInset),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = t("写下今日学习心得/反思:", "Write down today's learning insights / reflection:", viewModel),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.FgColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (checkIn == null) {
                        OutlinedTextField(
                            value = reflectionInput,
                            onValueChange = { reflectionInput = it },
                            placeholder = { Text(t("写下今天完成了什么，有什么认知收获或执行难点...", "Write what you completed today, cognitive gains, or execution difficulties...", viewModel), color = com.example.ui.theme.MutedColor, fontSize = 13.sp) },
                            minLines = 4,
                            maxLines = 6,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentColor,
                                unfocusedBorderColor = com.example.ui.theme.FgColor.copy(alpha = 0.1f),
                                focusedTextColor = com.example.ui.theme.FgColor,
                                unfocusedTextColor = com.example.ui.theme.FgColor,
                                focusedContainerColor = SurfaceColor,
                                unfocusedContainerColor = SurfaceColor,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("reflection_input")

                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (isCheckInSubmitting) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(color = AccentColor, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(t("正在把您的心得发给AI导师撰写监督评价...", "Sending your insights to AI Mentor for supervision feedback...", viewModel), color = com.example.ui.theme.MutedColor, fontSize = 12.sp)
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (reflectionInput.isNotBlank()) {
                                        viewModel.submitDailyCheckIn(reflectionInput)
                                        reflectionInput = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentColor),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("submit_checkin_button")
                            ) {
                                Text(t("提交心得并获取导师监督反馈", "Submit Insights & Get Mentor Supervision Feedback", viewModel), fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        val currentCheckIn = checkIn!!
                        Text(
                            text = t("我的今日心得: ", "My Today's Insights: ", viewModel),
                            fontWeight = FontWeight.Bold,
                            color = AccentColor,
                            fontSize = 12.sp
                        )
                        Text(
                            text = currentCheckIn.reflectionText,
                            color = com.example.ui.theme.FgColor,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)

                        )
                        Divider(color = com.example.ui.theme.FgColor.copy(alpha = 0.05f))

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = t("🧙‍♂️ 导师监督反馈 report:", "🧙‍♂️ Mentor's Supervision Feedback Report:", viewModel),
                            fontWeight = FontWeight.Bold,
                            color = AccentColor,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = currentCheckIn.coachFeedback,
                            color = com.example.ui.theme.Fg2Color,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// AI API PROVIDERS CONFIGURATION DIALOGS
// ==========================================
@Composable
fun ApiSettingsDialog(
    viewModel: LifeOSViewModel,
    onDismiss: () -> Unit
) {
    val providers by viewModel.apiProviders.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedProviderId.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var providerToEdit by remember { mutableStateOf<com.example.api.ApiProvider?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceInset),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxSize()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = AccentColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(t("AI 接口与模型配置", "AI Connection & Model Config", viewModel), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = com.example.ui.theme.FgColor)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = com.example.ui.theme.MutedColor)
                    }
                }

                Divider(color = com.example.ui.theme.FgColor.copy(alpha = 0.06f), modifier = Modifier.padding(vertical = 10.dp))

                // Language Selection Row
                val uiLanguage by viewModel.uiLanguage.collectAsStateWithLifecycle()
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = t("应用界面语言:", "App UI Language:", viewModel),
                        color = com.example.ui.theme.Fg2Color,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("中文", "English").forEach { lang ->
                            val isSelected = uiLanguage == lang
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.setUiLanguage(lang) },
                                label = { Text(lang, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentColor,
                                    selectedLabelColor = com.example.ui.theme.SurfaceColor,
                                    containerColor = SurfaceColor,
                                    labelColor = com.example.ui.theme.MutedColor
                                )
                            )
                        }
                    }
                }

                Divider(color = com.example.ui.theme.FgColor.copy(alpha = 0.06f), modifier = Modifier.padding(vertical = 8.dp))

                Text(
                    text = t("选择当前使用的 AI 服务商，支持 OpenAI 通用格式 (可在下方添加自定义提供商，输入 Base URL、API 密钥 and 模型名称，例如 DeepSeek、自定义模型代理等)：", "Select the current AI provider (supports OpenAI generic formats. You can add custom providers below with Base URL, API Key, and Model name, such as DeepSeek, custom model proxies, etc.):", viewModel),
                    color = com.example.ui.theme.MutedColor,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(bottom = 12.dp)

                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(providers) { provider ->
                        val isSelected = provider.id == selectedId
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) AccentColor.copy(alpha = 0.12f) else SurfaceColor,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectProvider(provider.id) }
                                .border(
                                    1.dp,
                                    if (isSelected) AccentColor else com.example.ui.theme.FgColor.copy(alpha = 0.04f),
                                    RoundedCornerShape(14.dp)
                                )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { viewModel.selectProvider(provider.id) },
                                            colors = RadioButtonDefaults.colors(selectedColor = AccentColor)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = provider.name,
                                            fontWeight = FontWeight.Bold,
                                            color = com.example.ui.theme.FgColor,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { providerToEdit = provider },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = AccentColor, modifier = Modifier.size(16.dp))
                                        }
                                        if (!provider.isNativeGemini) {
                                            IconButton(
                                                onClick = { viewModel.deleteProvider(provider.id) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "模型: ${provider.model}",
                                    color = com.example.ui.theme.MutedColor,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(start = 38.dp)
                                )
                                Text(
                                    text = "接口: ${provider.baseUrl}",
                                    color = com.example.ui.theme.MutedColor.copy(alpha = 0.8f),
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 38.dp, top = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("add_custom_provider_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("添加自定义 API 提供商", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Add Provider Dialog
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

    // Edit Provider Dialog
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
    provider: com.example.api.ApiProvider?,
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
        if (!url.startsWith("http")) {
            return
        }
        scope.launch {
            isFetchingModels = true
            modelFetchStatus = "正在自动加载模型列表..."
            try {
                val models = viewModel.fetchAvailableModels(url, key)
                if (models.isNotEmpty()) {
                    fetchedModels = models
                    modelFetchStatus = "加载成功！已找到 ${models.size} 个可选模型"
                } else {
                    fetchedModels = emptyList()
                    modelFetchStatus = "未找到可用模型，可能需要完整的 API 密钥。"
                }
            } catch (e: Exception) {
                fetchedModels = emptyList()
                modelFetchStatus = "模型加载失败，请检查 URL 和密钥。"
            } finally {
                isFetchingModels = false
            }
        }
    }

    // Auto-load models on valid URL change (e.g. length > 12) or when API key changes
    LaunchedEffect(baseUrl, apiKey) {
        if (provider?.isNativeGemini == true) {
            fetchedModels = listOf("gemini-2.5-flash", "gemini-2.5-pro", "gemini-1.5-flash", "gemini-1.5-pro")
            modelFetchStatus = "内置 Gemini 模型列表"
        } else if (baseUrl.isNotBlank() && baseUrl.startsWith("http") && baseUrl.length > 12) {
            kotlinx.coroutines.delay(1000)
            loadModels(baseUrl, apiKey)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceInset),
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = if (provider == null) "添加 API 提供商" else "编辑 API 提供商",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = com.example.ui.theme.FgColor,
                    modifier = Modifier.padding(bottom = 12.dp)

                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("服务商名称 (e.g. DeepSeek / Llama)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentColor,
                        unfocusedBorderColor = com.example.ui.theme.MutedColor,
                        focusedLabelColor = AccentColor,
                        unfocusedLabelColor = com.example.ui.theme.MutedColor,
                        focusedTextColor = com.example.ui.theme.FgColor,
                        unfocusedTextColor = com.example.ui.theme.FgColor,
                    ),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("provider_name_input")

                )
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("API 基础 URL (Base URL)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentColor,
                        unfocusedBorderColor = com.example.ui.theme.MutedColor,
                        focusedLabelColor = AccentColor,
                        unfocusedLabelColor = com.example.ui.theme.MutedColor,
                        focusedTextColor = com.example.ui.theme.FgColor,
                        unfocusedTextColor = com.example.ui.theme.FgColor,
                    ),
                    enabled = provider?.isNativeGemini != true,
                    placeholder = { Text("https://api.deepseek.com/v1/") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("provider_url_input")

                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API 密钥 (API Key)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentColor,
                        unfocusedBorderColor = com.example.ui.theme.MutedColor,
                        focusedLabelColor = AccentColor,
                        unfocusedLabelColor = com.example.ui.theme.MutedColor,
                        focusedTextColor = com.example.ui.theme.FgColor,
                        unfocusedTextColor = com.example.ui.theme.FgColor,
                    ),
                    placeholder = { Text("sk-...") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).testTag("provider_key_input")

                )
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                    OutlinedTextField(
                        value = model,
                        onValueChange = { 
                            model = it
                            modelDropdownExpanded = false
                        },
                        label = { Text("模型名称 (Model Name)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentColor,
                            unfocusedBorderColor = com.example.ui.theme.MutedColor,
                            focusedLabelColor = AccentColor,
                            unfocusedLabelColor = com.example.ui.theme.MutedColor,
                            focusedTextColor = com.example.ui.theme.FgColor,
                            unfocusedTextColor = com.example.ui.theme.FgColor,
                        ),
                        placeholder = { Text("deepseek-chat") },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isFetchingModels) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = AccentColor,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                IconButton(onClick = { 
                                    if (fetchedModels.isNotEmpty()) {
                                        modelDropdownExpanded = !modelDropdownExpanded
                                    } else {
                                        loadModels(baseUrl, apiKey)
                                    }
                                }) {
                                    Icon(
                                        imageVector = if (modelDropdownExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                        contentDescription = "选择模型",
                                        tint = AccentColor
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("provider_model_input")

                    )
                    DropdownMenu(
                        expanded = modelDropdownExpanded,
                        onDismissRequest = { modelDropdownExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .background(SurfaceInset)
                    ) {
                        fetchedModels.forEach { modelId ->
                            DropdownMenuItem(
                                text = { Text(modelId, color = com.example.ui.theme.FgColor, fontSize = 13.sp) },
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
                        color = if (modelFetchStatus.contains("失败")) Color.Red.copy(alpha = 0.8f) else AccentColor.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (errorText.isNotEmpty()) {
                    Text(errorText, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(bottom = 10.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = com.example.ui.theme.MutedColor)) {
                        Text("取消")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isBlank() || baseUrl.isBlank() || model.isBlank()) {
                                errorText = "请填写完整配置字段！"
                            } else {
                                onSave(name, baseUrl, apiKey, model)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentColor, contentColor = com.example.ui.theme.SurfaceColor)
                    ) {
                        Text("保存", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
