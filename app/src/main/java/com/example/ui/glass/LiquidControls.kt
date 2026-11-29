package com.example.ui.glass

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AccentColor
import com.example.ui.theme.AccentSoftColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.LiquidAmbientBackground
import com.example.ui.theme.LocalAmbientBackdrop
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SurfaceInset
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.tanh

/**
 * 统一 iOS 26 弹簧滑动液态玻璃分段控制器：
 * 滑块严格限制在轨道内边距内，带真实弹簧位移动画，彻底消除旧 Surface 48dp 溢出缺陷。
 */
@Composable
fun LiquidSegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    icons: List<ImageVector>? = null,
    height: Dp = 44.dp
) {
    if (labels.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, labels.lastIndex)
    val trackShape = RoundedCornerShape(18.dp)
    val thumbShape = RoundedCornerShape(14.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(trackShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0x88DCE6F4), Color(0xA6E8F0FA))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.72f), trackShape)
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / labels.size
        val thumbOffsetX by animateDpAsState(
            targetValue = segmentWidth * safeIndex,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = 420f
            ),
            label = "segmented-thumb-offset"
        )

        // 滑动液态玻璃水滴指示器
        Box(
            modifier = Modifier
                .offset(x = thumbOffsetX)
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = 4.dp,
                    shape = thumbShape,
                    ambientColor = Color(0x220F172A),
                    spotColor = Color(0x1E0F172A)
                )
                .clip(thumbShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xF6FFFFFF), Color(0xDCF3F9FF))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.96f), thumbShape)
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            labels.forEachIndexed { index, label ->
                val active = index == safeIndex
                val contentColor by animateColorAsState(
                    targetValue = if (active) AccentColor else Fg2Color.copy(alpha = 0.86f),
                    animationSpec = tween(180),
                    label = "segmented-text-color"
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(thumbShape)
                        .testTag("segment_$label")
                        .semantics { selected = active }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelected(index) }
                        ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (icons != null && index < icons.size) {
                        Icon(
                            imageVector = icons[index],
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = label,
                        color = contentColor,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * 高对比度液态玻璃水滴勾选框：
 * 未选中状态下有清晰的磨砂白底与柔灰蓝边框，选中时展现翡翠渐变 + 弹性对勾 + 完成微光脉冲。
 */
@Composable
fun LiquidCheckBox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    accentColor: Color = AccentColor
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    var initialized by remember { mutableStateOf(false) }
    var showCompletionPulse by remember { mutableStateOf(false) }

    LaunchedEffect(checked) {
        if (initialized && checked) {
            showCompletionPulse = true
            delay(300)
            showCompletionPulse = false
        }
        initialized = true
    }

    val checkPathProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = if (checked) 230 else 120),
        label = "liquid-check-path"
    )
    val pressScale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.84f
            showCompletionPulse -> 1.14f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
        label = "liquid-check-press"
    )
    val pulseScale by animateFloatAsState(
        targetValue = if (showCompletionPulse) 1.72f else 0.7f,
        animationSpec = tween(280),
        label = "liquid-check-pulse-scale"
    )
    val pulseAlpha by animateFloatAsState(
        targetValue = if (showCompletionPulse) 0.45f else 0f,
        animationSpec = tween(280),
        label = "liquid-check-pulse-alpha"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) accentColor else Color(0xFF7B8CA3),
        animationSpec = tween(160),
        label = "liquid-check-border"
    )
    val fillColor by animateColorAsState(
        targetValue = if (checked) accentColor else Color(0xE8FFFFFF),
        animationSpec = tween(160),
        label = "liquid-check-fill"
    )
    val boxShape = RoundedCornerShape(9.dp)

    Box(
        modifier = modifier
            .size(34.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Checkbox,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCheckedChange()
                }
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                    alpha = pulseAlpha
                }
                .background(accentColor.copy(alpha = 0.28f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .clip(boxShape)
                .background(
                    if (checked) {
                        Brush.linearGradient(
                            colors = listOf(fillColor, fillColor.copy(alpha = 0.88f))
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(Color(0xF2FFFFFF), Color(0xDCEAF1FA))
                        )
                    }
                )
                .border(
                    width = if (checked) 1.dp else 1.8.dp,
                    color = borderColor,
                    shape = boxShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checkPathProgress > 0.01f) {
                Canvas(modifier = Modifier.size(15.dp)) {
                    val fullPath = Path().apply {
                        moveTo(size.width * 0.16f, size.height * 0.52f)
                        lineTo(size.width * 0.42f, size.height * 0.78f)
                        lineTo(size.width * 0.86f, size.height * 0.24f)
                    }
                    val drawnPath = Path()
                    val measure = PathMeasure()
                    measure.setPath(fullPath, false)
                    measure.getSegment(0f, measure.length * checkPathProgress, drawnPath, true)
                    drawPath(
                        path = drawnPath,
                        color = Color.White,
                        style = Stroke(
                            width = 2.4.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }
    }
}

/**
 * iOS Reminders 风格动态删除线文本：勾选时从左到右平滑扫过删除线，文字柔和变灰。
 */
@Composable
fun AnimatedStrikethroughText(
    text: String,
    struck: Boolean,
    modifier: Modifier = Modifier,
    color: Color = FgColor,
    struckColor: Color = MutedColor,
    fontSize: TextUnit = 15.sp,
    lineHeight: TextUnit = 20.sp,
    fontWeight: FontWeight = FontWeight.SemiBold,
    maxLines: Int = 2
) {
    val strikeProgress by animateFloatAsState(
        targetValue = if (struck) 1f else 0f,
        animationSpec = tween(durationMillis = if (struck) 240 else 150),
        label = "animated-strike-progress"
    )
    val animatedColor by animateColorAsState(
        targetValue = if (struck) struckColor else color,
        animationSpec = tween(durationMillis = 200),
        label = "animated-strike-color"
    )
    var textLayout by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = text,
        color = animatedColor,
        fontSize = fontSize,
        lineHeight = lineHeight,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { textLayout = it },
        modifier = modifier.drawWithContent {
            drawContent()
            val layout = textLayout
            if (layout != null && strikeProgress > 0.005f) {
                val strokePx = 1.6.dp.toPx()
                val lineColor = struckColor.copy(alpha = 0.88f)
                val lineCount = layout.lineCount
                for (i in 0 until lineCount) {
                    val left = layout.getLineLeft(i)
                    val right = layout.getLineRight(i)
                    val y = (layout.getLineTop(i) + layout.getLineBottom(i)) / 2f
                    val perLineStart = i.toFloat() / lineCount
                    val perLineEnd = (i + 1).toFloat() / lineCount
                    val localProgress = ((strikeProgress - perLineStart) / (perLineEnd - perLineStart))
                        .coerceIn(0f, 1f)
                    if (localProgress > 0f && right > left) {
                        drawLine(
                            color = lineColor,
                            start = Offset(left, y),
                            end = Offset(left + (right - left) * localProgress, y),
                            strokeWidth = strokePx,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    )
}

/**
 * 统一柔光液态玻璃输入框（替代生硬的原生 Material 默认输入框）。
 */
@Composable
fun LiquidTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    inputTestTag: String? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(18.dp)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Fg2Color
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Color(0x9AEAF1FA))
                .border(1.dp, Color.White.copy(alpha = 0.92f), shape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = singleLine,
                minLines = minLines,
                maxLines = maxLines,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                cursorBrush = SolidColor(AccentColor),
                textStyle = TextStyle(
                    color = FgColor,
                    fontSize = 14.5.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Normal
                ),
                modifier = if (inputTestTag != null) Modifier.weight(1f).testTag(inputTestTag) else Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                text = placeholder,
                                color = MutedColor,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }
                        innerTextField()
                    }
                }
            )
            if (trailingContent != null) {
                Spacer(Modifier.width(8.dp))
                trailingContent()
            }
        }
    }
}

