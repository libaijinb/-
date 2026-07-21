package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.example.ui.theme.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DocumentEntity
import com.example.data.HabitEntity
import com.example.data.LearningTaskEntity
import kotlin.math.hypot
import kotlin.math.roundToInt

enum class NodeType { DOCUMENT, TAG, INSIGHT_CARD, ACTION, HABIT }

class NodeState(
    val id: String,
    val title: String,
    val type: NodeType,
    val refDoc: DocumentEntity? = null,
    val refInsight: com.example.data.InsightEntity? = null,
    val refTask: LearningTaskEntity? = null,
    val refHabit: HabitEntity? = null,
    x: Float,
    y: Float
) {
    var x by mutableStateOf(x)
    var y by mutableStateOf(y)
    var vx by mutableStateOf(0f)
    var vy by mutableStateOf(0f)
    val radius = when (type) {
        NodeType.DOCUMENT -> 34f
        NodeType.INSIGHT_CARD, NodeType.ACTION, NodeType.HABIT -> 28f
        NodeType.TAG -> 22f
    }
}

class EdgeState(
    val node1: NodeState,
    val node2: NodeState,
    val isManual: Boolean
)

private fun findGraphNode(nodes: List<NodeState>, point: Offset): NodeState? =
    nodes.asReversed().firstOrNull { node ->
        val dotHit = hypot(node.x - point.x, node.y - point.y) <= node.radius + 34f
        val labelWidth = if (node.type == NodeType.DOCUMENT) 225f else 175f
        val labelHit = point.x in (node.x - 18f)..(node.x + labelWidth) &&
            point.y in (node.y - 48f)..(node.y + 48f)
        dotHit || labelHit
    }

