package com.example.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class TactileSurfaceState { Raised, Pressed, Selected, Inset, Flat }

/** Short, hard-edged bevel shared by keys, cards and console panels. */
fun Modifier.tactileBevel(
    state: TactileSurfaceState = TactileSurfaceState.Raised,
    cornerRadius: Dp = 7.dp,
    lightEdge: Color = HighlightEdge,
    darkEdge: Color = ShadowEdge,
    border: Color = BorderRule
) = drawBehind {
    val radius = cornerRadius.toPx()
    val one = 1.dp.toPx()
    val two = 2.dp.toPx()
    val raised = state == TactileSurfaceState.Raised || state == TactileSurfaceState.Selected
    val inset = state == TactileSurfaceState.Inset || state == TactileSurfaceState.Pressed

    if (raised) {
        drawRoundRect(
            color = darkEdge.copy(alpha = 0.55f),
            topLeft = androidx.compose.ui.geometry.Offset(two, two),
            size = size.copy(width = (size.width - two).coerceAtLeast(0f), height = (size.height - two).coerceAtLeast(0f)),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius)
        )
    }
    drawRoundRect(
        color = border,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius),
        style = Stroke(one)
    )
    if (raised) {
        drawLine(lightEdge, androidx.compose.ui.geometry.Offset(radius, one), androidx.compose.ui.geometry.Offset(size.width - radius, one), one)
        drawLine(lightEdge.copy(alpha = 0.8f), androidx.compose.ui.geometry.Offset(one, radius), androidx.compose.ui.geometry.Offset(one, size.height - radius), one)
    } else if (inset) {
        drawLine(darkEdge.copy(alpha = 0.7f), androidx.compose.ui.geometry.Offset(radius, one), androidx.compose.ui.geometry.Offset(size.width - radius, one), two)
        drawLine(darkEdge.copy(alpha = 0.55f), androidx.compose.ui.geometry.Offset(one, radius), androidx.compose.ui.geometry.Offset(one, size.height - radius), two)
        drawLine(lightEdge.copy(alpha = 0.8f), androidx.compose.ui.geometry.Offset(radius, size.height - one), androidx.compose.ui.geometry.Offset(size.width - radius, size.height - one), one)
    }
}

@Composable
fun TactilePanel(
    modifier: Modifier = Modifier,
    state: TactileSurfaceState = TactileSurfaceState.Raised,
    color: Color = SurfaceColor,
    cornerRadius: Dp = 7.dp,
    padding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier.tactileBevel(state, cornerRadius),
        color = color,
        shape = RoundedCornerShape(cornerRadius),
        border = BorderStroke(1.dp, BorderRule.copy(alpha = 0.9f)),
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
    enabled: Boolean = true,
    cornerRadius: Dp = 6.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val nudge by animateDpAsState(if (pressed) 1.dp else 0.dp, label = "tactile-key-nudge")
    val state = when {
        pressed -> TactileSurfaceState.Pressed
        selected -> TactileSurfaceState.Selected
        else -> TactileSurfaceState.Raised
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .padding(top = nudge, start = nudge)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .tactileBevel(state, cornerRadius),
        shape = RoundedCornerShape(cornerRadius),
        color = when {
            !enabled -> SurfaceInset.copy(alpha = 0.65f)
            selected -> AccentSoftColor
            pressed -> SurfaceInset
            else -> SurfaceColor
        },
        contentColor = when {
            selected -> AccentColor
            enabled -> MaterialTheme.colorScheme.onSurface
            else -> MutedColor
        },
        border = BorderStroke(1.dp, if (selected) AccentColor else BorderRule),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(Modifier.padding(contentPadding), content = content)
    }
}

// Compatibility wrappers for untouched legacy surfaces.
fun Modifier.neumorphicRaised(cornerRadius: Dp = 7.dp, lightColor1: Color = HighlightEdge, lightColor2: Color = HighlightEdge, darkColor1: Color = ShadowEdge, darkColor2: Color = ShadowEdge) =
    tactileBevel(TactileSurfaceState.Raised, cornerRadius, lightColor1, darkColor1)

fun Modifier.neumorphicFlat(cornerRadius: Dp = 7.dp, lightColor: Color = HighlightEdge, darkColor1: Color = ShadowEdge, darkColor2: Color = ShadowEdge) =
    tactileBevel(TactileSurfaceState.Flat, cornerRadius, lightColor, darkColor1)

fun Modifier.neumorphicInset(cornerRadius: Dp = 7.dp, lightColor: Color = HighlightEdge, darkColor: Color = ShadowEdge) =
    tactileBevel(TactileSurfaceState.Inset, cornerRadius, lightColor, darkColor)