/**
 * 统一可选中液态玻璃胶囊标签（接入 Kyant0 drawBackdrop 玻璃质感 + InteractiveHighlight 果冻按压 + 触觉反馈）。
 */
@Composable
fun LiquidSelectionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = AccentColor,
    leadingIcon: ImageVector? = null,
    showCheckWhenSelected: Boolean = false
) {
    val glassPrefs = LocalGlassPrefs.current
    val bakedGlass = LocalBakedAmbientGlass.current
    val useKyantGlass = isBackdropBlurSupported() && glassPrefs.enhancedRefraction
    val lensSupported = isLiquidLensSupported()
    val iceMistBackdrop = rememberIceMistBackdrop()
    val haptic = LocalHapticFeedback.current
    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(animationScope) { InteractiveHighlight(animationScope) }
    val boundsRef = remember { GlassBoundsRef() }

    val bgColorState = animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.20f) else Color.White.copy(alpha = glassPrefs.controlSurfaceAlpha(0.26f).coerceIn(0.12f, 0.50f)),
        animationSpec = tween(160),
        label = "chip-bg"
    )
    val bgColor by bgColorState
    val selectedState = rememberUpdatedState(selected)
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.54f) else Color.Transparent,
        animationSpec = tween(160),
        label = "chip-border"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) accentColor else Fg2Color,
        animationSpec = tween(160),
        label = "chip-text"
    )

    Row(
        modifier = modifier
            .then(
                if (useKyantGlass) {
                    Modifier.drawBackdrop(
                        backdrop = iceMistBackdrop,
                        shape = { CapsuleShape },
                        effects = {
                            if (lensSupported) lens(3.8f.dp.toPx(), 8f.dp.toPx(), depthEffect = false)
                        },
                        highlight = { Highlight(width = 0.5.dp, blurRadius = 0.25.dp, alpha = if (selectedState.value) 0.50f else 0.72f) },
                        shadow = { Shadow(radius = 6.dp, color = Color(0xFF0F172A), alpha = 0.06f) },
                        layerBlock = {
                            val p = interactiveHighlight.pressProgress
                            val s = lerp(1f, 1.05f, p)
                            scaleX = s
                            scaleY = s
                            val offset = interactiveHighlight.offset
                            val maxOffset = size.minDimension.coerceAtLeast(1f)
                            translationX = maxOffset * tanh(0.04f * offset.x / maxOffset)
                            translationY = maxOffset * tanh(0.04f * offset.y / maxOffset)
                        },
                        onDrawSurface = {
                            val curBg = bgColorState.value
                            if (selectedState.value) {
                                drawRect(Color.White.copy(alpha = 0.22f))
                                drawRect(curBg)
                            } else {
                                drawRect(curBg)
                            }
                        }
                    )
                } else {
                    Modifier
                        .graphicsLayer {
                            val p = interactiveHighlight.pressProgress
                            val s = lerp(1f, 1.05f, p)
                            scaleX = s
                            scaleY = s
                            val offset = interactiveHighlight.offset
                            val maxOffset = size.minDimension.coerceAtLeast(1f)
                            translationX = maxOffset * tanh(0.04f * offset.x / maxOffset)
                            translationY = maxOffset * tanh(0.04f * offset.y / maxOffset)
                        }
                        .drawBakedAmbientGlass(
                            shape = CapsuleShape,
                            tintColor = bgColor,
                            bakedGlass = bakedGlass,
                            boundsRef = boundsRef,
                            highlightAlpha = if (selected) 0.45f else 0.66f,
                            highlightWidth = 0.5.dp,
                            shadowAlpha = 0.06f,
                            shadowOffsetY = 2.dp
                        )
                }
            )
            .clip(CapsuleShape)
            .then(if (selected) Modifier.border(0.85.dp, borderColor, CapsuleShape) else Modifier)
            .clickable(
                interactionSource = null,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .then(interactiveHighlight.modifier)
            .then(interactiveHighlight.gestureModifier)
            .padding(horizontal = 13.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
    ) {
        if (showCheckWhenSelected && selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = label,
            color = textColor,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 全 App 统一 iOS 26 液态玻璃弹窗容器（取代旧系统居中弹窗）。
 */
@Composable
fun LiquidDialogShell(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    headerActions: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val overlayHost = LocalLiquidOverlayHost.current
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    val currentTitle by rememberUpdatedState(title)
    val currentSubtitle by rememberUpdatedState(subtitle)
    val currentHeaderActions by rememberUpdatedState(headerActions)
    val currentFooter by rememberUpdatedState(footer)
    val currentContent by rememberUpdatedState(content)
    val currentModifier by rememberUpdatedState(modifier)

    val renderDialog: @Composable () -> Unit = {
        LiquidFrostedDialogBody(
            onDismissRequest = { currentOnDismiss() },
            title = currentTitle,
            subtitle = currentSubtitle,
            headerActions = currentHeaderActions,
            footer = currentFooter,
            modifier = currentModifier,
            content = currentContent
        )
    }

    if (overlayHost != null) {
        val entryId = remember { System.nanoTime() }
        DisposableEffect(overlayHost, entryId) {
            overlayHost.upsert(LiquidOverlayEntry(entryId, renderDialog))
            onDispose { overlayHost.remove(entryId) }
        }
    } else {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            renderDialog()
        }
    }
}

@Composable
private fun LiquidFrostedDialogBody(
    onDismissRequest: () -> Unit,
    title: String,
    subtitle: String?,
    headerActions: (@Composable RowScope.() -> Unit)?,
    footer: (@Composable RowScope.() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val scaleAnim = remember { Animatable(0.93f) }
    val alphaAnim = remember { Animatable(0f) }
    val windowBackdrop = LocalWindowBackdrop.current ?: LocalAmbientBackdrop.current
    val blurSupported = isBackdropBlurSupported()
    val lensSupported = isLiquidLensSupported()
    val glassPrefs = LocalGlassPrefs.current
    val useRealBackdrop = blurSupported && windowBackdrop != null && glassPrefs.enhancedRefraction
    val cardShape = RoundedCornerShape(28.dp)

    LaunchedEffect(Unit) {
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
        )
    }
    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, animationSpec = tween(180))
    }

    BackHandler(onBack = onDismissRequest)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A).copy(alpha = 0.28f * alphaAnim.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismissRequest
            ),
        contentAlignment = Alignment.Center
    ) {
        val dialogSurfaceOpacity = glassPrefs.secondarySurfaceOpacity(minOpacity = 0.18f)
        Box(
            modifier = modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(0.92f)
                .heightIn(max = 720.dp)
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    alpha = alphaAnim.value
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            // 独立背景兄弟层：仅外壳实时折射 windowBackdrop，内部按钮走固化缓存零二次离屏录制
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(
                        if (useRealBackdrop && windowBackdrop != null) {
                            Modifier.drawBackdrop(
                                backdrop = windowBackdrop,
                                shape = { cardShape },
                                effects = {
                                    if (lensSupported) vibrancy()
                                    val blurPx = glassPrefs.secondaryBlurDp().dp.toPx()
                                    if (blurPx > 0.5f) blur(blurPx)
                                    if (lensSupported) lens(10f.dp.toPx(), 18f.dp.toPx(), depthEffect = false)
                                },
                                highlight = { Highlight(width = 0.75.dp, blurRadius = 0.45.dp, alpha = 0.68f) },
                                shadow = { Shadow(radius = 22.dp, color = Color(0xFF0F172A), alpha = 0.16f) },
                                onDrawSurface = { drawRect(Color(0xFFF6FAFF).copy(alpha = dialogSurfaceOpacity)) }
                            )
                        } else {
                            Modifier
                                .shadow(20.dp, cardShape, ambientColor = Color(0x280F172A), spotColor = Color(0x220F172A))
                                .clip(cardShape)
                                .background(Color(0xFFF6FAFF).copy(alpha = dialogSurfaceOpacity.coerceAtLeast(0.22f)))
                                .border(0.6.dp, Color.White.copy(alpha = 0.65f), cardShape)
                        }
                    )
            )
            Column(
                modifier = Modifier
                    .clip(cardShape)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = FgColor
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedColor
                                )
                            }
                        }
                        if (headerActions != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                content = headerActions
                            )
                        }
                        LiquidIconOrb(
                            onClick = onDismissRequest,
                            contentDescription = "关闭弹窗",
                            size = 34.dp,
                            iconTint = Fg2Color
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        content()
                    }

                    if (footer != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            content = footer
                        )
                    }
            }
        }
    }
}

