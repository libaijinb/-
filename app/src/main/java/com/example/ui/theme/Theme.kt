package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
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
    surface = Color(0xFFF6F9FD),
    onSurface = FgColor,
    surfaceVariant = Color(0xFFE3EBF4),
    onSurfaceVariant = Fg2Color,
    outline = BorderRule,
    outlineVariant = BorderRule.copy(alpha = 0.55f),
    error = DangerColor,
    onError = ColorWhite,
    scrim = ConsoleDark
)

private val ConsoleShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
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
