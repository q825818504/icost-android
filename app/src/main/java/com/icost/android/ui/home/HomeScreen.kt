package com.icost.android.ui.home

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Bill
import com.icost.android.data.RecordType
import com.icost.android.ui.Currencies
import com.icost.android.ui.components.IosAvatar
import com.icost.android.ui.components.IosBillRow
import com.icost.android.ui.components.IosDayHeader
import com.icost.android.ui.components.IosPageHeader
import com.icost.android.ui.components.IosPill
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt

/**
 * 首页 —— 按 App Store 截图 1 复刻：
 * ☰ 账本 [?][头像]
 * 2023年9月 ‹ ›                收支日历
 * ┌ 总支出 / ¥1,863.00 / 总收入 · 结余 ┐
 * 09/08 星期五            支出: ¥305.00 ⌄
 *   [icon] 分类名                  -¥305.00
 *          00:52 备注               账户
 */
@Composable
fun HomeScreen(
    vm: AppVm,
    onOpenDrawer: () -> Unit,
    onOpenRecord: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCalendar: () -> Unit,
    onEditBill: (Bill) -> Unit,
) {
    val sem = LocalIcoColors.current
    val symbol = Currencies.symbol(vm.settings.currency)
    val collapsed = remember { mutableStateMapOf<String, Boolean>() }

    val grouped = remember(vm.bills) {
        vm.bills.groupBy { Fmt.dayKey(it.date) }
    }
    val days = remember(grouped) { grouped.keys.sortedDescending() }

    Box(Modifier.fillMaxSize().background(if (sem.isDark) Color.Black else Color.White)) {
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 90.dp),
        ) {
            // ---------- 顶部标题 ----------
            item {
                IosPageHeader(
                    title = vm.currentLedger?.name ?: "账本",
                    left = {
                        IconButton(onClick = onOpenDrawer, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Outlined.Menu, "菜单", modifier = Modifier.size(21.dp),
                                tint = sem.textPrimary)
                        }
                    },
                    right = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(24.dp).clip(CircleShape)
                                    .background(Color(0xFF007AFF)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("?", color = Color.White, fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                            IosAvatar(30) { onOpenDrawer() }
                        }
                    },
                )
            }

            // ---------- 月份行 ----------
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        vm.rangeTitle(), fontSize = 15.sp, fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.width(4.dp))
                    IconButton(onClick = { vm.shiftRange(-1) }, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Outlined.ChevronLeft, null, modifier = Modifier.size(17.dp),
                            tint = sem.textSecondary)
                    }
                    IconButton(onClick = { vm.shiftRange(1) }, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Outlined.ChevronRight, null, modifier = Modifier.size(17.dp),
                            tint = sem.textSecondary)
                    }
                    Spacer(Modifier.weight(1f))
                    Row(
                        Modifier.clip(RoundedCornerShape(7.dp)).background(sem.cardBg2)
                            .clickable { onOpenCalendar() }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, null, tint = sem.textSecondary,
                            modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("收支日历", fontSize = 11.sp, color = sem.textSecondary)
                    }
                }
            }

            // ---------- 总支出卡 ----------
            item {
                Column(
                    Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(sem.cardBg2)
                        .padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(15.dp).clip(CircleShape)
                                .background(sem.expense.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(sem.expense))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text("总支出", fontSize = 12.sp, color = sem.expense,
                            fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        symbol + Fmt.money(vm.expense, 2),
                        fontSize = 32.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp, color = sem.textPrimary,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row {
                        Text("总收入", fontSize = 12.sp, color = sem.textSecondary)
                        Spacer(Modifier.width(4.dp))
                        Text(symbol + Fmt.money(vm.income, 2), fontSize = 12.sp,
                            color = sem.textPrimary, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.width(18.dp))
                        Text("结余", fontSize = 12.sp, color = sem.textSecondary)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            symbol + Fmt.money(vm.income - vm.expense, 2),
                            fontSize = 12.sp, fontWeight = FontWeight.Medium,
                            color = if (vm.income - vm.expense >= 0) sem.textPrimary else sem.expense,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    // 三页指示点（对应 支出/收入/资产 三张卡）
                    Row {
                        repeat(3) { i ->
                            Box(
                                Modifier.padding(end = 4.dp).size(if (i == 0) 10.dp else 4.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (i == 0) MaterialTheme.colorScheme.primary
                                        else sem.textTertiary
                                    ),
                            )
                        }
                    }
                }
            }

            // ---------- 账单分组 ----------
            if (days.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 60.dp),
                        contentAlignment = Alignment.Center) {
                        Text("本月还没有账单，点右下角 + 记一笔",
                            fontSize = 13.sp, color = sem.textSecondary)
                    }
                }
            }
            days.forEach { key ->
                val dayBills = grouped[key] ?: emptyList()
                val isCollapsed = collapsed[key] == true
                val dayExpense = dayBills.filter { it.type == RecordType.EXPENSE }.sumOf { it.amount }
                val dayIncome = dayBills.filter { it.type == RecordType.INCOME }.sumOf { it.amount }
                item(key = "h-$key") {
                    IosDayHeader(
                        dayLabel = Fmt.dayTitle(dayBills.first().date),
                        expense = dayExpense,
                        income = dayIncome,
                        symbol = symbol,
                        collapsed = isCollapsed,
                        onToggle = { collapsed[key] = !isCollapsed },
                    )
                }
                if (!isCollapsed) {
                    item(key = "c-$key") {
                        Column(
                            Modifier.padding(horizontal = 12.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(sem.cardBg),
                        ) {
                            dayBills.forEachIndexed { i, b ->
                                IosBillRow(vm, b, onClick = { onEditBill(b) })
                                if (i < dayBills.size - 1) {
                                    Box(
                                        Modifier.fillMaxWidth().padding(start = 65.dp)
                                            .height(0.6.dp).background(sem.divider)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---------- FAB ----------
        Box(
            Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 24.dp)
                .size(54.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable { onOpenRecord() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.Add, "记一笔",
                tint = Color.White, modifier = Modifier.size(28.dp),
            )
        }
    }
}