data class LiquidToastMessage(
    val id: Long,
    val text: String
)

val LocalLiquidToast = staticCompositionLocalOf<(String) -> Unit> { {} }

/**
 * 全局轻量液态玻璃微反馈胶囊，悬浮于页面顶部，1.8 秒自动淡出。
 */
@Composable
fun LiquidFeedbackToast(
    message: LiquidToastMessage?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(180)) + slideInVertically(
            animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium)
        ) { -it },
        exit = fadeOut(tween(180)) + slideOutVertically { -it },
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 10.dp, start = 20.dp, end = 20.dp)
    ) {
        val current = message ?: return@AnimatedVisibility
        Row(
            modifier = Modifier
                .shadow(
                    elevation = 10.dp,
                    shape = CapsuleShape,
                    ambientColor = Color(0x220F172A),
                    spotColor = Color(0x220F172A)
                )
                .clip(CapsuleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xF5FFFFFF), Color(0xE8EAF5FE))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.96f), CapsuleShape)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = AccentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = current.text,
                color = FgColor,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Apple HIG Inset Grouped 毛玻璃分组容器：
 * 以统一的高透圆角分组卡片承载同类行项，搭配 `LiquidGroupedDivider` 实现 iOS 原生呼吸感，
 * 避免每行单独包裹大卡片与左竖彩条带来的“AI 拼凑感”。
 */
