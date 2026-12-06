package com.icost.android.ui.bills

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Bill
import com.icost.android.data.RecordType
import com.icost.android.ui.Currencies
import com.icost.android.ui.components.IosBillRow
import com.icost.android.ui.components.IosDayHeader
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt

/**
 * 账单搜索 —— 照 App Store 截图 5：
 * [🔍 全部           ⊗] 取消
 * [时间 ▾][金额 ⚙][更多 ▾][排序 ▾]
 * [支出¥ ¥1,863.00][收入¥ ¥5,000.00][结余¥ ¥3,137.00]
 * 09/08 星期五                       支出: ¥305.00 ⌄
 *   [账单行…]
 */
@Composable
fun SearchScreen(vm: AppVm, onBack: () -> Unit, onEdit: (Bill) -> Unit) {
    val sem = LocalIcoColors.current
    val symbol = Currencies.symbol(vm.settings.currency)
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf<RecordType?>(null) }
    var sortDesc by remember { mutableStateOf(true) }

    val results = remember(query, typeFilter, sortDesc, vm.bills) {
        var list = vm.bills
        if (typeFilter != null) list = list.filter { it.type == typeFilter }
        if (query.isNotBlank()) {
            list = list.filter {
                it.note.contains(query, true) ||
                    vm.categoryName(it.categoryId).contains(query, true) ||
                    vm.accountName(it.accountId).contains(query, true)
            }
        }
        if (sortDesc) list.sortedByDescending { it.date } else list.sortedBy { it.date }
    }

    val expense = results.filter { it.type == RecordType.EXPENSE }.sumOf { it.amount }
    val income = results.filter { it.type == RecordType.INCOME }.sumOf { it.amount }
    val grouped = remember(results) { results.groupBy { Fmt.dayKey(it.date) } }
    val days = remember(grouped) { grouped.keys.sortedDescending() }

    Column(Modifier.fillMaxSize().background(if (sem.isDark) Color.Black else Color.White).statusBarsPadding()) {
        // 搜索框行
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("全部", fontSize = 14.sp, color = sem.textSecondary) },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, null, tint = sem.textSecondary,
                        modifier = Modifier.size(18.dp))
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        Icon(Icons.Outlined.Cancel, "清除",
                            tint = sem.textTertiary,
                            modifier = Modifier.size(16.dp).clickable { query = "" })
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = sem.cardBg2,
                    unfocusedContainerColor = sem.cardBg2,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.weight(1f).height(44.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text("取消", fontSize = 15.sp, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onBack() })
        }

        // 筛选 chips
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChipMini("时间", active = false) { }
            FilterChipMini(
                when (typeFilter) {
                    RecordType.EXPENSE -> "支出"
                    RecordType.INCOME -> "收入"
                    RecordType.TRANSFER -> "转账"
                    null -> "金额"
                }, active = typeFilter != null,
                withIcon = true,
            ) {
                typeFilter = when (typeFilter) {
                    null -> RecordType.EXPENSE
                    RecordType.EXPENSE -> RecordType.INCOME
                    RecordType.INCOME -> RecordType.TRANSFER
                    else -> null
                }
            }
            FilterChipMini("更多", active = false) { }
            FilterChipMini(if (sortDesc) "排序" else "升序", active = !sortDesc) { sortDesc = !sortDesc }
        }

        // 三列汇总
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SummaryCell("支出" + symbol, symbol + Fmt.money(expense, 2), sem.expense, Modifier.weight(1f))
            SummaryCell("收入" + symbol, symbol + Fmt.money(income, 2), sem.income, Modifier.weight(1f))
            SummaryCell(
                "结余" + symbol, symbol + Fmt.money(income - expense, 2),
                Color(0xFFAF52DE), Modifier.weight(1f),
            )
        }

        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 30.dp)) {
            if (days.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 60.dp), contentAlignment = Alignment.Center) {
                        Text("没有匹配的账单", fontSize = 13.sp, color = sem.textSecondary)
                    }
                }
            }
            days.forEach { key ->
                val dayBills = grouped[key] ?: emptyList()
                item(key = "h$key") {
                    IosDayHeader(
                        dayLabel = Fmt.dayTitle(dayBills.first().date),
                        expense = dayBills.filter { it.type == RecordType.EXPENSE }.sumOf { it.amount },
                        income = dayBills.filter { it.type == RecordType.INCOME }.sumOf { it.amount },
                        symbol = symbol,
                        collapsed = false,
                        onToggle = { },
                    )
                }
                item(key = "c$key") {
                    Column(
                        Modifier.padding(horizontal = 12.dp)
                            .clip(RoundedCornerShape(14.dp)).background(sem.cardBg),
                    ) {
                        dayBills.forEachIndexed { i, b ->
                            IosBillRow(vm, b, onClick = { onEdit(b) })
                            if (i < dayBills.size - 1) {
                                Box(Modifier.fillMaxWidth().padding(start = 65.dp)
                                    .height(0.6.dp).background(sem.divider))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipMini(
    label: String,
    active: Boolean,
    withIcon: Boolean = false,
    onClick: () -> Unit,
) {
    val sem = LocalIcoColors.current
    Row(
        Modifier.clip(RoundedCornerShape(8.dp))
            .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else sem.cardBg2)
            .clickable { onClick() }
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label, fontSize = 12.sp,
            color = if (active) MaterialTheme.colorScheme.primary else sem.textSecondary,
        )
        Spacer(Modifier.width(3.dp))
        Icon(
            if (withIcon) Icons.Outlined.Settings else Icons.Outlined.KeyboardArrowDown, null,
            tint = if (active) MaterialTheme.colorScheme.primary else sem.textTertiary,
            modifier = Modifier.size(13.dp),
        )
    }
}

@Composable
private fun SummaryCell(label: String, value: String, color: Color, modifier: Modifier) {
    val sem = LocalIcoColors.current
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).background(sem.cardBg)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(5.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(4.dp))
            Text(label, fontSize = 10.sp, color = sem.textSecondary, maxLines = 1)
        }
        Spacer(Modifier.height(3.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = sem.textPrimary,
            maxLines = 1)
    }
}
