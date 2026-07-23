package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorWhite = androidx.compose.ui.graphics.Color.White

private val ConsoleColorScheme = lightColorScheme(
    primary = AccentColor,
    onPrimary = ColorWhite,
    primaryContainer = AccentSoftColor,
    onPrimaryContainer = FgColor,
    secondary = ConsoleDark,
    onSecondary = ColorWhite,
    secondaryContainer = SurfaceInset,
    onSecondaryContainer = FgColor,
    background = BgColor,
    onBackground = FgColor,
    surface = SurfaceColor,
    onSurface = FgColor,
    surfaceVariant = SurfaceInset,
    onSurfaceVariant = Fg2Color,
    outline = BorderRule,
    outlineVariant = BorderRule.copy(alpha = 0.65f),
    error = DangerColor,
    onError = ColorWhite,
    scrim = ConsoleDark
)

private val ConsoleShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ConsoleColorScheme,
        typography = Typography,
        shapes = ConsoleShapes,
        content = content
    )
}