@Composable
fun LiquidInsetGroupedSection(
    modifier: Modifier = Modifier,
    title: String? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(vertical = 2.dp),
    tintColor: Color = Color.Unspecified,
    enableLiveRefraction: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val glassPrefs = LocalGlassPrefs.current
    val resolvedTint = if (tintColor.isSpecified) {
        tintColor
    } else {
        Color.White.copy(alpha = glassPrefs.cardSurfaceAlpha(0.66f))
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (!title.isNullOrBlank() || trailingAction != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Fg2Color
                    )
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                if (trailingAction != null) {
                    trailingAction()
                }
            }
        }
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = cornerRadius,
            padding = contentPadding,
            tintColor = resolvedTint,
            enableLiveRefraction = enableLiveRefraction
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}

/**
 * Apple HIG Inset Grouped 缩进细分割线。
 */
@Composable
fun LiquidGroupedDivider(startIndent: Dp = 16.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent, end = 16.dp),
        thickness = 0.5.dp,
        color = Color(0x160F172A)
    )
}

/**
 * Apple HIG 二级推入页统一顶部导航栏（56.dp 标准高度，左侧返回圆球，居中/左对齐标题，右侧动作）。
 */
@Composable
fun LiquidTopNavBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    backContentDescription: String = "返回",
    backdrop: Backdrop? = LocalAmbientBackdrop.current,
    trailingActions: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LiquidIconOrb(
            onClick = onBack,
            backdrop = backdrop,
            contentDescription = backContentDescription,
            size = 42.dp,
            iconTint = FgColor
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = FgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailingActions != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = trailingActions
            )
        }
    }
}