@OptIn(ExperimentalTextApi::class)
@Composable
fun ConceptMapScreen(
    viewModel: LifeOSViewModel,
    onDocClick: (DocumentEntity) -> Unit = {}
) {
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val manualConnections by viewModel.manualConnections.collectAsStateWithLifecycle()
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val tasks by viewModel.learningTasks.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val textMeasurer = rememberTextMeasurer()

    var canvasSize by remember { mutableStateOf(IntSize(0, 0)) }
    var selectedNode by remember { mutableStateOf<NodeState?>(null) }
    var showAddLinkDialog by remember { mutableStateOf(false) }
    var showInsightDialog by remember { mutableStateOf<com.example.data.InsightEntity?>(null) }

    var scale by remember { mutableStateOf(0.92f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var hasCenteredInitialGraph by remember { mutableStateOf(false) }
    var activeInsightTag by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedNode) {
        if (selectedNode?.type != NodeType.DOCUMENT && selectedNode?.type != NodeType.TAG) {
            activeInsightTag = null
        }
    }

    val nodes = remember(documents, insights, tasks, habits, activeInsightTag, selectedNode) {
        val list = mutableStateListOf<NodeState>()
        val tags = mutableSetOf<String>()
        val tagRadius = 235f
        val documentRadius = 430f
        
        documents.forEach { doc ->
            doc.domains.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { tags.add(it) }
        }
        
        tags.forEachIndexed { index, tag ->
            val angle = index * (2 * Math.PI / maxOf(1, tags.size))
            list.add(
                NodeState(
                    id = "tag_$tag",
                    title = tag,
                    type = NodeType.TAG,
                    x = (tagRadius * kotlin.math.cos(angle)).toFloat(),
                    y = (tagRadius * kotlin.math.sin(angle)).toFloat()
                )
            )
        }
        
        documents.forEachIndexed { index, doc ->
            val angle = index * (2 * Math.PI / maxOf(1, documents.size)) + Math.PI / 2
            list.add(
                NodeState(
                    id = "doc_${doc.id}",
                    title = doc.title,
                    type = NodeType.DOCUMENT,
                    refDoc = doc,
                    x = (documentRadius * kotlin.math.cos(angle)).toFloat(),
                    y = (documentRadius * kotlin.math.sin(angle)).toFloat()
                )
            )
        }

        if (selectedNode != null && selectedNode?.type == NodeType.DOCUMENT && activeInsightTag != null) {
            val doc = selectedNode?.refDoc
            if (doc != null) {
                val matchingInsights = insights.filter { 
                    it.documentId == doc.id && 
                    it.domains.split(",").map { d -> d.trim().lowercase() }.contains(activeInsightTag!!.lowercase())
                }
                val parentX = selectedNode!!.x
                val parentY = selectedNode!!.y
                matchingInsights.forEachIndexed { idx, ins ->
                    val angle = idx * (2 * Math.PI / maxOf(1, matchingInsights.size))
                    val offsetRadius = 160f
                    list.add(
                        NodeState(
                            id = "insight_${ins.id}",
                            title = if (ins.content.length > 8) ins.content.take(7) + ".." else ins.content,
                            type = NodeType.INSIGHT_CARD,
                            refInsight = ins,
                            x = parentX + (offsetRadius * kotlin.math.cos(angle)).toFloat(),
                            y = parentY + (offsetRadius * kotlin.math.sin(angle)).toFloat()
                        )
                    )
                }
                val matchingTasks = tasks.filter { it.linkedDocId == doc.id && (activeInsightTag == null || it.domains.contains(activeInsightTag!!, true)) }
                matchingTasks.forEachIndexed { idx, task ->
                    val angle = (idx + matchingInsights.size) * (2 * Math.PI / maxOf(1, matchingInsights.size + matchingTasks.size + habits.size))
                    list.add(NodeState("task_${task.id}", task.title.take(10), NodeType.ACTION, refTask = task,
                        x = parentX + (190f * kotlin.math.cos(angle)).toFloat(), y = parentY + (190f * kotlin.math.sin(angle)).toFloat()))
                }
                val matchingHabits = habits.filter { it.sourceDocumentId == doc.id || it.domains.contains(activeInsightTag.orEmpty(), true) }
                matchingHabits.forEachIndexed { idx, habit ->
                    val angle = (idx + matchingInsights.size + matchingTasks.size) * (2 * Math.PI / maxOf(1, matchingInsights.size + matchingTasks.size + matchingHabits.size))
                    list.add(NodeState("habit_${habit.id}", habit.title.take(10), NodeType.HABIT, refHabit = habit,
                        x = parentX + (210f * kotlin.math.cos(angle)).toFloat(), y = parentY + (210f * kotlin.math.sin(angle)).toFloat()))
                }
            }
        } else if (selectedNode != null && selectedNode?.type == NodeType.TAG) {
            val tagTitle = selectedNode!!.title
            val matchingInsights = insights.filter {
                it.domains.split(",").map { d -> d.trim().lowercase() }.contains(tagTitle.lowercase())
            }
            val parentX = selectedNode!!.x
            val parentY = selectedNode!!.y
            matchingInsights.forEachIndexed { idx, ins ->
                val angle = idx * (2 * Math.PI / maxOf(1, matchingInsights.size))
                val offsetRadius = 160f
                list.add(
                    NodeState(
                        id = "insight_${ins.id}",
                        title = if (ins.content.length > 8) ins.content.take(7) + ".." else ins.content,
                        type = NodeType.INSIGHT_CARD,
                        refInsight = ins,
                        x = parentX + (offsetRadius * kotlin.math.cos(angle)).toFloat(),
                        y = parentY + (offsetRadius * kotlin.math.sin(angle)).toFloat()
                    )
                )
            }
            val matchingTasks = tasks.filter { it.domains.contains(tagTitle, true) }
            matchingTasks.forEachIndexed { idx, task ->
                val angle = (idx + matchingInsights.size) * (2 * Math.PI / maxOf(1, matchingInsights.size + matchingTasks.size + habits.size))
                list.add(NodeState("task_${task.id}", task.title.take(10), NodeType.ACTION, refTask = task,
                    x = parentX + (190f * kotlin.math.cos(angle)).toFloat(), y = parentY + (190f * kotlin.math.sin(angle)).toFloat()))
            }
            val matchingHabits = habits.filter { it.domains.contains(tagTitle, true) }
            matchingHabits.forEachIndexed { idx, habit ->
                val angle = (idx + matchingInsights.size + matchingTasks.size) * (2 * Math.PI / maxOf(1, matchingInsights.size + matchingTasks.size + matchingHabits.size))
                list.add(NodeState("habit_${habit.id}", habit.title.take(10), NodeType.HABIT, refHabit = habit,
                    x = parentX + (210f * kotlin.math.cos(angle)).toFloat(), y = parentY + (210f * kotlin.math.sin(angle)).toFloat()))
            }
        }
        
        list
    }

    val edges = remember(nodes, manualConnections, activeInsightTag, selectedNode) {
        val list = mutableListOf<EdgeState>()
        val docNodes = nodes.filter { it.type == NodeType.DOCUMENT }
        val tagNodes = nodes.filter { it.type == NodeType.TAG }
        val insightNodes = nodes.filter { it.type == NodeType.INSIGHT_CARD }
        val actionNodes = nodes.filter { it.type == NodeType.ACTION }
        val habitNodes = nodes.filter { it.type == NodeType.HABIT }
        
        docNodes.forEach { docNode ->
            val doc = docNode.refDoc!!
            val docTags = doc.domains.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            docTags.forEach { tagStr ->
                val tagNode = tagNodes.find { it.title == tagStr }
                if (tagNode != null) {
                    list.add(EdgeState(node1 = docNode, node2 = tagNode, isManual = false))
                }
            }
        }
        
        manualConnections.forEach { (id1, id2) ->
            val n1 = docNodes.find { it.refDoc?.id == id1 }
            val n2 = docNodes.find { it.refDoc?.id == id2 }
            if (n1 != null && n2 != null) {
                list.add(EdgeState(node1 = n1, node2 = n2, isManual = true))
            }
        }

        if (selectedNode != null && selectedNode?.type == NodeType.DOCUMENT && activeInsightTag != null) {
            val parentNode = nodes.find { it.id == selectedNode!!.id }
            if (parentNode != null) {
                (insightNodes + actionNodes + habitNodes).forEach { child ->
                    list.add(EdgeState(node1 = parentNode, node2 = child, isManual = false))
                }
            }
        } else if (selectedNode != null && selectedNode?.type == NodeType.TAG) {
            val parentNode = nodes.find { it.id == selectedNode!!.id }
            if (parentNode != null) {
                (insightNodes + actionNodes + habitNodes).forEach { child ->
                    list.add(EdgeState(node1 = parentNode, node2 = child, isManual = false))
                }
            }
        }
        
        list
    }

    fun fitGraphToViewport() {
        if (canvasSize.width == 0 || canvasSize.height == 0 || nodes.isEmpty()) return
        // Labels sit to the right of their dots, so fitting node centers alone clips them.
        val minX = nodes.minOf { it.x - it.radius - 28f }
        val maxX = nodes.maxOf {
            it.x + it.radius + if (it.type == NodeType.DOCUMENT) 225f else 175f
        }
        val minY = nodes.minOf { it.y - 58f }
        val maxY = nodes.maxOf { it.y + 58f }
        val graphWidth = (maxX - minX).coerceAtLeast(1f)
        val graphHeight = (maxY - minY).coerceAtLeast(1f)
        val viewportLeft = 24f
        val viewportTop = 56f
        val availableWidth = (canvasSize.width - 48f).coerceAtLeast(1f)
        val availableHeight = (canvasSize.height - 88f).coerceAtLeast(1f)
        scale = minOf(
            availableWidth / graphWidth,
            availableHeight / graphHeight
        ).coerceIn(0.28f, 1.28f)
        offset = Offset(
            viewportLeft + (availableWidth - graphWidth * scale) / 2f - minX * scale,
            viewportTop + (availableHeight - graphHeight * scale) / 2f - minY * scale
        )
    }

    LaunchedEffect(canvasSize, nodes.size) {
        if (
            hasCenteredInitialGraph ||
            canvasSize.width == 0 ||
            canvasSize.height == 0 ||
            nodes.isEmpty()
        ) return@LaunchedEffect

        repeat(24) { withFrameNanos { } }
        fitGraphToViewport()
        hasCenteredInitialGraph = true
    }

    LaunchedEffect(nodes, edges, canvasSize) {
        if (canvasSize.width == 0 || canvasSize.height == 0) return@LaunchedEffect
        
        while (true) {
            withFrameNanos { _ ->
                for (i in nodes.indices) {
                    val n1 = nodes[i]
                    for (j in i + 1 until nodes.size) {
                        val n2 = nodes[j]
                        val dx = n2.x - n1.x
                        val dy = n2.y - n1.y
                        val dist = hypot(dx, dy)
                        val minDist = n1.radius + n2.radius + 116f
                        if (dist < minDist) {
                            val d = if (dist < 1f) 1f else dist
                            val force = (minDist - d) * 0.05f
                            val fx = (dx / d) * force
                            val fy = (dy / d) * force
                            
                            n1.vx -= fx
                            n1.vy -= fy
                            n2.vx += fx
                            n2.vy += fy
                        }
                    }
                }

                edges.forEach { edge ->
                    val n1 = edge.node1
                    val n2 = edge.node2
                    val dx = n2.x - n1.x
                    val dy = n2.y - n1.y
                    val dist = hypot(dx, dy)
                    val targetDist = if (edge.isManual) 330f else 245f
                    if (dist > 1f) {
                        val force = (dist - targetDist) * 0.02f
                        val fx = (dx / dist) * force
                        val fy = (dy / dist) * force
                        
                        n1.vx += fx
                        n1.vy += fy
                        n2.vx -= fx
                        n2.vy -= fy
                    }
                }

                nodes.forEach { n ->
                    n.vx += (0 - n.x) * 0.0015f
                    n.vy += (0 - n.y) * 0.0015f
                    n.vx *= 0.88f
                    n.vy *= 0.88f
                    n.x += n.vx
                    n.y += n.vy
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .testTag("concept_map_container")
            .background(Color.White)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { size ->
                    canvasSize = size
                    if (offset == Offset.Zero && size.width > 0) {
                        offset = Offset(size.width / 2f, size.height / 2f)
                    }
                }
                .pointerInput(nodes) {
                    awaitPointerEventScope {
                        var activeDraggedNode: NodeState? = null
                        var isZooming = false
                        var lastPosition = Offset.Zero
                        var initialTapPosition = Offset.Zero
                        var isTap = false

                        while (true) {
                            val event = awaitPointerEvent()
                            val changes = event.changes
                            val pointerCount = changes.size

                            if (pointerCount == 1) {
                                val change = changes[0]
                                if (change.pressed) {
                                    if (!change.previousPressed) {
                                        // Down
                                        initialTapPosition = change.position
                                        lastPosition = change.position
                                        isTap = true
                                        isZooming = false
                                        val worldTapX = (change.position.x - offset.x) / scale
                                        val worldTapY = (change.position.y - offset.y) / scale
                                        activeDraggedNode = findGraphNode(nodes, Offset(worldTapX, worldTapY))
                                    } else {
                                        // Move
                                        if (!isZooming) {
                                            val dragAmount = change.position - lastPosition
                                            if (dragAmount.getDistanceSquared() > 10f) {
                                                isTap = false
                                            }
                                            if (activeDraggedNode != null) {
                                                activeDraggedNode.x += dragAmount.x / scale
                                                activeDraggedNode.y += dragAmount.y / scale
                                                activeDraggedNode.vx = 0f
                                                activeDraggedNode.vy = 0f
                                            } else {
                                                offset += dragAmount
                                            }
                                            lastPosition = change.position
                                        }
                                    }
                                    change.consume()
                                } else {
                                    // Up
                                    if (isTap) {
                                        val worldTapX = (initialTapPosition.x - offset.x) / scale
                                        val worldTapY = (initialTapPosition.y - offset.y) / scale
                                        val clickedNode = findGraphNode(nodes, Offset(worldTapX, worldTapY))
                                        if (clickedNode != null) {
                                            if (selectedNode?.id == clickedNode.id) {
                                                selectedNode = null
                                            } else {
                                                selectedNode = clickedNode
                                                if (clickedNode.type == NodeType.INSIGHT_CARD) {
                                                    showInsightDialog = clickedNode.refInsight
                                                }
                                            }
                                        } else {
                                            selectedNode = null
                                        }
                                    }
                                    activeDraggedNode = null
                                    isZooming = false
                                }
                            } else if (pointerCount >= 2) {
                                isTap = false
                                activeDraggedNode = null
                                isZooming = true

                                var centroid = Offset.Zero
                                var prevCentroid = Offset.Zero
                                var validPointersCount = 0

                                changes.forEach { change ->
                                    if (change.pressed) {
                                        centroid += change.position
                                        prevCentroid += change.previousPosition
                                        validPointersCount++
                                    }
                                }

                                if (validPointersCount >= 2) {
                                    centroid /= validPointersCount.toFloat()
                                    prevCentroid /= validPointersCount.toFloat()

                                    var currentDistSum = 0f
                                    var prevDistSum = 0f
                                    changes.forEach { change ->
                                        if (change.pressed) {
                                            currentDistSum += (change.position - centroid).getDistance()
                                            prevDistSum += (change.previousPosition - prevCentroid).getDistance()
                                        }
                                    }

                                    val zoomFactor = if (prevDistSum > 0f) currentDistSum / prevDistSum else 1f
                                    changes.forEach { it.consume() }

                                    val newScale = (scale * zoomFactor).coerceIn(0.2f, 5f)
                                    val centroidInWorldBefore = (centroid - offset) / scale
                                    scale = newScale
                                    offset = centroid - centroidInWorldBefore * scale + (centroid - prevCentroid)
                                }
                            }
                        }
                    }
                }
        ) {
            withTransform({
                translate(left = offset.x, top = offset.y)
                scale(scale, scale, pivot = Offset.Zero)
            }) {
                // A quiet Obsidian-style dot field keeps the graph spatial without competing with it.
                val gridSpacing = 60f
                for (x in -15..15) {
                    for (y in -15..15) {
                        drawCircle(
                            color = Color(0xFFD1D5DB).copy(alpha = 0.5f),
                            radius = 1.2f,
                            center = Offset(x * gridSpacing, y * gridSpacing)
                        )
                    }
                }

                edges.forEach { edge ->
                    val start = Offset(edge.node1.x, edge.node1.y)
                    val end = Offset(edge.node2.x, edge.node2.y)
                    if (edge.isManual) {
                        drawLine(
                            color = AccentColor.copy(alpha = 0.8f),
                            start = start,
                            end = end,
                            strokeWidth = 1.8.dp.toPx() / scale.coerceAtLeast(0.5f),
                            cap = StrokeCap.Round
                        )
                    } else {
                        val isInsightEdge = edge.node1.type == NodeType.INSIGHT_CARD || edge.node2.type == NodeType.INSIGHT_CARD
                        drawLine(
                            color = if (isInsightEdge) AccentColor.copy(alpha = 0.32f) else com.example.ui.theme.PrimaryColor.copy(alpha = 0.2f),
                            start = start,
                            end = end,
                            strokeWidth = (if (isInsightEdge) 0.9.dp else 1.1.dp).toPx() / scale.coerceAtLeast(0.5f),
                            cap = StrokeCap.Round,
                            pathEffect = if (isInsightEdge) PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) else null
                        )
                    }
                }

                nodes.forEach { n ->
                    val isSelected = (selectedNode?.id == n.id)
                    val centerOffset = Offset(n.x, n.y)

                    val nodeColor = if (n.type == NodeType.DOCUMENT) {
                        when (n.refDoc?.cognitiveLevel?.uppercase()) {
                            "FACT" -> Color(0xFF1E88E5)       // Vibrant Blue
                            "INSIGHT" -> Color(0xFF00A86B)    // Emerald Green (AccentColor)
                            "PRINCIPLE" -> Color(0xFFE65100)  // Deep Orange/Gold
                            "MODEL" -> Color(0xFF8E24AA)      // Rich Purple
                            else -> AccentColor
                        }
                    } else if (n.type == NodeType.INSIGHT_CARD) {
                        when (n.refInsight?.cognitiveLevel?.uppercase()) {
                            "FACT" -> Color(0xFF1E88E5)
                            "INSIGHT" -> Color(0xFF00A86B)
                            "PRINCIPLE" -> Color(0xFFE65100)
                            "MODEL" -> Color(0xFF8E24AA)
                            else -> AccentColor
                        }
                    } else {
                        Color(0xFF52B788) // Soft green for tag node
                    }

                    val dotRadius = when (n.type) {
                        NodeType.DOCUMENT -> 15f
                        NodeType.INSIGHT_CARD, NodeType.ACTION, NodeType.HABIT -> 11f
                        NodeType.TAG -> 8f
                    }
                    if (isSelected) {
                        drawCircle(color = nodeColor.copy(alpha = 0.16f), radius = dotRadius + 14f, center = centerOffset)
                        drawCircle(
                            color = nodeColor.copy(alpha = 0.75f),
                            radius = dotRadius + 8f,
                            center = centerOffset,
                            style = Stroke(width = 1.6.dp.toPx() / scale.coerceAtLeast(0.5f))
                        )
                    }
                    drawCircle(color = Color.White, radius = dotRadius + 2f, center = centerOffset)
                    drawCircle(color = nodeColor, radius = dotRadius, center = centerOffset)

                    val textStyle = TextStyle(
                        color = com.example.ui.theme.FgColor,
                        fontSize = if (n.type == NodeType.DOCUMENT) 10.sp else 9.sp,
                        fontWeight = if (n.type == NodeType.DOCUMENT) FontWeight.SemiBold else FontWeight.Medium
                    )
                    val textLayoutResult = textMeasurer.measure(
                        text = AnnotatedString(n.title),
                        style = textStyle,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        constraints = Constraints(maxWidth = if (n.type == NodeType.DOCUMENT) 190 else 138)
                    )
                    val labelTopLeft = Offset(
                        n.x + dotRadius + 7f,
                        n.y - textLayoutResult.size.height / 2f
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.86f),
                        topLeft = labelTopLeft - Offset(4f, 2f),
                        size = Size(textLayoutResult.size.width + 8f, textLayoutResult.size.height + 4f),
                        cornerRadius = CornerRadius(5f)
                    )
                    drawText(
                        textLayoutResult = textLayoutResult,
                        topLeft = labelTopLeft
                    )
                }
            }
        }

        val density = LocalDensity.current
        val semanticTouchPx = with(density) { 48.dp.toPx() }
        nodes.forEach { node ->
            val center = offset + Offset(node.x, node.y) * scale
            Box(
                Modifier
                    .offset {
                        IntOffset(
                            (center.x - semanticTouchPx / 2f).roundToInt(),
                            (center.y - semanticTouchPx / 2f).roundToInt()
                        )
                    }
                    .size(48.dp)
                    .semantics {
                        role = Role.Button
                        contentDescription = "关系节点：${node.title}"
                        stateDescription = if (selectedNode?.id == node.id) "已选择" else "未选择"
                        onClick(label = "选择节点") {
                            selectedNode = if (selectedNode?.id == node.id) null else node
                            if (node.type == NodeType.INSIGHT_CARD) showInsightDialog = node.refInsight
                            true
                        }
                    }
            )
        }

        Text(
            text = t("拖动画布 · 双指缩放 · 节点可移动", "Drag canvas · Pinch to zoom · Move nodes", viewModel),
            color = Color.Gray,
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp)
        )

        IconButton(
            onClick = ::fitGraphToViewport,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(48.dp)
                .testTag("relationship_fit")
        ) {
            Icon(
                Icons.Default.CenterFocusStrong,
                contentDescription = "适配关系图",
                tint = com.example.ui.theme.Fg2Color
            )
        }

        if (nodes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Hub, contentDescription = "Empty Graph", tint = com.example.ui.theme.MutedColor, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = t("暂无关联图谱", "No Connection Map Yet", viewModel), color = com.example.ui.theme.FgColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = t("请先导入文档，系统将自动构建您的第二大脑神经网。", "Import documents to build your second brain neural network.", viewModel), color = com.example.ui.theme.MutedColor, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        }

        AnimatedVisibility(
            visible = selectedNode != null && selectedNode?.type == NodeType.TAG,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("relationship_selection")
        ) {
            selectedNode?.let { tagNode ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceInset),
                    modifier = Modifier.fillMaxWidth().border(1.dp, AccentColor.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Hub, contentDescription = "Tag", tint = AccentColor)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "${t("生活领域标签", "Life Domain Tag", viewModel)}: ${tagNode.title}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = com.example.ui.theme.FgColor)
                            }
                            IconButton(onClick = { selectedNode = null }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = com.example.ui.theme.MutedColor)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = t("已在图谱中展开该领域下的所有认知卡片。点击展开的绿色/橙色卡片节点可阅读卡片详情。", "Expanded all cognitive cards under this domain on the map. Click on any green/orange card node to view details.", viewModel),
                            fontSize = 11.sp,
                            color = com.example.ui.theme.MutedColor,
                            lineHeight = 15.sp
                        )

                        val linkedDocs = documents.filter { doc ->
                            doc.domains.split(",").map { it.trim().lowercase() }.contains(tagNode.title.lowercase())
                        }

                        if (linkedDocs.isNotEmpty()) {
                            HorizontalDivider(color = com.example.ui.theme.BorderRule, modifier = Modifier.padding(vertical = 10.dp))
                            Text(
                                text = "${t("关联课题/文档", "Linked Topics/Docs", viewModel)} (${linkedDocs.size}):",
                                color = com.example.ui.theme.FgColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(linkedDocs) { doc ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .background(com.example.ui.theme.SurfaceColor, RoundedCornerShape(8.dp))
                                            .border(0.5.dp, AccentColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                            .clickable { 
                                                val foundNode = nodes.find { it.id == "doc_${doc.id}" }
                                                if (foundNode != null) {
                                                    selectedNode = foundNode
                                                }
                                            }
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Doc", tint = AccentColor, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = doc.title, color = com.example.ui.theme.Fg2Color, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 120.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = selectedNode != null && selectedNode?.type == NodeType.DOCUMENT,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("relationship_selection")
        ) {
            selectedNode?.refDoc?.let { doc ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceInset),
                    modifier = Modifier.fillMaxWidth().border(1.dp, AccentColor.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Doc", tint = AccentColor)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = doc.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = com.example.ui.theme.FgColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { selectedNode = null }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = com.example.ui.theme.MutedColor)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(text = t("标签 (点击显示卡片): ", "Tags (click to show cards): ", viewModel), fontSize = 12.sp, color = com.example.ui.theme.MutedColor)
                            doc.domains.split(",").forEach { dom ->
                                val trimmedDom = dom.trim()
                                if (trimmedDom.isNotEmpty()) {
                                    val isSelected = activeInsightTag?.lowercase() == trimmedDom.lowercase()
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (isSelected) AccentColor else com.example.ui.theme.PrimaryColor.copy(alpha = 0.1f),
                                                RoundedCornerShape(4.dp)
                                            )
                                            .clickable {
                                                activeInsightTag = if (isSelected) null else trimmedDom
                                            }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            trimmedDom,
                                            color = if (isSelected) Color.White else com.example.ui.theme.PrimaryColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = com.example.ui.theme.BorderRule, modifier = Modifier.padding(vertical = 12.dp))
                        Text(text = doc.summary, fontSize = 12.sp, color = com.example.ui.theme.Fg2Color, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 16.sp, modifier = Modifier.padding(bottom = 12.dp))

                        val connectedEdges = edges.filter { (it.node1.id == selectedNode!!.id || it.node2.id == selectedNode!!.id) && it.isManual }
                        if (connectedEdges.isNotEmpty()) {
                            Text(text = t("手动关联 (${connectedEdges.size}):", "Manual Links (${connectedEdges.size}):", viewModel), color = com.example.ui.theme.FgColor, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                                items(connectedEdges) { edge ->
                                    val linkedNode = if (edge.node1.id == selectedNode!!.id) edge.node2 else edge.node1
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.background(com.example.ui.theme.SurfaceColor, RoundedCornerShape(8.dp)).border(0.5.dp, AccentColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp).clickable { selectedNode = linkedNode }
                                    ) {
                                        Icon(Icons.Default.Link, contentDescription = "Link", tint = AccentColor, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = linkedNode.title, color = com.example.ui.theme.Fg2Color, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 100.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.LinkOff, contentDescription = "Disconnect", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(12.dp).clickable { viewModel.removeDocumentConnection(doc.id, linkedNode.refDoc!!.id) })
                                    }
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = { showAddLinkDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentColor, contentColor = Color.White),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(36.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Default.Link, contentDescription = "Add Link", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(t("建立双链", "Link Doc", viewModel), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { viewModel.selectCoachingDoc(doc); viewModel.selectTab(2); selectedNode = null },
                                border = BorderStroke(1.dp, com.example.ui.theme.PrimaryColor),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = com.example.ui.theme.PrimaryColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(36.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Default.School, contentDescription = "Coach", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(t("开始导师训练", "Train with AI", viewModel), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onDocClick(doc); selectedNode = null },
                                border = BorderStroke(1.dp, AccentColor),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(36.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = "Details", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(t("详细内容", "Details", viewModel), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddLinkDialog && selectedNode?.type == NodeType.DOCUMENT) {
        val docId = selectedNode!!.refDoc!!.id
        val otherDocs = documents.filter { d -> 
            d.id != docId && !edges.any { e -> e.isManual && ((e.node1.refDoc?.id == docId && e.node2.refDoc?.id == d.id) || (e.node2.refDoc?.id == docId && e.node1.refDoc?.id == d.id)) }
        }
        
        Dialog(onDismissRequest = { showAddLinkDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceInset),
                modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp).border(1.dp, com.example.ui.theme.BorderRule, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Text(t("建立双向链接", "Create Bidirectional Link", viewModel), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = com.example.ui.theme.FgColor, modifier = Modifier.padding(bottom = 12.dp))
                    if (otherDocs.isEmpty()) {
                        Text(t("没有可关联的其他文档。", "No other documents available to link.", viewModel), color = com.example.ui.theme.MutedColor, fontSize = 13.sp)
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                            items(otherDocs) { d ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).background(SurfaceInset, RoundedCornerShape(8.dp)).clickable {
                                        viewModel.addDocumentConnection(docId, d.id)
                                        showAddLinkDialog = false
                                    }.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = com.example.ui.theme.PrimaryColor, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = d.title, color = com.example.ui.theme.FgColor, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = { showAddLinkDialog = false }, modifier = Modifier.align(Alignment.End)) {
                        Text(t("关闭", "Close", viewModel), color = com.example.ui.theme.MutedColor)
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
