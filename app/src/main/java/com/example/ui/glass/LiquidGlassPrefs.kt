package com.example.ui.glass

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class GlassPreferences(
    val enhancedRefraction: Boolean = true,
    val ambientGlow: Boolean = true,
    val mindMapRadialDefault: Boolean = false
)

class LiquidGlassPrefsController(context: Context) {
    private val prefs = context.getSharedPreferences("lifeos_glass_prefs", Context.MODE_PRIVATE)

    var state by mutableStateOf(
        GlassPreferences(
            enhancedRefraction = prefs.getBoolean(KEY_ENHANCED_REFRACTION, true),
            ambientGlow = prefs.getBoolean(KEY_AMBIENT_GLOW, true),
            mindMapRadialDefault = prefs.getBoolean(KEY_MIND_MAP_RADIAL, false)
        )
    )
        private set

    fun setEnhancedRefraction(enabled: Boolean) {
        state = state.copy(enhancedRefraction = enabled)
        prefs.edit().putBoolean(KEY_ENHANCED_REFRACTION, enabled).apply()
    }

    fun setAmbientGlow(enabled: Boolean) {
        state = state.copy(ambientGlow = enabled)
        prefs.edit().putBoolean(KEY_AMBIENT_GLOW, enabled).apply()
    }

    fun setMindMapRadialDefault(enabled: Boolean) {
        state = state.copy(mindMapRadialDefault = enabled)
        prefs.edit().putBoolean(KEY_MIND_MAP_RADIAL, enabled).apply()
    }

    private companion object {
        const val KEY_ENHANCED_REFRACTION = "enhanced_refraction"
        const val KEY_AMBIENT_GLOW = "ambient_glow"
        const val KEY_MIND_MAP_RADIAL = "mind_map_radial"
    }
}

val LocalGlassPrefs = staticCompositionLocalOf { GlassPreferences() }

@Composable
fun rememberLiquidGlassPrefsController(context: Context): LiquidGlassPrefsController =
    remember(context) { LiquidGlassPrefsController(context) }