class LiquidOverlayEntry(
    val id: Long,
    val content: @Composable () -> Unit
)

class LiquidOverlayHostState {
    val entries = mutableStateListOf<LiquidOverlayEntry>()

    fun upsert(entry: LiquidOverlayEntry) {
        val idx = entries.indexOfFirst { it.id == entry.id }
        if (idx >= 0) entries[idx] = entry else entries.add(entry)
    }

    fun remove(id: Long) {
        entries.removeAll { it.id == id }
    }
}

val LocalLiquidOverlayHost = staticCompositionLocalOf<LiquidOverlayHostState?> { null }
val LocalWindowBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/**
 * 挂在 LifeOSApp 根视图最顶层的窗内毛玻璃浮层容器（与主内容同处一个 Activity Window，
 * 既不会被任何子容器 clipToBounds 裁切，也能直接对主界面做实时硬件毛玻璃折射）。
 */
@Composable
fun LiquidOverlayHost(
    state: LiquidOverlayHostState,
    windowBackdrop: Backdrop?,
    modifier: Modifier = Modifier
) {
    if (state.entries.isEmpty()) return
    CompositionLocalProvider(LocalWindowBackdrop provides windowBackdrop) {
        Box(modifier = modifier.fillMaxSize()) {
            state.entries.forEach { entry ->
                key(entry.id) {
                    entry.content()
                }
            }
        }
    }
}

/**
 * 全 App 统一 iOS 26 窗内真毛玻璃悬停跟手浮窗（彻底取代死白 Material3 ModalBottomSheet）：
 * - 实时采样底层页面 windowBackdrop 做 26dp 磨砂玻璃折射与顶缘高光
 * - 支持手指上下悬停跟手拖拽（上拉带 tanh 橡皮筋弹性阻尼、下拉联动遮罩淡出、松手按速度弹簧退场或归位）
 * - 浮窗内部自动向下提供 sheetBackdrop，让窗内全部按钮与胶囊拥有真实玻璃折射与按压果冻反馈
 */
@Composable
fun LiquidBottomSheet(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingAction: (@Composable RowScope.() -> Unit)? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    scrollable: Boolean = false,
    dismissible: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val overlayHost = LocalLiquidOverlayHost.current
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    val currentTitle by rememberUpdatedState(title)
    val currentSubtitle by rememberUpdatedState(subtitle)
    val currentTrailing by rememberUpdatedState(trailingAction)
    val currentFooter by rememberUpdatedState(footer)
    val currentContent by rememberUpdatedState(content)
    val currentScrollable by rememberUpdatedState(scrollable)
    val currentDismissible by rememberUpdatedState(dismissible)
    val currentModifier by rememberUpdatedState(modifier)

    val renderSheet: @Composable () -> Unit = {
        LiquidFrostedSheetBody(
            onDismissRequest = { currentOnDismiss() },
            title = currentTitle,
            subtitle = currentSubtitle,
            trailingAction = currentTrailing,
            footer = currentFooter,
            scrollable = currentScrollable,
            dismissible = currentDismissible,
            modifier = currentModifier,
            content = currentContent
        )
    }

    if (overlayHost != null) {
        val entryId = remember { System.nanoTime() }
        DisposableEffect(overlayHost, entryId) {
            overlayHost.upsert(LiquidOverlayEntry(entryId, renderSheet))
            onDispose { overlayHost.remove(entryId) }
        }
    } else {
        // 独立单测（无 LifeOSApp 根宿主）时直接在当前树中渲染，保持 100% 兼容
        renderSheet()
    }
}

