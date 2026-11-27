package com.example.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class TactileSurfaceState { Raised, Pressed, Selected, Inset, Flat }

/**
 * 保留原有 Tactile / Neumorphism 公开 API 名称以便全项目平滑迁移，
 * 内部已替换为零每帧 Paint 分配的 iOS 液态玻璃水滴渲染系统。
 */
fun Modifier.tactileBevel(
    state: TactileSurfaceState = TactileSurfaceState.Raised,
    cornerRadius: Dp = 20.dp,
    lightEdge: Color = HighlightEdge,
    darkEdge: Color = ShadowEdge,
    drawDropShadow: Boolean = true
): Modifier {
    val tier = when (state) {
        TactileSurfaceState.Inset -> LiquidGlassTier.Inset
        TactileSurfaceState.Pressed, TactileSurfaceState.Selected -> LiquidGlassTier.Pill
        TactileSurfaceState.Flat, TactileSurfaceState.Raised -> LiquidGlassTier.Card
    }
    return this.liquidGlass(
        tier = tier,
        cornerRadius = cornerRadius
    )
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
    val tier = when (state) {
        TactileSurfaceState.Inset -> LiquidGlassTier.Inset
        TactileSurfaceState.Selected, TactileSurfaceState.Pressed -> LiquidGlassTier.Pill
        TactileSurfaceState.Raised, TactileSurfaceState.Flat -> LiquidGlassTier.Card
    }
    val tintOverride = when {
        color != SurfaceColor && color != SurfaceInset -> color
        else -> null
    }
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .liquidGlass(
                tier = tier,
                cornerRadius = cornerRadius,
                tintOverride = tintOverride
            )
            .clip(shape)
            .padding(padding),
        content = content
    )
}

@Composable
fun TactileKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    unselectedInset: Boolean = false,
    enabled: Boolean = true,
    cornerRadius: Dp = 14.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "liquid-key-scale"
    )
    val tier = when {
        pressed || selected -> LiquidGlassTier.Pill
        unselectedInset -> LiquidGlassTier.Inset
        else -> LiquidGlassTier.Card
    }
    val tintOverride = when {
        !enabled -> SurfaceInset.copy(alpha = 0.6f)
        selected -> AccentSoftColor
        else -> null
    }
    val contentColor = when {
        selected -> AccentColor
        enabled -> MaterialTheme.colorScheme.onSurface
        else -> MutedColor
    }
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .liquidGlass(
                tier = tier,
                cornerRadius = cornerRadius,
                tintOverride = tintOverride
            )
            .clip(shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding)
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

fun Modifier.neumorphicRaised(
    cornerRadius: Dp = 20.dp,
    lightColor1: Color = HighlightEdge,
    lightColor2: Color = HighlightEdge,
    darkColor1: Color = ShadowEdge,
    darkColor2: Color = ShadowEdge
) = liquidGlass(tier = LiquidGlassTier.Card, cornerRadius = cornerRadius)

fun Modifier.neumorphicFlat(
    cornerRadius: Dp = 20.dp,
    lightColor: Color = HighlightEdge,
    darkColor1: Color = ShadowEdge,
    darkColor2: Color = ShadowEdge
) = liquidGlass(tier = LiquidGlassTier.Card, cornerRadius = cornerRadius)

fun Modifier.neumorphicInset(
    cornerRadius: Dp = 20.dp,
    lightColor: Color = HighlightEdge,
    darkColor: Color = ShadowEdge
) = liquidGlass(tier = LiquidGlassTier.Inset, cornerRadius = cornerRadius)
