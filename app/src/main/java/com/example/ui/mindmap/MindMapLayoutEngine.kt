package com.example.ui.mindmap

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import com.example.ui.CubicConnector
import com.example.ui.computeMindMapConnector
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

@Immutable
data class PositionedMindNode(
    val node: MindNode,
    val rect: Rect,
    val depth: Int,
    val expanded: Boolean,
    val hasChildren: Boolean,
    val titleLayout: TextLayoutResult? = null,
    val subtitleLayout: TextLayoutResult? = null
)

@Immutable
data class MindMapEdgeLayout(
    val fromId: String,
    val toId: String,
    val curve: CubicConnector,
    val color: Color
)

@Immutable
data class MindMapLayoutResult(
    val nodes: List<PositionedMindNode>,
    val edges: List<MindMapEdgeLayout>,
    val contentBounds: Rect
)

data class MeasuredNodeGeometry(
    val size: Size,
    val titleLayout: TextLayoutResult? = null,
    val subtitleLayout: TextLayoutResult? = null
)

private data class MeasuredTreeNode(
    val source: MindNode,
    val geometry: MeasuredNodeGeometry,
    val depth: Int,
    val expanded: Boolean,
    val visibleChildren: List<MeasuredTreeNode>,
    val subtreeHeight: Float,
    val leafWeight: Float
)

/**
 * 纯函数思维导图几何排版引擎：支持 HORIZONTAL_TREE（水平树）与 RADIAL（中心放射）双模式。
 * 支持无 UI 依赖的纯 JVM 单元测试验证零重叠与零断线。
 */
object MindMapLayoutEngine {

    fun layout(
        root: MindNode,
        expandedIds: Set<String>,
        mode: MindMapLayoutMode,
        measureNode: (MindNode, Int) -> MeasuredNodeGeometry
    ): MindMapLayoutResult {
        val horizontalGap = 86f
        val verticalGap = 24f

        fun buildTree(node: MindNode, depth: Int): MeasuredTreeNode {
            val geom = measureNode(node, depth)
            val isExpanded = depth == 0 || node.id in expandedIds
            val children = if (isExpanded) node.children.map { buildTree(it, depth + 1) } else emptyList()
            val childrenHeight = if (children.isEmpty()) 0f else {
                children.sumOf { it.subtreeHeight.toDouble() }.toFloat() + verticalGap * (children.size - 1)
            }
            val weight = if (children.isEmpty()) 1f else children.sumOf { it.leafWeight.toDouble() }.toFloat()
            return MeasuredTreeNode(
                source = node,
                geometry = geom,
                depth = depth,
                expanded = isExpanded,
                visibleChildren = children,
                subtreeHeight = max(geom.size.height, childrenHeight),
                leafWeight = weight
            )
        }

        val measuredRoot = buildTree(root, 0)
        return when (mode) {
            MindMapLayoutMode.HORIZONTAL_TREE -> layoutHorizontalTree(measuredRoot, horizontalGap, verticalGap)
            MindMapLayoutMode.RADIAL -> layoutRadial(measuredRoot)
        }
    }

