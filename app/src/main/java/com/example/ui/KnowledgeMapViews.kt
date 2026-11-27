package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DocumentEntity
import com.example.data.HabitEntity
import com.example.data.InsightEntity
import com.example.data.KnowledgeLinkEntity
import com.example.data.LearningTaskEntity
import com.example.data.LifeDomainDefaults
import com.example.data.LifeDomainEntity
import com.example.data.MarkdownMindMapParser
import com.example.data.MarkdownMindNode
import com.example.data.MarkdownMindNodeType
import com.example.data.VaultMarkdownFile
import com.example.data.domainSelection
import com.example.data.toDomainIdList
import com.example.ui.theme.AccentColor
import com.example.ui.theme.BgColor
import com.example.ui.theme.BorderRule
import com.example.ui.theme.DangerColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.SurfaceColor
import com.example.ui.theme.MapGlass
import com.example.ui.theme.TactileSurfaceState
import com.example.ui.theme.tactileBevel
import com.example.ui.theme.WarmHighlight
import kotlin.math.min
import kotlin.math.roundToInt

private enum class KnowledgeNodeKind(val label: String) {
    ROOT("LifeOS"), DOMAIN("领域"), LEVEL("层级"), DOCUMENT("文档"), INSIGHT("认知"), ACTION("行动"), HABIT("习惯")
}

private data class KnowledgeRecord(
    val id: String,
    val entityId: Int,
    val title: String,
    val domain: String,
    val level: String,
    val kind: KnowledgeNodeKind,
    val document: DocumentEntity? = null
)

private data class StaticMapNode(
    val id: String,
    val title: String,
    val kind: KnowledgeNodeKind,
    val position: Offset,
    val document: DocumentEntity? = null,
    val metadata: String = "",
    val entityId: Int? = null,
    val expandable: Boolean = false,
    val expanded: Boolean = false
)

private data class StaticMapEdge(val from: String, val to: String)

private data class StaticMap(val nodes: List<StaticMapNode>, val edges: List<StaticMapEdge>, val width: Float, val height: Float)

private class RelationNode(
    val id: String,
    val title: String,
    val kind: KnowledgeNodeKind,
    initialPosition: Offset,
    val document: DocumentEntity? = null
) {
    var position by mutableStateOf(initialPosition)
}

private data class RelationEdge(val from: String, val to: String, val relation: String)

private const val MAP_NODE_WIDTH = 360f
private const val MAP_NODE_HEIGHT = 112f
private const val MIND_MAP_COLUMN_GAP = 300f
private const val MIND_MAP_ROW_GAP = 22f
private const val MIND_MAP_TEXT_MAX_WIDTH = 250

private data class MindMapVisualNode(
    val source: MarkdownMindNode,
    val position: Offset,
    val width: Float,
    val height: Float,
    val depth: Int,
    val textLayout: TextLayoutResult,
    val expanded: Boolean
)

private data class MindMapVisualEdge(
    val fromId: String,
    val toId: String
)

private data class MindMapVisualLayout(
    val nodes: List<MindMapVisualNode>,
    val edges: List<MindMapVisualEdge>,
    val width: Float,
    val height: Float
)

private data class MeasuredMindNode(
    val source: MarkdownMindNode,
    val textLayout: TextLayoutResult,
    val width: Float,
    val height: Float,
    val depth: Int,
    val children: List<MeasuredMindNode>,
    val subtreeHeight: Float
)

