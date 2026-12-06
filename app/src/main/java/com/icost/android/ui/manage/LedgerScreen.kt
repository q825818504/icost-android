package com.icost.android.ui.manage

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Ledger
import com.icost.android.ui.components.ConfirmDialog
import com.icost.android.ui.components.IcoTopBar
import com.icost.android.ui.components.SegmentedRow
import com.icost.android.ui.theme.LocalIcoColors

@Composable
fun LedgerScreen(vm: AppVm, onClose: () -> Unit) {
    var editing by remember { mutableStateOf<Ledger?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Ledger?>(null) }
    var menuFor by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = {
            IcoTopBar("账本管理", onClose) {
                IconButton(onClick = { creating = true }) { Icon(Icons.Outlined.Add, "新建") }
            }
        },
        floatingActionButton = {
            Button(onClick = { creating = true }, shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Outlined.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("新建账本")
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad).padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(vm.ledgers, key = { it.id }) { l ->
                val current = l.id == vm.currentLedger?.id
                val count = remember(l.id) { vm.repo.bills(ledgerId = l.id).size }
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clickable { vm.setLedger(l.id); onClose() }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        if (current) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        null,
                        tint = if (current) MaterialTheme.colorScheme.primary
                        else LocalIcoColors.current.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(l.name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            if (current) {
                                Spacer(Modifier.width(6.dp))
                                Text("当前", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            if (l.archived) {
                                Spacer(Modifier.width(6.dp))
                                Text("已归档", fontSize = 10.sp, color = LocalIcoColors.current.textSecondary)
                            }
                        }
                        Text("${l.currency} · $count 笔账单",
                            fontSize = 11.sp, color = LocalIcoColors.current.textSecondary)
                    }
                    Box {
                        IconButton(onClick = { menuFor = if (menuFor == l.id) null else l.id }) {
                            Icon(Icons.Outlined.MoreVert, "更多", modifier = Modifier.size(18.dp))
                        }
                        DropdownMenu(expanded = menuFor == l.id, onDismissRequest = { menuFor = null }) {
                            DropdownMenuItem(text = { Text("重命名") }, leadingIcon = {
                                Icon(Icons.Outlined.Edit, null, modifier = Modifier.size(18.dp))
                            }, onClick = { menuFor = null; editing = l })
                            DropdownMenuItem(text = { Text("复制账本") }, leadingIcon = {
                                Icon(Icons.Outlined.ContentCopy, null, modifier = Modifier.size(18.dp))
                            }, onClick = { menuFor = null; vm.repo.copyLedger(l.id); vm.refresh() })
                            DropdownMenuItem(text = { Text(if (l.archived) "取消归档" else "归档") }, onClick = {
                                menuFor = null
                                vm.repo.updateLedger(l.copy(archived = !l.archived)); vm.refresh()
                            })
                            DropdownMenuItem(
                                text = { Text("删除", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Delete, null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp))
                                },
                                onClick = { menuFor = null; deleting = l },
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (creating) {
        LedgerEditDialog(
            ledger = null,
            onCancel = { creating = false },
            onDone = { name, currency ->
                vm.repo.addLedger(name, currency)
                vm.refresh()
                creating = false
            },
        )
    }
    editing?.let { l ->
        LedgerEditDialog(
            ledger = l,
            onCancel = { editing = null },
            onDone = { name, currency ->
                vm.repo.updateLedger(l.copy(name = name, currency = currency))
                vm.refresh()
                editing = null
            },
        )
    }
    deleting?.let { l ->
        ConfirmDialog(
            title = "删除账本",
            message = "将同时删除「${l.name}」及其全部账单，操作不可撤销。",
            confirmText = "删除",
            danger = true,
            onConfirm = { vm.repo.deleteLedger(l.id); vm.refresh() },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun LedgerEditDialog(
    ledger: Ledger?,
    onCancel: () -> Unit,
    onDone: (String, String) -> Unit,
) {
    var name by remember { mutableStateOf(ledger?.name ?: "") }
    var currency by remember { mutableStateOf(ledger?.currency ?: "CNY") }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(if (ledger == null) "新建账本" else "重命名账本", fontSize = 16.sp) },
        text = {
            Column {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("账本名称") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                Text("币种", fontSize = 12.sp, color = LocalIcoColors.current.textSecondary)
                Spacer(Modifier.height(6.dp))
                SegmentedRow(
                    options = listOf("CNY" to "人民币", "USD" to "美元", "HKD" to "港币", "JPY" to "日元"),
                    selected = currency,
                    onSelect = { currency = it },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onDone(name.trim(), currency) }) { Text("确定") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("取消") } },
    )
}
