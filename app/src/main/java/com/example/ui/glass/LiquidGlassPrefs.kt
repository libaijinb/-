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
    val mindMapRadialDefault: Boolean = false,
    val secondaryGlassTransparency: Float = DEFAULT_SECONDARY_TRANSPARENCY,
    val secondaryBlurRadiusDp: Float = DEFAULT_SECONDARY_BLUR_DP
) {
    /** 二级界面/浮窗底面不透明度：透明度越高，表面白雾越薄、背透越清晰 */
    fun secondarySurfaceOpacity(
        minOpacity: Float = 0.14f,
        maxOpacity: Float = 0.94f
    ): Float = (1f - secondaryGlassTransparency.coerceIn(MIN_TRANSPARENCY, MAX_TRANSPARENCY))
        .coerceIn(minOpacity, maxOpacity)

    /** 二级悬浮顶栏/底栏不透明度：略高于底面以保障文字与图标对比度 */
    fun secondaryBarSurfaceOpacity(): Float =
        (secondarySurfaceOpacity() + 0.08f).coerceIn(0.20f, 0.94f)

    /** 卡片与分组容器不透明度：以默认透明度为基准温和联动，保持清晰层次 */
    fun cardSurfaceAlpha(baseOpacity: Float = 0.72f): Float =
        (baseOpacity + (DEFAULT_SECONDARY_TRANSPARENCY - secondaryGlassTransparency.coerceIn(MIN_TRANSPARENCY, MAX_TRANSPARENCY)) * 0.55f)
            .coerceIn(0.24f, 0.92f)

    /** 胶囊/圆球/按钮不透明度：轻盈通透，拒绝死白 */
    fun controlSurfaceAlpha(baseOpacity: Float = 0.44f): Float =
        (baseOpacity + (DEFAULT_SECONDARY_TRANSPARENCY - secondaryGlassTransparency.coerceIn(MIN_TRANSPARENCY, MAX_TRANSPARENCY)) * 0.45f)
            .coerceIn(0.16f, 0.84f)

    /** 实时高斯模糊半径（dp），按比例缩放并限制在安全范围 */
    fun secondaryBlurDp(scale: Float = 1f): Float =
        (secondaryBlurRadiusDp.coerceIn(MIN_BLUR_DP, MAX_BLUR_DP) * scale)
            .coerceIn(0f, MAX_BLUR_DP)

    companion object {
        const val MIN_TRANSPARENCY = 0.05f
        const val MAX_TRANSPARENCY = 0.85f
        const val DEFAULT_SECONDARY_TRANSPARENCY = 0.46f
        const val MIN_BLUR_DP = 0f
        const val MAX_BLUR_DP = 48f
        const val DEFAULT_SECONDARY_BLUR_DP = 24f
    }
}

class LiquidGlassPrefsController(context: Context) {
    private val prefs = context.getSharedPreferences("lifeos_glass_prefs", Context.MODE_PRIVATE)

    var state by mutableStateOf(
        GlassPreferences(
            enhancedRefraction = prefs.getBoolean(KEY_ENHANCED_REFRACTION, true),
            ambientGlow = prefs.getBoolean(KEY_AMBIENT_GLOW, true),
            mindMapRadialDefault = prefs.getBoolean(KEY_MIND_MAP_RADIAL, false),
            secondaryGlassTransparency = prefs.getFloat(
                KEY_SECONDARY_TRANSPARENCY,
                GlassPreferences.DEFAULT_SECONDARY_TRANSPARENCY
            ).coerceIn(GlassPreferences.MIN_TRANSPARENCY, GlassPreferences.MAX_TRANSPARENCY),
            secondaryBlurRadiusDp = prefs.getFloat(
                KEY_SECONDARY_BLUR_DP,
                GlassPreferences.DEFAULT_SECONDARY_BLUR_DP
            ).coerceIn(GlassPreferences.MIN_BLUR_DP, GlassPreferences.MAX_BLUR_DP)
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

    fun setSecondaryGlassTransparency(value: Float, persist: Boolean = true) {
        val clamped = value.coerceIn(GlassPreferences.MIN_TRANSPARENCY, GlassPreferences.MAX_TRANSPARENCY)
        state = state.copy(secondaryGlassTransparency = clamped)
        if (persist) {
            prefs.edit().putFloat(KEY_SECONDARY_TRANSPARENCY, clamped).apply()
        }
    }

    fun setSecondaryBlurRadiusDp(value: Float, persist: Boolean = true) {
        val clamped = value.coerceIn(GlassPreferences.MIN_BLUR_DP, GlassPreferences.MAX_BLUR_DP)
        state = state.copy(secondaryBlurRadiusDp = clamped)
        if (persist) {
            prefs.edit().putFloat(KEY_SECONDARY_BLUR_DP, clamped).apply()
        }
    }

    fun applyGlassPreset(transparency: Float, blurRadiusDp: Float) {
        val clampedT = transparency.coerceIn(GlassPreferences.MIN_TRANSPARENCY, GlassPreferences.MAX_TRANSPARENCY)
        val clampedB = blurRadiusDp.coerceIn(GlassPreferences.MIN_BLUR_DP, GlassPreferences.MAX_BLUR_DP)
        state = state.copy(
            secondaryGlassTransparency = clampedT,
            secondaryBlurRadiusDp = clampedB
        )
        prefs.edit()
            .putFloat(KEY_SECONDARY_TRANSPARENCY, clampedT)
            .putFloat(KEY_SECONDARY_BLUR_DP, clampedB)
            .apply()
    }

    fun resetGlassAppearance() {
        applyGlassPreset(
            transparency = GlassPreferences.DEFAULT_SECONDARY_TRANSPARENCY,
            blurRadiusDp = GlassPreferences.DEFAULT_SECONDARY_BLUR_DP
        )
    }

    private companion object {
        const val KEY_ENHANCED_REFRACTION = "enhanced_refraction"
        const val KEY_AMBIENT_GLOW = "ambient_glow"
        const val KEY_MIND_MAP_RADIAL = "mind_map_radial"
        const val KEY_SECONDARY_TRANSPARENCY = "secondary_glass_transparency"
        const val KEY_SECONDARY_BLUR_DP = "secondary_blur_radius_dp"
    }
}

val LocalGlassPrefs = staticCompositionLocalOf { GlassPreferences() }

@Composable
fun rememberLiquidGlassPrefsController(context: Context): LiquidGlassPrefsController =
    remember(context) { LiquidGlassPrefsController(context) }
