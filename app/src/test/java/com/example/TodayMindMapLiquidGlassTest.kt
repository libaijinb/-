package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.DocumentEntity
import com.example.data.HabitEntity
import com.example.data.InsightEntity
import com.example.data.LearningTaskEntity
import com.example.ui.TodayMindMap
import com.example.ui.TodayMindMapPrototype
import com.example.ui.theme.MyApplicationTheme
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
        ),
        LearningTaskEntity(
            id = 11,
            title = "在雷电模拟器实机检验界面",
            description = "ADB 截图检查",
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
    fun `inline TodayMindMap renders all branches and supports collapse toggle`() {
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
        composeTestRule.onNodeWithText("今天").assertIsDisplayed()
        composeTestRule.onNodeWithText("4 项").assertIsDisplayed()
        composeTestRule.onNodeWithText("整理今日思维导图连线").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("收起行动分支").performClick()
        composeTestRule.onNodeWithContentDescription("展开行动分支").assertIsDisplayed()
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
        composeTestRule.onNodeWithText("今天").assertIsDisplayed()
        composeTestRule.onNodeWithText("0 项").assertIsDisplayed()
    }
}
