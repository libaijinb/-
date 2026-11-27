package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.DocumentEntity
import com.example.data.HabitEntity
import com.example.data.InsightEntity
import com.example.data.LearningTaskEntity
import com.example.ui.TodayMindMap
import com.example.ui.TodayMindMapPrototype
import com.example.ui.glass.GlassPreferences
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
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
        composeTestRule.onNodeWithText("本地探索者账号").assertIsDisplayed()
        composeTestRule.onNodeWithText("增强液态光学折射").performClick()
        assertEquals(false, latestRefraction)
    }
}
