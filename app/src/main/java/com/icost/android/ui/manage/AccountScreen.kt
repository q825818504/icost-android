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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.icost.android.IcostApp
import com.icost.android.data.Account
import com.icost.android.data.AccountType
import com.icost.android.ui.IconLib
import com.icost.android.ui.components.CategoryBadge
import com.icost.android.ui.components.ConfirmDialog
import com.icost.android.ui.components.IcoTopBar
import com.icost.android.ui.components.PickRow
import com.icost.android.ui.components.SectionTitle
import com.icost.android.ui.components.SegmentedRow
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt
import org.json.JSONArray

@Composable
fun AccountScreen(vm: AppVm, onClose: () -> Unit) {
    var editing by remember { mutableStateOf<Account?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Account?>(null) }

    val symbol = com.icost.android.ui.Currencies.symbol(vm.settings.currency)
    val assetAcc = vm.accounts.filter { it.type != AccountType.CREDIT && it.type != AccountType.DEBT }
    val debtAcc = vm.accounts.filter { it.type == AccountType.CREDIT || it.type == AccountType.DEBT }

    Scaffold(
        topBar = {
            IcoTopBar("账户与资产", onClose) {
                IconButton(onClick = { creating = true }) { Icon(Icons.Outlined.Add, "新建") }
            }
        },
        floatingActionButton = {
            Button(onClick = { creating = true }, shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Outlined.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("新建账户")
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad).padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 10.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(14.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("总资产", fontSize = 11.sp, color = LocalIcoColors.current.textSecondary)
                        Text(Fmt.money(assetAcc.sumOf { it.balance }, 2, symbol), fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("总负债", fontSize = 11.sp, color = LocalIcoColors.current.textSecondary)
                        Text(Fmt.money(kotlin.math.abs(debtAcc.sumOf { it.balance }), 2, symbol),
                            fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                            color = LocalIcoColors.current.expense)
                    }
                }
            }
            if (assetAcc.isNotEmpty()) {
                item { SectionTitle("资产账户") }
                items(assetAcc, key = { "a" + it.id }) { a ->
                    AccountRow(a) { editing = a }
                }
            }
            if (debtAcc.isNotEmpty()) {
                item { SectionTitle("信用与负债") }
                items(debtAcc, key = { "d" + it.id }) { a ->
                    AccountRow(a) { editing = a }
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (creating) {
        AccountEditDialog(
            account = Account(name = "", type = AccountType.SAVING),
            isNew = true,
            onCancel = { creating = false },
            onDone = { vm.saveAccount(it); creating = false },
            onDelete = null,
        )
    }
    editing?.let { a ->
        AccountEditDialog(
            account = a,
            isNew = false,
            onCancel = { editing = null },
            onDone = { vm.saveAccount(it); editing = null },
            onDelete = { deleting = a; editing = null },
        )
    }
    deleting?.let { a ->
        var withBills by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("删除账户", fontSize = 16.sp) },
            text = {
                Column {
                    Text("确定删除「${a.name}」？", fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth().clickable { withBills = !withBills },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        androidx.compose.material3.Checkbox(checked = withBills, onCheckedChange = { withBills = it })
                        Text("同时删除该账户的账单", fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteAccount(a.id, withBills)
                    deleting = null
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("取消") } },
        )
    }
}

@Composable
private fun AccountRow(a: Account, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryBadge(a.iconKey, a.colorHex, 40)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(a.name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(
                buildString {
                    append(a.type.label)
                    if (a.bank.isNotBlank()) { append(" · "); append(a.bank) }
                    if (a.type == AccountType.CREDIT && a.creditLimit > 0) {
                        append(" · 额度 "); append(Fmt.money(a.creditLimit, 0))
                    }
                },
                fontSize = 11.sp, color = LocalIcoColors.current.textSecondary, maxLines = 1,
            )
        }
        Text(
            Fmt.money(a.balance, 2),
            fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
            color = if (a.balance < 0) LocalIcoColors.current.expense else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun AccountEditDialog(
    account: Account,
    isNew: Boolean,
    onCancel: () -> Unit,
    onDone: (Account) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var name by remember { mutableStateOf(account.name) }
    var type by remember { mutableStateOf(account.type) }
    var bank by remember { mutableStateOf(account.bank) }
    var init by remember { mutableStateOf(if (account.initialBalance == 0.0) "" else account.initialBalance.toString()) }
    var limit by remember { mutableStateOf(if (account.creditLimit == 0.0) "" else account.creditLimit.toString()) }
    var color by remember { mutableStateOf(account.colorHex) }
    var icon by remember { mutableStateOf(account.iconKey) }
    var includeAsset by remember { mutableStateOf(account.includeInAssets) }
    var showBank by remember { mutableStateOf(false) }

    Surface(color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            IcoTopBar(if (isNew) "新建账户" else "编辑账户", onCancel, actions = {
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Outlined.Delete, "删除", tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp))
                    }
                }
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        onDone(
                            account.copy(
                                name = name.trim(), type = type, bank = bank,
                                initialBalance = init.toDoubleOrNull() ?: 0.0,
                                creditLimit = limit.toDoubleOrNull() ?: 0.0,
                                colorHex = color, iconKey = icon,
                                includeInAssets = includeAsset,
                            )
                        )
                    }
                }) { Text("保存", fontWeight = FontWeight.SemiBold) }
            })
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp),
            ) {
                SectionTitle("基本信息")
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("账户名称") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                Text("账户类型", fontSize = 12.sp, color = LocalIcoColors.current.textSecondary)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccountType.entries.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { t ->
                                val on = type == t
                                Box(
                                    Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable {
                                            type = t
                                            icon = when (t) {
                                                AccountType.CASH -> "account_cash"
                                                AccountType.CREDIT -> "account_credit"
                                                AccountType.INVEST -> "account_invest"
                                                AccountType.DEBT -> "account_debt"
                                                AccountType.EXTERNAL -> "account_external"
                                                else -> "account_saving"
                                            }
                                        }
                                        .padding(vertical = 9.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(t.label, fontSize = 12.5.sp,
                                        color = if (on) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal)
                                }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }

                SectionTitle("金额")
                OutlinedTextField(
                    value = init, onValueChange = { init = it },
                    label = { Text("初始余额") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = limit, onValueChange = { limit = it },
                    label = { Text("信用额度（信用卡用）") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("计入总资产", fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Switch(checked = includeAsset, onCheckedChange = { includeAsset = it })
                }

                SectionTitle("账户信息")
                if (type == AccountType.SAVING || type == AccountType.CREDIT) {
                    PickRow("开户银行", if (bank.isBlank()) "未选择" else bank) { showBank = true }
                }
                Text("图标", fontSize = 12.sp, color = LocalIcoColors.current.textSecondary,
                    modifier = Modifier.padding(top = 8.dp))
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        "account_cash", "account_saving", "account_credit",
                        "account_invest", "account_debt", "account_external",
                    ).forEach { k ->
                        val on = icon == k
                        Box(
                            Modifier.size(44.dp).clip(CircleShape)
                                .background(
                                    if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.surface
                                )
                                .clickable { icon = k },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(IconLib.forKey(k), null,
                                tint = if (on) MaterialTheme.colorScheme.primary
                                else LocalIcoColors.current.textSecondary,
                                modifier = Modifier.size(21.dp))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("颜色", fontSize = 12.sp, color = LocalIcoColors.current.textSecondary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconLib.palette.take(12).forEach { hex ->
                        val c = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color.Gray)
                        Box(
                            Modifier.size(26.dp).clip(CircleShape).background(c)
                                .clickable { color = hex },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (color == hex) Text("✓", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(30.dp))
            }
        }
    }

    if (showBank) {
        BankPickerDialog(current = bank) { bank = it; showBank = false }
    }
}

/** 银行选择：数据来自 IPA 内 banks.plist（506 家，分 27 组） */
@Composable
fun BankPickerDialog(current: String, onPick: (String) -> Unit) {
    var q by remember { mutableStateOf("") }
    val groups = remember {
        runCatching {
            val txt = IcostApp.instance.assets.open("banks.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(txt)
            buildList<Pair<String, List<String>>> {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val key = o.keys().next()
                    val list = o.getJSONArray(key)
                    add(key to (0 until list.length()).map { list.getString(it) })
                }
            }
        }.getOrDefault(emptyList())
    }
    val filtered = remember(q, groups) {
        if (q.isBlank()) groups
        else groups.map { (k, l) -> k to l.filter { it.contains(q, true) } }.filter { it.second.isNotEmpty() }
    }

    Surface(color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            IcoTopBar("选择银行", { onPick(current) })
            OutlinedTextField(
                value = q, onValueChange = { q = it },
                placeholder = { Text("搜索银行") },
                leadingIcon = { Icon(Icons.Outlined.Search, null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
            )
            LazyColumn(Modifier.fillMaxSize()) {
                filtered.forEach { (k, list) ->
                    item(key = "h" + k) {
                        Text(
                            k, fontSize = 12.sp, color = LocalIcoColors.current.textSecondary,
                            modifier = Modifier.padding(start = 18.dp, top = 10.dp, bottom = 4.dp),
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    items(list) { b ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onPick(b) }
                                .padding(horizontal = 18.dp, vertical = 11.dp),
                        ) {
                            Text(b, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
