package com.example.ui.mindmap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DocumentEntity
import com.example.data.HabitEntity
import com.example.data.InsightEntity
import com.example.data.LearningTaskEntity
import com.example.data.LifeDomainEntity
import com.example.ui.glass.CapsuleShape
import com.example.ui.glass.LiquidButton
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidIconOrb
import com.example.ui.glass.LocalGlassPrefs
import com.example.ui.theme.AccentColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.LiquidAmbientBackground
import com.example.ui.theme.LocalAmbientBackdrop
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SignalBlue
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.launch
import kotlin.math.min

/**
 * 120fps 原生 Kotlin Compose 物理思维导图画布引擎：
 * - 单指拖动 + 松手 exponentialDecay() 惯性滑行
 * - 双指焦点缩放（0.35x ~ 2.4x），双击/按钮居中弹簧动画
 * - 视口裁剪（Viewport Culling）仅绘制屏幕可见区域节点与曲线
 * - 直接支持点击任务/习惯左侧液态勾选框、点击展开/收起分支与选中后快捷编辑
 */
@Composable
fun LiquidMindMapCanvas(
    root: MindNode,
    expandedIds: Set<String>,
    onToggleExpand: (MindNode) -> Unit,
    modifier: Modifier = Modifier,
    layoutMode: MindMapLayoutMode = MindMapLayoutMode.HORIZONTAL_TREE,
    selectedNodeId: String? = null,
    onSelectNode: ((MindNode?) -> Unit)? = null,
    onToggleCheck: ((MindNode) -> Unit)? = null,
    fitTrigger: Int = 0,
    interactivePanZoom: Boolean = true,
    minFitScale: Float = 0.34f,
    contentTopInsetDp: Dp = 0.dp,
    contentBottomInsetDp: Dp = 0.dp,
    canvasTestTag: String = "liquid_mind_map_canvas"
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    // 缓存节点文本测量结果，避免展开/收起节点时重测整棵树的 TextLayoutResult
    val measureCache = remember(textMeasurer, density) { HashMap<String, MeasuredNodeGeometry>(160) }
    val layout = remember(root, expandedIds, layoutMode, textMeasurer, density) {
        MindMapLayoutEngine.layout(root, expandedIds, layoutMode) { node, depth ->
            val cacheKey = "${node.id}|${node.kind}|${node.title}|${node.subtitle}|${node.isCompleted}|$depth|${node.children.isNotEmpty()}|${node.isCheckable}"
            measureCache[cacheKey]?.let { return@layout it }
            val titleStyle = TextStyle(
                color = if (node.isCompleted) MutedColor else FgColor,
                fontSize = when {
                    depth == 0 -> 17.sp
                    node.kind == MindNodeKind.CATEGORY || node.kind == MindNodeKind.FOLDER -> 14.sp
                    else -> 13.sp
                },
                fontWeight = when {
                    depth <= 1 -> FontWeight.Bold
                    node.kind == MindNodeKind.FILE -> FontWeight.SemiBold
                    else -> FontWeight.Medium
                },
                textDecoration = if (node.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                lineHeight = 19.sp
            )
            val maxTextW = with(density) {
                if (depth == 0) 96.dp.toPx() else 184.dp.toPx()
            }.toInt().coerceAtLeast(120)
            val titleLayout = textMeasurer.measure(
                text = AnnotatedString(node.title),
                style = titleStyle,
                maxLines = if (depth == 0) 2 else 3,
                overflow = TextOverflow.Ellipsis,
                constraints = Constraints(maxWidth = maxTextW)
            )
            val subtitleLayout = if (node.subtitle.isNotBlank()) {
                textMeasurer.measure(
                    text = AnnotatedString(node.subtitle),
                    style = TextStyle(color = MutedColor, fontSize = 10.sp, lineHeight = 14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    constraints = Constraints(maxWidth = maxTextW)
                )
            } else null

            val leftInset = if (node.isCheckable) 44f else 18f
            val rightInset = if (node.children.isNotEmpty()) 46f else 18f
            val contentW = maxOf(titleLayout.size.width, subtitleLayout?.size?.width ?: 0)
            val width = (contentW + leftInset + rightInset).coerceAtLeast(if (depth == 0) 104f else 112f)
            val contentH = titleLayout.size.height + if (subtitleLayout != null) subtitleLayout.size.height + 4f else 0f
            val height = (contentH + 22f).coerceAtLeast(if (depth == 0) 64f else 46f)
            MeasuredNodeGeometry(Size(width, height), titleLayout, subtitleLayout).also {
                if (measureCache.size > 600) measureCache.clear()
                measureCache[cacheKey] = it
            }
        }
    }

    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    val topInsetPx = with(density) { contentTopInsetDp.toPx() }
    val bottomInsetPx = with(density) { contentBottomInsetDp.toPx() }
    val panX = remember { Animatable(0f) }
    val panY = remember { Animatable(0f) }
    val zoom = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()
    val decaySpec = remember { exponentialDecay<Float>(frictionMultiplier = 1.6f) }
    var hasFittedOnce by remember(root.id, layoutMode) { mutableStateOf(false) }
    // 节点展开/收起锚点锁定：保持当前缩放倍率不变，仅平移以锁定被点击节点在屏幕原位
    var pendingAnchor by remember { mutableStateOf<Pair<String, Offset>?>(null) }
    val currentLayout by rememberUpdatedState(layout)

    fun computeFitTarget(): Triple<Float, Float, Float>? {
        if (viewportSize.width <= 0 || viewportSize.height <= 0) return null
        val bounds = currentLayout.contentBounds
        val availW = (viewportSize.width - 44f).coerceAtLeast(1f)
        val availH = (viewportSize.height - topInsetPx - bottomInsetPx - 36f).coerceAtLeast(1f)
        val rawFit = min(availW / bounds.width.coerceAtLeast(1f), availH / bounds.height.coerceAtLeast(1f))
        val targetScale = rawFit.coerceIn(minFitScale, 1.35f)
        val targetPanX = (viewportSize.width - bounds.width * targetScale) / 2f - bounds.left * targetScale
        val safeCenterY = topInsetPx + (viewportSize.height - topInsetPx - bottomInsetPx) / 2f
        val targetPanY = safeCenterY - (bounds.top + bounds.height / 2f) * targetScale
        return Triple(targetPanX, targetPanY, targetScale)
    }

    // 仅在首次拿到有效视口或切换布局模式时自动适配一次，彻底不再监听 layout.contentBounds
    LaunchedEffect(viewportSize, layoutMode, root.id) {
        if (hasFittedOnce) return@LaunchedEffect
        val fit = computeFitTarget() ?: return@LaunchedEffect
        panX.snapTo(fit.first)
        panY.snapTo(fit.second)
        zoom.snapTo(fit.third)
        hasFittedOnce = true
    }

    // 仅在用户主动点击「居中自适应」按钮时触发一次动画居中
    LaunchedEffect(fitTrigger) {
        if (fitTrigger <= 0) return@LaunchedEffect
        pendingAnchor = null
        val fit = computeFitTarget() ?: return@LaunchedEffect
        val spec = spring<Float>(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
        launch { panX.animateTo(fit.first, spec) }
        launch { panY.animateTo(fit.second, spec) }
        launch { zoom.animateTo(fit.third, spec) }
    }

    // 展开/收起节点后：100% 保持当前 zoom 不变，仅微调 panX/panY 锁定被点击节点的屏幕坐标
    LaunchedEffect(layout) {
        val anchor = pendingAnchor ?: return@LaunchedEffect
        val (anchorId, prevScreenCenter) = anchor
        val updated = layout.nodes.firstOrNull { it.node.id == anchorId }
        if (updated != null) {
            val targetPanX = prevScreenCenter.x - updated.rect.center.x * zoom.value
            val targetPanY = prevScreenCenter.y - updated.rect.center.y * zoom.value
            val spec = spring<Float>(dampingRatio = 0.88f, stiffness = Spring.StiffnessMedium)
            launch { panX.animateTo(targetPanX, spec) }
            launch { panY.animateTo(targetPanY, spec) }
        }
        pendingAnchor = null
    }

    val nodeById = remember(layout) { layout.nodes.associateBy { it.node.id } }
    val visibleNodesCount = remember { mutableStateOf(0) }
    val currentOnToggleCheck by rememberUpdatedState(onToggleCheck)
    val currentOnSelectNode by rememberUpdatedState(onSelectNode)
    val currentOnToggleExpand by rememberUpdatedState(onToggleExpand)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .testTag(canvasTestTag)
            .onSizeChanged { viewportSize = it }
            .pointerInput(interactivePanZoom) {
                val velocityTracker = VelocityTracker()
                var lastTapTime = 0L
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downPos = down.position
                    val downTime = System.currentTimeMillis()
                    velocityTracker.resetTracking()
                    velocityTracker.addPosition(down.uptimeMillis, down.position)
                    coroutineScope.launch {
                        panX.stop()
                        panY.stop()
                        zoom.stop()
                    }
                    var moved = false
                    var multiTouch = false

                    do {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (interactivePanZoom && pressed.size >= 2) {
                            multiTouch = true
                            moved = true
                            pendingAnchor = null
                            val centroid = event.calculateCentroid(useCurrent = true)
                            val pan = event.calculatePan()
                            val pinch = event.calculateZoom()
                            val prevScale = zoom.value
                            val nextScale = (prevScale * pinch).coerceIn(0.30f, 2.4f)
                            val nextX = centroid.x - (centroid.x - panX.value) / prevScale * nextScale + pan.x
                            val nextY = centroid.y - (centroid.y - panY.value) / prevScale * nextScale + pan.y
                            coroutineScope.launch {
                                zoom.snapTo(nextScale)
                                panX.snapTo(nextX)
                                panY.snapTo(nextY)
                            }
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        } else if (pressed.size == 1) {
                            val change = pressed.first()
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            val dist = (change.position - downPos).getDistance()
                            if (dist > viewConfiguration.touchSlop) {
                                moved = true
                                pendingAnchor = null
                            }
                            if (interactivePanZoom && moved && !multiTouch) {
                                val delta = change.position - change.previousPosition
                                coroutineScope.launch {
                                    panX.snapTo(panX.value + delta.x)
                                    panY.snapTo(panY.value + delta.y)
                                }
                                change.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })

                    if (interactivePanZoom && moved && !multiTouch) {
                        val velocity = velocityTracker.calculateVelocity()
                        coroutineScope.launch {
                            launch { panX.animateDecay(velocity.x, decaySpec) }
                            launch { panY.animateDecay(velocity.y, decaySpec) }
                        }
                    } else if (!moved && !multiTouch) {
                        val now = System.currentTimeMillis()
                        val worldPoint = Offset(
                            (downPos.x - panX.value) / zoom.value,
                            (downPos.y - panY.value) / zoom.value
                        )
                        val hit = currentLayout.nodes.lastOrNull {
                            val expandedRect = Rect(
                                it.rect.left - 10f,
                                it.rect.top - 10f,
                                it.rect.right + 10f,
                                it.rect.bottom + 10f
                            )
                            expandedRect.contains(worldPoint)
                        }
                        if (hit != null) {
                            val clickedCheckZone = hit.node.isCheckable && worldPoint.x <= hit.rect.left + 44f
                            val clickedExpandZone = hit.hasChildren && worldPoint.x >= hit.rect.right - 44f
                            val lockAndToggleExpand = {
                                val screenCenter = Offset(
                                    panX.value + hit.rect.center.x * zoom.value,
                                    panY.value + hit.rect.center.y * zoom.value
                                )
                                pendingAnchor = hit.node.id to screenCenter
                                currentOnToggleExpand(hit.node)
                            }
                            when {
                                clickedCheckZone && currentOnToggleCheck != null -> currentOnToggleCheck?.invoke(hit.node)
                                clickedExpandZone || (hit.hasChildren && hit.depth > 0 && currentOnSelectNode == null) ->
                                    lockAndToggleExpand()
                                else -> {
                                    currentOnSelectNode?.invoke(hit.node)
                                    if (hit.hasChildren && currentOnSelectNode != null && hit.depth > 0) {
                                        lockAndToggleExpand()
                                    }
                                }
                            }
                        } else {
                            currentOnSelectNode?.invoke(null)
                            if (interactivePanZoom && now - lastTapTime < 300L) {
                                val fit = computeFitTarget()
                                if (fit != null) {
                                    val spec = spring<Float>(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                                    coroutineScope.launch {
                                        launch { panX.animateTo(fit.first, spec) }
                                        launch { panY.animateTo(fit.second, spec) }
                                        launch { zoom.animateTo(fit.third, spec) }
                                    }
                                }
                            }
                        }
                        lastTapTime = downTime
                    }
                }
            }
    ) {
        val scaleVal = zoom.value
        val tx = panX.value
        val ty = panY.value
        val viewportWorldRect = Rect(
            left = (-tx) / scaleVal,
            top = (-ty) / scaleVal,
            right = (size.width - tx) / scaleVal,
            bottom = (size.height - ty) / scaleVal
        )

        withTransform({
            translate(tx, ty)
            scale(scaleVal, scaleVal, pivot = Offset.Zero)
        }) {
            layout.edges.forEach { edge ->
                val edgeBounds = Rect(
                    minOf(edge.curve.start.x, edge.curve.end.x),
                    minOf(edge.curve.start.y, edge.curve.end.y),
                    maxOf(edge.curve.start.x, edge.curve.end.x),
                    maxOf(edge.curve.start.y, edge.curve.end.y)
                )
                if (!MindMapLayoutEngine.isVisibleInViewport(edgeBounds, viewportWorldRect, margin = 120f)) {
                    return@forEach
                }
                val path = Path().apply {
                    moveTo(edge.curve.start.x, edge.curve.start.y)
                    cubicTo(
                        edge.curve.control1.x, edge.curve.control1.y,
                        edge.curve.control2.x, edge.curve.control2.y,
                        edge.curve.end.x, edge.curve.end.y
                    )
                }
                val strokeScale = scaleVal.coerceAtLeast(0.45f)
                drawPath(
                    path = path,
                    color = edge.color.copy(alpha = 0.16f),
                    style = Stroke(width = 6f / strokeScale, cap = StrokeCap.Round)
                )
                drawPath(
                    path = path,
                    color = edge.color.copy(alpha = 0.78f),
                    style = Stroke(width = 2.4f / strokeScale, cap = StrokeCap.Round)
                )
            }

            var drawnCount = 0
            layout.nodes.forEach { positioned ->
                if (!MindMapLayoutEngine.isVisibleInViewport(positioned.rect, viewportWorldRect)) {
                    return@forEach
                }
                drawnCount++
                drawLiquidMindNode(positioned, selected = positioned.node.id == selectedNodeId, scale = scaleVal)
            }
            visibleNodesCount.value = drawnCount
        }
    }
}

private fun DrawScope.drawLiquidMindNode(
    item: PositionedMindNode,
    selected: Boolean,
    scale: Float
) {
    val rect = item.rect
    val cornerRadius = if (item.depth == 0) 20f else 16f
    val cr = CornerRadius(cornerRadius, cornerRadius)
    val accent = item.node.accentColor
    val isRoot = item.depth == 0

    // 轻量柔和外阴影
    drawRoundRect(
        color = if (selected) accent.copy(alpha = 0.20f) else Color(0x140F172A),
        topLeft = rect.topLeft + Offset(0f, 3.5f),
        size = rect.size,
        cornerRadius = cr
    )

    // 半透明液态玻璃渐变填充
    val fillBrush = if (isRoot) {
        Brush.linearGradient(
            colors = listOf(Color(0xE8FFFFFF), Color(0xD2E6F7F1)),
            start = rect.topLeft,
            end = rect.bottomRight
        )
    } else if (selected) {
        Brush.linearGradient(
            colors = listOf(Color(0xF5FFFFFF), accent.copy(alpha = 0.18f)),
            start = rect.topLeft,
            end = rect.bottomRight
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xD8FFFFFF), Color(0xADF2F7FE)),
            start = rect.topLeft,
            end = rect.bottomRight
        )
    }
    drawRoundRect(
        brush = fillBrush,
        topLeft = rect.topLeft,
        size = rect.size,
        cornerRadius = cr
    )

    // 顶部 45° 镜面高光与强调描边
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.96f),
            if (selected) accent.copy(alpha = 0.78f) else accent.copy(alpha = 0.34f)
        ),
        start = rect.topLeft,
        end = rect.bottomRight
    )
    drawRoundRect(
        brush = rimBrush,
        topLeft = rect.topLeft,
        size = rect.size,
        cornerRadius = cr,
        style = Stroke(width = if (selected || isRoot) 2.2f else 1.4f)
    )

    // 左侧：可勾选任务/习惯的水滴勾选圈，或分类色点
    val textLeft = if (item.node.isCheckable) {
        val checkCenter = Offset(rect.left + 22f, rect.center.y)
        drawCircle(
            color = if (item.node.isCompleted) accent else Color.White.copy(alpha = 0.85f),
            radius = 9f,
            center = checkCenter
        )
        drawCircle(
            color = if (item.node.isCompleted) accent else accent.copy(alpha = 0.65f),
            radius = 9f,
            center = checkCenter,
            style = Stroke(width = 1.8f)
        )
        if (item.node.isCompleted) {
            val checkPath = Path().apply {
                moveTo(checkCenter.x - 4f, checkCenter.y + 0.3f)
                lineTo(checkCenter.x - 1f, checkCenter.y + 3.5f)
                lineTo(checkCenter.x + 4.5f, checkCenter.y - 3f)
            }
            drawPath(checkPath, Color.White, style = Stroke(width = 2f, cap = StrokeCap.Round))
        }
        rect.left + 40f
    } else {
        if (!isRoot) {
            drawCircle(
                color = accent,
                radius = 4f,
                center = Offset(rect.left + 12f, rect.center.y)
            )
            rect.left + 22f
        } else {
            rect.left + 16f
        }
    }

    val titleLayout = item.titleLayout
    val subtitleLayout = item.subtitleLayout
    val totalTextH = (titleLayout?.size?.height ?: 0) + if (subtitleLayout != null) subtitleLayout.size.height + 4 else 0
    val textTop = rect.center.y - totalTextH / 2f

    if (titleLayout != null) {
        drawText(titleLayout, topLeft = Offset(textLeft, textTop))
    }
    if (subtitleLayout != null && titleLayout != null) {
        drawText(subtitleLayout, topLeft = Offset(textLeft, textTop + titleLayout.size.height + 4f))
    }

    // 右侧：展开/收起水滴指示器
    if (item.hasChildren && !isRoot) {
        val badgeCenter = Offset(rect.right - 18f, rect.center.y)
        drawCircle(
            color = if (item.expanded) accent.copy(alpha = 0.14f) else accent,
            radius = 8.5f,
            center = badgeCenter
        )
        val strokeColor = if (item.expanded) accent else Color.White
        drawLine(
            color = strokeColor,
            start = Offset(badgeCenter.x - 4f, badgeCenter.y),
            end = Offset(badgeCenter.x + 4f, badgeCenter.y),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round
        )
        if (!item.expanded) {
            drawLine(
                color = strokeColor,
                start = Offset(badgeCenter.x, badgeCenter.y - 4f),
                end = Offset(badgeCenter.x, badgeCenter.y + 4f),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * 首页嵌入的活态液态玻璃思维导图卡片（支持一键切换树状/放射、直接勾选任务、双指缩放、一键进入全屏引擎）。
 */
@Composable
fun TodayMindMapPreviewCard(
    tasks: List<LearningTaskEntity>,
    habits: List<HabitEntity>,
    checkedHabitIds: Set<Int>,
    insights: List<InsightEntity>,
    documentsById: Map<Int, DocumentEntity>,
    activeDomains: List<LifeDomainEntity>,
    onToggleTaskId: (Int) -> Unit = {},
    onToggleHabitId: (Int) -> Unit = {},
    onOpenFullscreen: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val defaultRadial = LocalGlassPrefs.current.mindMapRadialDefault
    var layoutMode by rememberSaveable(defaultRadial) {
        mutableStateOf(if (defaultRadial) MindMapLayoutMode.RADIAL else MindMapLayoutMode.HORIZONTAL_TREE)
    }
    var expandedIdList by rememberSaveable {
        mutableStateOf(listOf("today-root", "cat-action", "cat-habit", "cat-insight"))
    }
    val expandedIds = remember(expandedIdList) { expandedIdList.toSet() }
    var fitTrigger by remember { mutableStateOf(0) }

    val tree = remember(tasks, habits, checkedHabitIds, insights, documentsById, activeDomains) {
        buildTodayMindTree(tasks, habits, checkedHabitIds, insights, documentsById, activeDomains)
    }
    val ambientBackdrop = LocalAmbientBackdrop.current

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("today_mind_map"),
        cornerRadius = 26.dp,
        padding = PaddingValues(14.dp),
        tintColor = Color(0x74FFFFFF),
        enableLiveRefraction = true
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "今日思维导图",
                        style = MaterialTheme.typography.titleMedium,
                        color = FgColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "点选圆圈可直接完成 · 双指缩放拖动",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedColor
                    )
                }
                LiquidButton(
                    onClick = {
                        layoutMode = if (layoutMode == MindMapLayoutMode.HORIZONTAL_TREE) {
                            MindMapLayoutMode.RADIAL
                        } else {
                            MindMapLayoutMode.HORIZONTAL_TREE
                        }
                        fitTrigger++
                    },
                    backdrop = ambientBackdrop,
                    height = 34.dp,
                    horizontalPadding = 11.dp,
                    surfaceColor = Color(0x8FFFFFFF)
                ) {
                    Icon(
                        if (layoutMode == MindMapLayoutMode.HORIZONTAL_TREE) Icons.Default.Hub else Icons.Default.AccountTree,
                        contentDescription = "切换导图布局",
                        tint = AccentColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        layoutMode.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FgColor
                    )
                }
                if (onOpenFullscreen != null) {
                    LiquidIconOrb(
                        onClick = onOpenFullscreen,
                        backdrop = ambientBackdrop,
                        contentDescription = "切换到思维导图",
                        size = 34.dp,
                        iconTint = AccentColor
                    ) {
                        Icon(Icons.Default.OpenInFull, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x38FFFFFF))
            ) {
                LiquidMindMapCanvas(
                    root = tree,
                    expandedIds = expandedIds,
                    layoutMode = layoutMode,
                    fitTrigger = fitTrigger,
                    minFitScale = 0.62f,
                    onToggleExpand = { node ->
                        expandedIdList = if (node.id in expandedIds) {
                            expandedIdList - node.id
                        } else {
                            expandedIdList + node.id
                        }
                    },
                    onToggleCheck = { node ->
                        node.taskId?.let(onToggleTaskId)
                        node.habitId?.let(onToggleHabitId)
                    }
                )
            }
        }
    }
}

