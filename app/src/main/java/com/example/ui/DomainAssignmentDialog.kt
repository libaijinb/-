package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LifeDomainDefaults
import com.example.data.LifeDomainEntity
import com.example.ui.theme.AccentSoftColor
import com.example.ui.theme.Fg2Color
import com.example.ui.theme.MutedColor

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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑人生领域") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 500.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = itemTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2
                )
                Text(
                    text = "主要领域在思维导图中展开完整内容；次要领域只显示标题引用。",
                    color = Fg2Color,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(2.dp))
                Text("主要领域", style = MaterialTheme.typography.labelLarge)
                available.forEach { domain ->
                    Row(modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp)) {
                        RadioButton(
                            selected = primary == domain.id,
                            onClick = {
                                primary = domain.id
                                secondary = secondary.filterNot { it == domain.id }
                            }
                        )
                        Text(
                            text = domain.name,
                            modifier = Modifier.padding(top = 10.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text("次要领域（可多选）", style = MaterialTheme.typography.labelLarge)
                available.filterNot { it.id == primary }.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { domain ->
                            FilterChip(
                                selected = domain.id in secondary,
                                onClick = {
                                    secondary = if (domain.id in secondary) {
                                        secondary - domain.id
                                    } else {
                                        secondary + domain.id
                                    }
                                },
                                label = { Text(domain.name, maxLines = 1) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AccentSoftColor
                                )
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Text(
                    text = "知识库筛选仍会同时匹配主要和次要领域。",
                    color = MutedColor,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(primary, secondary.filterNot { it == primary }.distinct())
                    onDismiss()
                }
            ) {
                Text("保存并更新 Markdown")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
