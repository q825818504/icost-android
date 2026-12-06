package com.icost.android.ui.record

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Bill
import com.icost.android.data.Category
import com.icost.android.data.RecordType
import com.icost.android.data.Tag
import com.icost.android.ui.Currencies
import com.icost.android.ui.IconLib
import com.icost.android.ui.components.CategoryBadge
import com.icost.android.ui.components.EmojiBadge
import com.icost.android.ui.components.IconBadge
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordScreen(vm: AppVm, edit: Bill?, onClose: () -> Unit) {
    val sem = LocalIcoColors.current
    val symbol = Currencies.symbol(vm.settings.currency)

    var type by remember { mutableStateOf(edit?.type ?: RecordType.EXPENSE) }
    var expr by remember { mutableStateOf(if (edit != null) trimNum(edit.amount) else "") }
    var categoryId by remember { mutableStateOf(edit?.categoryId ?: 0L) }
    var parentCat by remember { mutableStateOf<Category?>(null) }
    var accountId by remember {
        mutableStateOf(edit?.accountId ?: vm.accounts.firstOrNull()?.id ?: 0L)
    }
    var toAccountId by remember {
        mutableStateOf(edit?.toAccountId ?: vm.accounts.drop(1).firstOrNull()?.id ?: 0L)
    }
    var date by remember { mutableStateOf(edit?.date ?: System.currentTimeMillis()) }
    var note by remember { mutableStateOf(edit?.note ?: "") }
    var tagIds by remember {
        mutableStateOf<MutableSet<String>>(
            edit?.tagIds?.split(",")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
        )
    }
    var excludeBudget by remember { mutableStateOf(edit?.excludeFromBudget ?: false) }
    var reimbursable by remember { mutableStateOf(edit?.reimbursable ?: false) }

    var showAccountPicker by remember { mutableStateOf(false) }
    var showToAccountPicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showNote by remember { mutableStateOf(false) }
    var showTags by remember { mutableStateOf(false) }
    var showMore by remember { mutableStateOf(false) }

    val topCats = vm.topCategories(type)
    val shownCats: List<Category> = parentCat?.let { vm.childrenOf(it) } ?: topCats

    val amount = evalExpr(expr)

    fun save() {
        val amt = evalExpr(expr)
        if (amt <= 0.0) return
        val lid = vm.currentLedger?.id ?: return
        vm.saveBill(
            Bill(
                id = edit?.id ?: 0L,
                ledgerId = lid,
                type = type,
                amount = amt,
                categoryId = categoryId,
                accountId = accountId,
                toAccountId = if (type == RecordType.TRANSFER) toAccountId else 0L,
                toAmount = if (type == RecordType.TRANSFER) amt else 0.0,
                date = date,
                note = note,
                tagIds = tagIds.joinToString(","),
                excludeFromBudget = excludeBudget,
                reimbursable = reimbursable,
                createdAt = edit?.createdAt ?: System.currentTimeMillis(),
            )
        )
        onClose()
    }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {

            // ---------- 顶部 ----------
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = {
                    if (parentCat != null) parentCat = null else onClose()
                }) {
                    Icon(
                        if (parentCat != null) Icons.Outlined.ArrowBack else Icons.Outlined.Close,
                        "关闭", modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                        .background(sem.divider).padding(3.dp),
                ) {
                    listOf(
                        RecordType.EXPENSE to "支出",
                        RecordType.INCOME to "收入",
                        RecordType.TRANSFER to "转账",
                    ).forEach { (t, label) ->
                        val on = type == t
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                .background(if (on) MaterialTheme.colorScheme.surface else Color.Transparent)
                                .clickable {
                                    type = t
                                    parentCat = null
                                    categoryId = 0L
                                }
                                .padding(horizontal = 14.dp, vertical = 5.dp),
                        ) {
                            Text(
                                label, fontSize = 13.sp,
                                fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (on) MaterialTheme.colorScheme.primary else sem.textSecondary,
                            )
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { save() }) {
                    Text("保存", fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        color = if (amount > 0) MaterialTheme.colorScheme.primary else sem.textSecondary)
                }
            }

            // ---------- 金额 ----------
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(symbol, fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
                    color = if (amount > 0) MaterialTheme.colorScheme.onBackground else sem.textSecondary,
                    modifier = Modifier.padding(bottom = 4.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    displayExpr(expr),
                    fontSize = 38.sp, fontWeight = FontWeight.Bold,
                    color = if (amount > 0) MaterialTheme.colorScheme.onBackground else sem.textSecondary,
                    maxLines = 1,
                )
            }

            // ---------- 分类 ----------
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    parentCat?.name ?: if (type == RecordType.TRANSFER) "选择转出/转入账户" else "选择分类",
                    fontSize = 12.sp, color = sem.textSecondary,
                )
            }
            if (type == RecordType.TRANSFER) {
                TransferPicker(vm, accountId, toAccountId,
                    onPickFrom = { showAccountPicker = true },
                    onPickTo = { showToAccountPicker = true })
                Spacer(Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    val rows = shownCats.chunked(5)
                    items(rows.size) { ri ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            rows[ri].forEach { c ->
                                val selected = if (parentCat == null)
                                    categoryId == c.id || vm.categoryById(categoryId)?.parentId == c.id
                                else categoryId == c.id
                                CategoryCell(
                                    cat = c,
                                    selected = selected,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    val kids = vm.childrenOf(c)
                                    if (kids.isNotEmpty() && parentCat == null) {
                                        parentCat = c
                                    } else {
                                        categoryId = c.id
                                    }
                                }
                            }
                            repeat(5 - rows[ri].size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            // ---------- 选项行 ----------
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                OptionChip(if (type == RecordType.TRANSFER) "转出" else "账户",
                    vm.accountName(accountId), Icons.Outlined.Wallet) {
                    if (type == RecordType.TRANSFER) showAccountPicker = true else showAccountPicker = true
                }
                OptionChip("日期", Fmt.monthLabel(date).drop(2).let { Fmt.friendlyDateTime(date) },
                    Icons.Outlined.CalendarMonth) { showDatePicker = true }
                OptionChip("备注", if (note.isBlank()) "无" else note, Icons.Outlined.Edit) { showNote = true }
                OptionChip("标签", if (tagIds.isEmpty()) "无" else "${tagIds.size} 个", Icons.Outlined.Label) {
                    showTags = true
                }
                OptionChip("更多", if (excludeBudget || reimbursable) "已设置" else "", Icons.Outlined.MoreHoriz) {
                    showMore = true
                }
            }

            // ---------- 键盘 ----------
            Keypad(
                onKey = { k ->
                    expr = applyKey(expr, k)
                },
                onDone = { save() },
            )
        }
    }

    // ================= 弹窗 =================

    if (showAccountPicker) {
        AccountPickDialog(vm, "选择账户", accountId) { id ->
            accountId = id; showAccountPicker = false
        }
    }
    if (showToAccountPicker) {
        AccountPickDialog(vm, "选择转入账户", toAccountId) { id ->
            toAccountId = id; showToAccountPicker = false
        }
    }
    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = date)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { d ->
                        val c = Calendar.getInstance().apply { timeInMillis = d }
                        val old = Calendar.getInstance().apply { timeInMillis = date }
                        c.set(Calendar.HOUR_OF_DAY, old.get(Calendar.HOUR_OF_DAY))
                        c.set(Calendar.MINUTE, old.get(Calendar.MINUTE))
                        date = c.timeInMillis
                    }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("取消") } },
        ) { DatePicker(state = state) }
    }
    if (showNote) {
        NoteDialog(note) { note = it; showNote = false }
    }
    if (showTags) {
        TagPickDialog(vm, tagIds) { tagIds = it.toMutableSet(); showTags = false }
    }
    if (showMore) {
        AlertDialog(
            onDismissRequest = { showMore = false },
            title = { Text("更多选项", fontSize = 16.sp) },
            text = {
                Column {
                    Row(
                        Modifier.fillMaxWidth().clickable { excludeBudget = !excludeBudget }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        androidx.compose.material3.Checkbox(checked = excludeBudget, onCheckedChange = { excludeBudget = it })
                        Text("不计入预算", fontSize = 14.sp)
                    }
                    Row(
                        Modifier.fillMaxWidth().clickable { reimbursable = !reimbursable }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        androidx.compose.material3.Checkbox(checked = reimbursable, onCheckedChange = { reimbursable = it })
                        Text("标记为待报销", fontSize = 14.sp)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showMore = false }) { Text("完成") } },
        )
    }
}

