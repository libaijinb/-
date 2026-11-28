package com.example.ui.theme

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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.glass.LocalGlassPrefs
import com.example.ui.glass.isLiquidGlassHardwareSupported
import com.example.ui.glass.isLiquidLensSupported
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow

val LocalAmbientBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }
val LocalContentBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }
val LocalBottomDockInset = staticCompositionLocalOf { 0.dp }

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
        tintColor = Color(0x78F4F8FF),
        fallbackFillTop = Color(0xB8FFFFFF),
        fallbackFillBottom = Color(0x96EEF4FC),
        highlightAlpha = 0.94f,
        blurDp = 16.dp,
        refractionHeightDp = 14.dp,
        refractionAmountDp = 24.dp,
        shadowAlpha = 0.14f,
        shadowRadiusDp = 20.dp,
        useRealRefraction = true
    )
    LiquidGlassTier.Card -> LiquidGlassSpec(
        tintColor = Color(0xA6FFFFFF),
        fallbackFillTop = Color(0xCCFFFFFF),
        fallbackFillBottom = Color(0xA6F0F6FE),
        highlightAlpha = 0.96f,
        blurDp = 12.dp,
        refractionHeightDp = 6.dp,
        refractionAmountDp = 10.dp,
        shadowAlpha = 0.06f,
        shadowRadiusDp = 16.dp,
        useRealRefraction = false
    )
    LiquidGlassTier.Pill -> LiquidGlassSpec(
        tintColor = Color(0x98FFFFFF),
        fallbackFillTop = Color(0xD4FFFFFF),
        fallbackFillBottom = Color(0xB0F0F6FE),
        highlightAlpha = 0.96f,
        blurDp = 8.dp,
        refractionHeightDp = 10.dp,
        refractionAmountDp = 16.dp,
        shadowAlpha = 0.08f,
        shadowRadiusDp = 12.dp,
        useRealRefraction = true
    )
    LiquidGlassTier.Inset -> LiquidGlassSpec(
        tintColor = Color(0x70DCE7F5),
        fallbackFillTop = Color(0x9AE1EAF6),
        fallbackFillBottom = Color(0xB0EBF2FA),
        highlightAlpha = 0.65f,
        blurDp = 6.dp,
        refractionHeightDp = 0.dp,
        refractionAmountDp = 0.dp,
        shadowAlpha = 0.02f,
        shadowRadiusDp = 6.dp,
        useRealRefraction = false
    )
}

fun Modifier.liquidGlass(
    tier: LiquidGlassTier = LiquidGlassTier.Card,
    cornerRadius: Dp = 20.dp,
    backdrop: Backdrop? = null,
    tintOverride: Color? = null,
    enableLiveBackdrop: Boolean = false
): Modifier = composed {
    val spec = liquidGlassSpecFor(tier)
    val hwSupported = isLiquidGlassHardwareSupported()
    val lensSupported = isLiquidLensSupported()
    val glassPrefs = LocalGlassPrefs.current
    val resolvedBackdrop = backdrop ?: if (tier == LiquidGlassTier.FloatingDock) {
        LocalContentBackdrop.current ?: LocalAmbientBackdrop.current
    } else {
        LocalAmbientBackdrop.current
    }
    val tint = tintOverride ?: spec.tintColor
    val canUseBackdrop = hwSupported &&
        glassPrefs.enhancedRefraction &&
        resolvedBackdrop != null &&
        (enableLiveBackdrop || spec.useRealRefraction)

    if (canUseBackdrop && resolvedBackdrop != null) {
        val shape = RoundedCornerShape(cornerRadius)
        this.drawBackdrop(
            backdrop = resolvedBackdrop,
            shape = { shape },
            effects = {
                if (lensSupported) vibrancy()
                val blurPx = spec.blurDp.toPx()
                if (blurPx > 0.5f) blur(radius = blurPx)
                val rh = spec.refractionHeightDp.toPx()
                val ra = spec.refractionAmountDp.toPx()
                if (lensSupported && rh > 0f && ra > 0f) {
                    lens(
                        refractionHeight = rh.coerceAtMost(8.dp.toPx()),
                        refractionAmount = ra.coerceAtMost(14.dp.toPx()),
                        depthEffect = (tier == LiquidGlassTier.FloatingDock),
                        chromaticAberration = (tier == LiquidGlassTier.FloatingDock)
                    )
                }
            },
            highlight = {
                Highlight(
                    width = 0.65.dp,
                    blurRadius = 0.4.dp,
                    alpha = (spec.highlightAlpha * 0.68f).coerceIn(0.35f, 0.70f)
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
                tintOverride.copy(alpha = (tintOverride.alpha * 0.86f).coerceIn(0f, 1f))
            )
        )
    } else {
        Brush.verticalGradient(listOf(spec.fallbackFillTop, spec.fallbackFillBottom))
    }
    val rimBrush = if (tier == LiquidGlassTier.Inset) {
        Brush.linearGradient(
            colors = listOf(Color(0x2864748B), Color(0x1494A3B8), Color(0xB3FFFFFF)),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = spec.highlightAlpha),
                Color.White.copy(alpha = 0.44f),
                Color(0x3294A3B8)
            ),
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )
    }
    val strokePx = 0.6.dp.toPx()
    val shadowOffsetY = 3.dp.toPx()

    onDrawWithContent {
        if (tier != LiquidGlassTier.Inset) {
            drawRoundRect(
                color = Color(0x0E0F172A),
                topLeft = Offset(0f, shadowOffsetY),
                size = size,
                cornerRadius = corner
            )
        }
        drawRoundRect(brush = fillBrush, cornerRadius = corner)
        drawContent()
        drawRoundRect(brush = rimBrush, cornerRadius = corner, style = Stroke(width = strokePx))
    }
}

/**
 * 明亮通透的 iOS 26 浅色微彩流体光影基底：
 * 冰川蓝、薄荷翡翠、柔雾紫青与浅暖光晕交织，让上方半透明玻璃产生清晰鲜明的光影折射与水润感。
 */
@Composable
fun LiquidAmbientBackground(
    modifier: Modifier = Modifier,
    showAmbientOrbs: Boolean = LocalGlassPrefs.current.ambientGlow,
    content: @Composable BoxScope.() -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFE1EEFF),
                        Color(0xFFF2F7FD),
                        Color(0xFFE3F5EE)
                    ),
                    start = Offset.Zero,
                    end = Offset(1080f, 2200f)
                )
            )
    ) {
        if (showAmbientOrbs) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x5210B981), Color.Transparent),
                        center = Offset(size.width * 0.14f, size.height * 0.12f),
                        radius = size.width * 0.64f
                    ),
                    center = Offset(size.width * 0.14f, size.height * 0.12f),
                    radius = size.width * 0.64f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x4D0A84FF), Color.Transparent),
                        center = Offset(size.width * 0.90f, size.height * 0.24f),
                        radius = size.width * 0.66f
                    ),
                    center = Offset(size.width * 0.90f, size.height * 0.24f),
                    radius = size.width * 0.66f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3E7C83FF), Color.Transparent),
                        center = Offset(size.width * 0.16f, size.height * 0.68f),
                        radius = size.width * 0.62f
                    ),
                    center = Offset(size.width * 0.16f, size.height * 0.68f),
                    radius = size.width * 0.62f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x4538BDF8), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.88f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.88f),
                    radius = size.width * 0.72f
                )
            }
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
