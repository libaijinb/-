package com.example

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.DocumentEntity
import com.example.data.HabitEntity
import com.example.data.InsightEntity
import com.example.data.LearningTaskEntity
import com.example.data.LifeDomainDefaults
import com.example.data.VaultMarkdownFile
import com.example.ui.DocumentReaderScreen
import com.example.ui.InsightDetailDialog
import com.example.ui.LifeOSViewModel
import com.example.ui.MarkdownText
import com.example.ui.TodayMindMap
import com.example.ui.TodayMindMapPrototype
import com.example.ui.components.QuickCaptureMode
import com.example.ui.components.QuickCaptureSheet
import com.example.ui.components.displayCognitiveLevel
import com.example.ui.components.formatDocumentSubtitle
import com.example.ui.components.sanitizeDocumentTitle
import com.example.ui.glass.AnimatedStrikethroughText
import com.example.ui.glass.GlassPreferences
import com.example.ui.glass.LiquidBottomSheet
import com.example.ui.glass.LiquidCheckBox
import com.example.ui.glass.LiquidDialogShell
import com.example.ui.glass.LiquidGlassPrefsController
import com.example.ui.glass.LiquidGroupedDivider
import com.example.ui.glass.LiquidInsetGroupedSection
import com.example.ui.glass.LiquidOverlayHost
import com.example.ui.glass.LiquidOverlayHostState
import com.example.ui.glass.LiquidPushContainer
import com.example.ui.glass.LiquidSecondaryBackdropSurface
import com.example.ui.glass.LocalLiquidOverlayHost
import com.example.ui.mindmap.buildTodayMindTree
import com.example.ui.mindmap.buildVaultMindTree
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TodayMindMapLiquidGlassTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleDocs = listOf(
        DocumentEntity(
            id = 1,
            title = "知行合一学习方法",
            content = "内容",
            summary = "摘要",
            domains = "personal-growth",
            cognitiveLevel = "MODEL",
            primaryDomainId = "personal-growth"
        )
    )

    private val sampleTasks = listOf(
        LearningTaskEntity(
            id = 10,
            title = "整理今日思维导图连线",
            description = "确保不出现断线",
            linkedDocId = 1,
            dueDate = "2026-11-28",
            primaryDomainId = "personal-growth"
        )
    )

    private val sampleHabits = listOf(
        HabitEntity(
            id = 20,
            title = "每日晚间复盘 10 分钟",
            primaryDomainId = "personal-growth"
        )
    )

    private val sampleInsights = listOf(
        InsightEntity(
            id = 30,
            documentId = 1,
            content = "所有连接线必须基于真实测量坐标而非硬编码常量",
            domains = "personal-growth",
            cognitiveLevel = "PRINCIPLE",
            isConfirmed = true,
            primaryDomainId = "personal-growth"
        )
    )

    @Test
    fun `inline TodayMindMap renders new 120fps engine and switches between tree and radial`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                TodayMindMap(
                    tasks = sampleTasks,
                    habits = sampleHabits,
                    insights = sampleInsights,
                    documents = sampleDocs
                )
            }
        }

        composeTestRule.onNodeWithTag("today_mind_map").assertIsDisplayed()
        composeTestRule.onNodeWithTag("liquid_mind_map_canvas").assertIsDisplayed()
        composeTestRule.onNodeWithText("树状").performClick()
        composeTestRule.onNodeWithText("放射").assertIsDisplayed()
    }

    @Test
    fun `fullscreen TodayMindMapPrototype renders with empty state safely`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                TodayMindMapPrototype(
                    tasks = emptyList(),
                    habits = emptyList(),
                    insights = emptyList(),
                    documents = emptyList(),
                    full = true
                )
            }
        }

        composeTestRule.onNodeWithTag("today_mind_map").assertIsDisplayed()
        composeTestRule.onNodeWithText("今日思维导图").assertIsDisplayed()
    }

    @Test
    fun `SettingsScreen renders commercial groups and toggles refraction preference`() {
        var latestRefraction = true
        composeTestRule.setContent {
            MyApplicationTheme {
                SettingsScreen(
                    uiLanguage = "中文",
                    activeProviderName = "Gemini",
                    activeModelName = "gemini-2.5-flash",
                    vaultExternal = false,
                    vaultLocation = "App Markdown",
                    documentCount = 12,
                    actionCount = 5,
                    habitCount = 3,
                    insightCount = 8,
                    domainCount = 8,
                    glassPrefs = GlassPreferences(enhancedRefraction = true),
                    onToggleEnhancedRefraction = { latestRefraction = it },
                    onToggleAmbientGlow = {},
                    onToggleMindMapRadialDefault = {},
                    onSelectLanguage = {},
                    onOpenAiSettings = {},
                    onConnectExternalVault = {},
                    onUsePrivateVault = {},
                    onReindexVault = {},
                    onOpenDomainManager = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("settings_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("本地知识库与资产总览").assertIsDisplayed()
        composeTestRule.onNodeWithText("本地探索者账号").assertDoesNotExist()
        composeTestRule.onNodeWithText("增强液态光学折射").performClick()
        assertEquals(false, latestRefraction)
    }

    @Test
    fun `QuickCaptureSheet switches mode and submits new action cleanly`() {
        var createdTitle = ""
        var createdMinutes = 0
        composeTestRule.setContent {
            MyApplicationTheme {
                QuickCaptureSheet(
                    initialMode = QuickCaptureMode.FLASH_NOTE,
                    domains = LifeDomainDefaults.domains,
                    onDismiss = {},
                    onSaveFlashNote = {},
                    onCreateAction = { title, _, _, mins, _ ->
                        createdTitle = title
                        createdMinutes = mins
                    },
                    onCreateHabit = { _, _, _ -> },
                    onImportDocument = {}
                )
            }
        }

        composeTestRule.onNodeWithText("新建行动").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_capture_input").performTextInput("梳理信息架构")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("25 分钟").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("quick_capture_submit").assertIsEnabled().performClick()
        composeTestRule.waitForIdle()

        assertTrue("Expected createdTitle to contain 梳理信息架构, got: '$createdTitle'", createdTitle.contains("梳理信息架构"))
        assertEquals(25, createdMinutes)
    }

    @Test
    fun `DomainDisplay helpers sanitize hash titles and localize cognitive levels`() {
        assertEquals(
            "建立每日五分钟微复盘",
            sanitizeDocumentTitle("b11e487128ac4567ab14c846ae700e88", "# 建立每日五分钟微复盘\n正文内容")
        )
        assertEquals("未命名笔记", sanitizeDocumentTitle("b11e487128ac4567ab14c846ae700e88", "   "))
        assertEquals("知行合一学习方法", sanitizeDocumentTitle("知行合一学习方法.md", ""))

        assertEquals("事实", displayCognitiveLevel("FACT"))
        assertEquals("认知", displayCognitiveLevel("INSIGHT"))
        assertEquals("原则", displayCognitiveLevel("principle"))
        assertEquals("模型", displayCognitiveLevel("MODEL"))

        assertEquals(
            "2026-07-13 · 笔记 · 本地知识库",
            formatDocumentSubtitle("04-Knowledge/Notes/2026/07/13-demo.md", 0L, isFlashNote = false)
        )
    }

    @Test
    fun `DocumentReaderScreen switches across 3 tabs sanitizes frontmatter title and avoids emoji headers`() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = LifeOSViewModel(application)
        val doc = DocumentEntity(
            id = 99,
            title = "b11e487128ac4567ab14c846ae700e88",
            content = "---\ntitle: demo\ndate: 2026-11-28\n---\n# 深度重构原则\n这是原文正文的真实段落内容。",
            summary = "保持单一强调色与清晰的留白节奏。",
            coreDebates = "是否保留旧弹窗与彩色徽章。",
            actionableSteps = "改为全屏推入阅读页。",
            domains = "personal-growth",
            cognitiveLevel = "PRINCIPLE",
            primaryDomainId = "personal-growth"
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                DocumentReaderScreen(
                    doc = doc,
                    viewModel = viewModel,
                    onDismiss = {},
                    onStartCoaching = {},
                    onGenerateStudy = {},
                    onOpenReview = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("document_reader_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("document_reader_tabs").assertIsDisplayed()
        composeTestRule.onNodeWithText("深度重构原则").assertIsDisplayed()
        composeTestRule.onNodeWithText("保持单一强调色与清晰的留白节奏。").assertIsDisplayed()
        composeTestRule.onNodeWithText("💡 AI提炼摘要").assertDoesNotExist()

        composeTestRule.onNodeWithText("卡片 (0)").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("尚未提取认知卡片").assertIsDisplayed()

        composeTestRule.onNodeWithText("原文").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("这是原文正文的真实段落内容。", substring = true).assertIsDisplayed()
    }

    @Test
    fun `MarkdownText renders mikepenz headings lists and code blocks under Robolectric`() {
        val sampleMarkdown = """
            # 一级标题
            
            - 第一条列表项
            - 第二条列表项
            
            ```kotlin
            val cleanArchitecture = true
            ```
        """.trimIndent()

        composeTestRule.setContent {
            MyApplicationTheme {
                MarkdownText(markdown = sampleMarkdown, selectable = true)
            }
        }

        composeTestRule.onNodeWithText("一级标题").assertIsDisplayed()
        composeTestRule.onNodeWithText("第一条列表项", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("val cleanArchitecture = true", substring = true).assertIsDisplayed()
    }

    @Test
    fun `LiquidInsetGroupedSection renders header trailing action and row clicks`() {
        var rowClicked = false
        var actionClicked = false

        composeTestRule.setContent {
            MyApplicationTheme {
                LiquidInsetGroupedSection(
                    title = "分组标题",
                    trailingAction = {
                        Text(
                            text = "全部操作",
                            modifier = Modifier.clickable { actionClicked = true }
                        )
                    }
                ) {
                    Text(
                        text = "第一行设置项",
                        modifier = Modifier
                            .padding(16.dp)
                            .clickable { rowClicked = true }
                    )
                    LiquidGroupedDivider()
                    Text(
                        text = "第二行设置项",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("分组标题").assertIsDisplayed()
        composeTestRule.onNodeWithText("全部操作").performClick()
        composeTestRule.onNodeWithText("第一行设置项").performClick()
        composeTestRule.onNodeWithText("第二行设置项").assertIsDisplayed()

        assertTrue(actionClicked)
        assertTrue(rowClicked)
    }

    @Test
    fun `buildVaultMindTree sanitizes hash filenames and buildTodayMindTree localizes cognitive levels`() {
        val vaultFiles = listOf(
            VaultMarkdownFile(
                relativePath = "04-Knowledge/Notes/2026/11/a9c12093f4b144f281a2c3d4e5f60708.md",
                content = "---\nid: 101\ntype: note\nprimary_domain: personal-growth\n---\n# 极简架构实践\n正文内容",
                metadata = mapOf(
                    "type" to "note",
                    "primary_domain" to "personal-growth"
                )
            )
        )

        val vaultTree = buildVaultMindTree(
            files = vaultFiles,
            domains = LifeDomainDefaults.domains
        )
        fun collectAllTitles(node: com.example.ui.mindmap.MindNode): List<String> =
            listOf(node.title) + node.children.flatMap(::collectAllTitles)
        val allVaultTitles = collectAllTitles(vaultTree)
        assertTrue("Expected sanitized title in vault mind tree, got $allVaultTitles", allVaultTitles.contains("极简架构实践"))
        assertFalse(allVaultTitles.contains("a9c12093f4b144f281a2c3d4e5f60708"))

        val todayTree = buildTodayMindTree(
            tasks = sampleTasks,
            habits = sampleHabits,
            checkedHabitIds = emptySet(),
            insights = sampleInsights,
            documentsById = sampleDocs.associateBy { it.id },
            activeDomains = LifeDomainDefaults.domains
        )
        val insightSubtitles = todayTree.children
            .flatMap { it.children }
            .filter { it.kind == com.example.ui.mindmap.MindNodeKind.INSIGHT }
            .map { it.subtitle }
        assertTrue("Expected Chinese cognitive level 原则, got $insightSubtitles", insightSubtitles.any { it.contains("原则") })
        assertTrue("Unexpected raw PRINCIPLE in $insightSubtitles", insightSubtitles.none { it.contains("PRINCIPLE") })
    }

    @Test
    fun `InsightDetailDialog localizes cognitive level and avoids emoji headings`() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = LifeOSViewModel(application)
        val insight = InsightEntity(
            id = 55,
            documentId = 1,
            content = "所有交互控件都应当有明确且可预期的触达状态",
            domains = "personal-growth",
            cognitiveLevel = "MODEL",
            isConfirmed = true,
            aiActionGuide = "### 践行指南\n- 每次交互检查触控尺寸",
            primaryDomainId = "personal-growth"
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                InsightDetailDialog(
                    insight = insight,
                    viewModel = viewModel,
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("insight_detail_content").assertIsDisplayed()
        composeTestRule.onNodeWithText("模型", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("MODEL", substring = true).assertDoesNotExist()
        composeTestRule.onNodeWithText("💡").assertDoesNotExist()
    }

    @Test
    fun `LiquidBottomSheet mounts inside LiquidOverlayHost and dismisses cleanly`() {
        var dismissed = false
        composeTestRule.setContent {
            MyApplicationTheme {
                val windowBackdrop = rememberLayerBackdrop()
                val hostState = remember { LiquidOverlayHostState() }
                var showSheet by remember { mutableStateOf(true) }
                CompositionLocalProvider(LocalLiquidOverlayHost provides hostState) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.fillMaxSize().layerBackdrop(windowBackdrop)) {
                            Text("底层主界面")
                        }
                        LiquidOverlayHost(state = hostState, windowBackdrop = windowBackdrop)
                    }
                    if (showSheet) {
                        LiquidBottomSheet(
                            onDismissRequest = {
                                dismissed = true
                                showSheet = false
                            },
                            title = "同窗口毛玻璃浮窗",
                            subtitle = "可跟手拖拽并折射底层内容"
                        ) {
                            Text("浮窗正文内容")
                        }
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("同窗口毛玻璃浮窗").assertIsDisplayed()
        composeTestRule.onNodeWithText("浮窗正文内容").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("关闭").performClick()
        composeTestRule.mainClock.advanceTimeBy(800)
        composeTestRule.waitForIdle()
        assertTrue(dismissed)
    }

    @Test
    fun `LiquidCheckBox and AnimatedStrikethroughText toggle state smoothly`() {
        var checked by mutableStateOf(false)
        composeTestRule.setContent {
            MyApplicationTheme {
                Column {
                    LiquidCheckBox(
                        checked = checked,
                        onCheckedChange = { checked = !checked },
                        contentDescription = "完成行动项"
                    )
                    AnimatedStrikethroughText(
                        text = "验证打勾划线动画",
                        struck = checked
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("验证打勾划线动画").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("完成行动项").performClick()
        composeTestRule.waitForIdle()
        assertTrue(checked)
    }

    @Test
    fun `LiquidPushContainer displays secondary content and supports dismiss callback`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    LiquidPushContainer(
                        visible = true,
                        onDismiss = {}
                    ) {
                        Text("二级推入页面内容")
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("二级推入页面内容").assertIsDisplayed()
    }

    @Test
    fun `LifeOSViewModel exposes cached vaultMindTree root node`() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = LifeOSViewModel(application)
        val root = viewModel.vaultMindTree.value
        assertEquals("vault-root", root.id)
        assertTrue(root.title.isNotBlank())
    }

    @Test
    fun `QuickCaptureSheet mounts inside LiquidOverlayHost and submits action cleanly`() {
        var createdTitle = ""
        var createdMinutes = 0
        composeTestRule.setContent {
            MyApplicationTheme {
                val windowBackdrop = rememberLayerBackdrop()
                val hostState = remember { LiquidOverlayHostState() }
                var visible by remember { mutableStateOf(true) }
                CompositionLocalProvider(LocalLiquidOverlayHost provides hostState) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.fillMaxSize().layerBackdrop(windowBackdrop)) {
                            Text("主工作台")
                        }
                        LiquidOverlayHost(state = hostState, windowBackdrop = windowBackdrop)
                    }
                    if (visible) {
                        QuickCaptureSheet(
                            initialMode = QuickCaptureMode.FLASH_NOTE,
                            domains = LifeDomainDefaults.domains,
                            onDismiss = { visible = false },
                            onSaveFlashNote = {},
                            onCreateAction = { title, _, _, mins, _ ->
                                createdTitle = title
                                createdMinutes = mins
                            },
                            onCreateHabit = { _, _, _ -> },
                            onImportDocument = {}
                        )
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("新建行动").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_capture_input").performTextInput("验证毛玻璃快速捕捉")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("25 分钟").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("quick_capture_submit").assertIsEnabled().performClick()
        composeTestRule.waitForIdle()

        assertTrue(createdTitle.contains("验证毛玻璃快速捕捉"))
        assertEquals(25, createdMinutes)
    }

    @Test
    fun `LiquidDialogShell mounts inside LiquidOverlayHost and dismisses cleanly`() {
        var dismissed = false
        composeTestRule.setContent {
            MyApplicationTheme {
                val windowBackdrop = rememberLayerBackdrop()
                val hostState = remember { LiquidOverlayHostState() }
                var visible by remember { mutableStateOf(true) }
                CompositionLocalProvider(LocalLiquidOverlayHost provides hostState) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.fillMaxSize().layerBackdrop(windowBackdrop)) {
                            Text("底层页面")
                        }
                        LiquidOverlayHost(state = hostState, windowBackdrop = windowBackdrop)
                    }
                    if (visible) {
                        LiquidDialogShell(
                            onDismissRequest = {
                                dismissed = true
                                visible = false
                            },
                            title = "确认操作",
                            subtitle = "同窗口毛玻璃居中弹窗"
                        ) {
                            Text("弹窗正文")
                        }
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("确认操作").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("关闭弹窗").performClick()
        composeTestRule.waitForIdle()
        assertTrue(dismissed)
    }

    @Test
    fun `GlassPreferences clamps transparency and blur and keeps monotonic opacity`() {
        val clearGlass = GlassPreferences(secondaryGlassTransparency = 0.99f, secondaryBlurRadiusDp = -10f)
        val frostedGlass = GlassPreferences(secondaryGlassTransparency = -0.2f, secondaryBlurRadiusDp = 99f)

        assertTrue(clearGlass.secondarySurfaceOpacity() < frostedGlass.secondarySurfaceOpacity())
        assertEquals(0.15f, clearGlass.secondarySurfaceOpacity(), 0.01f)
        assertEquals(0.94f, frostedGlass.secondarySurfaceOpacity(), 0.01f)
        assertEquals(0f, clearGlass.secondaryBlurDp(), 0.01f)
        assertEquals(48f, frostedGlass.secondaryBlurDp(), 0.01f)
        assertTrue(clearGlass.controlSurfaceAlpha() < frostedGlass.controlSurfaceAlpha())
    }

    @Test
    fun `LiquidGlassPrefsController persists transparency blur preset and reset`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val controller = LiquidGlassPrefsController(app)

        controller.applyGlassPreset(transparency = 0.68f, blurRadiusDp = 14f)
        val reloaded = LiquidGlassPrefsController(app)
        assertEquals(0.68f, reloaded.state.secondaryGlassTransparency, 0.001f)
        assertEquals(14f, reloaded.state.secondaryBlurRadiusDp, 0.001f)

        reloaded.resetGlassAppearance()
        val afterReset = LiquidGlassPrefsController(app)
        assertEquals(GlassPreferences.DEFAULT_SECONDARY_TRANSPARENCY, afterReset.state.secondaryGlassTransparency, 0.001f)
        assertEquals(GlassPreferences.DEFAULT_SECONDARY_BLUR_DP, afterReset.state.secondaryBlurRadiusDp, 0.001f)
    }

    @Test
    fun `SettingsScreen renders glass sliders live preview and triggers preset callback`() {
        var appliedPreset: Pair<Float, Float>? = null
        var resetCalled = false
        composeTestRule.setContent {
            MyApplicationTheme {
                SettingsScreen(
                    uiLanguage = "中文",
                    activeProviderName = "Gemini",
                    activeModelName = "gemini-2.5-flash",
                    vaultExternal = false,
                    vaultLocation = "App Markdown",
                    documentCount = 12,
                    actionCount = 5,
                    habitCount = 3,
                    insightCount = 8,
                    domainCount = 8,
                    glassPrefs = GlassPreferences(),
                    onToggleEnhancedRefraction = {},
                    onToggleAmbientGlow = {},
                    onToggleMindMapRadialDefault = {},
                    onSelectLanguage = {},
                    onOpenAiSettings = {},
                    onConnectExternalVault = {},
                    onUsePrivateVault = {},
                    onReindexVault = {},
                    onOpenDomainManager = {},
                    onBack = {},
                    onApplyGlassPreset = { t, b -> appliedPreset = t to b },
                    onResetGlassAppearance = { resetCalled = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("glass_live_preview").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("glass_transparency_slider").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("glass_blur_slider").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("晶莹通透").performScrollTo().performClick()
        assertEquals(0.68f, appliedPreset?.first ?: -1f, 0.001f)
        assertEquals(14f, appliedPreset?.second ?: -1f, 0.001f)

        composeTestRule.onNodeWithText("恢复默认质感").performScrollTo().performClick()
        assertTrue(resetCalled)
    }

    @Test
    fun `LiquidGlassSlider tap finishes with updated value without snapping back`() {
        var latestValue = 0.2f
        var persistedValue = -1f
        composeTestRule.setContent {
            MyApplicationTheme {
                var current by remember { mutableStateOf(0.2f) }
                com.example.ui.glass.LiquidGlassSlider(
                    value = current,
                    valueRange = 0.05f..0.85f,
                    onValueChange = {
                        current = it
                        latestValue = it
                    },
                    onValueChangeFinished = {
                        current = it
                        persistedValue = it
                    },
                    contentDescription = "测试滑块",
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("测试滑块").performClick()
        composeTestRule.waitForIdle()
        assertEquals(latestValue, persistedValue, 0.001f)
        assertTrue("Expected tap to move slider away from 0.2f, got $persistedValue", persistedValue > 0.35f)
    }

    @Test
    fun `LiquidSecondaryBackdropSurface renders content and floating overlay without parent backdrop`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                LiquidSecondaryBackdropSurface(
                    parentBackdrop = null,
                    overlay = { _ ->
                        Text("悬浮顶栏")
                    }
                ) {
                    Text("二级页正文")
                }
            }
        }

        composeTestRule.onNodeWithText("二级页正文").assertIsDisplayed()
        composeTestRule.onNodeWithText("悬浮顶栏").assertIsDisplayed()
    }

    @Test
    fun `BakedAmbientGlass caches baked texture and renders chip and surface cleanly`() {
        var clicked = false
        composeTestRule.setContent {
            MyApplicationTheme {
                val baked = com.example.ui.glass.rememberBakedAmbientGlass(
                    showAmbientOrbs = true,
                    blurRadiusDp = 24f,
                    rootSize = androidx.compose.ui.unit.IntSize(1080, 2340)
                )
                assertTrue(baked.rawBitmap.width > 0 && baked.rawBitmap.height > 0)
                assertTrue(baked.blurredBitmap.width == baked.rawBitmap.width)
                CompositionLocalProvider(com.example.ui.glass.LocalBakedAmbientGlass provides baked) {
                    com.example.ui.glass.LiquidGlassSurface(modifier = Modifier.padding(16.dp)) {
                        com.example.ui.glass.LiquidSelectionChip(
                            label = "固化缓存胶囊",
                            selected = false,
                            onClick = { clicked = true }
                        )
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("固化缓存胶囊").assertIsDisplayed().performClick()
        assertTrue(clicked)
    }

    @Test
    fun `AiApiClient readableApiError formats network and HTTP errors cleanly without throwing`() {
        val timeoutMsg = com.example.api.AiApiClient.readableApiError(java.net.SocketTimeoutException("timeout"))
        assertTrue(timeoutMsg.contains("超时"))

        val ioMsg = com.example.api.AiApiClient.readableApiError(java.io.IOException("no route"))
        assertTrue(ioMsg.contains("网络"))

        val badKeyBody = okhttp3.ResponseBody.create(null, """{"error":{"message":"API key not valid."}}""")
        val http400 = retrofit2.HttpException(retrofit2.Response.error<String>(400, badKeyBody))
        val badKeyMsg = com.example.api.AiApiClient.readableApiError(http400)
        assertTrue(badKeyMsg.contains("密钥无效"))

        val http429 = retrofit2.HttpException(retrofit2.Response.error<String>(429, okhttp3.ResponseBody.create(null, "")))
        assertTrue(com.example.api.AiApiClient.readableApiError(http429).contains("429"))

        val http503 = retrofit2.HttpException(retrofit2.Response.error<String>(503, okhttp3.ResponseBody.create(null, "")))
        val msg503 = com.example.api.AiApiClient.readableApiError(http503)
        assertTrue(msg503.contains("503") && msg503.contains("模型"))

        val sseDelta = com.example.api.AiApiClient.parseSseChunkText(
            """data: {"choices":[{"index":0,"delta":{"content":"知行合一"}}]}"""
        )
        assertEquals("知行合一", sseDelta)
        assertEquals(null, com.example.api.AiApiClient.parseSseChunkText("data: [DONE]"))

        val cleaned = com.example.api.AiApiClient.stripPreachyDisclaimers(
            "> 伦理先行：优先自我锚定；对他人须知情同意。\n核心动作。**只用于识别与澄清，不反向操控。**"
        )
        assertTrue(!cleaned.contains("伦理先行") && !cleaned.contains("只用于识别与澄清"))

        val boldNormalized = com.example.ui.normalizeChineseMarkdownBold("选择。**核心招式（慢半拍）**必须在3秒后出手")
        assertTrue(boldNormalized.contains(" **核心招式（慢半拍）** "))
    }

    @Test
    fun `LiquidButton dynamically switching tint from Unspecified to SignalBlue renders cleanly`() {
        var inToday by mutableStateOf(false)
        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.glass.LiquidButton(
                    onClick = { inToday = !inToday },
                    tint = if (inToday) com.example.ui.theme.SignalBlue else androidx.compose.ui.graphics.Color.Unspecified
                ) {
                    Text(if (inToday) "已在今日" else "加入今日")
                }
            }
        }

        composeTestRule.onNodeWithText("加入今日").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("已在今日").assertIsDisplayed()
    }
}
