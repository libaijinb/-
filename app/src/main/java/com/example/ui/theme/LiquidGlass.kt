package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow

/**
 * 底层环境光背景对应的 Backdrop（供前景卡片、悬浮按钮采样的折射底层）。
 */
val LocalAmbientBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/**
 * 主内容滚动区对应的 Backdrop（供顶层悬浮 iOS 液态玻璃胶囊导航栏采样真实背景折射）。
 */
val LocalContentBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/**
 * 底部悬浮液态玻璃导航栏预留高度（供可滚动列表内容区底部留白，避免最后一项被 Dock 遮挡）。
 */
val LocalBottomDockInset = staticCompositionLocalOf { 0.dp }

/**
 * 液态玻璃材质分级：
 * - FloatingDock：悬浮胶囊导航栏/控制栏（强折射 + 色散 + 通透边缘高光）
 * - Card：主内容信息卡片（柔和磨砂透底 + 微弱折射，保证文本高对比度）
 * - Pill：水滴交互芯片/按钮（高光镜面边 + 轻折射）
 * - Inset：磨砂凹槽/搜索框/输入区（柔和内收雾感底）
 */
enum class LiquidGlassTier {
    FloatingDock,
    Card,
    Pill,
    Inset
}

@Immutable
data class LiquidGlassSpec(
    val tintColor: Color,
    val fallbackFillTop: Color,
    val fallbackFillBottom: Color,
    val highlightAlpha: Float,
    val blurDp: Dp,
    val refractionHeightDp: Dp,
    val refractionAmountDp: Dp,
    val shadowAlpha: Float,
    val shadowRadiusDp: Dp,
    val useRealRefraction: Boolean
)

fun liquidGlassSpecFor(tier: LiquidGlassTier): LiquidGlassSpec = when (tier) {
    LiquidGlassTier.FloatingDock -> LiquidGlassSpec(
        tintColor = Color(0x9CECF3FB),
        fallbackFillTop = Color(0xECFFFFFF),
        fallbackFillBottom = Color(0xD6EFF5FC),
        highlightAlpha = 0.92f,
        blurDp = 22.dp,
        refractionHeightDp = 12.dp,
        refractionAmountDp = 22.dp,
        shadowAlpha = 0.14f,
        shadowRadiusDp = 22.dp,
        useRealRefraction = true
    )
    LiquidGlassTier.Card -> LiquidGlassSpec(
        tintColor = Color(0xC9FFFFFF),
        fallbackFillTop = Color(0xEAFFFFFF),
        fallbackFillBottom = Color(0xCCF4F8FD),
        highlightAlpha = 0.85f,
        blurDp = 14.dp,
        refractionHeightDp = 6.dp,
        refractionAmountDp = 10.dp,
        shadowAlpha = 0.08f,
        shadowRadiusDp = 14.dp,
        useRealRefraction = false
    )
    LiquidGlassTier.Pill -> LiquidGlassSpec(
        tintColor = Color(0xBAFFFFFF),
        fallbackFillTop = Color(0xEEFFFFFF),
        fallbackFillBottom = Color(0xD2EEF4FB),
        highlightAlpha = 0.88f,
        blurDp = 12.dp,
        refractionHeightDp = 7.dp,
        refractionAmountDp = 12.dp,
        shadowAlpha = 0.10f,
        shadowRadiusDp = 12.dp,
        useRealRefraction = false
    )
    LiquidGlassTier.Inset -> LiquidGlassSpec(
        tintColor = Color(0x8CDCE6F2),
        fallbackFillTop = Color(0xB8E5EDF7),
        fallbackFillBottom = Color(0xCCEAF1F9),
        highlightAlpha = 0.55f,
        blurDp = 8.dp,
        refractionHeightDp = 0.dp,
        refractionAmountDp = 0.dp,
        shadowAlpha = 0.03f,
        shadowRadiusDp = 6.dp,
        useRealRefraction = false
    )
}

/**
 * 统一 iOS 26 液态玻璃水滴修饰符：
 * - 当设备为 Android 13+（API 33+）且传入真实 [Backdrop]（如 FloatingDock 采样内容层）时，
 *   使用 Kyant0 `AndroidLiquidGlass` (`drawBackdrop`) 实现实时光学折射、色散、鲜艳度增强与高光描边；
 * - 列表海量卡片默认走零帧分配的 `drawWithCache` 液态镜面描边与柔雾透底，保证 120Hz 滑动流畅不卡顿；
 * - API < 33 或 Robolectric 单元测试环境下自动平滑降级，零崩溃。
 */