@Composable
fun StructuredMindMapScreen(
    viewModel: LifeOSViewModel,
    onDocClick: (DocumentEntity) -> Unit
) {
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val markdownFiles by viewModel.vaultMarkdownFiles.collectAsStateWithLifecycle()
    val activeDomains by viewModel.activeLifeDomains.collectAsStateWithLifecycle()
    val root = remember(markdownFiles, activeDomains) {
        buildLifeDomainMindMap(markdownFiles, activeDomains)
    }
    var expandedIdList by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val defaultExpandedIds = remember(root) {
        buildSet {
            add("root")
            root.children.forEach { year ->
                add(year.id)
                year.children.forEach { month ->
                    add(month.id)
                }
            }
        }
    }
    val expandedIds = remember(expandedIdList, defaultExpandedIds) {
        if (expandedIdList.isEmpty()) defaultExpandedIds else expandedIdList.toSet()
    }
    val textMeasurer = rememberTextMeasurer()
    val map = remember(root, expandedIds, textMeasurer) {
        buildMarkdownMindMapLayout(root, expandedIds, textMeasurer)
    }
    var selected by remember { mutableStateOf<MindMapVisualNode?>(null) }
    var editingNode by remember { mutableStateOf<MindMapVisualNode?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var scale by remember { mutableStateOf(0.82f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var hasFittedInitialMap by remember { mutableStateOf(false) }
    var pendingRevealId by remember { mutableStateOf<String?>(null) }

    fun fitMap() {
        if (canvasSize.width == 0 || canvasSize.height == 0 || map.nodes.isEmpty()) return
        // Long leaf labels and expand indicators need breathing room at the clip edge.
        val horizontalInset = 44f
        val availableWidth = (canvasSize.width - horizontalInset * 2f).coerceAtLeast(1f)
        val availableHeight = (canvasSize.height - 118f).coerceAtLeast(1f)
        scale = min(availableWidth / map.width, availableHeight / map.height).coerceIn(0.18f, 1f)
        offset = Offset(
            horizontalInset + (availableWidth - map.width * scale) / 2f,
            78f + (availableHeight - map.height * scale) / 2f
        )
    }

    fun activateMindNode(hit: MindMapVisualNode?) {
        selected = hit
        if (hit != null && hit.source.children.isNotEmpty()) {
            val isExpanding = hit.source.id !in expandedIds
            expandedIdList = if (isExpanding) {
                (expandedIds + hit.source.id).toList()
            } else {
                (expandedIds - hit.source.id).toList()
            }
            if (isExpanding) pendingRevealId = hit.source.id
        }
    }

    LaunchedEffect(canvasSize, map.width, map.height, markdownFiles.size) {
        if (
            !hasFittedInitialMap &&
            canvasSize.width > 0 &&
            markdownFiles.isNotEmpty() &&
            map.nodes.size > 1
        ) {
            fitMap()
            hasFittedInitialMap = true
        }
    }

    LaunchedEffect(map, pendingRevealId, canvasSize, scale) {
        val parentId = pendingRevealId ?: return@LaunchedEffect
        if (canvasSize.width == 0 || canvasSize.height == 0) return@LaunchedEffect
        val parent = map.nodes.firstOrNull { it.source.id == parentId } ?: return@LaunchedEffect
        val childIds = map.edges.filter { it.fromId == parentId }.mapTo(mutableSetOf()) { it.toId }
        val children = map.nodes.filter { it.source.id in childIds }
        if (children.isEmpty()) {
            pendingRevealId = null
            return@LaunchedEffect
        }

        val worldLeft = parent.position.x - 18f
        val worldRight = children.maxOf { it.position.x + it.width + 24f }
        val worldTop = minOf(parent.position.y, children.minOf { it.position.y }) - 24f
        val worldBottom = maxOf(
            parent.position.y + parent.height,
            children.maxOf { it.position.y + it.height }
        ) + 24f
        val viewportLeft = 16f
        val viewportRight = canvasSize.width - 16f
        val viewportTop = 66f
        val viewportBottom = canvasSize.height - 16f
        var next = offset

        val screenRight = worldRight * scale + next.x
        if (screenRight > viewportRight) next = next.copy(x = next.x - (screenRight - viewportRight))
        val screenLeft = worldLeft * scale + next.x
        if (screenLeft < viewportLeft) next = next.copy(x = next.x + (viewportLeft - screenLeft))

        val screenBottom = worldBottom * scale + next.y
        if (screenBottom > viewportBottom) next = next.copy(y = next.y - (screenBottom - viewportBottom))
        val screenTop = worldTop * scale + next.y
        if (screenTop < viewportTop) next = next.copy(y = next.y + (viewportTop - screenTop))

        offset = next
        pendingRevealId = null
    }

    MapCanvasShell(
        title = "Markdown 思维导图",
        summary = "${markdownFiles.size} 个文件 · ${map.nodes.size} 个节点 · 单击展开 · 选中可编辑",
        scale = scale,
        onZoomOut = { scale = (scale * 0.82f).coerceAtLeast(0.25f) },
        onZoomIn = { scale = (scale * 1.22f).coerceAtMost(2.4f) },
        onFit = ::fitMap,
        selectedTitle = selected?.source?.title,
        selectedMeta = selected?.source?.let { node ->
            "${node.type.name.lowercase().replaceFirstChar { it.uppercase() }} · ${node.children.size} 个下级"
        },
        onOpenSource = null,
        onEditSelected = selected?.takeIf { it.source.isEditable }?.let { node ->
            { editingNode = node }
        },
        compactControls = true
    ) {
        if (markdownFiles.isEmpty()) {
            MapEmptyState("还没有 Markdown 内容", "先记录或连接 Vault，结构图会直接从 Markdown 的目录、标题和列表生成。")
            return@MapCanvasShell
        }
        val density = LocalDensity.current
        val semanticTouchPx = with(density) { 48.dp.toPx() }
        Box(Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("structured_mind_map")
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(map, expandedIds) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val tapPosition = down.position
                        var moved = false
                        var transformed = false
                        do {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.filter { it.pressed }
                            when {
                                pressed.size >= 2 -> {
                                    transformed = true
                                    moved = true
                                    val centroid = event.calculateCentroid(useCurrent = true)
                                    val pan = event.calculatePan()
                                    val zoom = event.calculateZoom()
                                    val previous = scale
                                    val next = (scale * zoom).coerceIn(0.18f, 2.4f)
                                    offset = centroid - (centroid - offset) / previous * next + pan
                                    scale = next
                                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                                }
                                pressed.size == 1 -> {
                                    val change = pressed.first()
                                    if ((change.position - tapPosition).getDistance() > viewConfiguration.touchSlop) {
                                        moved = true
                                    }
                                    if (moved && !transformed) {
                                        offset += change.position - change.previousPosition
                                        change.consume()
                                    }
                                }
                            }
                        } while (event.changes.any { it.pressed })

                        if (!moved && !transformed) {
                            val world = (tapPosition - offset) / scale
                            val hit = map.nodes.lastOrNull { mindNodeHit(it, world) }
                            activateMindNode(hit)
                        }
                    }
                }
            ) {
                withTransform({
                    translate(offset.x, offset.y)
                    scale(scale, scale, pivot = Offset.Zero)
                }) {
                    val byId = map.nodes.associateBy { it.source.id }
                    map.edges.forEach { edge ->
                        val from = byId[edge.fromId] ?: return@forEach
                        val to = byId[edge.toId] ?: return@forEach
                        drawMindMapBranch(from, to, scale)
                    }
                    map.nodes.forEach { node ->
                        drawMindMapNode(node, node.source.id == selected?.source?.id, scale)
                    }
                }
            }
            map.nodes.forEach { node ->
                val center = offset + Offset(
                    node.position.x + node.width / 2f,
                    node.position.y + node.height / 2f
                ) * scale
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
                            contentDescription = "思维节点：${node.source.title}"
                            stateDescription = when {
                                node.source.children.isEmpty() -> "叶节点"
                                node.expanded -> "已展开"
                                else -> "已收起"
                            }
                            onClick(label = "选择或展开节点") {
                                activateMindNode(node)
                                true
                            }
                        }
                )
            }
        }
    }

    editingNode?.let { node ->
        EditKnowledgeNodeDialog(
            initialValue = node.source.title,
            onDismiss = { editingNode = null },
            onSave = { value ->
                node.source.editRef?.let { viewModel.updateMarkdownMindNode(it, value) }
                editingNode = null
                selected = null
            }
        )
    }
}

