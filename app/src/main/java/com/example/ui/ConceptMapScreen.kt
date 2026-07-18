package com.example.ui

import androidx.compose.ui.platform.testTag


import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.positionChanged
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DocumentEntity
import com.example.data.InsightEntity
import kotlin.math.hypot

enum class NodeType { DOCUMENT, TAG, INSIGHT }

class NodeState(
    val id: String,
    val title: String,
    val type: NodeType,
    val refDoc: DocumentEntity? = null,
    val refInsight: InsightEntity? = null,
    x: Float,
    y: Float
) {
    var x by mutableStateOf(x)
    var y by mutableStateOf(y)
    var vx by mutableStateOf(0f)
    var vy by mutableStateOf(0f)
    val radius = when (type) {
        NodeType.DOCUMENT -> 60f
        NodeType.TAG -> 40f
        NodeType.INSIGHT -> 45f
    }
}

class EdgeState(
    val node1: NodeState,
    val node2: NodeState,
    val isManual: Boolean
)

@OptIn(ExperimentalTextApi::class)
@Composable
fun ConceptMapScreen(
    viewModel: LifeOSViewModel,
    onDocClick: (DocumentEntity) -> Unit
) {
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val manualConnections by viewModel.manualConnections.collectAsStateWithLifecycle()
    val textMeasurer = rememberTextMeasurer()

    var canvasSize by remember { mutableStateOf(IntSize(0, 0)) }
    var selectedNode by remember { mutableStateOf<NodeState?>(null) }
    var draggingNode by remember { mutableStateOf<NodeState?>(null) }
    var selectedInsight by remember { mutableStateOf<InsightEntity?>(null) }
    var showAddLinkDialog by remember { mutableStateOf(false) }
    
    var expandedTags by remember { mutableStateOf<Set<String>>(emptySet()) }

    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    val nodes = remember(documents, insights, expandedTags) {
        val list = mutableStateListOf<NodeState>()
        val tags = mutableSetOf<String>()
        val radius = 300f
        
        documents.forEach { doc ->
            doc.domains.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { tags.add(it) }
        }
        
        tags.forEachIndexed { index, tag ->
            val angle = index * (2 * Math.PI / maxOf(1, tags.size))
            val tagNode = NodeState(
                id = "tag_$tag",
                title = tag,
                type = NodeType.TAG,
                x = (radius * kotlin.math.cos(angle)).toFloat(),
                y = (radius * kotlin.math.sin(angle)).toFloat()
            )
            list.add(tagNode)

            if (expandedTags.contains(tag)) {
                val tagInsights = insights.filter { it.domains.split(",").map { d -> d.trim() }.contains(tag) }
                tagInsights.forEach { insight ->
                    if (list.none { it.id == "insight_${insight.id}" }) {
                        list.add(
                            NodeState(
                                id = "insight_${insight.id}",
                                title = insight.content,
                                type = NodeType.INSIGHT,
                                refInsight = insight,
                                x = tagNode.x + ((-50..50).random()).toFloat(),
                                y = tagNode.y + ((-50..50).random()).toFloat()
                            )
                        )
                    }
                }
            }
        }
        
        documents.forEachIndexed { index, doc ->
            val angle = index * (2 * Math.PI / maxOf(1, documents.size)) + Math.PI / 2
            list.add(
                NodeState(
                    id = "doc_${doc.id}",
                    title = doc.title,
                    type = NodeType.DOCUMENT,
                    refDoc = doc,
                    x = (radius * 1.5f * kotlin.math.cos(angle)).toFloat(),
                    y = (radius * 1.5f * kotlin.math.sin(angle)).toFloat()
                )
            )
        }
        
        list
    }

    val edges = remember(nodes, manualConnections) {
        val list = mutableListOf<EdgeState>()
        val docNodes = nodes.filter { it.type == NodeType.DOCUMENT }
        val tagNodes = nodes.filter { it.type == NodeType.TAG }
        val insightNodes = nodes.filter { it.type == NodeType.INSIGHT }
        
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

        insightNodes.forEach { insightNode ->
            val insight = insightNode.refInsight!!
            val insightTags = insight.domains.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            insightTags.forEach { tagStr ->
                val tagNode = tagNodes.find { it.title == tagStr }
                if (tagNode != null) {
                    list.add(EdgeState(node1 = insightNode, node2 = tagNode, isManual = false))
                }
            }
            // Connect to source document if it exists
            val sourceDocNode = docNodes.find { it.refDoc?.id == insight.documentId }
            if (sourceDocNode != null) {
                list.add(EdgeState(node1 = insightNode, node2 = sourceDocNode, isManual = false))
            }
        }
        
        manualConnections.forEach { (id1, id2) ->
            val n1 = docNodes.find { it.refDoc?.id == id1 }
            val n2 = docNodes.find { it.refDoc?.id == id2 }
            if (n1 != null && n2 != null) {
                list.add(EdgeState(node1 = n1, node2 = n2, isManual = true))
            }
        }
        
        list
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
                        val minDist = n1.radius + n2.radius + 100f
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
                    val targetDist = if (edge.isManual) 250f else 150f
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
                    n.vx += (0 - n.x) * 0.003f
                    n.vy += (0 - n.y) * 0.003f
                    n.vx *= 0.85f
                    n.vy *= 0.85f
                    n.x += n.vx
                    n.y += n.vy
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("concept_map_container")
            .background(Color(0xFF0D0D12))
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
                    detectTapGestures(
                        onTap = { tapOffset ->
                            val worldTapX = (tapOffset.x - offset.x) / scale
                            val worldTapY = (tapOffset.y - offset.y) / scale
                            val hitRadiusBonus = 40f / scale
                            val tapped = nodes.find { n ->
                                hypot(n.x - worldTapX, n.y - worldTapY) <= n.radius + hitRadiusBonus
                            }
                            
                            if (tapped != null) {
                                if (tapped.type == NodeType.TAG) {
                                    val tagTitle = tapped.title
                                    expandedTags = if (expandedTags.contains(tagTitle)) expandedTags - tagTitle else expandedTags + tagTitle
                                } else if (tapped.type == NodeType.INSIGHT) {
                                    selectedInsight = tapped.refInsight
                                } else {
                                    selectedNode = tapped
                                }
                            } else {
                                selectedNode = null
                                selectedInsight = null
                            }
                        }
                    )
                }
                .pointerInput(nodes) {
                    awaitPointerEventScope {
                        while (true) {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val worldTapX = (down.position.x - offset.x) / scale
                            val worldTapY = (down.position.y - offset.y) / scale
                            val hitRadiusBonus = 40f / scale
                            var hitNode = nodes.find { n ->
                                hypot(n.x - worldTapX, n.y - worldTapY) <= n.radius + hitRadiusBonus
                            }
                            draggingNode = hitNode
                            var isMultiTouch = false
                            
                            do {
                                val event = awaitPointerEvent()
                                val changes = event.changes
                                
                                if (changes.size > 1) {
                                    isMultiTouch = true
                                    hitNode = null
                                    draggingNode = null
                                }
                                
                                val zoomChange = event.calculateZoom()
                                val panChange = event.calculatePan()
                                val centroid = event.calculateCentroid(useCurrent = false)
                                
                                if (hitNode != null && !isMultiTouch) {
                                    if (panChange != Offset.Zero) {
                                        hitNode.x += panChange.x / scale
                                        hitNode.y += panChange.y / scale
                                        hitNode.vx = 0f
                                        hitNode.vy = 0f
                                        changes.forEach { 
                                            if (it.positionChanged()) it.consume() 
                                        }
                                    }
                                } else {
                                    if (zoomChange != 1f || panChange != Offset.Zero) {
                                        val oldScale = scale
                                        scale = (scale * zoomChange).coerceIn(0.1f, 10f)
                                        val ratio = scale / oldScale
                                        offset = centroid - (centroid - offset) * ratio + panChange
                                        changes.forEach { 
                                            if (it.positionChanged()) it.consume() 
                                        }
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                            draggingNode = null
                        }
                    }
                }
        ) {
            withTransform({
                translate(left = offset.x, top = offset.y)
                scale(scale, scale, pivot = Offset.Zero)
            }) {
                edges.forEach { edge ->
                    val start = Offset(edge.node1.x, edge.node1.y)
                    val end = Offset(edge.node2.x, edge.node2.y)
                    if (edge.isManual) {
                        drawLine(
                            color = NeonPurple.copy(alpha = 0.8f),
                            start = start,
                            end = end,
                            strokeWidth = 3.dp.toPx() / scale.coerceAtLeast(0.5f),
                            cap = StrokeCap.Round
                        )
                    } else {
                        drawLine(
                            color = NeonCyan.copy(alpha = 0.4f),
                            start = start,
                            end = end,
                            strokeWidth = 1.5.dp.toPx() / scale.coerceAtLeast(0.5f),
                            cap = StrokeCap.Round
                        )
                    }
                }

                nodes.forEach { n ->
                    val isSelected = (selectedNode?.id == n.id) || (selectedInsight?.id?.let { "insight_$it" } == n.id)
                    val centerOffset = Offset(n.x, n.y)
                    
                    val nodeColor = when (n.type) {
                        NodeType.DOCUMENT -> NeonPurple
                        NodeType.TAG -> NeonCyan
                        NodeType.INSIGHT -> Color(0xFFFFB74D) // Orange for insights
                    }

                    if (isSelected) {
                        drawCircle(
                            color = nodeColor.copy(alpha = 0.3f),
                            radius = n.radius + 20f,
                            center = centerOffset
                        )
                    }

                    drawCircle(
                        color = if (n.type == NodeType.DOCUMENT) CardsBg.copy(alpha = 0.95f) else Color(0xFF1A1A24).copy(alpha = 0.95f),
                        radius = n.radius,
                        center = centerOffset
                    )

                    drawCircle(
                        color = nodeColor,
                        radius = n.radius,
                        center = centerOffset,
                        style = Stroke(width = (if (n.type == NodeType.DOCUMENT) 3.dp else 2.dp).toPx())
                    )

                    val textStyle = TextStyle(
                        color = Color.White,
                        fontSize = if (n.type == NodeType.DOCUMENT) 12.sp else 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    val titleText = if (n.title.length > 8) n.title.take(7) + ".." else n.title
                    val textLayoutResult = textMeasurer.measure(
                        text = AnnotatedString(titleText),
                        style = textStyle
                    )
                    drawText(
                        textLayoutResult = textLayoutResult,
                        topLeft = Offset(
                            n.x - textLayoutResult.size.width / 2f,
                            n.y - textLayoutResult.size.height / 2f
                        )
                    )
                }
            }
        }

        Text(
            text = t("双指缩放 | 拖动背景平移 | 拖动节点移动", "Pinch to Zoom | Drag to Pan | Drag Nodes", viewModel),
            color = Color.Gray,
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp)
        )

        if (nodes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Hub, contentDescription = "Empty Graph", tint = Color.Gray, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = t("暂无关联图谱", "No Connection Map Yet", viewModel), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = t("请先导入文档，系统将自动构建您的第二大脑神经网。", "Import documents to build your second brain neural network.", viewModel), color = Color.Gray, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        }

        AnimatedVisibility(
            visible = selectedNode != null && selectedNode?.type == NodeType.DOCUMENT,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp)
        ) {
            selectedNode?.refDoc?.let { doc ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SecondaryCardBg),
                    modifier = Modifier.fillMaxWidth().border(1.dp, NeonPurple.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Doc", tint = NeonPurple)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = doc.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { selectedNode = null }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(text = t("标签: ", "Tags: ", viewModel), fontSize = 12.sp, color = Color.Gray)
                            doc.domains.split(",").forEach { dom ->
                                if (dom.trim().isNotEmpty()) {
                                    Box(modifier = Modifier.background(NeonCyan.copy(alpha = 0.1f), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                        Text(dom.trim(), color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.06f), modifier = Modifier.padding(vertical = 12.dp))
                        Text(text = doc.summary, fontSize = 12.sp, color = Color.LightGray, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 16.sp, modifier = Modifier.padding(bottom = 12.dp))

                        val connectedEdges = edges.filter { (it.node1.id == selectedNode!!.id || it.node2.id == selectedNode!!.id) && it.isManual }
                        if (connectedEdges.isNotEmpty()) {
                            Text(text = t("手动关联 (${connectedEdges.size}):", "Manual Links (${connectedEdges.size}):", viewModel), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                                items(connectedEdges) { edge ->
                                    val linkedNode = if (edge.node1.id == selectedNode!!.id) edge.node2 else edge.node1
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(8.dp)).border(0.5.dp, NeonPurple.copy(alpha = 0.4f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp).clickable { selectedNode = linkedNode }
                                    ) {
                                        Icon(Icons.Default.Link, contentDescription = "Link", tint = NeonPurple, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = linkedNode.title, color = Color.LightGray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 100.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.LinkOff, contentDescription = "Disconnect", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(12.dp).clickable { viewModel.removeDocumentConnection(doc.id, linkedNode.refDoc!!.id) })
                                    }
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = { showAddLinkDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = Color.White),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(36.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Default.Link, contentDescription = "Add Link", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("建立双链", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onDocClick(doc); selectedNode = null },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(36.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Details", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("详细内容", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { viewModel.selectCoachingDoc(doc); viewModel.selectTab(2); selectedNode = null },
                                border = BorderStroke(1.dp, NeonCyan),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(36.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Default.School, contentDescription = "Coach", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("导师训练", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                colors = CardDefaults.cardColors(containerColor = SecondaryCardBg),
                modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Text(t("建立双向链接", "Create Bidirectional Link", viewModel), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))
                    if (otherDocs.isEmpty()) {
                        Text(t("没有可关联的其他文档。", "No other documents available to link.", viewModel), color = Color.Gray, fontSize = 13.sp)
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                            items(otherDocs) { d ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).background(CardsBg, RoundedCornerShape(8.dp)).clickable {
                                        viewModel.addDocumentConnection(docId, d.id)
                                        showAddLinkDialog = false
                                    }.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = d.title, color = Color.White, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = { showAddLinkDialog = false }, modifier = Modifier.align(Alignment.End)) {
                        Text(t("关闭", "Close", viewModel), color = Color.Gray)
                    }
                }
            }
        }
    }

    if (selectedInsight != null) {
        Dialog(onDismissRequest = { selectedInsight = null }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SecondaryCardBg),
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFFFB74D).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lightbulb, contentDescription = "Insight", tint = Color(0xFFFFB74D))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("认知卡片", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        IconButton(onClick = { selectedInsight = null }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = selectedInsight!!.content, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        selectedInsight!!.domains.split(",").forEach { dom ->
                            if (dom.trim().isNotEmpty()) {
                                Box(modifier = Modifier.background(NeonCyan.copy(alpha = 0.1f), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                    Text(dom.trim(), color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
