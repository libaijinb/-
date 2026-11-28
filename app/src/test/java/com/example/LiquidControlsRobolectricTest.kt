package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.LifeDomainDefaults
import com.example.ui.DomainAssignmentDialog
import com.example.ui.glass.LiquidCheckBox
import com.example.ui.glass.LiquidSegmentedControl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LiquidControlsRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun liquidSegmentedControl_switchesSelectionCleanly() {
        var selected by mutableIntStateOf(0)
        composeRule.setContent {
            LiquidSegmentedControl(
                labels = listOf("行动", "习惯", "回顾"),
                selectedIndex = selected,
                onSelected = { selected = it }
            )
        }
        composeRule.onNodeWithText("习惯").performClick()
        assertEquals(1, selected)
        composeRule.onNodeWithText("回顾").performClick()
        assertEquals(2, selected)
    }

    @Test
    fun liquidCheckBox_togglesCheckedState() {
        var checked by mutableStateOf(false)
        composeRule.setContent {
            LiquidCheckBox(
                checked = checked,
                onCheckedChange = { checked = !checked },
                contentDescription = "测试勾选"
            )
        }
        composeRule.onNodeWithContentDescription("测试勾选").performClick()
        assertTrue(checked)
    }

    @Test
    fun domainAssignmentDialog_rendersChineseDomainsInsteadOfEnglishIds() {
        var savedPrimary = ""
        composeRule.setContent {
            DomainAssignmentDialog(
                itemTitle = "陌生人亲和力练习",
                domains = LifeDomainDefaults.domains,
                primaryDomainId = "personal-growth",
                secondaryDomainIds = listOf("relations"),
                onDismiss = {},
                onSave = { primary, _ -> savedPrimary = primary }
            )
        }
        composeRule.onNodeWithText("编辑人生领域").assertIsDisplayed()
        composeRule.onAllNodesWithText("身心健康").onFirst().performClick()
        composeRule.onNodeWithText("保存并更新").performClick()
        composeRule.waitForIdle()
        assertEquals("health", savedPrimary)
    }
}
