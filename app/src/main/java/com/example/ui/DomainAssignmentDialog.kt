package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LifeDomainDefaults
import com.example.data.LifeDomainEntity
import com.example.ui.components.resolveDomainDisplayName
import com.example.ui.glass.LiquidButton
import com.example.ui.glass.LiquidDialogShell
import com.example.ui.glass.LiquidSelectionChip
import com.example.ui.theme.AccentColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.MutedColor
import com.example.ui.theme.SignalBlue

@Composable
fun DomainAssignmentDialog(
    itemTitle: String,
    domains: List<LifeDomainEntity>,
    primaryDomainId: String,
    secondaryDomainIds: List<String>,
    onDismiss: () -> Unit,
    onSave: (primaryId: String, secondaryIds: List<String>) -> Unit
) {
    val available = remember(domains) {
        domains.filter { it.isActive }.ifEmpty { LifeDomainDefaults.domains }
    }
    val initialPrimary = remember(primaryDomainId, available) {
        LifeDomainDefaults.normalizeId(primaryDomainId, available)
    }
    var primary by rememberSaveable(initialPrimary) { mutableStateOf(initialPrimary) }
    var secondary by rememberSaveable(secondaryDomainIds, initialPrimary) {
        mutableStateOf(
            secondaryDomainIds
                .map { LifeDomainDefaults.normalizeId(it, available) }
                .filterNot { it == initialPrimary }
                .distinct()
        )
    }

    LiquidDialogShell(
        onDismissRequest = onDismiss,
        title = "编辑人生领域",
        subtitle = "主领域决定导图归属，次要领域用于交叉检索",
        footer = {
            LiquidButton(
                onClick = onDismiss,
                backdrop = null,
                height = 40.dp,
                horizontalPadding = 16.dp
            ) {
                Text("取消", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            LiquidButton(
                onClick = {
                    onSave(primary, secondary.filterNot { it == primary }.distinct())
                    onDismiss()
                },
                backdrop = null,
                height = 40.dp,
                horizontalPadding = 18.dp,
                tint = AccentColor
            ) {
                Text("保存并更新", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = 470.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = itemTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2
            )

            Text(
                text = "主要领域（单选 · 思维导图完整展开）",
                style = MaterialTheme.typography.labelLarge,
                color = Fg2Color
            )
            available.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { domain ->
                        LiquidSelectionChip(
                            label = resolveDomainDisplayName(domain.id, available),
                            selected = primary == domain.id,
                            onClick = {
                                primary = domain.id
                                secondary = secondary.filterNot { it == domain.id }
                            },
                            accentColor = AccentColor,
                            showCheckWhenSelected = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(2.dp))
            Text(
                text = "次要领域（可多选 · 显示引用关联）",
                style = MaterialTheme.typography.labelLarge,
                color = Fg2Color
            )
            available.filterNot { it.id == primary }.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { domain ->
                        LiquidSelectionChip(
                            label = resolveDomainDisplayName(domain.id, available),
                            selected = domain.id in secondary,
                            onClick = {
                                secondary = if (domain.id in secondary) {
                                    secondary - domain.id
                                } else {
                                    secondary + domain.id
                                }
                            },
                            accentColor = SignalBlue,
                            showCheckWhenSelected = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            Text(
                text = "保存后将同步更新本地 Markdown 与知识库领域标签。",
                color = MutedColor,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