    private fun layoutHorizontalTree(
        root: MeasuredTreeNode,
        horizontalGap: Float,
        verticalGap: Float
    ): MindMapLayoutResult {
        // 先算每一列最大宽度，使同层级左对齐且不同宽度文案绝不碰线
        val maxColWidth = mutableMapOf<Int, Float>()
        fun collectWidths(n: MeasuredTreeNode) {
            maxColWidth[n.depth] = max(maxColWidth[n.depth] ?: 0f, n.geometry.size.width)
            n.visibleChildren.forEach(::collectWidths)
        }
        collectWidths(root)

        val colStartX = mutableMapOf<Int, Float>()
        var cursorX = 32f
        val maxDepth = maxColWidth.keys.maxOrNull() ?: 0
        for (d in 0..maxDepth) {
            colStartX[d] = cursorX
            cursorX += (maxColWidth[d] ?: 140f) + horizontalGap
        }

        val placedNodes = mutableListOf<PositionedMindNode>()
        val parentRects = mutableMapOf<String, Rect>()
        val edges = mutableListOf<MindMapEdgeLayout>()

        fun place(n: MeasuredTreeNode, topY: Float): Float {
            val childrenTotalH = if (n.visibleChildren.isEmpty()) 0f else {
                n.visibleChildren.sumOf { it.subtreeHeight.toDouble() }.toFloat() +
                    verticalGap * (n.visibleChildren.size - 1)
            }
            var childTop = topY + max(0f, (n.subtreeHeight - childrenTotalH) / 2f)
            val childCenters = mutableListOf<Pair<MeasuredTreeNode, Float>>()
            n.visibleChildren.forEach { child ->
                val centerY = place(child, childTop)
                childCenters += child to centerY
                childTop += child.subtreeHeight + verticalGap
            }
            val centerY = if (childCenters.isEmpty()) {
                topY + n.geometry.size.height / 2f
            } else {
                (childCenters.first().second + childCenters.last().second) / 2f
            }
            val x = colStartX[n.depth] ?: 32f
            val y = centerY - n.geometry.size.height / 2f
            val rect = Rect(Offset(x, y), n.geometry.size)
            parentRects[n.source.id] = rect
            placedNodes += PositionedMindNode(
                node = n.source,
                rect = rect,
                depth = n.depth,
                expanded = n.expanded,
                hasChildren = n.source.children.isNotEmpty(),
                titleLayout = n.geometry.titleLayout,
                subtitleLayout = n.geometry.subtitleLayout
            )
            n.visibleChildren.forEach { child ->
                val childRect = parentRects[child.source.id] ?: return@forEach
                val start = Offset(rect.right, rect.center.y)
                val end = Offset(childRect.left, childRect.center.y)
                edges += MindMapEdgeLayout(
                    fromId = n.source.id,
                    toId = child.source.id,
                    curve = computeMindMapConnector(start, end),
                    color = child.source.accentColor
                )
            }
            return centerY
        }

        place(root, 32f)
        return MindMapLayoutResult(
            nodes = placedNodes,
            edges = edges,
            contentBounds = computeBounds(placedNodes)
        )
    }

