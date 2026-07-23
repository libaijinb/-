package com.example.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class TactileSurfaceState { Raised, Pressed, Selected, Inset, Flat }

private data class CssShadowLayer(
    val color: Color,
    val offsetX: Dp,
    val offsetY: Dp,
    val blur: Dp
)

/**
 * Draws the LifeOS prototype's CSS shadow stacks with Android's real blurred
 * shadow API. `graphicsLayer` is required for setShadowLayer to render
 * consistently on the hardware canvas, matching the Xuanshu implementation.
 */
fun Modifier.tactileBevel(
    state: TactileSurfaceState = TactileSurfaceState.Raised,
    cornerRadius: Dp = 20.dp,
    lightEdge: Color = HighlightEdge,
    darkEdge: Color = ShadowEdge,
    drawDropShadow: Boolean = true
) = composed {
    val shape = RoundedCornerShape(cornerRadius)
    val raised = state == TactileSurfaceState.Raised || state == TactileSurfaceState.Selected
    val flat = state == TactileSurfaceState.Flat
    val inset = state == TactileSurfaceState.Inset || state == TactileSurfaceState.Pressed
    val outerLayers = when {
        raised -> listOf(
            // Android softens setShadowLayer more than CSS box-shadow. Keep the
            // prototype's direction and scale, but add enough contrast for the
            // convex surface to read on a physical device.
            CssShadowLayer(darkEdge.copy(alpha = 0.25f), 5.dp, 5.dp, 10.dp),
            CssShadowLayer(darkEdge.copy(alpha = 0.14f), 12.dp, 12.dp, 24.dp),
            CssShadowLayer(darkEdge.copy(alpha = 0.07f), 24.dp, 24.dp, 48.dp),
            CssShadowLayer(lightEdge.copy(alpha = 0.98f), (-5).dp, (-5).dp, 10.dp),
            CssShadowLayer(lightEdge.copy(alpha = 0.74f), (-12).dp, (-12).dp, 24.dp)
        )
        flat -> listOf(
            CssShadowLayer(darkEdge.copy(alpha = 0.18f), 2.dp, 2.dp, 5.dp),
            CssShadowLayer(darkEdge.copy(alpha = 0.05f), 6.dp, 6.dp, 14.dp),
            CssShadowLayer(lightEdge.copy(alpha = 0.90f), (-2).dp, (-2).dp, 5.dp)
        )
        else -> emptyList()
    }

    this
        .then(
            if (!drawDropShadow || outerLayers.isEmpty()) {
                Modifier
            } else {
                Modifier
                    .graphicsLayer { }
                    .drawWithPrototypeShadows(shape, outerLayers)
            }
        )
        .drawWithContent {
            drawContent()

            if (inset) {
                // A clipped Android shadow cannot reproduce CSS's `inset`
                // stack. The old approximation used several colour stops;
                // on short controls those stops became two visible contour
                // lines. A single continuous inner-wall ramp gives the same
                // recessed light direction without introducing an extra rim.
                val isPressed = state == TactileSurfaceState.Pressed
                val minSide = minOf(size.width, size.height)
                val compact = minSide <= 76.dp.toPx()
                val reachFactor = if (compact) 0.26f else 0.34f
                val darkReach = minOf(
                    if (isPressed) 8.dp.toPx() else if (compact) 7.dp.toPx() else 16.dp.toPx(),
                    minSide * reachFactor
                ).coerceAtLeast(1.dp.toPx())
                val lightReach = minOf(
                    if (isPressed) 4.dp.toPx() else if (compact) 7.dp.toPx() else 13.dp.toPx(),
                    minSide * reachFactor
                ).coerceAtLeast(1.dp.toPx())
                val darkPeak = when {
                    isPressed -> 0.28f
                    compact -> 0.20f
                    else -> 0.25f
                }
                val lightPeak = when {
                    isPressed -> 0.38f
                    compact -> 0.65f
                    else -> 0.80f
                }
                val outline = shape.createOutline(size, layoutDirection, this)
                val path = Path().apply { addOutline(outline) }

                clipPath(path) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to darkEdge.copy(alpha = darkPeak),
                            1f to Color.Transparent,
                            startY = 0f,
                            endY = darkReach
                        )
                    )
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0f to darkEdge.copy(alpha = darkPeak),
                            1f to Color.Transparent,
                            startX = 0f,
                            endX = darkReach
                        )
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Transparent,
                            1f to lightEdge.copy(alpha = lightPeak),
                            startY = size.height - lightReach,
                            endY = size.height
                        )
                    )
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0f to Color.Transparent,
                            1f to lightEdge.copy(alpha = lightPeak),
                            startX = size.width - lightReach,
                            endX = size.width
                        )
                    )
                }
            }
        }
}