@Composable
private fun TransferPicker(
    vm: AppVm,
    fromId: Long,
    toId: Long,
    onPickFrom: () -> Unit,
    onPickTo: () -> Unit,
) {
    val sem = LocalIcoColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                .background(sem.divider).clickable { onPickFrom() }.padding(14.dp),
        ) {
            Text("转出账户", fontSize = 11.sp, color = sem.textSecondary)
            Spacer(Modifier.height(4.dp))
            Text(vm.accountName(fromId), fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text("余额 " + Fmt.money(vm.accountById(fromId)?.balance ?: 0.0, 2),
                fontSize = 11.sp, color = sem.textSecondary)
        }
        Box(Modifier.padding(horizontal = 8.dp)) {
            Icon(Icons.Outlined.SwapHoriz, null, tint = sem.transfer, modifier = Modifier.size(22.dp))
        }
        Column(
            modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                .background(sem.divider).clickable { onPickTo() }.padding(14.dp),
        ) {
            Text("转入账户", fontSize = 11.sp, color = sem.textSecondary)
            Spacer(Modifier.height(4.dp))
            Text(vm.accountName(toId), fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text("余额 " + Fmt.money(vm.accountById(toId)?.balance ?: 0.0, 2),
                fontSize = 11.sp, color = sem.textSecondary)
        }
    }
}

