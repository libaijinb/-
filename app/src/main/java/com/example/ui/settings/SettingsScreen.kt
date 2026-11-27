package com.example.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.glass.CapsuleShape
import com.example.ui.glass.GlassPreferences
import com.example.ui.glass.LiquidButton
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidIconOrb
import com.example.ui.glass.LiquidToggle
import com.example.ui.theme.AccentColor
import com.example.ui.theme.AccentSoftColor
import com.example.ui.theme.BorderRule
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.LocalAmbientBackdrop
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.WarmHighlight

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
    modifier: Modifier = Modifier
) {
    val backdrop = LocalAmbientBackdrop.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 顶栏
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidIconOrb(
                    onClick = onBack,
                    backdrop = backdrop,
                    contentDescription = "返回工作台",
                    size = 40.dp
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text("PREFERENCES", fontSize = 10.sp, color = MutedColor, fontWeight = FontWeight.SemiBold)
                    Text("设置与偏好", style = MaterialTheme.typography.displayMedium, color = FgColor)
                }
            }
        }

        // 1. 账户与云同步预留卡（商用架构位）
        item {
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                padding = PaddingValues(18.dp),
                tintColor = Color(0x8FFFFFFF)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(AccentColor.copy(alpha = 0.22f), SignalBlue.copy(alpha = 0.22f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = AccentColor,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("本地探索者账号", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = FgColor)
                            Box(
                                modifier = Modifier
                                    .clip(CapsuleShape)
                                    .background(SignalBlue.copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("单机隐私版", fontSize = 10.sp, color = SignalBlue, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Text(
                            "账户登录与加密云同步架构已预留，当前所有数据安全保存于本机。",
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MutedColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CapsuleShape)
                            .background(Color(0x5594A3B8))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.CloudQueue, contentDescription = null, tint = Fg2Color, modifier = Modifier.size(13.dp))
                            Text("即将支持", fontSize = 11.sp, color = Fg2Color, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // 2. 液态玻璃外观与交互体验
        item {
            SettingsGroupTitle("外观与液态玻璃效果")
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                padding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                tintColor = Color(0x88FFFFFF)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsToggleRow(
                        icon = Icons.Default.WaterDrop,
                        iconTint = SignalBlue,
                        title = "增强液态光学折射",
                        subtitle = "底栏、悬浮球与卡片开启实时毛玻璃透镜色散",
                        checked = glassPrefs.enhancedRefraction,
                        onCheckedChange = onToggleEnhancedRefraction,
                        backdrop = backdrop,
                        toggleDescription = "开关增强液态光学折射"
                    )
                    HorizontalDivider(color = BorderRule)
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
                    HorizontalDivider(color = BorderRule)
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
                    HorizontalDivider(color = BorderRule)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(Icons.Default.Language, AccentColor)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("界面语言", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = FgColor)
                            Text("实时切换主导航与界面文案语言", fontSize = 11.5.sp, color = MutedColor)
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
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        label,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) AccentColor else Fg2Color
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. AI 引擎与个人模型配置
        item {
            SettingsGroupTitle("AI 教练与认知提炼引擎")
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAiSettings),
                cornerRadius = 24.dp,
                padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                tintColor = Color(0x88FFFFFF)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    SettingsIconBadge(Icons.Default.SmartToy, AccentColor)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("模型与 API 接口配置", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = FgColor)
                        Text(
                            "当前：$activeProviderName · $activeModelName",
                            fontSize = 12.sp,
                            color = MutedColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedColor)
                }
            }
        }

        // 4. 知识库与存储管理（原首页顶部的 Vault 调试条收纳到此）
        item {
            SettingsGroupTitle("知识库存储与同步")
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                padding = PaddingValues(16.dp),
                tintColor = Color(0x88FFFFFF)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        SettingsIconBadge(if (vaultExternal) Icons.Default.FolderOpen else Icons.Default.Lock, SignalBlue)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                if (vaultExternal) "已连接外部 Markdown 文件夹" else "应用私有沙盒存储",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = FgColor
                            )
                            Text(
                                vaultLocation.ifBlank { "App 内部私有 Markdown 目录" },
                                fontSize = 11.5.sp,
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
                            height = 40.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                if (vaultExternal) "切换回私有存储" else "连接 Obsidian / 外部目录",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        LiquidButton(
                            onClick = onReindexVault,
                            backdrop = backdrop,
                            height = 40.dp,
                            horizontalPadding = 14.dp
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = AccentColor, modifier = Modifier.size(16.dp))
                            Text("重建索引", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AccentColor)
                        }
                    }
                }
            }
        }

        // 5. 人生领域与本地成长资产统计
        item {
            SettingsGroupTitle("系统结构与本地资产")
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                padding = PaddingValues(16.dp),
                tintColor = Color(0x88FFFFFF)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenDomainManager)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(Icons.Default.Category, WarmHighlight)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("人生领域管理", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = FgColor)
                            Text("已启用 $domainCount 个活跃领域标签", fontSize = 11.5.sp, color = MutedColor)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedColor)
                    }
                    HorizontalDivider(color = BorderRule)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssetStatPill("文档", documentCount, SignalBlue, Modifier.weight(1f))
                        AssetStatPill("行动", actionCount, WarmHighlight, Modifier.weight(1f))
                        AssetStatPill("习惯", habitCount, AccentColor, Modifier.weight(1f))
                        AssetStatPill("认知", insightCount, Color(0xFF7C3AED), Modifier.weight(1f))
                    }
                    Text(
                        "LifeOS Mentor v1.0 · 知行合一个人成长操作系统（Liquid Glass 重构版）",
                        fontSize = 11.sp,
                        color = MutedColor,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SettingsGroupTitle(title: String) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Fg2Color,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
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
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(icon, iconTint)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = FgColor)
            Text(subtitle, fontSize = 11.5.sp, lineHeight = 16.sp, color = MutedColor)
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
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text("$count", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = tint)
        Text(label, fontSize = 11.sp, color = Fg2Color)
    }
}
