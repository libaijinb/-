package com.example.ui.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceAtMost
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.example.ui.theme.AccentColor
import com.example.ui.theme.FgColor
import com.example.ui.theme.LocalAmbientBackdrop
import com.example.ui.theme.SignalBlue
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.tanh

val CapsuleShape = RoundedCornerShape(999.dp)

internal val LocalLiquidBottomTabScale = staticCompositionLocalOf { { 1f } }

/**
 * 可手指左右拖拽的 iOS 26 液态玻璃水滴底栏（直接移植并适配自 Kyant0/AndroidLiquidGlass Catalog 1.0.6）。
 */
@Composable
fun LiquidBottomTabs(
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: Backdrop?,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    accentColor: Color = SignalBlue,
    externalPageFraction: (() -> Float)? = null,
    isExternalScrollActive: (() -> Boolean)? = null,
    content: @Composable RowScope.() -> Unit
) {
    val blurSupported = isBackdropBlurSupported()
    val lensSupported = isLiquidLensSupported()
    val glassPrefs = LocalGlassPrefs.current
    if (!blurSupported || backdrop == null || !glassPrefs.enhancedRefraction) {
        FallbackLiquidBottomTabs(
            selectedTabIndex = selectedTabIndex,
            tabsCount = tabsCount,
            modifier = modifier,
            accentColor = accentColor,
            content = content
        )
        return
    }

    val containerColor = Color(0xCCF7FAFF)
    val tabsBackdrop = rememberLayerBackdrop()

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.CenterStart
    ) {
        val density = LocalDensity.current
        val tabWidth = with(density) {
            (constraints.maxWidth.toFloat() - 8f.dp.toPx()) / tabsCount
        }

        val offsetAnimation = remember { Animatable(0f) }
        val panelOffset by remember(density) {
            derivedStateOf {
                val fraction = (offsetAnimation.value / constraints.maxWidth.coerceAtLeast(1)).fastCoerceIn(-1f, 1f)
                with(density) {
                    4f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
                }
            }
        }

        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val animationScope = rememberCoroutineScope()
        var currentIndex by remember { mutableIntStateOf(selectedTabIndex()) }
        val dampedDragAnimation = remember(animationScope, tabsCount) {
            DampedDragAnimation(
                animationScope = animationScope,
                initialValue = selectedTabIndex().toFloat(),
                valueRange = 0f..(tabsCount - 1).toFloat(),
                visibilityThreshold = 0.001f,
                initialScale = 1f,
                pressedScale = 76f / 56f,
                onDragStarted = {},
                onDragStopped = {
                    val targetIndex = targetValue.fastRoundToInt().coerceIn(0, tabsCount - 1)
                    currentIndex = targetIndex
                    animateToValue(targetIndex.toFloat())
                    animationScope.launch {
                        offsetAnimation.animateTo(0f, spring(1f, 300f, 0.5f))
                    }
                },
                onDrag = { _, dragAmount ->
                    updateValue(
                        (targetValue + dragAmount.x / tabWidth * if (isLtr) 1f else -1f)
                            .fastCoerceIn(0f, (tabsCount - 1).toFloat())
                    )
                    animationScope.launch {
                        offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x)
                    }
                }
            )
        }
        LaunchedEffect(selectedTabIndex) {
            snapshotFlow { selectedTabIndex() }
                .collectLatest { index ->
                    if (currentIndex != index) {
                        currentIndex = index
                    }
                }
        }
        LaunchedEffect(dampedDragAnimation) {
            snapshotFlow { currentIndex }
                .drop(1)
                .collectLatest { index ->
                    dampedDragAnimation.animateToValue(index.toFloat())
                    onTabSelected(index)
                }
        }

        val interactiveHighlight = remember(animationScope) {
            InteractiveHighlight(
                animationScope = animationScope,
                position = { size, _ ->
                    Offset(
                        if (isLtr) (dampedDragAnimation.value + 0.5f) * tabWidth + panelOffset
                        else size.width - (dampedDragAnimation.value + 0.5f) * tabWidth + panelOffset,
                        size.height / 2f
                    )
                }
            )
        }

        // 底层通透玻璃底座
        Row(
            Modifier
                .graphicsLayer { translationX = panelOffset }
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { CapsuleShape },
                    effects = {
                        if (lensSupported) vibrancy()
                        blur(glassPrefs.secondaryBlurDp(0.85f).coerceAtLeast(8f).dp.toPx())
                        if (lensSupported) lens(14f.dp.toPx(), 18f.dp.toPx())
                    },
                    highlight = { Highlight(width = 0.65.dp, blurRadius = 0.4.dp, alpha = 0.70f) },
                    shadow = { Shadow(radius = 16.dp, color = Color(0xFF0F172A), alpha = 0.12f) },
                    layerBlock = {
                        val progress = dampedDragAnimation.pressProgress
                        val scale = lerp(1f, 1f + 12f.dp.toPx() / size.width.coerceAtLeast(1f), progress)
                        scaleX = scale
                        scaleY = scale
                    },
                    onDrawSurface = { drawRect(containerColor) }
                )
                .then(interactiveHighlight.modifier)
                .height(62f.dp)
                .fillMaxWidth()
                .padding(4f.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )

        val isDraggingLens by remember(dampedDragAnimation) {
            derivedStateOf { dampedDragAnimation.pressProgress > 0.01f }
        }

        // 隐藏于水滴透镜下方的强调色层：仅在手指按住拖拽触发水滴透镜时录制，平时 0 离屏模糊开销
        if (isDraggingLens) {
            CompositionLocalProvider(
                LocalLiquidBottomTabScale provides { lerp(1f, 1.18f, dampedDragAnimation.pressProgress) }
            ) {
                Row(
                    Modifier
                        .clearAndSetSemantics {}
                        .alpha(0f)
                        .layerBackdrop(tabsBackdrop)
                        .graphicsLayer { translationX = panelOffset }
                        .drawBackdrop(
                            backdrop = backdrop,
                            shape = { CapsuleShape },
                            effects = {
                                val progress = dampedDragAnimation.pressProgress
                                if (lensSupported) vibrancy()
                                blur(8f.dp.toPx())
                                if (lensSupported) lens(18f.dp.toPx() * progress, 20f.dp.toPx() * progress)
                            },
                            highlight = { Highlight.Default.copy(alpha = dampedDragAnimation.pressProgress) },
                            onDrawSurface = {
                                drawRect(containerColor)
                                drawRect(accentColor.copy(alpha = 0.20f))
                            }
                        )
                        .then(interactiveHighlight.modifier)
                        .height(54f.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 4f.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }

        // 顶层可拖拽水滴指示器：平时走极速轻量玻璃水滴（保留 1:1 跟手位移与弹性形变），按住拖拽瞬间满血开启硬件色散透镜
        Box(
            Modifier
                .padding(horizontal = 4f.dp)
                .graphicsLayer {
                    val activeFraction = if (
                        externalPageFraction != null &&
                        isExternalScrollActive?.invoke() == true &&
                        dampedDragAnimation.pressProgress < 0.05f
                    ) {
                        externalPageFraction().fastCoerceIn(0f, (tabsCount - 1).toFloat())
                    } else {
                        dampedDragAnimation.value
                    }
                    translationX =
                        if (isLtr) activeFraction * tabWidth + panelOffset
                        else size.width - (activeFraction + 1f) * tabWidth + panelOffset
                    if (!isDraggingLens) {
                        scaleX = dampedDragAnimation.scaleX
                        scaleY = dampedDragAnimation.scaleY
                        val v = dampedDragAnimation.velocity / 10f
                        scaleX /= 1f - (v * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                        scaleY *= 1f - (v * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                    }
                }
                .then(interactiveHighlight.gestureModifier)
                .then(dampedDragAnimation.modifier)
                .then(
                    if (isDraggingLens) {
                        Modifier.drawBackdrop(
                            backdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop),
                            shape = { CapsuleShape },
                            effects = {
                                val progress = dampedDragAnimation.pressProgress
                                val base = 0.28f + 0.72f * progress
                                if (lensSupported) {
                                    lens(
                                        refractionHeight = 10f.dp.toPx() * base,
                                        refractionAmount = 14f.dp.toPx() * base,
                                        depthEffect = true,
                                        chromaticAberration = true
                                    )
                                } else {
                                    blur(6f.dp.toPx())
                                }
                            },
                            highlight = {
                                val progress = dampedDragAnimation.pressProgress
                                Highlight.Default.copy(alpha = 0.72f + 0.28f * progress)
                            },
                            shadow = {
                                val progress = dampedDragAnimation.pressProgress
                                Shadow(radius = 8.dp, color = Color(0xFF0F172A), alpha = 0.08f + 0.08f * progress)
                            },
                            innerShadow = {
                                val progress = dampedDragAnimation.pressProgress
                                InnerShadow(radius = 8f.dp * progress, alpha = 0.55f * progress)
                            },
                            layerBlock = {
                                scaleX = dampedDragAnimation.scaleX
                                scaleY = dampedDragAnimation.scaleY
                                val v = dampedDragAnimation.velocity / 10f
                                scaleX /= 1f - (v * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                                scaleY *= 1f - (v * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                            },
                            onDrawSurface = {
                                val progress = dampedDragAnimation.pressProgress
                                drawRect(Color.White.copy(alpha = 0.42f * (1f - progress * 0.45f)))
                                drawRect(accentColor.copy(alpha = 0.16f * (1f - progress * 0.50f)))
                            }
                        )
                    } else {
                        Modifier
                            .clip(CapsuleShape)
                            .drawBehind {
                                drawRect(Color.White.copy(alpha = 0.42f))
                                drawRect(accentColor.copy(alpha = 0.16f))
                                val strokePx = 0.5.dp.toPx()
                                val corner = size.height / 2f
                                drawRoundRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.72f),
                                            Color.White.copy(alpha = 0.24f)
                                        )
                                    ),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokePx)
                                )
                            }
                    }
                )
                .height(54f.dp)
                .fillMaxWidth(1f / tabsCount)
        )
    }
}