    private fun layoutRadial(root: MeasuredTreeNode): MindMapLayoutResult {
        val placedNodes = mutableListOf<PositionedMindNode>()
        val edges = mutableListOf<MindMapEdgeLayout>()
        val rectsById = mutableMapOf<String, Rect>()

        val rootSize = root.geometry.size
        val rootRect = Rect(
            offset = Offset(-rootSize.width / 2f, -rootSize.height / 2f),
            size = rootSize
        )
        rectsById[root.source.id] = rootRect
        placedNodes += PositionedMindNode(
            node = root.source,
            rect = rootRect,
            depth = 0,
            expanded = root.expanded,
            hasChildren = root.source.children.isNotEmpty(),
            titleLayout = root.geometry.titleLayout,
            subtitleLayout = root.geometry.subtitleLayout
        )

        val branches = root.visibleChildren
        if (branches.isEmpty()) {
            return MindMapLayoutResult(placedNodes, edges, computeBounds(placedNodes))
        }

        val totalWeight = branches.sumOf { it.leafWeight.toDouble() }.toFloat().coerceAtLeast(1f)
        var currentAngle = -PI / 2.0

        fun placeSubtree(
            node: MeasuredTreeNode,
            parentRect: Rect,
            angleCenter: Double,
            angleSpan: Double,
            radius: Float
        ) {
            val center = Offset(
                x = (cos(angleCenter) * radius).toFloat(),
                y = (sin(angleCenter) * radius).toFloat()
            )
            val rect = Rect(
                offset = Offset(
                    center.x - node.geometry.size.width / 2f,
                    center.y - node.geometry.size.height / 2f
                ),
                size = node.geometry.size
            )
            rectsById[node.source.id] = rect
            placedNodes += PositionedMindNode(
                node = node.source,
                rect = rect,
                depth = node.depth,
                expanded = node.expanded,
                hasChildren = node.source.children.isNotEmpty(),
                titleLayout = node.geometry.titleLayout,
                subtitleLayout = node.geometry.subtitleLayout
            )

            val startAnchor = anchorOnRectEdge(parentRect, rect.center)
            val endAnchor = anchorOnRectEdge(rect, parentRect.center)
            edges += MindMapEdgeLayout(
                fromId = "",
                toId = node.source.id,
                curve = radialCurve(startAnchor, endAnchor),
                color = node.source.accentColor
            )

            val children = node.visibleChildren
            if (children.isEmpty()) return
            val subTotal = children.sumOf { it.leafWeight.toDouble() }.toFloat().coerceAtLeast(1f)
            val minChildStep = 0.24
            val effectiveSpan = max(angleSpan, minChildStep * children.size)
            var childAngle = angleCenter - effectiveSpan / 2.0
            val nextRadius = radius + max(node.geometry.size.width, 180f) + 90f
            children.forEach { child ->
                val slice = effectiveSpan * (child.leafWeight / subTotal)
                val mid = childAngle + slice / 2.0
                placeSubtree(child, rect, mid, slice, nextRadius)
                childAngle += slice
            }
        }

        val ring1Radius = max(rootSize.width, rootSize.height) + 185f
        branches.forEach { branch ->
            val slice = (2.0 * PI) * (branch.leafWeight / totalWeight)
            val mid = currentAngle + slice / 2.0
            placeSubtree(branch, rootRect, mid, slice * 0.88, ring1Radius)
            currentAngle += slice
        }

        return MindMapLayoutResult(
            nodes = placedNodes,
            edges = edges,
            contentBounds = computeBounds(placedNodes)
        )
    }

    fun anchorOnRectEdge(rect: Rect, targetCenter: Offset): Offset {
        val c = rect.center
        val dx = targetCenter.x - c.x
        val dy = targetCenter.y - c.y
        if (abs(dx) < 0.001f && abs(dy) < 0.001f) return c
        val halfW = (rect.width / 2f).coerceAtLeast(1f)
        val halfH = (rect.height / 2f).coerceAtLeast(1f)
        val scaleX = if (abs(dx) > 0.001f) halfW / abs(dx) else Float.POSITIVE_INFINITY
        val scaleY = if (abs(dy) > 0.001f) halfH / abs(dy) else Float.POSITIVE_INFINITY
        val t = minOf(scaleX, scaleY)
        return Offset(c.x + dx * t, c.y + dy * t)
    }

    private fun radialCurve(start: Offset, end: Offset): CubicConnector {
        val dx = end.x - start.x
        val dy = end.y - start.y
        return CubicConnector(
            start = start,
            control1 = Offset(start.x + dx * 0.42f, start.y + dy * 0.16f),
            control2 = Offset(end.x - dx * 0.42f, end.y - dy * 0.16f),
            end = end
        )
    }

    private fun computeBounds(nodes: List<PositionedMindNode>): Rect {
        if (nodes.isEmpty()) return Rect(0f, 0f, 360f, 220f)
        var minX = Float.POSITIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY
        nodes.forEach {
            minX = minOf(minX, it.rect.left)
            minY = minOf(minY, it.rect.top)
            maxX = maxOf(maxX, it.rect.right)
            maxY = maxOf(maxY, it.rect.bottom)
        }
        return Rect(minX - 48f, minY - 48f, maxX + 48f, maxY + 48f)
    }

    fun isVisibleInViewport(nodeRect: Rect, viewportWorldRect: Rect, margin: Float = 64f): Boolean =
        nodeRect.right + margin >= viewportWorldRect.left &&
            nodeRect.left - margin <= viewportWorldRect.right &&
            nodeRect.bottom + margin >= viewportWorldRect.top &&
            nodeRect.top - margin <= viewportWorldRect.bottom
}
