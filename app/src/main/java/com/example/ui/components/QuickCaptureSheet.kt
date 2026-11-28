package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LifeDomainDefaults
import com.example.data.LifeDomainEntity
import com.example.ui.glass.CapsuleShape
import com.example.ui.glass.LiquidBottomSheet
import com.example.ui.glass.LiquidButton
import com.example.ui.glass.LiquidSegmentedControl
import com.example.ui.glass.LiquidSelectionChip
import com.example.ui.glass.LiquidTextField
import com.example.ui.theme.AccentColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.SignalBlue
import com.example.ui.theme.WarmHighlight

enum class QuickCaptureMode(val label: String) {
    FLASH_NOTE("闪念"),
    ACTION("新建行动"),
    HABIT("新建习惯")
}

@OptIn(ExperimentalLayoutApi::class)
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
    var showNoteField by rememberSaveable { mutableStateOf(false) }
    val domainOptions = remember(availableDomains) {
        availableDomains.filterNot { it.id == LifeDomainDefaults.UNCATEGORIZED_ID }
    }

    LiquidBottomSheet(
        onDismissRequest = onDismiss,
        title = "快速捕捉",
        subtitle = "记录灵感，或直接生成行动与习惯",
        scrollable = true,
        trailingAction = {
            LiquidButton(
                onClick = {
                    onDismiss()
                    onImportDocument()
                },
                height = 36.dp,
                horizontalPadding = 12.dp,
                surfaceColor = Color(0xCCFFFFFF)
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, tint = SignalBlue, modifier = Modifier.size(16.dp))
                Text("导入文档", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = SignalBlue)
            }
        },
        footer = {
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
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) {
        // 模式切换胶囊（iOS 弹簧滑块）
        LiquidSegmentedControl(
            labels = QuickCaptureMode.entries.map { it.label },
            icons = listOf(Icons.Default.AutoAwesome, Icons.Default.AddTask, Icons.Default.DoneAll),
            selectedIndex = QuickCaptureMode.entries.indexOf(mode),
            onSelected = { idx -> mode = QuickCaptureMode.entries[idx] }
        )

        LiquidTextField(
            value = title,
            onValueChange = { title = it },
            label = when (mode) {
                QuickCaptureMode.FLASH_NOTE -> "此刻记下的一句话或真实经历"
                QuickCaptureMode.ACTION -> "行动标题（将直接加入今日工作区）"
                QuickCaptureMode.HABIT -> "每日微习惯标题"
            },
            placeholder = when (mode) {
                QuickCaptureMode.FLASH_NOTE -> "例如：今天开会发现先给结论再展开更省时间"
                QuickCaptureMode.ACTION -> "例如：整理本周复盘要点"
                QuickCaptureMode.HABIT -> "例如：睡前阅读 10 页书"
            },
            singleLine = mode != QuickCaptureMode.FLASH_NOTE,
            minLines = if (mode == QuickCaptureMode.FLASH_NOTE) 3 else 1,
            maxLines = if (mode == QuickCaptureMode.FLASH_NOTE) 6 else 2,
            inputTestTag = "quick_capture_input",
            modifier = Modifier.fillMaxWidth()
        )

        if (mode != QuickCaptureMode.FLASH_NOTE) {
            Row(
                modifier = Modifier
                    .clip(CapsuleShape)
                    .clickable { showNoteField = !showNoteField }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    if (showNoteField) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = SignalBlue,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    if (showNoteField) "收起完成标准 / 备注" else "添加完成标准 / 备注（可选）",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SignalBlue
                )
            }

            AnimatedVisibility(visible = showNoteField) {
                LiquidTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = "完成标准 / 备注",
                    placeholder = "定义做到什么程度算完成…",
                    singleLine = false,
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("所属领域", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Fg2Color)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    domainOptions.forEach { domain ->
                        LiquidSelectionChip(
                            label = resolveDomainDisplayName(domain.id, availableDomains),
                            selected = domainId == domain.id,
                            onClick = { domainId = domain.id },
                            accentColor = SignalBlue
                        )
                    }
                }
            }
        }

        if (mode == QuickCaptureMode.ACTION) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("预计耗时", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Fg2Color)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(10, 15, 25, 45).forEach { mins ->
                            LiquidSelectionChip(
                                label = "$mins 分钟",
                                selected = minutes == mins,
                                onClick = { minutes = mins },
                                accentColor = WarmHighlight
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("安排日期", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Fg2Color)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "今天", 1 to "明天").forEach { (offset, label) ->
                            LiquidSelectionChip(
                                label = label,
                                selected = dueOffsetDays == offset,
                                onClick = { dueOffsetDays = offset },
                                accentColor = AccentColor
                            )
                        }
                    }
                }
            }
        }
    }
}
