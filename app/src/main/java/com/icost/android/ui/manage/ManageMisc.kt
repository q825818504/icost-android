package com.icost.android.ui.manage

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.ui.Currencies
import com.icost.android.data.Budget
import com.icost.android.data.Recurring
import com.icost.android.data.Tag
import com.icost.android.ui.IconLib
import com.icost.android.ui.components.CategoryBadge
import com.icost.android.ui.components.ConfirmDialog
import com.icost.android.ui.components.IcoTopBar
import com.icost.android.ui.components.SectionTitle
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt

// ==================== 标签 ====================

@Composable
fun TagScreen(vm: AppVm, onClose: () -> Unit) {
    var editing by remember { mutableStateOf<Tag?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Tag?>(null) }

    Scaffold(
        topBar = {
            IcoTopBar("标签管理", onClose) {
                IconButton(onClick = { creating = true }) { Icon(Icons.Outlined.Add, "新建") }
            }
        },
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad).padding(horizontal = 16.dp)) {
            if (vm.tags.isEmpty()) {
                item {
                    com.icost.android.ui.components.EmptyView("还没有标签，点右上角新建")
                }
            }
            items(vm.tags, key = { it.id }) { t ->
                Row(
                    Modifier.fillMaxWidth().clickable { editing = t }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(28.dp).clip(RoundedCornerShape(8.dp))
                            .background(runCatching { Color(android.graphics.Color.parseColor(t.colorHex)) }
                                .getOrDefault(Color.Gray).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("#", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(t.name, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { deleting = t }) {
                        Icon(Icons.Outlined.Delete, "删除",
                            tint = LocalIcoColors.current.textSecondary, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }

    if (creating || editing != null) {
        var name by remember { mutableStateOf(editing?.name ?: "") }
        AlertDialog(
            onDismissRequest = { creating = false; editing = null },
            title = { Text(if (creating) "新建标签" else "编辑标签", fontSize = 16.sp) },
            text = {
                OutlinedTextField(value = name, onValueChange = { name = it },
                    label = { Text("标签名称") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        vm.saveTag((editing ?: Tag(name = "")).copy(name = name.trim()))
                    }
                    creating = false; editing = null
                }) { Text("保存") }
            },
            dismissButton = { TextButton(onClick = { creating = false; editing = null }) { Text("取消") } },
        )
    }
    deleting?.let { t ->
        ConfirmDialog("删除标签", "删除「${t.name}」？", "删除", danger = true,
            onConfirm = { vm.deleteTag(t.id) }, onDismiss = { deleting = null })
    }
}

@Composable
private fun BudgetPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(8.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
            else MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(label, fontSize = 12.sp,
            color = if (selected) MaterialTheme.colorScheme.primary else LocalIcoColors.current.textSecondary)
    }
}

// ==================== 周期记账 ====================

@Composable
fun RecurringScreen(vm: AppVm, onClose: () -> Unit) {
    var creating by remember { mutableStateOf(false) }
    val rules = remember { vm.repo.recurrings() }

    Scaffold(
        topBar = {
            IcoTopBar("周期记账", onClose) {
                IconButton(onClick = { creating = true }) { Icon(Icons.Outlined.Add, "新建") }
            }
        },
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad).padding(horizontal = 12.dp)) {
            item {
                Text(
                    "周期记账会在每次打开 App 时补记到期账单（含转账）。全部功能已解锁，无数量限制。",
                    fontSize = 11.sp, color = LocalIcoColors.current.textSecondary,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            if (rules.isEmpty()) {
                item { com.icost.android.ui.components.EmptyView("还没有周期记账规则") }
            }
            items(rules, key = { it.id }) { r ->
                val cat = vm.categoryById(r.categoryId)
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryBadge(cat?.iconKey ?: "other_more", cat?.colorHex ?: "#FF8C42", 36, useOriginalColor = cat?.isColorIcon == true)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            (cat?.name ?: "未分类") + " · " + Fmt.money(r.amount, 2),
                            fontSize = 14.sp, fontWeight = FontWeight.Medium,
                        )
                        Text(
                            freqLabel(r.freq) + " · " + vm.accountName(r.accountId) +
                                if (r.note.isNotBlank()) " · " + r.note else "",
                            fontSize = 11.sp, color = LocalIcoColors.current.textSecondary,
                        )
                    }
                    Switch(checked = r.enabled, onCheckedChange = {
                        vm.repo.saveRecurring(r.copy(enabled = it))
                    })
                    IconButton(onClick = { vm.repo.deleteRecurring(r.id) }) {
                        Icon(Icons.Outlined.Delete, "删除",
                            tint = LocalIcoColors.current.textSecondary, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }

    if (creating) {
        var amount by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var freq by remember { mutableStateOf("MONTHLY") }
        AlertDialog(
            onDismissRequest = { creating = false },
            title = { Text("新建周期记账", fontSize = 16.sp) },
            text = {
                Column {
                    OutlinedTextField(value = amount, onValueChange = { amount = it },
                        label = { Text("金额") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = note, onValueChange = { note = it },
                        label = { Text("备注") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Text("频率", fontSize = 12.sp, color = LocalIcoColors.current.textSecondary)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("DAILY" to "每天", "WEEKLY" to "每周", "MONTHLY" to "每月", "YEARLY" to "每年")
                            .forEach { (k, l) -> BudgetPill(l, freq == k) { freq = k } }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val a = amount.toDoubleOrNull()
                    val lid = vm.currentLedger?.id ?: 0L
                    if (a != null && a > 0 && lid > 0) {
                        vm.repo.saveRecurring(
                            Recurring(
                                ledgerId = lid,
                                type = com.icost.android.data.RecordType.EXPENSE,
                                amount = a, categoryId = 0L,
                                accountId = vm.accounts.firstOrNull()?.id ?: 0L,
                                note = note, freq = freq,
                            )
                        )
                    }
                    creating = false
                }) { Text("保存") }
            },
            dismissButton = { TextButton(onClick = { creating = false }) { Text("取消") } },
        )
    }
}

private fun freqLabel(f: String): String = when (f) {
    "DAILY" -> "每天"
    "WEEKLY" -> "每周"
    "YEARLY" -> "每年"
    else -> "每月"
}