fun Modifier.liquidGlass(
    tier: LiquidGlassTier = LiquidGlassTier.Card,
    cornerRadius: Dp = 20.dp,
    backdrop: Backdrop? = null,
    tintOverride: Color? = null,
    enableLiveBackdrop: Boolean = false
): Modifier = composed {
    val spec = liquidGlassSpecFor(tier)
    val inInspection = LocalInspectionMode.current
    val resolvedBackdrop = backdrop ?: if (tier == LiquidGlassTier.FloatingDock) {
        LocalContentBackdrop.current ?: LocalAmbientBackdrop.current
    } else {
        LocalAmbientBackdrop.current
    }
    val tint = tintOverride ?: spec.tintColor
    val canUseBackdrop = !inInspection &&
        !Build.FINGERPRINT.equals("robolectric", ignoreCase = true) &&
        resolvedBackdrop != null &&
        (enableLiveBackdrop || spec.useRealRefraction) &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    if (canUseBackdrop) {
        val backdropSource = resolvedBackdrop!!
        val shape = RoundedCornerShape(cornerRadius)
        this.drawBackdrop(
            backdrop = backdropSource,
            shape = { shape },
            effects = {
                vibrancy()
                val blurPx = spec.blurDp.toPx()
                if (blurPx > 0f) blur(radius = blurPx)
                val rh = spec.refractionHeightDp.toPx()
                val ra = spec.refractionAmountDp.toPx()
                if (rh > 0f && ra > 0f) {
                    lens(
                        refractionHeight = rh,
                        refractionAmount = ra,
                        depthEffect = true,
                        chromaticAberration = (tier == LiquidGlassTier.FloatingDock)
                    )
                }
            },
            highlight = {
                Highlight(
                    width = 1.dp,
                    blurRadius = 2.dp,
                    alpha = spec.highlightAlpha
                )
            },
            shadow = {
                Shadow(
                    radius = spec.shadowRadiusDp,
                    color = Color(0xFF0F172A),
                    alpha = spec.shadowAlpha
                )
            },
            onDrawSurface = {
                drawRect(tint)
            }
        )
    } else {
        this.liquidGlassFallback(
            tier = tier,
            cornerRadius = cornerRadius,
            tintOverride = tintOverride
        )
    }
}

private fun Modifier.liquidGlassFallback(
    tier: LiquidGlassTier,
    cornerRadius: Dp,
    tintOverride: Color?
): Modifier = drawWithCache {
    val spec = liquidGlassSpecFor(tier)
    val cr = cornerRadius.toPx()
    val corner = CornerRadius(cr, cr)
    val fillBrush = if (tintOverride != null) {
        Brush.verticalGradient(
            listOf(
                tintOverride,
                tintOverride.copy(alpha = (tintOverride.alpha * 0.90f).coerceIn(0f, 1f))
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(spec.fallbackFillTop, spec.fallbackFillBottom)
        )
    }
    val rimBrush = if (tier == LiquidGlassTier.Inset) {
        Brush.linearGradient(
            colors = listOf(
                Color(0x2E64748B),
                Color(0x1494A3B8),
                Color(0x99FFFFFF)
            ),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = spec.highlightAlpha),
                Color.White.copy(alpha = 0.42f),
                Color(0x2B94A3B8)
            ),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )
    }
    val shadowStrokeWidth = 1.dp.toPx()

    onDrawWithContent {
        if (tier != LiquidGlassTier.Inset) {
            // 极轻量外缘柔影（无 Android Paint shadowLayer 每帧分配）
            drawRoundRect(
                color = Color(0x0D0F172A),
                topLeft = Offset(0f, 3.dp.toPx()),
                size = size,
                cornerRadius = corner
            )
        }
        drawRoundRect(
            brush = fillBrush,
            cornerRadius = corner
        )
        drawContent()
        drawRoundRect(
            brush = rimBrush,
            cornerRadius = corner,
            style = Stroke(width = shadowStrokeWidth)
        )
    }
}

/**
 * 通透液态玻璃环境底层：冷雾蓝白基调 + 柔和翡翠/天青环境光球，
 * 为上层悬浮水滴玻璃提供优雅的光影折射基底，同时保证正文区域清爽高对比。
 */
@Composable
fun LiquidAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEAF1FA),
                        Color(0xFFF3F6FB),
                        Color(0xFFEBF3F5)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x2E10B981), Color.Transparent),
                    center = Offset(size.width * 0.14f, size.height * 0.10f),
                    radius = size.width * 0.62f
                ),
                center = Offset(size.width * 0.14f, size.height * 0.10f),
                radius = size.width * 0.62f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x280A84FF), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.28f),
                    radius = size.width * 0.66f
                ),
                center = Offset(size.width * 0.88f, size.height * 0.28f),
                radius = size.width * 0.66f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x2238BDF8), Color.Transparent),
                    center = Offset(size.width * 0.50f, size.height * 0.86f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.50f, size.height * 0.86f),
                radius = size.width * 0.72f
            )
        }
        content()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    tier: LiquidGlassTier = LiquidGlassTier.Card,
    cornerRadius: Dp = 20.dp,
    padding: PaddingValues = PaddingValues(0.dp),
    tintOverride: Color? = null,
    enableLiveBackdrop: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .liquidGlass(
                tier = tier,
                cornerRadius = cornerRadius,
                tintOverride = tintOverride,
                enableLiveBackdrop = enableLiveBackdrop
            )
            .clip(shape)
            .padding(padding),
        content = content
    )
}