private fun Modifier.drawWithPrototypeShadows(
    shape: RoundedCornerShape,
    layers: List<CssShadowLayer>
) = drawBehind {
    val outline = shape.createOutline(size, layoutDirection, this)
    layers.forEach { layer ->
        drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                asFrameworkPaint().apply {
                    isAntiAlias = true
                    color = AndroidColor.TRANSPARENT
                    setShadowLayer(
                        layer.blur.toPx(),
                        layer.offsetX.toPx(),
                        layer.offsetY.toPx(),
                        layer.color.toArgb()
                    )
                }
            }
            canvas.drawOutline(outline, paint)
        }
    }
}

@Composable
fun TactilePanel(
    modifier: Modifier = Modifier,
    state: TactileSurfaceState = TactileSurfaceState.Raised,
    color: Color = if (state == TactileSurfaceState.Inset) SurfaceInset else SurfaceColor,
    cornerRadius: Dp = 20.dp,
    padding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier.tactileBevel(state, cornerRadius),
        color = color,
        shape = RoundedCornerShape(cornerRadius),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(Modifier.padding(padding), content = content)
    }
}

@Composable
fun TactileKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    unselectedInset: Boolean = false,
    enabled: Boolean = true,
    cornerRadius: Dp = 12.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val nudge by animateDpAsState(if (pressed) 1.dp else 0.dp, label = "tactile-key-nudge")
    val state = when {
        pressed -> TactileSurfaceState.Pressed
        selected -> TactileSurfaceState.Selected
        unselectedInset -> TactileSurfaceState.Inset
        else -> TactileSurfaceState.Raised
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .offset(y = nudge)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .tactileBevel(state, cornerRadius),
        shape = RoundedCornerShape(cornerRadius),
        color = when {
            !enabled -> SurfaceInset.copy(alpha = 0.72f)
            selected -> AccentSoftColor
            pressed -> SurfaceInset
            unselectedInset -> SurfaceInset.copy(alpha = 0.72f)
            else -> SurfaceColor
        },
        contentColor = when {
            selected -> AccentColor
            enabled -> MaterialTheme.colorScheme.onSurface
            else -> MutedColor
        },
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(Modifier.padding(contentPadding), content = content)
    }
}

fun Modifier.neumorphicRaised(
    cornerRadius: Dp = 20.dp,
    lightColor1: Color = HighlightEdge,
    lightColor2: Color = HighlightEdge,
    darkColor1: Color = ShadowEdge,
    darkColor2: Color = ShadowEdge
) = tactileBevel(TactileSurfaceState.Raised, cornerRadius, lightColor1, darkColor1)

fun Modifier.neumorphicFlat(
    cornerRadius: Dp = 20.dp,
    lightColor: Color = HighlightEdge,
    darkColor1: Color = ShadowEdge,
    darkColor2: Color = ShadowEdge
) = tactileBevel(TactileSurfaceState.Flat, cornerRadius, lightColor, darkColor1)

fun Modifier.neumorphicInset(
    cornerRadius: Dp = 20.dp,
    lightColor: Color = HighlightEdge,
    darkColor: Color = ShadowEdge
) = tactileBevel(TactileSurfaceState.Inset, cornerRadius, lightColor, darkColor)
