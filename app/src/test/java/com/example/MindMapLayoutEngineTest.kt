package com.example

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.example.ui.mindmap.MeasuredNodeGeometry
import com.example.ui.mindmap.MindMapLayoutEngine
import com.example.ui.mindmap.MindMapLayoutMode
import com.example.ui.mindmap.MindNode
import com.example.ui.mindmap.MindNodeKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MindMapLayoutEngineTest {

    private val sampleTree = MindNode(
        id = "root",
        title = "今天",
        kind = MindNodeKind.ROOT,
        accentColor = Color.Green,
        children = listOf(
            MindNode(
                id = "action",
                title = "行动",
                kind = MindNodeKind.CATEGORY,
                accentColor = Color.Yellow,
                children = listOf(
                    MindNode(id = "t1", title = "完成导图引擎", kind = MindNodeKind.TASK, accentColor = Color.Yellow, isCheckable = true),
                    MindNode(id = "t2", title = "实机截图验收", kind = MindNodeKind.TASK, accentColor = Color.Yellow, isCheckable = true)
                )
            ),
            MindNode(
                id = "habit",
                title = "习惯",
                kind = MindNodeKind.CATEGORY,
                accentColor = Color.Blue,
                children = listOf(
                    MindNode(id = "h1", title = "晚间复盘", kind = MindNodeKind.HABIT, accentColor = Color.Blue, isCheckable = true)
                )
            ),
            MindNode(
                id = "insight",
                title = "认知",
                kind = MindNodeKind.CATEGORY,
                accentColor = Color.Green
            )
        )
    )

    private val fixedMeasurer: (MindNode, Int) -> MeasuredNodeGeometry = { _, depth ->
        MeasuredNodeGeometry(if (depth == 0) Size(110f, 64f) else Size(160f, 50f))
    }

    @Test
    fun `horizontal tree layout places all nodes without overlaps and connects edges seamlessly`() {
        val result = MindMapLayoutEngine.layout(
            root = sampleTree,
            expandedIds = setOf("root", "action", "habit", "insight"),
            mode = MindMapLayoutMode.HORIZONTAL_TREE,
            measureNode = fixedMeasurer
        )

        assertEquals(7, result.nodes.size)
        assertEquals(6, result.edges.size)

        // 验证任意两个节点包围盒均不重叠
        for (i in result.nodes.indices) {
            for (j in i + 1 until result.nodes.size) {
                assertFalse(
                    "Nodes ${result.nodes[i].node.id} and ${result.nodes[j].node.id} overlap",
                    result.nodes[i].rect.overlaps(result.nodes[j].rect)
                )
            }
        }

        // 验证每条边起点精确落在父节点右侧、终点精确落在子节点左侧
        val byId = result.nodes.associateBy { it.node.id }
        result.edges.forEach { edge ->
            val parent = byId[edge.fromId]!!
            val child = byId[edge.toId]!!
            assertEquals(parent.rect.right, edge.curve.start.x, 0.01f)
            assertEquals(parent.rect.center.y, edge.curve.start.y, 0.01f)
            assertEquals(child.rect.left, edge.curve.end.x, 0.01f)
            assertEquals(child.rect.center.y, edge.curve.end.y, 0.01f)
        }
    }

    @Test
    fun `radial layout places root at center and avoids overlaps across branches`() {
        val result = MindMapLayoutEngine.layout(
            root = sampleTree,
            expandedIds = setOf("root", "action", "habit", "insight"),
            mode = MindMapLayoutMode.RADIAL,
            measureNode = fixedMeasurer
        )

        val root = result.nodes.first { it.node.id == "root" }
        assertEquals(0f, root.rect.center.x, 0.01f)
        assertEquals(0f, root.rect.center.y, 0.01f)
        assertEquals(6, result.edges.size)

        for (i in result.nodes.indices) {
            for (j in i + 1 until result.nodes.size) {
                assertFalse(
                    "Radial nodes ${result.nodes[i].node.id} and ${result.nodes[j].node.id} overlap",
                    result.nodes[i].rect.overlaps(result.nodes[j].rect)
                )
            }
        }
    }

    @Test
    fun `viewport culling identifies visible and offscreen rectangles accurately`() {
        val viewport = Rect(0f, 0f, 1080f, 1920f)
        assertTrue(MindMapLayoutEngine.isVisibleInViewport(Rect(100f, 200f, 300f, 260f), viewport))
        assertFalse(MindMapLayoutEngine.isVisibleInViewport(Rect(2000f, 200f, 2200f, 260f), viewport, margin = 32f))
    }

    @Test
    fun `multi-task dense branch lays out 7 child tasks cleanly without overlaps and supports collapse`() {
        val denseTasks = (1..7).map { idx ->
            MindNode(id = "dense-$idx", title = "深度演练任务 $idx", kind = MindNodeKind.TASK, accentColor = Color.Yellow, isCheckable = true)
        }
        val denseTree = MindNode(
            id = "root",
            title = "今天",
            kind = MindNodeKind.ROOT,
            accentColor = Color.Green,
            children = listOf(
                MindNode(id = "action", title = "行动", kind = MindNodeKind.CATEGORY, accentColor = Color.Yellow, children = denseTasks)
            )
        )
        val expanded = MindMapLayoutEngine.layout(denseTree, setOf("root", "action"), MindMapLayoutMode.HORIZONTAL_TREE, fixedMeasurer)
        assertEquals(9, expanded.nodes.size)
        for (i in expanded.nodes.indices) {
            for (j in i + 1 until expanded.nodes.size) {
                assertFalse(expanded.nodes[i].rect.overlaps(expanded.nodes[j].rect))
            }
        }

        val collapsed = MindMapLayoutEngine.layout(denseTree, setOf("root"), MindMapLayoutMode.HORIZONTAL_TREE, fixedMeasurer)
        assertEquals(2, collapsed.nodes.size)
    }
}