@Composable
private fun LiquidFrostedSheetBody(
    onDismissRequest: () -> Unit,
    title: String,
    subtitle: String?,
    trailingAction: (@Composable RowScope.() -> Unit)?,
    footer: (@Composable RowScope.() -> Unit)?,
    scrollable: Boolean,
    dismissible: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val windowBackdrop = LocalWindowBackdrop.current ?: LocalAmbientBackdrop.current
    val blurSupported = isBackdropBlurSupported()
    val lensSupported = isLiquidLensSupported()
    val glassPrefs = LocalGlassPrefs.current
    val useRealBackdrop = blurSupported && windowBackdrop != null && glassPrefs.enhancedRefraction
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val dismissThresholdPx = with(density) { 128.dp.toPx() }
    val maxOverscrollPx = with(density) { 36.dp.toPx() }

    val enterProgress = remember { Animatable(0f) }
    val dragOffsetY = remember { Animatable(0f) }
    var sheetHeightPx by remember { mutableStateOf(with(density) { 460.dp.toPx() }) }
    var dismissing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.84f, stiffness = 380f)
        )
    }

    fun dismissSmoothly() {
        if (dismissing || !dismissible) return
        dismissing = true
        coroutineScope.launch {
            enterProgress.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.92f, stiffness = 420f)
            )
            onDismissRequest()
        }
    }

    BackHandler(enabled = !dismissing) {
        if (dismissible) dismissSmoothly()
    }

    val dismissFraction = ((dragOffsetY.value.coerceAtLeast(0f)) / sheetHeightPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val scrimAlpha = (0.26f * enterProgress.value * (1f - dismissFraction * 0.85f)).coerceIn(0f, 0.30f)
    val sheetSurfaceOpacity = glassPrefs.secondarySurfaceOpacity(minOpacity = 0.15f)
    val sheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)

    val draggableState = rememberDraggableState { delta ->
        if (dismissing || !dismissible) return@rememberDraggableState
        coroutineScope.launch {
            val next = dragOffsetY.value + delta
            if (next >= 0f) {
                dragOffsetY.snapTo(next)
            } else {
                // 上拉橡皮筋弹性阻尼
                val stretched = -maxOverscrollPx * tanh((-next) / (maxOverscrollPx * 2.2f))
                dragOffsetY.snapTo(stretched)
            }
        }
    }

    val sheetNestedScrollConnection = remember(dismissThresholdPx, dismissible) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (dismissing || !dismissible) return Offset.Zero
                val currentY = dragOffsetY.value
                if (currentY > 0f && available.y < 0f) {
                    val nextY = (currentY + available.y).coerceAtLeast(0f)
                    coroutineScope.launch { dragOffsetY.snapTo(nextY) }
                    return Offset(0f, nextY - currentY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (dismissing || !dismissible || source != NestedScrollSource.UserInput) return Offset.Zero
                if (available.y > 0f) {
                    val nextY = dragOffsetY.value + available.y
                    coroutineScope.launch { dragOffsetY.snapTo(nextY) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (dismissing || !dismissible || dragOffsetY.value <= 0f) return Velocity.Zero
                if (dragOffsetY.value > dismissThresholdPx || available.y > 950f) {
                    dismissSmoothly()
                } else {
                    dragOffsetY.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = 0.76f, stiffness = 380f)
                    )
                }
                return Velocity(0f, available.y)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A).copy(alpha = scrimAlpha))
            .pointerInput(dismissible) {
                detectTapGestures(onTap = { if (dismissible) dismissSmoothly() })
            }
            .imePadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .onSizeChanged { if (it.height > 0) sheetHeightPx = it.height.toFloat() }
                .offset {
                    val enterOffset = ((1f - enterProgress.value) * sheetHeightPx).roundToInt()
                    val drag = dragOffsetY.value.roundToInt()
                    IntOffset(0, enterOffset + drag)
                }
                .pointerInput(Unit) { detectTapGestures { } }
                .nestedScroll(sheetNestedScrollConnection)
        ) {
            // 独立背景兄弟层：仅外壳实时折射 windowBackdrop，内部 15+ 胶囊与按钮走固化缓存（0 二次离屏录制）
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(
                        if (useRealBackdrop && windowBackdrop != null) {
                            Modifier.drawBackdrop(
                                backdrop = windowBackdrop,
                                shape = { sheetShape },
                                effects = {
                                    if (lensSupported) vibrancy()
                                    val blurPx = glassPrefs.secondaryBlurDp().dp.toPx()
                                    if (blurPx > 0.5f) blur(blurPx)
                                    if (lensSupported) lens(10f.dp.toPx(), 18f.dp.toPx(), depthEffect = false)
                                },
                                highlight = { Highlight(width = 0.75.dp, blurRadius = 0.45.dp, alpha = 0.68f) },
                                shadow = { Shadow(radius = 22.dp, color = Color(0xFF0F172A), alpha = 0.16f) },
                                onDrawSurface = { drawRect(Color(0xFFF5F9FF).copy(alpha = sheetSurfaceOpacity)) }
                            )
                        } else {
                            Modifier
                                .shadow(20.dp, sheetShape, ambientColor = Color(0x280F172A), spotColor = Color(0x220F172A))
                                .clip(sheetShape)
                                .background(Color(0xFFF5F9FF).copy(alpha = sheetSurfaceOpacity.coerceAtLeast(0.20f)))
                                .border(0.6.dp, Color.White.copy(alpha = 0.65f), sheetShape)
                        }
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(sheetShape)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 10.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                    // 顶部抓手与标题区：支持上下直接跟手拖拽（含上拉 tanh 橡皮筋阻尼）
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .draggable(
                                state = draggableState,
                                orientation = Orientation.Vertical,
                                onDragStopped = { velocity ->
                                    if (dragOffsetY.value > dismissThresholdPx || velocity > 950f) {
                                        dismissSmoothly()
                                    } else {
                                        coroutineScope.launch {
                                            dragOffsetY.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(dampingRatio = 0.76f, stiffness = 380f)
                                            )
                                        }
                                    }
                                }
                            ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 顶部悬浮抓手条
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(38.dp)
                                    .height(4.5.dp)
                                    .clip(CapsuleShape)
                                    .background(Color(0xFF64748B).copy(alpha = 0.42f))
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = FgColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!subtitle.isNullOrBlank()) {
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedColor,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (trailingAction != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    content = trailingAction
                                )
                            }
                            if (dismissible) {
                                LiquidIconOrb(
                                    onClick = { dismissSmoothly() },
                                    contentDescription = "关闭",
                                    size = 36.dp,
                                    iconTint = Fg2Color
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .then(
                                if (scrollable) {
                                    Modifier
                                        .heightIn(max = 520.dp)
                                        .verticalScroll(rememberScrollState())
                                } else {
                                    Modifier
                                }
                            ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        content = content
                    )

                    if (footer != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            content = footer
                        )
                    }
            }
        }
    }
}

