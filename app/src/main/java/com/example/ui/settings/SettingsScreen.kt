package com.example.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.glass.CapsuleShape
import com.example.ui.glass.GlassPreferences
import com.example.ui.glass.LiquidButton
import com.example.ui.glass.LiquidGlassSlider
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidGroupedDivider
import com.example.ui.glass.LiquidIconOrb
import com.example.ui.glass.LiquidInsetGroupedSection
import com.example.ui.glass.LiquidSecondaryBackdropSurface
import com.example.ui.glass.LiquidSelectionChip
import com.example.ui.glass.LiquidToggle
import com.example.ui.glass.LiquidTopNavBar
import com.example.ui.theme.AccentColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.LocalAmbientBackdrop
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.WarmHighlight
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    uiLanguage: String,
    activeProviderName: String,
    activeModelName: String,
    vaultExternal: Boolean,
    vaultLocation: String,
    documentCount: Int,
    actionCount: Int,
    habitCount: Int,
    insightCount: Int,
    domainCount: Int,
    glassPrefs: GlassPreferences,
    onToggleEnhancedRefraction: (Boolean) -> Unit,
    onToggleAmbientGlow: (Boolean) -> Unit,
    onToggleMindMapRadialDefault: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenAiSettings: () -> Unit,
    onConnectExternalVault: () -> Unit,
    onUsePrivateVault: () -> Unit,
    onReindexVault: () -> Unit,
    onOpenDomainManager: () -> Unit,
    onBack: () -> Unit,
    onUpdateGlassTransparency: (Float, Boolean) -> Unit = { _, _ -> },
    onUpdateGlassBlurRadius: (Float, Boolean) -> Unit = { _, _ -> },
    onApplyGlassPreset: (Float, Float) -> Unit = { _, _ -> },
    onResetGlassAppearance: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LiquidSecondaryBackdropSurface(
        modifier = modifier.testTag("settings_screen"),
        overlay = { settingsContentBackdrop ->
            LiquidGlassSurface(
                shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
                tintColor = Color(0xFFF4F8FE).copy(alpha = glassPrefs.secondaryBarSurfaceOpacity()),
                blurRadius = glassPrefs.secondaryBlurDp().dp,
                backdrop = settingsContentBackdrop,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
            ) {
                Box(modifier = Modifier.statusBarsPadding()) {
                    LiquidTopNavBar(
                        title = "系统设置",
                        onBack = onBack,
                        backContentDescription = "返回工作台",
                        backdrop = settingsContentBackdrop
                    )
                }
            }
        }
    ) {
        val backdrop = LocalAmbientBackdrop.current
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = statusTopPadding + 74.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. 本地知识库与资产总览
            item {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    padding = PaddingValues(18.dp),
                    tintColor = Color.White.copy(alpha = glassPrefs.cardSurfaceAlpha(0.76f))
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("本地知识库与资产总览", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = FgColor)
                            Text(
                                "本机私有知识库 · 随时可连 Obsidian 目录",
                                fontSize = 13.sp,
                                color = MutedColor
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AssetStatPill("笔记", documentCount, SignalBlue, Modifier.weight(1f))
                            AssetStatPill("行动", actionCount, AccentColor, Modifier.weight(1f))
                            AssetStatPill("习惯", habitCount, WarmHighlight, Modifier.weight(1f))
                            AssetStatPill("认知", insightCount, Color(0xFF7C3AED), Modifier.weight(1f))
                        }
                    }
                }
            }

            // 2. 外观与交互体验（iOS Inset Grouped）
            item {
                LiquidInsetGroupedSection(title = "外观与液态玻璃效果") {
                    SettingsToggleRow(
                        icon = Icons.Default.WaterDrop,
                        iconTint = SignalBlue,
                        title = "增强液态光学折射",
                        subtitle = "为底栏、悬浮球与二级页开启实时光学模糊",
                        checked = glassPrefs.enhancedRefraction,
                        onCheckedChange = onToggleEnhancedRefraction,
                        backdrop = backdrop,
                        toggleDescription = "开关增强液态光学折射"
                    )
                    LiquidGroupedDivider(startIndent = 16.dp)
                    // 实时毛玻璃材质调节与预览（同步作用于全 App 二级页与浮窗）
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GlassAppearanceLivePreview(glassPrefs = glassPrefs)

                        // 二级毛玻璃透明度滑块
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SettingsIconBadge(Icons.Default.Opacity, SignalBlue)
                                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text("毛玻璃透明度", fontWeight = FontWeight.Medium, fontSize = 15.sp, color = FgColor)
                                        Text("作用于浮窗、弹窗、顶底栏与玻璃卡片", fontSize = 11.5.sp, color = MutedColor)
                                    }
                                }
                                Text(
                                    text = "${(glassPrefs.secondaryGlassTransparency * 100f).roundToInt()}%",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = SignalBlue
                                )
                            }
                            LiquidGlassSlider(
                                value = glassPrefs.secondaryGlassTransparency,
                                valueRange = GlassPreferences.MIN_TRANSPARENCY..GlassPreferences.MAX_TRANSPARENCY,
                                onValueChange = { onUpdateGlassTransparency(it, false) },
                                onValueChangeFinished = { onUpdateGlassTransparency(it, true) },
                                activeColor = SignalBlue,
                                contentDescription = "二级毛玻璃透明度",
                                modifier = Modifier.testTag("glass_transparency_slider")
                            )
                        }

                        // 高斯模糊强度滑块
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SettingsIconBadge(Icons.Default.BlurOn, AccentColor)
                                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        Text("高斯模糊强度", fontWeight = FontWeight.Medium, fontSize = 15.sp, color = FgColor)
                                        Text("左：清晰透视 · 右：柔雾重磨砂", fontSize = 11.5.sp, color = MutedColor)
                                    }
                                }
                                Text(
                                    text = "${glassPrefs.secondaryBlurRadiusDp.roundToInt()} dp",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = AccentColor
                                )
                            }
                            LiquidGlassSlider(
                                value = glassPrefs.secondaryBlurRadiusDp,
                                valueRange = GlassPreferences.MIN_BLUR_DP..GlassPreferences.MAX_BLUR_DP,
                                onValueChange = { onUpdateGlassBlurRadius(it, false) },
                                onValueChangeFinished = { onUpdateGlassBlurRadius(it, true) },
                                activeColor = AccentColor,
                                contentDescription = "高斯模糊强度",
                                modifier = Modifier.testTag("glass_blur_slider")
                            )
                        }

                        // 快捷质感预设胶囊 + 恢复默认
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val presets = listOf(
                                Triple("晶莹通透", 0.68f, 14f),
                                Triple("默认冰雾", GlassPreferences.DEFAULT_SECONDARY_TRANSPARENCY, GlassPreferences.DEFAULT_SECONDARY_BLUR_DP),
                                Triple("厚润磨砂", 0.22f, 38f)
                            )
                            presets.forEach { (label, presetT, presetB) ->
                                val isSelected = abs(glassPrefs.secondaryGlassTransparency - presetT) < 0.03f &&
                                    abs(glassPrefs.secondaryBlurRadiusDp - presetB) < 2f
                                LiquidSelectionChip(
                                    label = label,
                                    selected = isSelected,
                                    onClick = { onApplyGlassPreset(presetT, presetB) },
                                    accentColor = SignalBlue,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            Text(
                                text = "恢复默认质感",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MutedColor,
                                modifier = Modifier
                                    .clip(CapsuleShape)
                                    .clickable(onClick = onResetGlassAppearance)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    LiquidGroupedDivider(startIndent = 64.dp)
                    SettingsToggleRow(
                        icon = Icons.Default.AutoAwesome,
                        iconTint = AccentColor,
                        title = "流体环境光晕背景",
                        subtitle = "为浅色通透玻璃提供微彩光影折射底色",
                        checked = glassPrefs.ambientGlow,
                        onCheckedChange = onToggleAmbientGlow,
                        backdrop = backdrop,
                        toggleDescription = "开关流体环境光晕"
                    )
                    LiquidGroupedDivider(startIndent = 64.dp)
                    SettingsToggleRow(
                        icon = Icons.Default.Hub,
                        iconTint = WarmHighlight,
                        title = "思维导图默认放射布局",
                        subtitle = "关闭时默认水平树状，开启后默认中心放射",
                        checked = glassPrefs.mindMapRadialDefault,
                        onCheckedChange = onToggleMindMapRadialDefault,
                        backdrop = backdrop,
                        toggleDescription = "开关思维导图默认放射布局"
                    )
                    LiquidGroupedDivider(startIndent = 64.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(Icons.Default.Language, AccentColor)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("界面语言", fontWeight = FontWeight.Medium, fontSize = 15.5.sp, color = FgColor)
                            Text("实时切换主导航与界面文案", fontSize = 12.5.sp, color = MutedColor)
                        }
                        Row(
                            modifier = Modifier
                                .clip(CapsuleShape)
                                .background(Color(0x66DCE7F5))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("中文" to "中文", "English" to "EN").forEach { (value, label) ->
                                val active = uiLanguage != "English" && value == "中文" || uiLanguage == value
                                Box(
                                    modifier = Modifier
                                        .clip(CapsuleShape)
                                        .background(if (active) Color.White else Color.Transparent)
                                        .clickable { onSelectLanguage(value) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        label,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) AccentColor else Fg2Color
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. AI 引擎与系统配置
            item {
                LiquidInsetGroupedSection(title = "智能与结构") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenAiSettings)
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(Icons.Default.SmartToy, AccentColor)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("模型与 API 接口配置", fontWeight = FontWeight.Medium, fontSize = 15.5.sp, color = FgColor)
                            Text(
                                "$activeProviderName · $activeModelName",
                                fontSize = 12.5.sp,
                                color = MutedColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedColor)
                    }
                    LiquidGroupedDivider(startIndent = 64.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenDomainManager)
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(Icons.Default.Category, WarmHighlight)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("人生领域管理", fontWeight = FontWeight.Medium, fontSize = 15.5.sp, color = FgColor)
                            Text("已启用 $domainCount 个活跃领域", fontSize = 12.5.sp, color = MutedColor)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedColor)
                    }
                }
            }

            // 4. 知识库存储与同步
            item {
                LiquidInsetGroupedSection(title = "知识库存储与同步") {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            SettingsIconBadge(if (vaultExternal) Icons.Default.FolderOpen else Icons.Default.Lock, SignalBlue)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    if (vaultExternal) "已连接外部 Markdown 文件夹" else "应用私有沙盒存储",
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.5.sp,
                                    color = FgColor
                                )
                                Text(
                                    vaultLocation.ifBlank { "应用内部私有 Markdown 目录" },
                                    fontSize = 12.5.sp,
                                    color = MutedColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LiquidButton(
                                onClick = if (vaultExternal) onUsePrivateVault else onConnectExternalVault,
                                backdrop = backdrop,
                                tint = SignalBlue,
                                height = 44.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    if (vaultExternal) "切换回私有存储" else "连接 Obsidian / 外部目录",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            LiquidButton(
                                onClick = onReindexVault,
                                backdrop = backdrop,
                                height = 44.dp,
                                horizontalPadding = 14.dp
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = AccentColor, modifier = Modifier.size(16.dp))
                                Text("重建索引", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AccentColor)
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        "LifeOS Mentor v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE})",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Fg2Color
                    )
                    Text(
                        "冰雾液态玻璃架构 · SSE 流式后台 AI 引擎",
                        fontSize = 11.5.sp,
                        color = MutedColor
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassAppearanceLivePreview(glassPrefs: GlassPreferences) {
    val previewBackdrop = rememberLayerBackdrop()
    val previewShape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(previewShape)
            .testTag("glass_live_preview")
    ) {
        // 底层高对比度彩色几何色块（layerBackdrop 必须在 background 之前，确保渐变底色与色块一同被模糊采样）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(previewBackdrop)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0EA5E9),
                            Color(0xFF10B981),
                            Color(0xFF6366F1)
                        )
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 18.dp, top = 8.dp)
                    .size(44.dp)
                    .clip(CapsuleShape)
                    .background(Color(0xFFF59E0B).copy(alpha = 0.85f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
                    .size(width = 76.dp, height = 28.dp)
                    .clip(CapsuleShape)
                    .background(Color(0xFFEC4899).copy(alpha = 0.78f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 22.dp, top = 12.dp)
                    .size(48.dp)
                    .clip(CapsuleShape)
                    .background(Color(0xFF22D3EE).copy(alpha = 0.82f))
            )
        }

        // 上层实时毛玻璃样片 + 小按钮精致细边示例
        LiquidGlassSurface(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            cornerRadius = 16.dp,
            padding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            tintColor = Color(0xFFF4F8FF).copy(alpha = glassPrefs.secondarySurfaceOpacity()),
            blurRadius = glassPrefs.secondaryBlurDp().dp,
            backdrop = previewBackdrop
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("二级毛玻璃实时预览", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = FgColor)
                    Text(
                        "透明度 ${(glassPrefs.secondaryGlassTransparency * 100f).roundToInt()}% · 模糊 ${glassPrefs.secondaryBlurRadiusDp.roundToInt()}dp",
                        fontSize = 11.5.sp,
                        color = Fg2Color
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidSelectionChip(
                        label = "细边胶囊",
                        selected = false,
                        onClick = {}
                    )
                    LiquidIconOrb(
                        onClick = {},
                        backdrop = previewBackdrop,
                        contentDescription = "预览圆球",
                        size = 34.dp,
                        iconTint = AccentColor
                    ) {
                        Icon(Icons.Default.Hub, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    backdrop: com.kyant.backdrop.Backdrop?,
    toggleDescription: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(icon, iconTint)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontWeight = FontWeight.Medium, fontSize = 15.5.sp, color = FgColor)
            Text(subtitle, fontSize = 12.5.sp, lineHeight = 17.sp, color = MutedColor)
        }
        LiquidToggle(
            selected = { checked },
            onSelect = onCheckedChange,
            backdrop = backdrop,
            contentDescription = toggleDescription
        )
    }
}

@Composable
private fun AssetStatPill(label: String, count: Int, tint: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(tint.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text("$count", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = tint)
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Fg2Color)
    }
}