@Composable
private fun FallbackLiquidBottomTabs(
    selectedTabIndex: () -> Int,
    tabsCount: Int,
    modifier: Modifier,
    accentColor: Color,
    content: @Composable RowScope.() -> Unit
) {
    val selected = selectedTabIndex().coerceIn(0, (tabsCount - 1).coerceAtLeast(0))
    BoxWithConstraints(
        modifier = modifier
            .frostedGlassFallback(cornerRadius = 999.dp, topAlpha = 0.90f, bottomAlpha = 0.80f)
            .clip(CapsuleShape)
            .height(62.dp)
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val tabW = maxWidth / tabsCount.coerceAtLeast(1)
        val xOffset by animateDpAsState(
            targetValue = tabW * selected,
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
            label = "fallback-tab-slide"
        )
        Box(
            Modifier
                .offset(x = xOffset)
                .width(tabW)
                .height(54.dp)
                .background(accentColor.copy(alpha = 0.16f), CapsuleShape)
        )
        Row(
            Modifier.fillMaxWidth().height(54.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun RowScope.LiquidBottomTab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val scale = LocalLiquidBottomTabScale.current
    Column(
        modifier
            .clip(CapsuleShape)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .fillMaxHeight()
            .weight(1f)
            .graphicsLayer {
                val s = scale()
                scaleX = s
                scaleY = s
            },
        verticalArrangement = Arrangement.spacedBy(2f.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

/**
 * iOS 26 水滴按钮：带真实折射、按压高光、果冻形变与触觉震动（源自 Kyant0 LiquidButton 1.0.6）。
 * 无论硬件是否支持实时 Backdrop，均强制保留按压果冻缩放、跟手微移与光斑反馈。
 */
@Composable
fun LiquidButton(
    onClick: () -> Unit,
    backdrop: Backdrop? = LocalAmbientBackdrop.current,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isInteractive: Boolean = true,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = Color.Unspecified,
    height: Dp = 44.dp,
    horizontalPadding: Dp = 16.dp,
    content: @Composable RowScope.() -> Unit
) {
    val blurSupported = isBackdropBlurSupported()
    val lensSupported = isLiquidLensSupported()
    val glassPrefs = LocalGlassPrefs.current
    val haptic = LocalHapticFeedback.current
    val ambientBackdrop = LocalAmbientBackdrop.current
    val bakedGlass = LocalBakedAmbientGlass.current
    val effectiveBackdrop = backdrop ?: ambientBackdrop
    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(animationScope) { InteractiveHighlight(animationScope) }
    val boundsRef = remember { GlassBoundsRef() }
    val isDynamicBackdrop = effectiveBackdrop != null && effectiveBackdrop !== ambientBackdrop
    val useKyantGlass = blurSupported && glassPrefs.enhancedRefraction
    val iceMistBackdrop = rememberIceMistBackdrop()
    val resolvedSurfaceColor = if (surfaceColor.isSpecified) {
        surfaceColor
    } else {
        Color.White.copy(alpha = glassPrefs.controlSurfaceAlpha(0.28f).coerceIn(0.14f, 0.54f))
    }
    // 在 onDrawSurface / effects 内读取 State.value，规避 DrawBackdropElement.update 漏调 invalidateDraw 导致的同宽变色滞后（如「加入今日」->「已在今日」泛白）
    val tintState = rememberUpdatedState(tint)
    val enabledState = rememberUpdatedState(enabled)
    val surfaceColorState = rememberUpdatedState(surfaceColor)
    val resolvedSurfaceState = rememberUpdatedState(resolvedSurfaceColor)
    val glassPrefsState = rememberUpdatedState(glassPrefs)
    val bakedTint = when {
        !enabled -> Color(0xFFE6EFF9).copy(alpha = 0.78f)
        tint.isSpecified -> tint.copy(alpha = 0.86f)
        else -> resolvedSurfaceColor
    }

    val shape = CapsuleShape
    val modifierChain = modifier
        .then(
            if (useKyantGlass) {
                val activeBackdrop = if (isDynamicBackdrop && effectiveBackdrop != null) effectiveBackdrop else iceMistBackdrop
                Modifier.drawBackdrop(
                    backdrop = activeBackdrop,
                    shape = { shape },
                    effects = if (isDynamicBackdrop && effectiveBackdrop != null) {
                        {
                            val curTint = tintState.value
                            if (lensSupported && curTint.isSpecified) vibrancy()
                            val blurPx = glassPrefsState.value.secondaryBlurDp(0.50f).dp.toPx()
                            if (blurPx > 0.5f) blur(blurPx)
                            if (lensSupported) lens(5f.dp.toPx(), 10f.dp.toPx(), depthEffect = false)
                        }
                    } else {
                        {
                            if (lensSupported) lens(4.2f.dp.toPx(), 9f.dp.toPx(), depthEffect = false)
                        }
                    },
                    highlight = { Highlight(width = 0.55.dp, blurRadius = 0.25.dp, alpha = 0.72f) },
                    shadow = { Shadow(radius = 8.dp, color = Color(0xFF0F172A), alpha = 0.07f) },
                    layerBlock = if (isInteractive && enabled) {
                        {
                            val width = size.width.coerceAtLeast(1f)
                            val heightPx = size.height.coerceAtLeast(1f)
                            val progress = interactiveHighlight.pressProgress
                            val scale = lerp(1f, 1f + 4f.dp.toPx() / heightPx, progress)
                            val maxOffset = size.minDimension.coerceAtLeast(1f)
                            val offset = interactiveHighlight.offset
                            translationX = maxOffset * tanh(0.05f * offset.x / maxOffset)
                            translationY = maxOffset * tanh(0.05f * offset.y / maxOffset)
                            val maxDragScale = 4f.dp.toPx() / heightPx
                            val angle = atan2(offset.y, offset.x)
                            scaleX = scale + maxDragScale * abs(cos(angle) * offset.x / size.maxDimension.coerceAtLeast(1f)) * (width / heightPx).fastCoerceAtMost(1f)
                            scaleY = scale + maxDragScale * abs(sin(angle) * offset.y / size.maxDimension.coerceAtLeast(1f)) * (heightPx / width).fastCoerceAtMost(1f)
                        }
                    } else null,
                    onDrawSurface = {
                        val curEnabled = enabledState.value
                        val curTint = tintState.value
                        val curSurface = surfaceColorState.value
                        val curResolved = resolvedSurfaceState.value
                        if (!curEnabled) {
                            drawRect(Color(0xFFE6EFF9).copy(alpha = 0.76f))
                        } else if (curTint.isSpecified) {
                            if (lensSupported) drawRect(curTint, blendMode = BlendMode.Hue)
                            drawRect(curTint.copy(alpha = 0.88f))
                        } else if (curSurface.isSpecified && !(curSurface.red > 0.92f && curSurface.green > 0.94f && curSurface.blue > 0.96f)) {
                            drawRect(curResolved)
                        } else {
                            if (isDynamicBackdrop) {
                                drawRect(Color(0xFFD6EBFF).copy(alpha = 0.28f))
                            }
                            val veilAlpha = glassPrefsState.value.controlSurfaceAlpha(0.28f).coerceIn(0.14f, 0.54f)
                            drawRect(Color.White.copy(alpha = veilAlpha))
                        }
                    }
                )
            } else {
                Modifier
                    .graphicsLayer {
                        if (isInteractive && enabled) {
                            val progress = interactiveHighlight.pressProgress
                            val s = lerp(1f, 1.045f, progress)
                            scaleX = s
                            scaleY = s
                            val offset = interactiveHighlight.offset
                            val maxOffset = size.minDimension.coerceAtLeast(1f)
                            translationX = maxOffset * tanh(0.04f * offset.x / maxOffset)
                            translationY = maxOffset * tanh(0.04f * offset.y / maxOffset)
                        }
                    }
                    .drawBakedAmbientGlass(
                        shape = shape,
                        tintColor = bakedTint,
                        bakedGlass = bakedGlass,
                        boundsRef = boundsRef,
                        highlightAlpha = 0.68f,
                        highlightWidth = 0.55.dp,
                        shadowAlpha = 0.08f
                    )
            }
        )
        .clip(shape)
        .clickable(
            enabled = enabled,
            interactionSource = null,
            indication = if (isInteractive) null else LocalIndication.current,
            role = Role.Button,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
        .then(
            if (isInteractive && enabled) {
                Modifier
                    .then(interactiveHighlight.modifier)
                    .then(interactiveHighlight.gestureModifier)
            } else {
                Modifier
            }
        )
        .height(height)
        .padding(horizontal = horizontalPadding)

    val contentTint = when {
        !enabled -> Color(0xFF475569)
        tint.isSpecified -> Color.White
        else -> FgColor
    }
    Row(
        modifier = modifierChain,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides contentTint) {
            content()
        }
    }
}

/**
 * 圆形液态玻璃悬浮水滴球（用于顶栏动作、底部右侧 `+` 捕捉球、全二级页返回与菜单按钮）。
 */
@Composable
fun LiquidIconOrb(
    onClick: () -> Unit,
    backdrop: Backdrop? = LocalAmbientBackdrop.current,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color = Color.Unspecified,
    iconTint: Color = FgColor,
    content: @Composable BoxScope.() -> Unit
) {
    val blurSupported = isBackdropBlurSupported()
    val lensSupported = isLiquidLensSupported()
    val glassPrefs = LocalGlassPrefs.current
    val haptic = LocalHapticFeedback.current
    val ambientBackdrop = LocalAmbientBackdrop.current
    val bakedGlass = LocalBakedAmbientGlass.current
    val effectiveBackdrop = backdrop ?: ambientBackdrop
    val animationScope = rememberCoroutineScope()
    val interactiveHighlight = remember(animationScope) { InteractiveHighlight(animationScope) }
    val boundsRef = remember { GlassBoundsRef() }
    val isDynamicBackdrop = effectiveBackdrop != null && effectiveBackdrop !== ambientBackdrop
    val useKyantGlass = blurSupported && glassPrefs.enhancedRefraction
    val iceMistBackdrop = rememberIceMistBackdrop()
    val tintState = rememberUpdatedState(tint)
    val glassPrefsState = rememberUpdatedState(glassPrefs)
    val orbSurfaceColor = if (tint.isSpecified) {
        tint.copy(alpha = 0.90f)
    } else {
        Color.White.copy(alpha = glassPrefs.controlSurfaceAlpha(0.28f).coerceIn(0.14f, 0.54f))
    }

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (useKyantGlass) {
                    val activeBackdrop = if (isDynamicBackdrop && effectiveBackdrop != null) effectiveBackdrop else iceMistBackdrop
                    Modifier.drawBackdrop(
                        backdrop = activeBackdrop,
                        shape = { CircleShape },
                        effects = if (isDynamicBackdrop && effectiveBackdrop != null) {
                            {
                                val curTint = tintState.value
                                if (lensSupported && curTint.isSpecified) vibrancy()
                                val blurPx = glassPrefsState.value.secondaryBlurDp(0.55f).dp.toPx()
                                if (blurPx > 0.5f) blur(blurPx)
                                if (lensSupported) lens(4f.dp.toPx(), 8.5f.dp.toPx(), depthEffect = false, chromaticAberration = false)
                            }
                        } else {
                            {
                                if (lensSupported) lens(4f.dp.toPx(), 8.5f.dp.toPx(), depthEffect = false, chromaticAberration = false)
                            }
                        },
                        highlight = { Highlight(width = 0.55.dp, blurRadius = 0.25.dp, alpha = 0.72f) },
                        shadow = { Shadow(radius = 8.dp, color = Color(0xFF0F172A), alpha = 0.08f) },
                        layerBlock = {
                            val progress = interactiveHighlight.pressProgress
                            val s = lerp(1f, 1.08f, progress)
                            scaleX = s
                            scaleY = s
                        },
                        onDrawSurface = {
                            val curTint = tintState.value
                            if (curTint.isSpecified) {
                                drawRect(curTint.copy(alpha = 0.90f))
                            } else {
                                if (isDynamicBackdrop) {
                                    drawRect(Color(0xFFD8ECFF).copy(alpha = 0.28f))
                                }
                                val veilAlpha = glassPrefsState.value.controlSurfaceAlpha(0.28f).coerceIn(0.14f, 0.54f)
                                drawRect(Color.White.copy(alpha = veilAlpha))
                            }
                        }
                    )
                } else {
                    Modifier
                        .graphicsLayer {
                            val progress = interactiveHighlight.pressProgress
                            val s = lerp(1f, 1.07f, progress)
                            scaleX = s
                            scaleY = s
                        }
                        .drawBakedAmbientGlass(
                            shape = CircleShape,
                            tintColor = orbSurfaceColor,
                            bakedGlass = bakedGlass,
                            boundsRef = boundsRef,
                            highlightAlpha = 0.68f,
                            highlightWidth = 0.55.dp,
                            shadowAlpha = 0.09f
                        )
                }
            )
            .clip(CircleShape)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .then(interactiveHighlight.modifier)
            .then(interactiveHighlight.gestureModifier)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides iconTint) {
            content()
        }
    }
}

/**
 * 可滑动与点击的 iOS 26 液态水滴开关（移植自 Kyant0 LiquidToggle 1.0.6）。
 */
@Composable
fun LiquidToggle(
    selected: () -> Boolean,
    onSelect: (Boolean) -> Unit,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    contentDescription: String = ""
) {
    val hwSupported = isLiquidGlassHardwareSupported()
    val lensSupported = isLiquidLensSupported()
    val glassPrefs = LocalGlassPrefs.current
    val accentColor = AccentColor
    val trackColor = Color(0xFF64748B).copy(alpha = 0.24f)
    val isSelected = selected()

    if (!hwSupported || !glassPrefs.enhancedRefraction) {
        val thumbOffset by animateDpAsState(if (isSelected) 24.dp else 2.dp, label = "toggle-fallback")
        Box(
            modifier = modifier
                .size(52.dp, 28.dp)
                .clip(CapsuleShape)
                .background(if (isSelected) accentColor else trackColor)
                .clickable(role = Role.Switch) { onSelect(!isSelected) }
                .semantics {
                    if (contentDescription.isNotBlank()) this.contentDescription = contentDescription
                    this.stateDescription = if (isSelected) "已开启" else "已关闭"
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                Modifier
                    .offset(x = thumbOffset)
                    .size(24.dp)
                    .background(Color.White, CircleShape)
            )
        }
        return
    }

    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val dragWidth = with(density) { 20f.dp.toPx() }
    val animationScope = rememberCoroutineScope()
    var fraction by remember { mutableFloatStateOf(if (isSelected) 1f else 0f) }
    var didDrag = remember { false }

    val dampedDragAnimation = remember(animationScope) {
        DampedDragAnimation(
            animationScope = animationScope,
            initialValue = fraction,
            valueRange = 0f..1f,
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            pressedScale = 1.45f,
            onDragStarted = { didDrag = false },
            onDragStopped = {
                val next = if (didDrag) targetValue >= 0.5f else !selected()
                fraction = if (next) 1f else 0f
                onSelect(next)
                didDrag = false
            },
            onDrag = { _, dragAmount ->
                if (!didDrag && abs(dragAmount.x) > 1f) {
                    didDrag = true
                }
                val delta = dragAmount.x / dragWidth
                fraction = if (isLtr) (fraction + delta).fastCoerceIn(0f, 1f)
                else (fraction - delta).fastCoerceIn(0f, 1f)
            }
        )
    }
    LaunchedEffect(dampedDragAnimation) {
        snapshotFlow { fraction }.collectLatest { f ->
            dampedDragAnimation.updateValue(f)
        }
    }
    LaunchedEffect(selected) {
        snapshotFlow { selected() }.collectLatest { value ->
            val target = if (value) 1f else 0f
            if (target != fraction) {
                fraction = target
                dampedDragAnimation.animateToValue(target)
            }
        }
    }

    val trackBackdrop = rememberLayerBackdrop()

    Box(
        modifier = modifier
            .clickable(interactionSource = null, indication = null, role = Role.Switch) {
                onSelect(!selected())
            }
            .semantics {
                if (contentDescription.isNotBlank()) this.contentDescription = contentDescription
                this.stateDescription = if (isSelected) "已开启" else "已关闭"
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .layerBackdrop(trackBackdrop)
                .clip(CapsuleShape)
                .drawBehind {
                    drawRect(lerp(trackColor, accentColor, dampedDragAnimation.value))
                }
                .size(62f.dp, 28f.dp)
        )

        val thumbTrackBackdrop = rememberBackdrop(trackBackdrop) { drawTrack ->
            val progress = dampedDragAnimation.pressProgress
            val sx = lerp(2f / 3f, 0.75f, progress)
            val sy = lerp(0f, 0.75f, progress)
            scale(sx, sy) { drawTrack() }
        }
        val effectiveThumbBackdrop = if (backdrop != null) {
            rememberCombinedBackdrop(backdrop, thumbTrackBackdrop)
        } else {
            thumbTrackBackdrop
        }

        Box(
            Modifier
                .graphicsLayer {
                    val f = dampedDragAnimation.value
                    val padding = 2f.dp.toPx()
                    translationX = if (isLtr) lerp(padding, padding + dragWidth, f) else lerp(-padding, -(padding + dragWidth), f)
                }
                .then(dampedDragAnimation.modifier)
                .drawBackdrop(
                    backdrop = effectiveThumbBackdrop,
                    shape = { CapsuleShape },
                    effects = {
                        val progress = dampedDragAnimation.pressProgress
                        val blurPx = 8f.dp.toPx() * (1f - progress)
                        if (blurPx > 0.5f) blur(blurPx)
                        if (lensSupported) {
                            lens(5f.dp.toPx() * progress, 10f.dp.toPx() * progress, chromaticAberration = true)
                        }
                    },
                    highlight = {
                        val progress = dampedDragAnimation.pressProgress
                        Highlight.Ambient.copy(alpha = progress)
                    },
                    shadow = { Shadow(radius = 4f.dp, color = Color.Black.copy(alpha = 0.08f)) },
                    innerShadow = {
                        val progress = dampedDragAnimation.pressProgress
                        InnerShadow(radius = 4f.dp * progress, alpha = progress)
                    },
                    layerBlock = {
                        scaleX = dampedDragAnimation.scaleX
                        scaleY = dampedDragAnimation.scaleY
                        val v = dampedDragAnimation.velocity / 50f
                        scaleX /= 1f - (v * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                        scaleY *= 1f - (v * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                    },
                    onDrawSurface = {
                        val progress = dampedDragAnimation.pressProgress
                        drawRect(Color.White.copy(alpha = 0.94f - 0.75f * progress))
                    }
                )
                .size(38f.dp, 24f.dp)
        )
    }
}

/**
 * 浅色通透液态玻璃卡片容器：
 * - [enableLiveRefraction] 为 true 且硬件支持时，直接对底层环境光/背景进行光学模糊与边缘折射，透出柔和光影色彩。
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(cornerRadius),
    padding: PaddingValues = PaddingValues(0.dp),
    tintColor: Color = Color.Unspecified,
    enableLiveRefraction: Boolean = true,
    backdrop: Backdrop? = LocalAmbientBackdrop.current,
    blurRadius: Dp = Dp.Unspecified,
    content: @Composable BoxScope.() -> Unit
) {
    val blurSupported = isBackdropBlurSupported()
    val lensSupported = isLiquidLensSupported()
    val glassPrefs = LocalGlassPrefs.current
    val ambientBackdrop = LocalAmbientBackdrop.current
    val bakedGlass = LocalBakedAmbientGlass.current
    val boundsRef = remember { GlassBoundsRef() }
    val isDynamicBackdrop = backdrop != null && backdrop !== ambientBackdrop
    val useKyantGlass = blurSupported && enableLiveRefraction && glassPrefs.enhancedRefraction
    val resolvedTint = if (tintColor.isSpecified) {
        tintColor
    } else {
        Color.White.copy(alpha = glassPrefs.cardSurfaceAlpha())
    }
    val resolvedTintState = rememberUpdatedState(resolvedTint)
    val tintSpecifiedState = rememberUpdatedState(tintColor.isSpecified)
    val resolvedBlurDp = if (blurRadius != Dp.Unspecified) {
        blurRadius
    } else {
        glassPrefs.secondaryBlurDp(0.75f).dp
    }
    val resolvedBlurState = rememberUpdatedState(resolvedBlurDp)

    Box(
        modifier = modifier
            .then(
                if (useKyantGlass) {
                    val activeBackdrop = if (isDynamicBackdrop && backdrop != null) backdrop else emptyBackdrop()
                    Modifier.drawBackdrop(
                        backdrop = activeBackdrop,
                        shape = { shape },
                        effects = if (isDynamicBackdrop && backdrop != null) {
                            {
                                val blurPx = resolvedBlurState.value.toPx()
                                if (blurPx > 0.5f) blur(blurPx)
                                if (lensSupported) lens(6f.dp.toPx(), 11f.dp.toPx(), depthEffect = false)
                            }
                        } else {
                            {}
                        },
                        highlight = { Highlight(width = 0.65.dp, blurRadius = 0.4.dp, alpha = 0.72f) },
                        shadow = { Shadow(radius = 12.dp, color = Color(0xFF0F172A), alpha = 0.07f) },
                        onDrawSurface = {
                            val curTint = resolvedTintState.value
                            val isNeutralWhiteTint = !tintSpecifiedState.value ||
                                (curTint.red > 0.92f && curTint.green > 0.94f && curTint.blue > 0.96f)
                            if (isNeutralWhiteTint) {
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            curTint,
                                            Color(0xFFF5FAFF).copy(alpha = (curTint.alpha * 0.92f).coerceIn(0f, 1f))
                                        )
                                    )
                                )
                            } else {
                                drawRect(curTint)
                            }
                        }
                    )
                } else {
                    Modifier.drawBakedAmbientGlass(
                        shape = shape,
                        tintColor = resolvedTint,
                        bakedGlass = bakedGlass,
                        boundsRef = boundsRef,
                        highlightAlpha = 0.70f,
                        highlightWidth = 0.65.dp,
                        shadowAlpha = 0.06f
                    )
                }
            )
            .clip(shape)
            .padding(padding),
        content = content
    )
}

internal fun Modifier.frostedGlassFallback(
    cornerRadius: Dp,
    topAlpha: Float = 0.78f,
    bottomAlpha: Float = 0.54f,
    tintOverride: Color? = null
): Modifier = drawWithCache {
    val cr = cornerRadius.toPx()
    val corner = CornerRadius(cr, cr)
    val fillBrush = if (tintOverride != null) {
        Brush.verticalGradient(
            listOf(tintOverride, tintOverride.copy(alpha = (tintOverride.alpha * 0.84f).coerceIn(0f, 1f)))
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = topAlpha),
                Color(0xFFF0F6FF).copy(alpha = bottomAlpha)
            )
        )
    }
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.58f),
            Color.White.copy(alpha = 0.28f),
            Color(0x2894A3B8)
        ),
        start = Offset.Zero,
        end = Offset(size.width, size.height)
    )
    val strokePx = 0.6.dp.toPx()
    val shadowOffsetY = 3.dp.toPx()

    onDrawWithContent {
        drawRoundRect(
            color = Color(0x0F0F172A),
            topLeft = Offset(0f, shadowOffsetY),
            size = size,
            cornerRadius = corner
        )
        drawRoundRect(brush = fillBrush, cornerRadius = corner)
        drawContent()
        drawRoundRect(brush = rimBrush, cornerRadius = corner, style = Stroke(width = strokePx))
    }
}
