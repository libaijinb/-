package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LifeDomainDefaults
import com.example.data.LifeDomainEntity
import com.example.ui.glass.CapsuleShape
import com.example.ui.glass.LiquidButton
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidIconOrb
import com.example.ui.theme.AccentColor
import com.example.ui.theme.AccentSoftColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.FgColor
import com.example.ui.theme.LocalAmbientBackdrop
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.WarmHighlight

enum class QuickCaptureMode(val label: String) {
    FLASH_NOTE("闪念"),
    ACTION("新建行动"),
    HABIT("新建习惯")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickCaptureSheet(
    initialMode: QuickCaptureMode = QuickCaptureMode.FLASH_NOTE,
    domains: List<LifeDomainEntity>,
    onDismiss: () -> Unit,
    onSaveFlashNote: (String) -> Unit,
    onCreateAction: (title: String, note: String, domainId: String, minutes: Int, dueOffsetDays: Int) -> Unit,
    onCreateHabit: (title: String, note: String, domainId: String) -> Unit,
    onImportDocument: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val availableDomains = remember(domains) {
        domains.filter { it.isActive }.ifEmpty { LifeDomainDefaults.domains }
    }
    var mode by rememberSaveable(initialMode) { mutableStateOf(initialMode) }
    var title by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var domainId by rememberSaveable {
        mutableStateOf(
            availableDomains.firstOrNull { it.id == "personal-growth" }?.id
                ?: availableDomains.firstOrNull()?.id
                ?: LifeDomainDefaults.UNCATEGORIZED_ID
        )
    }
    var minutes by rememberSaveable { mutableIntStateOf(15) }
    var dueOffsetDays by rememberSaveable { mutableIntStateOf(0) }
    val backdrop = LocalAmbientBackdrop.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xEEF5F9FF),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text("快速捕捉", style = MaterialTheme.typography.titleLarge, color = FgColor)
                    Text("记录瞬间想法，或直接生成今日行动与习惯", style = MaterialTheme.typography.bodySmall, color = MutedColor)
                }
                LiquidButton(
                    onClick = {
                        onDismiss()
                        onImportDocument()
                    },
                    backdrop = backdrop,
                    height = 36.dp,
                    horizontalPadding = 12.dp,
                    surfaceColor = Color(0xB8FFFFFF)
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = SignalBlue, modifier = Modifier.size(16.dp))
                    Text("导入文档", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SignalBlue)
                }
                LiquidIconOrb(
                    onClick = onDismiss,
                    backdrop = backdrop,
                    contentDescription = "关闭快速捕捉",
                    size = 36.dp
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(17.dp))
                }
            }

            // 模式切换胶囊
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                padding = PaddingValues(4.dp),
                tintColor = Color(0x88E2EBF6),
                enableLiveRefraction = false
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    QuickCaptureMode.entries.forEach { entry ->
                        val active = mode == entry
                        val tint = when (entry) {
                            QuickCaptureMode.FLASH_NOTE -> AccentColor
                            QuickCaptureMode.ACTION -> WarmHighlight
                            QuickCaptureMode.HABIT -> SignalBlue
                        }
                        val icon = when (entry) {
                            QuickCaptureMode.FLASH_NOTE -> Icons.Default.AutoAwesome
                            QuickCaptureMode.ACTION -> Icons.Default.AddTask
                            QuickCaptureMode.HABIT -> Icons.Default.DoneAll
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) Color(0xEBFFFFFF) else Color.Transparent)
                                .clickable { mode = entry },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = if (active) tint else MutedColor, modifier = Modifier.size(15.dp))
                                Text(
                                    entry.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) FgColor else Fg2Color
                                )
                            }
                        }
                    }
                }
            }

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentColor,
                unfocusedBorderColor = Color(0x4094A3B8),
                focusedContainerColor = Color(0xCCFFFFFF),
                unfocusedContainerColor = Color(0xAAFFFFFF),
                focusedTextColor = FgColor,
                unfocusedTextColor = FgColor
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = {
                    Text(
                        when (mode) {
                            QuickCaptureMode.FLASH_NOTE -> "此刻记下的一句话或真实经历"
                            QuickCaptureMode.ACTION -> "行动标题（将直接加入今日工作区）"
                            QuickCaptureMode.HABIT -> "每日微习惯标题"
                        }
                    )
                },
                placeholder = {
                    Text(
                        when (mode) {
                            QuickCaptureMode.FLASH_NOTE -> "例如：今天开会发现先给结论再展开更省时间"
                            QuickCaptureMode.ACTION -> "例如：花 15 分钟整理本周复盘要点"
                            QuickCaptureMode.HABIT -> "例如：睡前阅读 10 页书"
                        }
                    )
                },
                minLines = if (mode == QuickCaptureMode.FLASH_NOTE) 3 else 1,
                maxLines = if (mode == QuickCaptureMode.FLASH_NOTE) 6 else 2,
                shape = RoundedCornerShape(18.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth().testTag("quick_capture_input")
            )

            if (mode != QuickCaptureMode.FLASH_NOTE) {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("完成标准 / 备注（可选）") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("所属领域", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Fg2Color)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    availableDomains.filterNot { it.id == LifeDomainDefaults.UNCATEGORIZED_ID }.chunked(3).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { domain ->
                                val selected = domainId == domain.id
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CapsuleShape)
                                        .background(if (selected) AccentSoftColor else Color(0x99FFFFFF))
                                        .clickable { domainId = domain.id }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = resolveDomainDisplayName(domain.id, availableDomains),
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) AccentColor else Fg2Color,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            if (mode == QuickCaptureMode.ACTION) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("耗时", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Fg2Color)
                    listOf(10, 15, 25, 45).forEach { mins ->
                        val active = minutes == mins
                        Box(
                            modifier = Modifier
                                .clip(CapsuleShape)
                                .background(if (active) WarmHighlight.copy(alpha = 0.16f) else Color(0x99FFFFFF))
                                .clickable { minutes = mins }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "${mins}m",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) WarmHighlight else Fg2Color
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    listOf(0 to "今天", 1 to "明天").forEach { (offset, label) ->
                        val active = dueOffsetDays == offset
                        Box(
                            modifier = Modifier
                                .clip(CapsuleShape)
                                .background(if (active) AccentSoftColor else Color(0x99FFFFFF))
                                .clickable { dueOffsetDays = offset }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) AccentColor else Fg2Color
                            )
                        }
                    }
                }
            }

            LiquidButton(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isNotBlank()) {
                        when (mode) {
                            QuickCaptureMode.FLASH_NOTE -> onSaveFlashNote(trimmed)
                            QuickCaptureMode.ACTION -> onCreateAction(trimmed, note.trim(), domainId, minutes, dueOffsetDays)
                            QuickCaptureMode.HABIT -> onCreateHabit(trimmed, note.trim(), domainId)
                        }
                        onDismiss()
                    }
                },
                backdrop = backdrop,
                enabled = title.isNotBlank(),
                tint = when (mode) {
                    QuickCaptureMode.FLASH_NOTE -> AccentColor
                    QuickCaptureMode.ACTION -> WarmHighlight
                    QuickCaptureMode.HABIT -> SignalBlue
                },
                height = 48.dp,
                modifier = Modifier.fillMaxWidth().testTag("quick_capture_submit")
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(
                    when (mode) {
                        QuickCaptureMode.FLASH_NOTE -> "保存到知识收件箱"
                        QuickCaptureMode.ACTION -> "创建并加入今日工作区"
                        QuickCaptureMode.HABIT -> "创建今日微习惯"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}