private fun buildLifeDomainMindMap(
    files: List<VaultMarkdownFile>,
    domains: List<LifeDomainEntity>
): MarkdownMindNode {
    val parsedRoot = MarkdownMindMapParser.build(files, rootTitle = "LifeOS")
    val fileByPath = files.associateBy { it.relativePath.replace('\\', '/').trim('/') }
    fun flatten(node: MarkdownMindNode): List<MarkdownMindNode> =
        if (node.type == MarkdownMindNodeType.FILE) listOf(node)
        else node.children.flatMap(::flatten)

    val domainById = domains.associateBy { it.id }
    val buckets = linkedMapOf<
        String,
        MutableMap<String, MutableMap<String, MutableMap<String, MutableList<MarkdownMindNode>>>>
    >()
    flatten(parsedRoot).forEach { fileNode ->
        val path = fileNode.relativePath.orEmpty()
        val source = fileByPath[path] ?: return@forEach
        val metadata = source.metadata
        val selection = domainSelection(
            primaryDomainId = metadata["primary_domain"].orEmpty(),
            secondaryDomainIds = metadata["secondary_domains"].orEmpty(),
            legacyDomains = metadata["domains"].orEmpty(),
            available = domains
        )
        val primary = selection.primaryId
        val secondary = selection.secondaryIds
        val segments = path.split('/').filter { it.isNotBlank() }
        val yearIndex = segments.indexOfFirst { it.matches(Regex("""20\d{2}""")) }
        val year = segments.getOrNull(yearIndex).takeIf { yearIndex >= 0 } ?: "未归档"
        val month = segments.getOrNull(yearIndex + 1)
            ?.takeIf { it.matches(Regex("""0[1-9]|1[0-2]""")) }
            ?: "未归档"
        val type = when (metadata["type"].orEmpty().lowercase()) {
            "insight" -> "认知"
            "action" -> "行动"
            "habit" -> "习惯"
            "review" -> "复盘"
            "document", "note", "book", "capture" -> "知识库"
            else -> "Markdown"
        }
        fun add(domainId: String, node: MarkdownMindNode) {
            buckets.getOrPut(year) { linkedMapOf() }
                .getOrPut(month) { linkedMapOf() }
                .getOrPut(domainId) { linkedMapOf() }
                .getOrPut(type) { mutableListOf() }
                .add(node)
        }
        add(primary, fileNode)
        secondary.forEach { secondaryId ->
            val name = domainById[secondaryId]?.name ?: secondaryId
            add(
                secondaryId,
                fileNode.copy(
                    id = "secondary:$path:$secondaryId",
                    title = "${fileNode.title} ↗ $name",
                    editRef = fileNode.editRef,
                    children = emptyList()
                )
            )
        }
    }

    val years = buckets.toSortedMap().map { (year, months) ->
        MarkdownMindNode(
            id = "year:$year",
            title = year,
            type = MarkdownMindNodeType.FOLDER,
            children = months.toSortedMap().map { (month, domainBuckets) ->
                MarkdownMindNode(
                    id = "month:$year:$month",
                    title = month,
                    type = MarkdownMindNodeType.FOLDER,
                    children = domainBuckets.toSortedMap(compareBy { domainById[it]?.sortOrder ?: Int.MAX_VALUE })
                        .map { (domainId, typeBuckets) ->
                            MarkdownMindNode(
                                id = "domain:$year:$month:$domainId",
                                title = domainById[domainId]?.name ?: domainId,
                                type = MarkdownMindNodeType.FOLDER,
                                children = typeBuckets.toSortedMap().map { (type, nodes) ->
                                    MarkdownMindNode(
                                        id = "type:$year:$month:$domainId:$type",
                                        title = type,
                                        type = MarkdownMindNodeType.FOLDER,
                                        children = nodes.sortedBy { it.title.lowercase() }
                                    )
                                }
                            )
                        }
                )
            }
        )
    }
    return MarkdownMindNode(
        id = "root",
        title = "LifeOS",
        type = MarkdownMindNodeType.ROOT,
        children = years
    )
}

private fun buildMarkdownMindMapLayout(
    root: MarkdownMindNode,
    expandedIds: Set<String>,
    textMeasurer: TextMeasurer
): MindMapVisualLayout {
    fun measure(node: MarkdownMindNode, depth: Int): MeasuredMindNode {
        val style = mindMapTextStyle(node.type, depth)
        val textLayout = textMeasurer.measure(
            text = AnnotatedString(node.title),
            style = style,
            constraints = Constraints(maxWidth = MIND_MAP_TEXT_MAX_WIDTH)
        )
        val width = (textLayout.size.width + 18f).coerceIn(68f, MIND_MAP_TEXT_MAX_WIDTH + 18f)
        val height = (textLayout.size.height + 14f).coerceAtLeast(34f)
        val visibleChildren = if (node.id in expandedIds) node.children else emptyList()
        val children = visibleChildren.map { measure(it, depth + 1) }
        val childrenHeight = children.sumOf { it.subtreeHeight.toDouble() }.toFloat() +
            MIND_MAP_ROW_GAP * (children.size - 1).coerceAtLeast(0)
        return MeasuredMindNode(
            source = node,
            textLayout = textLayout,
            width = width,
            height = height,
            depth = depth,
            children = children,
            subtreeHeight = maxOf(height, childrenHeight)
        )
    }

    val measuredRoot = measure(root, 0)
    val nodes = mutableListOf<MindMapVisualNode>()
    val edges = mutableListOf<MindMapVisualEdge>()
    var maxRight = 0f

    fun place(node: MeasuredMindNode, top: Float): Float {
        val childrenTotalHeight = node.children.sumOf { it.subtreeHeight.toDouble() }.toFloat() +
            MIND_MAP_ROW_GAP * (node.children.size - 1).coerceAtLeast(0)
        var childTop = top + ((node.subtreeHeight - childrenTotalHeight) / 2f).coerceAtLeast(0f)
        val childCenters = node.children.map { child ->
            val center = place(child, childTop)
            childTop += child.subtreeHeight + MIND_MAP_ROW_GAP
            edges += MindMapVisualEdge(node.source.id, child.source.id)
            center
        }
        val centerY = if (childCenters.isEmpty()) {
            top + node.subtreeHeight / 2f
        } else {
            (childCenters.first() + childCenters.last()) / 2f
        }
        val position = Offset(28f + node.depth * MIND_MAP_COLUMN_GAP, centerY - node.height / 2f)
        nodes += MindMapVisualNode(
            source = node.source,
            position = position,
            width = node.width,
            height = node.height,
            depth = node.depth,
            textLayout = node.textLayout,
            expanded = node.source.id in expandedIds
        )
        maxRight = maxOf(maxRight, position.x + node.width + 64f)
        return centerY
    }

    place(measuredRoot, 18f)
    return MindMapVisualLayout(
        nodes = nodes,
        edges = edges,
        width = maxRight.coerceAtLeast(360f),
        height = (measuredRoot.subtreeHeight + 36f).coerceAtLeast(220f)
    )
}

