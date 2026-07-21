package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = AccentColor,
    onPrimary = SurfaceColor,
    primaryContainer = AccentSoftColor,
    onPrimaryContainer = AccentColor,
    background = BgColor,
    onBackground = FgColor,
    surface = SurfaceColor,
    onSurface = FgColor,
    surfaceVariant = SurfaceInset,
    onSurfaceVariant = Fg2Color,
    outline = MutedColor,
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Neumorphic light theme by default
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = LightColorScheme
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
