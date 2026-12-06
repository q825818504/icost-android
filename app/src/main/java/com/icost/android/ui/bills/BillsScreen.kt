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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Bill
import com.icost.android.data.RecordType
import com.icost.android.ui.Currencies
import com.icost.android.ui.components.BillRow
import com.icost.android.ui.components.EmptyView
import com.icost.android.ui.components.SegmentedRow
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt

@Composable
fun BillsScreen(vm: AppVm, pad: PaddingValues, onEdit: (Bill) -> Unit) {
    val sem = LocalIcoColors.current
    val symbol = Currencies.symbol(vm.settings.currency)
    var filter by remember { mutableStateOf<RecordType?>(null) }

    val list = remember(vm.bills, filter) {
        if (filter == null) vm.bills else vm.bills.filter { it.type == filter }
    }
    val grouped = remember(list) {
        list.groupBy { Fmt.dateLabel(it.date) + "  " + Fmt.weekday(it.date) }
    }

    Column(Modifier.fillMaxSize().padding(pad).statusBarsPadding()) {
        // 月份切换
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { vm.shiftRange(-1) }) {
                Icon(Icons.Outlined.ChevronLeft, "上月", modifier = Modifier.size(20.dp))
            }
            Text(
                vm.rangeTitle(), fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(120.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            IconButton(onClick = { vm.shiftRange(1) }) {
                Icon(Icons.Outlined.ChevronRight, "下月", modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.weight(1f))
            SegmentedRow(
                options = AppVm.RangeMode.entries.map { it to it.label },
                selected = vm.rangeMode,
                onSelect = { vm.applyRangeMode(it) },
            )
        }

        // 汇总条
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text("支出", fontSize = 11.sp, color = sem.textSecondary)
                Text(Fmt.money(vm.expense, 2, symbol), fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold, color = sem.expense)
            }
            Column(Modifier.weight(1f)) {
                Text("收入", fontSize = 11.sp, color = sem.textSecondary)
                Text(Fmt.money(vm.income, 2, symbol), fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold, color = sem.income)
            }
            Column(Modifier.weight(1f)) {
                Text("结余", fontSize = 11.sp, color = sem.textSecondary)
                Text(
                    Fmt.money(vm.income - vm.expense, 2, symbol), fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (vm.income - vm.expense >= 0) sem.income else sem.expense,
                )
            }
        }

        // 筛选
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip("全部", filter == null) { filter = null }
            FilterChip("支出", filter == RecordType.EXPENSE) { filter = RecordType.EXPENSE }
            FilterChip("收入", filter == RecordType.INCOME) { filter = RecordType.INCOME }
            FilterChip("转账", filter == RecordType.TRANSFER) { filter = RecordType.TRANSFER }
        }

        if (list.isEmpty()) {
            EmptyView("当前范围内没有账单", Icons.Outlined.ReceiptLong)
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                grouped.forEach { (day, dayBills) ->
                    item(key = "h-" + day) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(day, fontSize = 12.sp, color = sem.textSecondary,
                                fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                            val e = dayBills.filter { it.type == RecordType.EXPENSE }.sumOf { it.amount }
                            val i = dayBills.filter { it.type == RecordType.INCOME }.sumOf { it.amount }
                            if (e > 0) Text("支 " + Fmt.money(e, 0), fontSize = 11.sp, color = sem.textSecondary)
                            if (i > 0) {
                                Spacer(Modifier.width(8.dp))
                                Text("收 " + Fmt.money(i, 0), fontSize = 11.sp, color = sem.textSecondary)
                            }
                        }
                    }
                    item(key = "c-" + day) {
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 12.dp),
                        ) {
                            dayBills.forEachIndexed { i, b ->
                                BillRow(vm, b, showDate = false) { onEdit(b) }
                                if (i < dayBills.size - 1) {
                                    Box(Modifier.fillMaxWidth().height(0.6.dp).background(sem.divider))
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier.clip(RoundedCornerShape(8.dp))
            .background(if (selected) primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        Text(
            label, fontSize = 12.sp,
            color = if (selected) primary else LocalIcoColors.current.textSecondary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}