private fun mindMapTextStyle(type: MarkdownMindNodeType, depth: Int): TextStyle = TextStyle(
    color = FgColor,
    fontFamily = if (type == MarkdownMindNodeType.ROOT) FontFamily.Serif else FontFamily.SansSerif,
    fontSize = when (type) {
        MarkdownMindNodeType.ROOT -> 18.sp
        MarkdownMindNodeType.FOLDER -> 15.sp
        MarkdownMindNodeType.FILE -> 14.sp
        MarkdownMindNodeType.HEADING -> if (depth <= 3) 13.sp else 12.sp
        else -> 12.sp
    },
    lineHeight = when (type) {
        MarkdownMindNodeType.ROOT -> 24.sp
        MarkdownMindNodeType.FOLDER -> 21.sp
        else -> 18.sp
    },
    fontWeight = when (type) {
        MarkdownMindNodeType.ROOT -> FontWeight.Bold
        MarkdownMindNodeType.FOLDER, MarkdownMindNodeType.FILE -> FontWeight.SemiBold
        MarkdownMindNodeType.HEADING -> FontWeight.Medium
        else -> FontWeight.Normal
    }
)

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMindMapBranch(
    from: MindMapVisualNode,
    to: MindMapVisualNode,
    scale: Float
) {
    val start = Offset(from.position.x + from.width + 6f, from.position.y + from.height - 5f)
    val end = Offset(to.position.x, to.position.y + to.height - 5f)
    val bend = (end.x - start.x).coerceAtLeast(28f) * 0.48f
    val path = Path().apply {
        moveTo(start.x, start.y)
        cubicTo(start.x + bend, start.y, end.x - bend, end.y, end.x, end.y)
    }
    drawPath(
        path = path,
        color = mindMapNodeColor(to.source).copy(alpha = 0.48f),
        style = Stroke(width = 2.2f / scale.coerceAtLeast(0.45f), cap = StrokeCap.Round)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMindMapNode(
    node: MindMapVisualNode,
    selected: Boolean,
    scale: Float
) {
    val color = mindMapNodeColor(node.source)
    if (selected) {
        drawRoundRect(
            color = color.copy(alpha = 0.1f),
            topLeft = node.position - Offset(7f, 3f),
            size = Size(node.width + 14f, node.height + 6f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(7f)
        )
    }
    drawText(
        textLayoutResult = node.textLayout,
        topLeft = node.position + Offset(8f, 3f)
    )
    val lineY = node.position.y + node.height - 5f
    drawLine(
        color = color,
        start = Offset(node.position.x, lineY),
        end = Offset(node.position.x + node.width, lineY),
        strokeWidth = (if (node.source.type == MarkdownMindNodeType.ROOT) 3.2f else 2f) /
            scale.coerceAtLeast(0.45f),
        cap = StrokeCap.Round
    )
    if (node.source.children.isNotEmpty()) {
        val center = Offset(node.position.x + node.width + 6f, lineY)
        drawCircle(
            color = SurfaceColor,
            radius = 7f,
            center = center
        )
        drawCircle(
            color = color,
            radius = 7f,
            center = center,
            style = Stroke(width = 2f / scale.coerceAtLeast(0.45f))
        )
        if (!node.expanded) {
            drawCircle(color = color, radius = 3.2f, center = center)
        }
    }
}

private fun mindNodeHit(node: MindMapVisualNode, point: Offset): Boolean =
    point.x in (node.position.x - 14f)..(node.position.x + node.width + 28f) &&
        point.y in (node.position.y - 14f)..(node.position.y + node.height + 14f)

private fun mindMapNodeColor(node: MarkdownMindNode): Color = when (node.type) {
    MarkdownMindNodeType.ROOT -> AccentColor
    MarkdownMindNodeType.FOLDER -> Fg2Color
    MarkdownMindNodeType.FILE -> SignalBlue
    MarkdownMindNodeType.HEADING -> AccentColor
    MarkdownMindNodeType.LIST_ITEM -> WarmHighlight
    MarkdownMindNodeType.CODE -> Fg2Color
    MarkdownMindNodeType.PARAGRAPH -> MutedColor
}

@Composable
fun RelationshipGraphScreen(
    viewModel: LifeOSViewModel,
    onDocClick: (DocumentEntity) -> Unit
) {
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val tasks by viewModel.learningTasks.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val links by viewModel.knowledgeLinks.collectAsStateWithLifecycle()
    val manualConnections by viewModel.manualConnections.collectAsStateWithLifecycle()
    val graph = remember(documents, insights, tasks, habits, links, manualConnections) {
        buildRelationshipGraph(documents, insights, tasks, habits, links, manualConnections)
    }
    val allNodes = graph.first
    val allEdges = graph.second
    var showAll by rememberSaveable { mutableStateOf(false) }
    val focusedIds = remember(allNodes, allEdges) { focusedRelationshipIds(allNodes, allEdges) }
    val nodes = remember(allNodes, focusedIds, showAll) {
        if (showAll || allNodes.size <= 14) allNodes else allNodes.filter { it.id in focusedIds }
    }
    val visibleIds = remember(nodes) { nodes.map { it.id }.toSet() }
    val edges = remember(allEdges, visibleIds) { allEdges.filter { it.from in visibleIds && it.to in visibleIds } }
    var selected by remember { mutableStateOf<RelationNode?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var scale by remember { mutableStateOf(0.78f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var draggedNode by remember { mutableStateOf<RelationNode?>(null) }
    var initialLayoutApplied by remember(nodes) { mutableStateOf(false) }
    val textMeasurer = rememberTextMeasurer()

    fun fitGraph() {
        if (canvasSize.width == 0 || canvasSize.height == 0 || nodes.isEmpty()) return
        val minX = nodes.minOf { it.position.x }
        val maxX = nodes.maxOf { it.position.x + MAP_NODE_WIDTH }
        val minY = nodes.minOf { it.position.y }
        val maxY = nodes.maxOf { it.position.y + MAP_NODE_HEIGHT }
        val graphWidth = (maxX - minX).coerceAtLeast(1f)
        val graphHeight = (maxY - minY).coerceAtLeast(1f)
        val availableWidth = canvasSize.width - 48f
        val availableHeight = canvasSize.height - 190f
        scale = min(availableWidth / graphWidth, availableHeight / graphHeight).coerceIn(0.32f, 1f)
        offset = Offset(24f - minX * scale, 250f - minY * scale)
    }

    LaunchedEffect(canvasSize, nodes) {
        if (!initialLayoutApplied && canvasSize.width > 0) {
            if (!showAll && nodes.size <= 14) {
                fitGraph()
            } else {
                scale = 0.72f
                offset = Offset(24f, 260f)
            }
            initialLayoutApplied = true
        }
    }

    MapCanvasShell(
        title = "自由关系图",
        summary = "${nodes.size} 个节点 · ${edges.size} 条关系",
        scale = scale,
        onZoomOut = { scale = (scale * 0.82f).coerceAtLeast(0.25f) },
        onZoomIn = { scale = (scale * 1.22f).coerceAtMost(2.6f) },
        onFit = ::fitGraph,
        selectedTitle = selected?.title,
        selectedMeta = selected?.let { "${it.kind.label} · ${edges.count { edge -> edge.from == it.id || edge.to == it.id }} 条连接" },
        onOpenSource = selected?.document?.let { doc -> { onDocClick(doc) } },
        legend = true,
        viewActionLabel = if (showAll) "聚焦" else "全部",
        onViewAction = {
            showAll = !showAll
            selected = null
        }
    ) {
        if (nodes.isEmpty() || edges.isEmpty()) {
            MapEmptyState("还没有可追溯关系", "从文档形成认知或行动后，来源于、支持、实践、关联与反思关系会出现在这里。")
            return@MapCanvasShell
        }
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("relationship_graph")
                .onSizeChanged { canvasSize = it }
                .pointerInput(nodes, scale, offset) {
                    detectTapGestures { tap ->
                        val world = (tap - offset) / scale
                        selected = nodes.lastOrNull { node -> nodeHit(node.position, world) }
                    }
                }
                .pointerInput(nodes, scale) {
                    detectDragGestures(
                        onDragStart = { start ->
                            val world = (start - offset) / scale
                            draggedNode = nodes.lastOrNull { node -> nodeHit(node.position, world) }
                        },
                        onDragEnd = { draggedNode = null },
                        onDragCancel = { draggedNode = null }
                    ) { change, drag ->
                        change.consume()
                        draggedNode?.let { node -> node.position += drag / scale } ?: run { offset += drag }
                    }
                }
                .pointerInput(nodes) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        val previous = scale
                        val next = (scale * zoom).coerceIn(0.25f, 2.6f)
                        offset = centroid - (centroid - offset) / previous * next + pan
                        scale = next
                    }
                }
        ) {
            withTransform({
                translate(offset.x, offset.y)
                scale(scale, scale, pivot = Offset.Zero)
            }) {
                val byId = nodes.associateBy { it.id }
                edges.forEach { edge ->
                    val from = byId[edge.from] ?: return@forEach
                    val to = byId[edge.to] ?: return@forEach
                    val start = from.position + Offset(MAP_NODE_WIDTH / 2f, MAP_NODE_HEIGHT / 2f)
                    val end = to.position + Offset(MAP_NODE_WIDTH / 2f, MAP_NODE_HEIGHT / 2f)
                    val color = relationColor(edge.relation)
                    val active = selected?.id == edge.from || selected?.id == edge.to
                    drawLine(
                        color.copy(alpha = when {
                            selected == null -> 0.34f
                            active -> 0.9f
                            else -> 0.12f
                        }),
                        start,
                        end,
                        (if (active) 3.2f else 1.8f) / scale.coerceAtLeast(0.45f),
                        cap = StrokeCap.Round
                    )
                    val midpoint = (start + end) / 2f
                    if (selected != null && !active) return@forEach
                    val label = textMeasurer.measure(
                        edge.relation,
                        style = TextStyle(color = color, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                    )
                    drawRoundRect(
                        color = SurfaceColor.copy(alpha = 0.92f),
                        topLeft = midpoint - Offset(label.size.width / 2f + 5f, label.size.height / 2f + 2f),
                        size = Size(label.size.width + 10f, label.size.height + 4f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
                    )
                    drawText(label, topLeft = midpoint - Offset(label.size.width / 2f, label.size.height / 2f))
                }
                nodes.forEach { node ->
                    drawRelationNode(node, node.id == selected?.id, textMeasurer)
                }
            }
        }
    }
}

@Composable
private fun MapCanvasShell(
    title: String,
    summary: String,
    scale: Float,
    onZoomOut: () -> Unit,
    onZoomIn: () -> Unit,
    onFit: () -> Unit,
    selectedTitle: String?,
    selectedMeta: String?,
    onOpenSource: (() -> Unit)?,
    onEditSelected: (() -> Unit)? = null,
    legend: Boolean = false,
    viewActionLabel: String? = null,
    onViewAction: (() -> Unit)? = null,
    compactControls: Boolean = false,
    content: @Composable () -> Unit
) {
    Box(Modifier.fillMaxSize().clipToBounds().background(BgColor)) {
        content()
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                modifier = Modifier.tactileBevel(TactileSurfaceState.Raised, 7.dp),
                color = MapGlass,
                shape = RoundedCornerShape(7.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderRule)
            ) {
                Row(
                    Modifier.fillMaxWidth().height(if (compactControls) 48.dp else 56.dp).padding(start = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(title, color = FgColor, fontWeight = FontWeight.SemiBold)
                        Text(summary, color = MutedColor, style = MaterialTheme.typography.bodySmall)
                    }
                    if (viewActionLabel != null && onViewAction != null) {
                        TextButton(onClick = onViewAction) { Text(viewActionLabel) }
                    }
                    if (!compactControls) {
                        IconButton(onClick = onZoomOut, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = "缩小")
                        }
                        Text("${(scale * 100).roundToInt()}%", color = MutedColor, style = MaterialTheme.typography.labelSmall)
                        IconButton(onClick = onZoomIn, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "放大")
                        }
                    }
                    IconButton(onClick = onFit, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.CenterFocusStrong, contentDescription = "适配屏幕")
                    }
                }
            }
            if (legend) RelationLegend()
        }
        if (selectedTitle != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(10.dp)
                    .testTag("map_selected_node"),
                color = MapGlass,
                shape = RoundedCornerShape(7.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderRule)
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(selectedTitle, color = FgColor, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        if (!selectedMeta.isNullOrBlank()) Text(selectedMeta, color = MutedColor, style = MaterialTheme.typography.bodySmall)
                    }
                    if (onEditSelected != null) TextButton(onClick = onEditSelected) { Text("编辑") }
                    if (onOpenSource != null) TextButton(onClick = onOpenSource) { Text("打开来源") }
                }
            }
        }
    }
}