/**
 * iOS 原生级二级全屏页推入与左边缘跟手右滑返回容器：
 * - 弹簧推入/退场，实时向父层回传 progress（0f..1f）驱动底层视差左移与归位
 * - 左边缘 32dp 区域支持手指右滑悬停跟手拖拽，过阈值或轻扫丝滑归位退出，未过阈值弹簧弹回
 */
@Composable
fun LiquidPushContainer(
    visible: Boolean,
    onDismiss: () -> Unit,
    onProgressChange: (Float) -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentOnProgressChange by rememberUpdatedState(onProgressChange)
    val progress = remember { Animatable(if (visible) 1f else 0f) }
    var keepMounted by remember { mutableStateOf(visible) }
    var dismissing by remember { mutableStateOf(false) }
    var widthPx by remember { mutableStateOf(with(density) { 400.dp.toPx() }) }

    LaunchedEffect(visible) {
        if (visible) {
            dismissing = false
            keepMounted = true
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.88f, stiffness = 360f)
            )
        } else if (keepMounted) {
            dismissing = true
            progress.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.90f, stiffness = 400f)
            )
            currentOnProgressChange(0f)
            keepMounted = false
            dismissing = false
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { progress.value }.collect { value ->
            currentOnProgressChange(value)
        }
    }

    BackHandler(enabled = visible && !dismissing) {
        currentOnDismiss()
    }

    if (!keepMounted) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { if (it.width > 0) widthPx = it.width.toFloat() }
            .graphicsLayer {
                translationX = (1f - progress.value) * widthPx
            }
            .shadow(elevation = (16f * progress.value).dp)
    ) {
        content()
        // 左边缘 32dp 透明跟手右滑返回热区（不干扰页面主区横向滚动与手势）
        var dragVelocityAcc by remember { mutableStateOf(0f) }
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(32.dp)
                .pointerInput(widthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragVelocityAcc = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            if (dismissing) return@detectHorizontalDragGestures
                            change.consume()
                            dragVelocityAcc = dragAmount
                            val next = (progress.value - dragAmount / widthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
                            coroutineScope.launch { progress.snapTo(next) }
                        },
                        onDragEnd = {
                            if (dismissing) return@detectHorizontalDragGestures
                            if (progress.value < 0.65f || dragVelocityAcc > 18f) {
                                dismissing = true
                                coroutineScope.launch {
                                    try {
                                        progress.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(dampingRatio = 0.90f, stiffness = 400f)
                                        )
                                    } finally {
                                        currentOnDismiss()
                                    }
                                }
                            } else {
                                coroutineScope.launch {
                                    progress.animateTo(
                                        targetValue = 1f,
                                        animationSpec = spring(dampingRatio = 0.84f, stiffness = 380f)
                                    )
                                }
                            }
                        },
                        onDragCancel = {
                            if (dismissing) return@detectHorizontalDragGestures
                            coroutineScope.launch {
                                progress.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 380f)
                                )
                            }
                        }
                    )
                }
        )
    }
}

val LocalParentSceneBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/**
 * 全二级页统一容器（纯净独立底板 + 严格兄弟层 DAG 本页二次折射，杜绝上一级页面文字串影与递归自采样）：
 * - 底层使用纯净独立的 [LiquidAmbientBackground]（写入 [secondaryAmbientBackdrop] 供页内卡片、气泡与胶囊折射）；
 * - 底板与主内容共同写入 [pageContentBackdrop]；
 * - 可选 [overlay]（如顶部/底部悬浮毛玻璃栏）放在 [pageContentBackdrop] 外部兄弟层，实时模糊折射本页滚过的正文与卡片，
 *   并完整响应设置页的「毛玻璃透明度」与「高斯模糊强度」。
 */
@Composable
fun LiquidSecondaryBackdropSurface(
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER")
    parentBackdrop: Backdrop? = LocalParentSceneBackdrop.current ?: LocalWindowBackdrop.current,
    overlay: (@Composable BoxScope.(contentBackdrop: LayerBackdrop) -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val pageContentBackdrop = rememberLayerBackdrop()

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        // 兄弟 1：纯净纹理底板 + 本页主内容，仅在存在悬浮 overlay 时才录制 pageContentBackdrop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (overlay != null) Modifier.layerBackdrop(pageContentBackdrop) else Modifier)
        ) {
            LiquidAmbientBackground(modifier = Modifier.matchParentSize())
            Box(modifier = Modifier.fillMaxSize(), content = content)
        }

        // 兄弟 2：悬浮顶栏/底栏层，位于 pageContentBackdrop 外部，采样 pageContentBackdrop 折射本页滚过内容
        if (overlay != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                overlay(pageContentBackdrop)
            }
        }
    }
}

/**
 * iOS 风格液态玻璃连续滑块：细胶囊轨道 + 高光圆润水滴柄 + 触觉微反馈。
 */
@Composable
fun LiquidGlassSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (Float) -> Unit = {},
    modifier: Modifier = Modifier,
    activeColor: Color = AccentColor,
    contentDescription: String = ""
) {
    val haptic = LocalHapticFeedback.current
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    var latestValue by remember { mutableStateOf(value) }
    latestValue = value
    var isDragging by remember { mutableStateOf(false) }
    val thumbScale by animateFloatAsState(
        targetValue = if (isDragging) 1.14f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 480f),
        label = "slider-thumb-scale"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .semantics {
                if (contentDescription.isNotBlank()) {
                    this.contentDescription = contentDescription
                }
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = value.coerceIn(valueRange.start, valueRange.endInclusive),
                    range = valueRange
                )
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val density = LocalDensity.current
        val thumbSize = 24.dp
        val thumbPx = with(density) { thumbSize.toPx() }
        val totalWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(thumbPx + 1f)
        val usableWidthPx = (totalWidthPx - thumbPx).coerceAtLeast(1f)

        fun updateFromX(x: Float): Float {
            val nextFraction = ((x - thumbPx / 2f) / usableWidthPx).coerceIn(0f, 1f)
            val nextValue = valueRange.start + nextFraction * span
            latestValue = nextValue
            currentOnValueChange(nextValue)
            return nextValue
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(valueRange, usableWidthPx) {
                    detectTapGestures { offset ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val updated = updateFromX(offset.x)
                        currentOnFinished(updated)
                    }
                }
                .pointerInput(valueRange, usableWidthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            updateFromX(offset.x)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            updateFromX(change.position.x)
                        },
                        onDragEnd = {
                            isDragging = false
                            currentOnFinished(latestValue)
                        },
                        onDragCancel = {
                            isDragging = false
                            currentOnFinished(latestValue)
                        }
                    )
                },
            contentAlignment = Alignment.CenterStart
        ) {
            // 未填充细胶囊轨道
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CapsuleShape)
                    .background(Color(0x2E64748B))
            )
            // 已填充激活轨道
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(CapsuleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(activeColor.copy(alpha = 0.78f), activeColor)
                        )
                    )
            )
            // 高光液态玻璃水滴圆柄
            Box(
                modifier = Modifier
                    .offset { IntOffset((fraction * usableWidthPx).roundToInt(), 0) }
                    .size(thumbSize)
                    .graphicsLayer {
                        scaleX = thumbScale
                        scaleY = thumbScale
                    }
                    .shadow(
                        elevation = if (isDragging) 8.dp else 5.dp,
                        shape = CircleShape,
                        ambientColor = Color(0x330F172A),
                        spotColor = Color(0x260F172A)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFFFFF), Color(0xF0EEF5FF))
                        )
                    )
                    .border(0.75.dp, Color(0x330F172A), CircleShape)
            )
        }
    }
}
