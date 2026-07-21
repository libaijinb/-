package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorWhite = androidx.compose.ui.graphics.Color(0xFFFDFBF6)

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
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(5.dp),
    medium = RoundedCornerShape(7.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(8.dp)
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