@Composable
fun TodayMindMap(
    tasks: List<LearningTaskEntity>,
    habits: List<HabitEntity>,
    insights: List<InsightEntity>,
    documents: List<DocumentEntity>,
    full: Boolean = false,
    modifier: Modifier = Modifier
) {
    var expandedBranches by rememberSaveable {
        mutableStateOf(setOf("action", "habit", "insight"))
    }
    val sourceNames = remember(documents) { documents.associate { it.id to it.title } }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (full) 390.dp else 190.dp)
            .testTag("today_mind_map")
            .tactileBevel(TactileSurfaceState.Inset, 20.dp),
        color = com.example.ui.theme.SurfaceInset,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.tactileBevel(TactileSurfaceState.Flat, 13.dp),
                color = AccentColor,
                contentColor = Color.White,
                shape = RoundedCornerShape(13.dp),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(
                    Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("今日", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(
                        "${tasks.size} 行动 · ${habits.size} 习惯 · ${insights.size} 认知",
                        color = Color.White.copy(alpha = 0.84f),
                        fontSize = 9.sp
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().then(if (full) Modifier.weight(1f) else Modifier),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.Top
            ) {
                XMindTodayBranch(
                    modifier = Modifier.weight(1f),
                    label = "行动",
                    values = tasks.map { task ->
                        DailyMindLeaf(
                            title = task.title,
                            meta = listOfNotNull(
                                task.primaryDomainId.takeIf { it.isNotBlank() },
                                task.linkedDocId?.let(sourceNames::get)
                            ).joinToString(" · ")
                        )
                    },
                    expanded = "action" in expandedBranches,
                    maxItems = if (full) 8 else 3,
                    onToggle = { expandedBranches = expandedBranches.toggle("action") }
                )
                XMindTodayBranch(
                    modifier = Modifier.weight(1f),
                    label = "习惯",
                    values = habits.map { habit -> DailyMindLeaf(habit.title, habit.primaryDomainId) },
                    expanded = "habit" in expandedBranches,
                    maxItems = if (full) 8 else 3,
                    onToggle = { expandedBranches = expandedBranches.toggle("habit") }
                )
                XMindTodayBranch(
                    modifier = Modifier.weight(1f),
                    label = "认知",
                    values = insights.map { insight ->
                        DailyMindLeaf(
                            title = insight.content,
                            meta = listOfNotNull(
                                insight.primaryDomainId.takeIf { it.isNotBlank() },
                                insight.documentId?.let(sourceNames::get)
                            ).joinToString(" · ")
                        )
                    },
                    expanded = "insight" in expandedBranches,
                    maxItems = if (full) 8 else 3,
                    onToggle = { expandedBranches = expandedBranches.toggle("insight") }
                )
            }
        }
    }
}