@Composable
private fun CategoryCell(cat: Category, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier.clip(RoundedCornerShape(12.dp)).clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape)
                .background(if (selected) primary else primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                IconLib.forKey(cat.iconKey), cat.name,
                tint = if (selected) Color.White else primary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            cat.name, fontSize = 11.sp, maxLines = 1, textAlign = TextAlign.Center,
            color = if (selected) primary else MaterialTheme.colorScheme.onBackground,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun OptionChip(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val sem = LocalIcoColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        Icon(icon, label, tint = sem.textSecondary, modifier = Modifier.size(19.dp))
        Spacer(Modifier.height(2.dp))
        Text(
            if (value.isBlank()) label else value,
            fontSize = 9.5.sp, color = sem.textSecondary, maxLines = 1,
        )
        Text(
            label,
            fontSize = 8.sp,
            color = sem.textTertiary,
            maxLines = 1,
        )
    }
}

/** 记账键盘（含加减计算） */
@Composable
private fun Keypad(onKey: (String) -> Unit, onDone: () -> Unit) {
    val sem = LocalIcoColors.current
    val primary = MaterialTheme.colorScheme.primary
    val rows = listOf(
        listOf("7", "8", "9", "⌫"),
        listOf("4", "5", "6", "+"),
        listOf("1", "2", "3", "-"),
        listOf(".", "0", "今天", "保存"),
    )
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { k ->
                    val isAction = k in listOf("⌫", "+", "-", "保存", "今天")
                    val bg = when (k) {
                        "保存" -> primary
                        "⌫", "+", "-" -> sem.divider
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val fg = when (k) {
                        "保存" -> Color.White
                        else -> MaterialTheme.colorScheme.onBackground
                    }
                    Box(
                        modifier = Modifier.weight(1f).padding(3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bg)
                            .clickable {
                                if (k == "保存") onDone() else onKey(k)
                            }
                            .height(46.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(k, fontSize = if (k == "保存") 14.sp else 18.sp,
                            fontWeight = if (isAction) FontWeight.Medium else FontWeight.Normal,
                            color = fg)
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountPickDialog(vm: AppVm, title: String, current: Long, onPick: (Long) -> Unit) {
    var sel by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = { onPick(sel) },
        title = { Text(title, fontSize = 16.sp) },
        text = {
            LazyColumn {
                items(vm.accounts.size) { i ->
                    val a = vm.accounts[i]
                    Row(
                        Modifier.fillMaxWidth().clickable { sel = a.id }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconBadge(IconLib.forKey(a.iconKey),
                            runCatching { Color(android.graphics.Color.parseColor(a.colorHex)) }.getOrDefault(MaterialTheme.colorScheme.primary), 34)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(a.name, fontSize = 14.sp)
                            Text(a.type.label + " · " + Fmt.money(a.balance, 2),
                                fontSize = 11.sp, color = LocalIcoColors.current.textSecondary)
                        }
                        if (sel == a.id) Icon(Icons.Outlined.Check, null,
                            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onPick(sel) }) { Text("确定") } },
    )
}

@Composable
private fun NoteDialog(note: String, onDone: (String) -> Unit) {
    var txt by remember { mutableStateOf(note) }
    AlertDialog(
        onDismissRequest = { onDone(txt) },
        title = { Text("备注", fontSize = 16.sp) },
        text = {
            OutlinedTextField(
                value = txt, onValueChange = { txt = it },
                placeholder = { Text("写点什么…") },
                minLines = 3, maxLines = 6,
                keyboardOptions = KeyboardOptions.Default,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = { TextButton(onClick = { onDone(txt) }) { Text("确定") } },
        dismissButton = { TextButton(onClick = { onDone(note) }) { Text("取消") } },
    )
}

@Composable
private fun TagPickDialog(vm: AppVm, current: Set<String>, onDone: (Set<String>) -> Unit) {
    var sel by remember { mutableStateOf(current.toMutableSet()) }
    AlertDialog(
        onDismissRequest = { onDone(sel) },
        title = { Text("选择标签", fontSize = 16.sp) },
        text = {
            if (vm.tags.isEmpty()) {
                Text("还没有标签，可在「我的 → 标签」中新建", fontSize = 13.sp,
                    color = LocalIcoColors.current.textSecondary)
            } else {
                Column {
                    vm.tags.forEach { t: Tag ->
                        val on = sel.contains(t.id.toString())
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable { if (on) sel.remove(t.id.toString()) else sel.add(t.id.toString()) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            androidx.compose.material3.Checkbox(checked = on, onCheckedChange = {
                                if (it) sel.add(t.id.toString()) else sel.remove(t.id.toString())
                            })
                            Text("#" + t.name, fontSize = 14.sp)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onDone(sel) }) { Text("确定") } },
    )
}

// ---------------- 金额表达式 ----------------

private fun trimNum(v: Double): String =
    if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()

fun displayExpr(expr: String): String =
    if (expr.isBlank()) "0.00" else expr

/** 简易计算器：支持 + - 连续运算 */
fun evalExpr(expr: String): Double {
    if (expr.isBlank()) return 0.0
    var total = 0.0
    var cur = StringBuilder()
    var sign = 1.0
    for (ch in expr) {
        when (ch) {
            '+', '-' -> {
                total += sign * (cur.toString().toDoubleOrNull() ?: 0.0)
                cur = StringBuilder()
                sign = if (ch == '+') 1.0 else -1.0
            }
            else -> cur.append(ch)
        }
    }
    total += sign * (cur.toString().toDoubleOrNull() ?: 0.0)
    return if (total < 0) 0.0 else Math.round(total * 100.0) / 100.0
}

/** 键盘按键 -> 新表达式 */
fun applyKey(expr: String, key: String): String {
    var s = expr
    when (key) {
        "⌫" -> if (s.isNotEmpty()) s = s.dropLast(1)
        "+", "-" -> {
            if (s.isEmpty()) return s
            if (s.last() == '+' || s.last() == '-') s = s.dropLast(1) + key
            else s += key
        }
        "." -> {
            // 当前数字段不能已有小数点
            val lastSeg = s.split('+', '-').last()
            if (!lastSeg.contains('.')) {
                s = if (lastSeg.isEmpty()) s + "0." else s + "."
            }
        }
        "今天" -> Unit
        else -> {
            // 数字
            val lastSeg = s.split('+', '-').last()
            if (lastSeg == "0") s = s.dropLast(1) + key
            else if (lastSeg.length >= 9) return s
            else s += key
        }
    }
    return s
}