/**
 * 全屏沉浸式 120fps 思维导图工作台（支持树状/放射切换、一键展开/收起、居中适配、底部节点快捷操作条）。
 */
@Composable
fun FullLiquidMindMapScreen(
    title: String,
    root: MindNode,
    onBack: (() -> Unit)? = null,
    onToggleTaskId: ((Int) -> Unit)? = null,
    onToggleHabitId: ((Int) -> Unit)? = null,
    onOpenDocumentId: ((Int) -> Unit)? = null,
    onEditNode: ((MindNode) -> Unit)? = null,
    applyStatusBarPadding: Boolean = false,
    transparentCanvasBackground: Boolean = false,
    canvasTestTag: String = "liquid_mind_map_canvas",
    modifier: Modifier = Modifier
) {
    val glassPrefs = LocalGlassPrefs.current
    val defaultRadial = glassPrefs.mindMapRadialDefault
    var layoutMode by rememberSaveable(defaultRadial) {
        mutableStateOf(if (defaultRadial) MindMapLayoutMode.RADIAL else MindMapLayoutMode.HORIZONTAL_TREE)
    }
    val allExpandableIds = remember(root) {
        buildList {
            fun walk(n: MindNode) {
                if (n.children.isNotEmpty()) add(n.id)
                n.children.forEach(::walk)
            }
            walk(root)
        }
    }
    var expandedIdList by rememberSaveable(root.id) {
        mutableStateOf(
            buildList {
                add(root.id)
                root.children.forEach { add(it.id) }
            }
        )
    }
    var hasAutoExpandedFirstLevel by rememberSaveable(root.id) { mutableStateOf(root.children.isNotEmpty()) }
    LaunchedEffect(root.children.size) {
        if (!hasAutoExpandedFirstLevel && root.children.isNotEmpty()) {
            expandedIdList = (expandedIdList + root.id + root.children.map { it.id }).distinct()
            hasAutoExpandedFirstLevel = true
        }
    }
    val expandedIds = remember(expandedIdList) { expandedIdList.toSet() }
    var selectedNodeId by remember { mutableStateOf<String?>(null) }
    var fitTrigger by remember { mutableStateOf(0) }

    val selectedNode = remember(root, selectedNodeId) {
        val target = selectedNodeId ?: return@remember null
        fun find(n: MindNode): MindNode? {
            if (n.id == target) return n
            n.children.forEach { child -> find(child)?.let { return it } }
            return null
        }
        find(root)
    }

    val outerAmbient = LocalAmbientBackdrop.current
    val canvasBackdrop = rememberLayerBackdrop()
    val controlsBackdrop: Backdrop = if (transparentCanvasBackground && outerAmbient != null) {
        rememberCombinedBackdrop(outerAmbient, canvasBackdrop)
    } else {
        canvasBackdrop
    }

    Box(modifier = modifier.fillMaxSize()) {
        val mindMapBody: @Composable () -> Unit = {
            LiquidMindMapCanvas(
                root = root,
                expandedIds = expandedIds,
                layoutMode = layoutMode,
                selectedNodeId = selectedNodeId,
                fitTrigger = fitTrigger,
                contentTopInsetDp = 86.dp,
                contentBottomInsetDp = 24.dp,
                onToggleExpand = { node ->
                    expandedIdList = if (node.id in expandedIds) expandedIdList - node.id else expandedIdList + node.id
                },
                onSelectNode = { node -> selectedNodeId = node?.id },
                onToggleCheck = { node ->
                    node.taskId?.let { onToggleTaskId?.invoke(it) }
                    node.habitId?.let { onToggleHabitId?.invoke(it) }
                },
                canvasTestTag = canvasTestTag,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (transparentCanvasBackground) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(canvasBackdrop)
            ) {
                mindMapBody()
            }
        } else {
            LiquidAmbientBackground(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(canvasBackdrop)
            ) {
                mindMapBody()
            }
        }

        // 顶部悬浮液态玻璃控制栏
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .then(if (applyStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onBack != null) {
                LiquidIconOrb(
                    onClick = onBack,
                    backdrop = controlsBackdrop,
                    contentDescription = "返回工作台",
                    size = 42.dp,
                    iconTint = FgColor
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(19.dp))
                }
            }
            LiquidGlassSurface(
                modifier = Modifier.weight(1f),
                cornerRadius = 22.dp,
                padding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                tintColor = Color(0xFFF4F8FE).copy(alpha = glassPrefs.secondaryBarSurfaceOpacity()),
                blurRadius = glassPrefs.secondaryBlurDp(0.85f).dp,
                backdrop = controlsBackdrop
            ) {
                Column {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = FgColor)
                    Text(
                        "${root.subtitle.ifBlank { "交互引擎" }} · 双击空白居中",
                        fontSize = 10.5.sp,
                        color = MutedColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            LiquidIconOrb(
                onClick = {
                    layoutMode = if (layoutMode == MindMapLayoutMode.HORIZONTAL_TREE) {
                        MindMapLayoutMode.RADIAL
                    } else {
                        MindMapLayoutMode.HORIZONTAL_TREE
                    }
                    fitTrigger++
                },
                backdrop = controlsBackdrop,
                contentDescription = "切换树状与放射布局",
                size = 42.dp,
                iconTint = AccentColor
            ) {
                Icon(
                    if (layoutMode == MindMapLayoutMode.HORIZONTAL_TREE) Icons.Default.Hub else Icons.Default.AccountTree,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            LiquidIconOrb(
                onClick = {
                    expandedIdList = if (expandedIds.size >= allExpandableIds.size) {
                        listOf(root.id)
                    } else {
                        allExpandableIds
                    }
                    fitTrigger++
                },
                backdrop = controlsBackdrop,
                contentDescription = "全部展开或收起",
                size = 42.dp,
                iconTint = Fg2Color
            ) {
                Icon(
                    if (expandedIds.size >= allExpandableIds.size) Icons.Default.UnfoldLess else Icons.Default.UnfoldMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            LiquidIconOrb(
                onClick = { fitTrigger++ },
                backdrop = controlsBackdrop,
                contentDescription = "居中自适应",
                size = 42.dp,
                iconTint = Fg2Color
            ) {
                Icon(Icons.Default.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }

        // 选中节点的底部悬浮液态玻璃操作栏
        AnimatedVisibility(
            visible = selectedNode != null,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            selectedNode?.let { node ->
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    padding = PaddingValues(14.dp),
                    tintColor = Color(0xFFF4F8FE).copy(alpha = glassPrefs.secondaryBarSurfaceOpacity()),
                    blurRadius = glassPrefs.secondaryBlurDp(0.85f).dp,
                    backdrop = controlsBackdrop
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(node.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = FgColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (node.subtitle.isNotBlank()) {
                                Text(node.subtitle, fontSize = 11.sp, color = MutedColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (node.isCheckable) {
                            LiquidButton(
                                onClick = {
                                    node.taskId?.let { onToggleTaskId?.invoke(it) }
                                    node.habitId?.let { onToggleHabitId?.invoke(it) }
                                },
                                backdrop = canvasBackdrop,
                                tint = AccentColor,
                                height = 36.dp,
                                horizontalPadding = 12.dp
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text(if (node.isCompleted) "恢复" else "完成", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (node.isEditable && onEditNode != null) {
                            LiquidButton(
                                onClick = { onEditNode(node) },
                                backdrop = canvasBackdrop,
                                tint = SignalBlue,
                                height = 36.dp,
                                horizontalPadding = 12.dp
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text("编辑", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (node.documentId != null && onOpenDocumentId != null) {
                            LiquidButton(
                                onClick = { onOpenDocumentId(node.documentId) },
                                backdrop = canvasBackdrop,
                                height = 36.dp,
                                horizontalPadding = 12.dp
                            ) {
                                Text("查看来源", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SignalBlue)
                            }
                        }
                        LiquidIconOrb(
                            onClick = { selectedNodeId = null },
                            backdrop = canvasBackdrop,
                            contentDescription = "关闭节点工具栏",
                            size = 34.dp
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