@Composable
fun TodayMindMapPrototype(
    tasks: List<LearningTaskEntity>,
    habits: List<HabitEntity>,
    insights: List<InsightEntity>,
    documents: List<DocumentEntity>,
    full: Boolean = false,
    modifier: Modifier = Modifier
) {
    var expandedBranches by rememberSaveable {
        mutableStateOf(setOf("action", "habit", "insight"))
    }
    val sourceNames = remember(documents) { documents.associate { it.id to it.title } }
    val branches = listOf(
        TodayMindMapPrototypeBranch(
            id = "action",
            label = "行动",
            color = WarmHighlight,
            values = tasks.map { task ->
                DailyMindLeaf(
                    title = task.title,
                    meta = listOfNotNull(
                        task.primaryDomainId.takeIf { it.isNotBlank() },
                        task.linkedDocId?.let(sourceNames::get)
                    ).joinToString(" · ")
                )
            }
        ),
        TodayMindMapPrototypeBranch(
            id = "habit",
            label = "习惯",
            color = SignalBlue,
            values = habits.map { habit -> DailyMindLeaf(habit.title, habit.primaryDomainId) }
        ),
        TodayMindMapPrototypeBranch(
            id = "insight",
            label = "认知",
            color = AccentColor,
            values = insights.map { insight ->
                DailyMindLeaf(
                    title = insight.content,
                    meta = listOfNotNull(
                        insight.primaryDomainId.takeIf { it.isNotBlank() },
                        insight.documentId?.let(sourceNames::get)
                    ).joinToString(" · ")
                )
            }
        )
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(if (full) 1.9f else 2.0f)
            .testTag("today_mind_map")
            .tactileBevel(TactileSurfaceState.Raised, 20.dp),
        color = SurfaceColor,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 14.dp)) {
            TodayMindMapPrototypeConnections(
                modifier = Modifier.fillMaxSize(),
                branchColors = branches.map { it.color }
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(if (full) 88.dp else 76.dp)
                    .padding(start = 4.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "今天",
                    color = FgColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (full) 18.sp else 16.sp
                )
                Box(Modifier.width(52.dp).height(2.dp).background(AccentColor))
                Text(
                    text = "${tasks.size + habits.size + insights.size} 项",
                    color = MutedColor,
                    fontSize = 9.sp
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = if (full) 104.dp else 88.dp, end = 3.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                branches.forEach { branch ->
                    TodayMindMapPrototypeBranchRow(
                        branch = branch,
                        expanded = branch.id in expandedBranches,
                        maxItems = if (full) 8 else 1,
                        full = full,
                        onToggle = { expandedBranches = expandedBranches.toggle(branch.id) }
                    )
                }
            }
        }
    }
}

private data class TodayMindMapPrototypeBranch(
    val id: String,
    val label: String,
    val color: Color,
    val values: List<DailyMindLeaf>
)

@Composable
private fun TodayMindMapPrototypeBranchRow(
    branch: TodayMindMapPrototypeBranch,
    expanded: Boolean,
    maxItems: Int,
    full: Boolean,
    onToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = branch.values.isNotEmpty(), onClick = onToggle)
            .padding(horizontal = 7.dp, vertical = if (full) 8.dp else 5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = branch.label,
                color = branch.color,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (full) 13.sp else 11.sp
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = if (expanded) branch.values.firstOrNull()?.title ?: "暂无内容" else "${branch.values.size} 项",
                color = Fg2Color,
                fontSize = if (full) 12.sp else 10.sp,
                maxLines = if (full) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (branch.values.isNotEmpty()) {
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                    contentDescription = if (expanded) "收起${branch.label}分支" else "展开${branch.label}分支",
                    tint = branch.color,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        if (expanded && branch.values.size > 1) {
            branch.values.drop(1).take((maxItems - 1).coerceAtLeast(0)).forEach { value ->
                Text(
                    text = value.title,
                    color = Fg2Color,
                    fontSize = if (full) 11.sp else 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 2.dp)
                )
                if (full && value.meta.isNotBlank()) {
                    Text(
                        text = value.meta,
                        color = MutedColor,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(branch.color.copy(alpha = 0.7f)))
    }
}

@Composable
private fun TodayMindMapPrototypeConnections(modifier: Modifier, branchColors: List<Color>) {
    Canvas(modifier) {
        val rootX = 45.dp.toPx()
        val rootY = size.height / 2f
        val branchX = 96.dp.toPx().coerceAtMost(size.width - 4.dp.toPx())
        val bend = 30.dp.toPx()

        branchColors.forEachIndexed { index, color ->
            val branchY = size.height * (index + 1f) / (branchColors.size + 1f)
            val path = Path().apply {
                moveTo(rootX, rootY)
                cubicTo(rootX + bend, rootY, branchX - bend, branchY, branchX, branchY)
            }
            drawPath(path, color = color.copy(alpha = 0.58f), style = Stroke(width = 1.5.dp.toPx()))
        }
    }
}

private data class DailyMindLeaf(val title: String, val meta: String)

@Composable
private fun XMindTodayBranch(
    modifier: Modifier,
    label: String,
    values: List<DailyMindLeaf>,
    expanded: Boolean,
    maxItems: Int,
    onToggle: () -> Unit
) {
    Surface(
        modifier = modifier
            .clickable(enabled = values.isNotEmpty(), onClick = onToggle)
            .tactileBevel(TactileSurfaceState.Flat, 13.dp),
        color = SurfaceColor,
        shape = RoundedCornerShape(13.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = AccentColor, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f))
                if (values.isNotEmpty()) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                        contentDescription = if (expanded) "收起${label}分支" else "展开${label}分支",
                        tint = AccentColor,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            if (expanded) {
                if (values.isEmpty()) {
                    MindMapItem("暂无内容")
                } else {
                    values.take(maxItems).forEach { value -> MindMapItem(value.title) }
                }
            } else {
                MindMapItem("${values.size} 项")
            }
        }
    }
}

@Composable
private fun MindMapItem(text: String) {
    Surface(
        color = com.example.ui.theme.SurfaceInset,
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Text(
            text = text,
            color = Fg2Color,
            fontSize = 9.sp,
            lineHeight = 12.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 5.dp)
        )
    }
}

private fun Set<String>.toggle(id: String): Set<String> =
    if (id in this) this - id else this + id

@Composable
private fun EditKnowledgeNodeDialog(
    initialValue: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var value by remember(initialValue) { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑节点") },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text("节点内容") },
                minLines = 2,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(value) }, enabled = value.isNotBlank()) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun RelationLegend() {
    Surface(color = SurfaceColor.copy(alpha = 0.94f), shape = RoundedCornerShape(6.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("来源于", "支持", "实践", "关联", "反思于").forEach { relation ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).background(relationColor(relation), RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(4.dp))
                    Text(relation, color = Fg2Color, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun MapEmptyState(title: String, body: String) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, color = FgColor, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(body, color = MutedColor, style = MaterialTheme.typography.bodySmall)
    }
}

private fun buildKnowledgeRecords(
    documents: List<DocumentEntity>,
    insights: List<InsightEntity>,
    tasks: List<LearningTaskEntity>,
    habits: List<HabitEntity>
): List<KnowledgeRecord> = buildList {
    documents.forEach { doc ->
        add(KnowledgeRecord("document:${doc.id}", doc.id, doc.title, primaryDomain(doc.domains), displayLevel(doc.cognitiveLevel), KnowledgeNodeKind.DOCUMENT, doc))
    }
    insights.forEach { insight ->
        add(KnowledgeRecord("insight:${insight.id}", insight.id, insight.content, primaryDomain(insight.domains), displayLevel(insight.cognitiveLevel), KnowledgeNodeKind.INSIGHT, documents.firstOrNull { it.id == insight.documentId }))
    }
    tasks.filterNot { it.isCompleted }.forEach { task ->
        add(KnowledgeRecord("task:${task.id}", task.id, task.title, primaryDomain(task.domains), "行动", KnowledgeNodeKind.ACTION, documents.firstOrNull { it.id == task.linkedDocId }))
    }
    habits.filter { it.isActive }.forEach { habit ->
        add(KnowledgeRecord("habit:${habit.id}", habit.id, habit.title, primaryDomain(habit.domains), "习惯", KnowledgeNodeKind.HABIT, documents.firstOrNull { it.id == habit.sourceDocumentId }))
    }
}

private fun buildStructuredMap(records: List<KnowledgeRecord>, expandedIds: Set<String>): StaticMap {
    val nodes = mutableListOf<StaticMapNode>()
    val edges = mutableListOf<StaticMapEdge>()
    var yCursor = 24f
    val rootId = "root"
    var maxDepth = 0
    if (rootId in expandedIds) {
        maxDepth = 1
        records.groupBy { it.domain }.toSortedMap().forEach { (domain, domainRecords) ->
            val domainId = "domain:$domain"
            val domainStart = yCursor
            if (domainId in expandedIds) {
                maxDepth = maxOf(maxDepth, 2)
                domainRecords.groupBy { it.level }.toSortedMap().forEach { (level, levelRecords) ->
                    val levelId = "level:$domain:$level"
                    val levelStart = yCursor
                    if (levelId in expandedIds) {
                        maxDepth = 3
                        levelRecords.take(8).forEach { record ->
                            nodes += StaticMapNode(
                                id = record.id,
                                title = record.title,
                                kind = record.kind,
                                position = Offset(1320f, yCursor),
                                document = record.document,
                                metadata = "${record.domain} · ${record.level} · ${record.kind.label}",
                                entityId = record.entityId
                            )
                            edges += StaticMapEdge(levelId, record.id)
                            yCursor += 136f
                        }
                    } else {
                        yCursor += 136f
                    }
                    val levelY = levelStart + ((yCursor - levelStart - 136f).coerceAtLeast(0f) / 2f)
                    nodes += StaticMapNode(
                        id = levelId,
                        title = level,
                        kind = KnowledgeNodeKind.LEVEL,
                        position = Offset(880f, levelY),
                        metadata = "$domain · ${levelRecords.size} 项",
                        expandable = true,
                        expanded = levelId in expandedIds
                    )
                    edges += StaticMapEdge(domainId, levelId)
                }
            } else {
                yCursor += 136f
            }
            val domainY = domainStart + ((yCursor - domainStart - 136f).coerceAtLeast(0f) / 2f)
            nodes += StaticMapNode(
                id = domainId,
                title = domain,
                kind = KnowledgeNodeKind.DOMAIN,
                position = Offset(440f, domainY),
                metadata = "${domainRecords.size} 项内容",
                expandable = true,
                expanded = domainId in expandedIds
            )
            edges += StaticMapEdge(rootId, domainId)
        }
    }
    val mapHeight = yCursor.coerceAtLeast(260f)
    nodes += StaticMapNode(
        id = rootId,
        title = "我的 LifeOS",
        kind = KnowledgeNodeKind.ROOT,
        position = Offset(0f, mapHeight / 2f - MAP_NODE_HEIGHT / 2f),
        metadata = "${records.size} 项内容",
        expandable = true,
        expanded = rootId in expandedIds
    )
    val width = when (maxDepth) { 0 -> 400f; 1 -> 840f; 2 -> 1280f; else -> 1720f }
    return StaticMap(nodes, edges, width, mapHeight + 24f)
}

private fun buildRelationshipGraph(
    documents: List<DocumentEntity>,
    insights: List<InsightEntity>,
    tasks: List<LearningTaskEntity>,
    habits: List<HabitEntity>,
    storedLinks: List<KnowledgeLinkEntity>,
    manualConnections: Set<Pair<Int, Int>>
): Pair<List<RelationNode>, List<RelationEdge>> {
    val edges = linkedSetOf<RelationEdge>()
    storedLinks.forEach { link ->
        edges += RelationEdge(entityKey(link.sourceType, link.sourceId), entityKey(link.targetType, link.targetId), link.relation)
    }
    insights.forEach { insight -> edges += RelationEdge("insight:${insight.id}", "document:${insight.documentId}", "来源于") }
    tasks.forEach { task -> edges += RelationEdge("task:${task.id}", "document:${task.linkedDocId}", "实践") }
    habits.forEach { habit ->
        habit.sourceInsightId?.let { edges += RelationEdge("habit:${habit.id}", "insight:$it", "实践") }
        habit.sourceDocumentId?.let { edges += RelationEdge("habit:${habit.id}", "document:$it", "实践") }
    }
    manualConnections.forEach { (from, to) -> edges += RelationEdge("document:$from", "document:$to", "关联") }

    val referenced = edges.flatMap { listOf(it.from, it.to) }.toSet()
    val entries = buildList {
        documents.forEach { add(Triple("document:${it.id}", it.title, it)) }
        insights.forEach { add(Triple("insight:${it.id}", it.content, documents.firstOrNull { doc -> doc.id == it.documentId })) }
        tasks.forEach { add(Triple("task:${it.id}", it.title, documents.firstOrNull { doc -> doc.id == it.linkedDocId })) }
        habits.forEach { add(Triple("habit:${it.id}", it.title, documents.firstOrNull { doc -> doc.id == it.sourceDocumentId })) }
    }.filter { it.first in referenced }
    val degree = edges.flatMap { listOf(it.from, it.to) }.groupingBy { it }.eachCount()
    val focusId = entries.firstOrNull { it.first.startsWith("document:") }?.first
        ?: entries.maxByOrNull { degree[it.first] ?: 0 }?.first
    val ordered = entries.sortedWith(compareByDescending<Triple<String, String, DocumentEntity?>> { degree[it.first] ?: 0 }.thenBy { it.first })
    val nodes = ordered.mapIndexed { index, entry ->
        if (entry.first == focusId) {
            RelationNode(entry.first, entry.second, kindForKey(entry.first), Offset(0f, 0f), entry.third)
        } else {
            val ringIndex = (index - 1).coerceAtLeast(0)
            val ring = ringIndex / 8 + 1
            val slot = ringIndex % 8
            val angle = (slot.toFloat() / 8f) * (2f * Math.PI.toFloat()) + ring * 0.38f
            val radius = 460f + (ring - 1) * 320f
            RelationNode(
                entry.first,
                entry.second,
                kindForKey(entry.first),
                Offset(kotlin.math.cos(angle) * radius, kotlin.math.sin(angle) * radius),
                entry.third
            )
        }
    }
    val visibleIds = nodes.map { it.id }.toSet()
    return nodes to edges.filter { it.from in visibleIds && it.to in visibleIds }
}

private fun kindForKey(key: String): KnowledgeNodeKind = when {
    key.startsWith("document:") -> KnowledgeNodeKind.DOCUMENT
    key.startsWith("insight:") -> KnowledgeNodeKind.INSIGHT
    key.startsWith("task:") -> KnowledgeNodeKind.ACTION
    else -> KnowledgeNodeKind.HABIT
}

private fun focusedRelationshipIds(nodes: List<RelationNode>, edges: List<RelationEdge>): Set<String> {
    if (nodes.size <= 14) return nodes.map { it.id }.toSet()
    val degree = edges.flatMap { listOf(it.from, it.to) }.groupingBy { it }.eachCount()
    val focus = nodes
        .filter { it.kind == KnowledgeNodeKind.DOCUMENT }
        .maxByOrNull { degree[it.id] ?: 0 }
        ?: nodes.maxByOrNull { degree[it.id] ?: 0 }
        ?: return emptySet()
    val selected = linkedSetOf(focus.id)
    repeat(3) {
        if (selected.size >= 12) return@repeat
        edges.forEach { edge ->
            if (selected.size >= 12) return@forEach
            when {
                edge.from in selected -> selected += edge.to
                edge.to in selected -> selected += edge.from
            }
        }
    }
    return selected
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawKnowledgeNode(
    node: StaticMapNode,
    selected: Boolean,
    textMeasurer: androidx.compose.ui.text.TextMeasurer
) {
    val color = nodeColor(node.kind)
    drawRoundRect(
        color = if (selected) color.copy(alpha = 0.18f) else SurfaceColor,
        topLeft = node.position,
        size = Size(MAP_NODE_WIDTH, MAP_NODE_HEIGHT),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f),
        style = androidx.compose.ui.graphics.drawscope.Fill
    )
    drawRoundRect(
        color = if (selected) color else BorderRule,
        topLeft = node.position,
        size = Size(MAP_NODE_WIDTH, MAP_NODE_HEIGHT),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f),
        style = Stroke(width = if (selected) 3f else 1.5f)
    )
    val label = textMeasurer.measure(
        node.title,
        style = TextStyle(color = FgColor, fontSize = 13.sp, fontWeight = if (node.kind <= KnowledgeNodeKind.LEVEL) FontWeight.SemiBold else FontWeight.Medium),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        constraints = androidx.compose.ui.unit.Constraints(maxWidth = (MAP_NODE_WIDTH - if (node.expandable) 82f else 24f).roundToInt())
    )
    drawText(label, topLeft = node.position + Offset(12f, (MAP_NODE_HEIGHT - label.size.height) / 2f))
    if (node.expandable) {
        val center = node.position + Offset(MAP_NODE_WIDTH - 34f, MAP_NODE_HEIGHT / 2f)
        drawCircle(color.copy(alpha = 0.13f), radius = 20f, center = center)
        drawCircle(color, radius = 20f, center = center, style = Stroke(width = 2f))
        drawLine(color, center - Offset(9f, 0f), center + Offset(9f, 0f), strokeWidth = 2.5f, cap = StrokeCap.Round)
        if (!node.expanded) {
            drawLine(color, center - Offset(0f, 9f), center + Offset(0f, 9f), strokeWidth = 2.5f, cap = StrokeCap.Round)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRelationNode(
    node: RelationNode,
    selected: Boolean,
    textMeasurer: androidx.compose.ui.text.TextMeasurer
) {
    val staticNode = StaticMapNode(node.id, node.title, node.kind, node.position, node.document)
    drawKnowledgeNode(staticNode, selected, textMeasurer)
    drawCircle(nodeColor(node.kind), radius = 5f, center = node.position + Offset(14f, 12f))
}

private fun nodeHit(position: Offset, point: Offset): Boolean =
    point.x in position.x..(position.x + MAP_NODE_WIDTH) && point.y in position.y..(position.y + MAP_NODE_HEIGHT)

private fun entityKey(type: String, id: Int): String = when (type.lowercase()) {
    "action", "learning_task" -> "task:$id"
    "doc" -> "document:$id"
    else -> "${type.lowercase()}:$id"
}

private fun primaryDomain(domains: String): String = domains
    .split(',', '，')
    .map { it.trim() }
    .firstOrNull { it.isNotBlank() }
    ?: "未分类"

private fun displayLevel(level: String): String = when (level.uppercase()) {
    "FACT" -> "事实"
    "INSIGHT" -> "认知"
    "PRINCIPLE" -> "原则"
    "MODEL" -> "模型"
    "ACTION" -> "行动"
    "HABIT" -> "习惯"
    else -> level.ifBlank { "原始记录" }
}

private fun nodeColor(kind: KnowledgeNodeKind): Color = when (kind) {
    KnowledgeNodeKind.ROOT -> AccentColor
    KnowledgeNodeKind.DOMAIN -> SignalBlue
    KnowledgeNodeKind.LEVEL -> MutedColor
    KnowledgeNodeKind.DOCUMENT -> SignalBlue
    KnowledgeNodeKind.INSIGHT -> AccentColor
    KnowledgeNodeKind.ACTION -> WarmHighlight
    KnowledgeNodeKind.HABIT -> DangerColor
}

private fun relationColor(relation: String): Color = when (relation) {
    "来源于" -> SignalBlue
    "支持" -> AccentColor
    "实践" -> WarmHighlight
    "反思于" -> DangerColor
    else -> MutedColor
}
