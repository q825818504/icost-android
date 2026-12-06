package com.icost.android.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Bill
import com.icost.android.data.Category
import com.icost.android.data.RecordType
import com.icost.android.data.Tag
import com.icost.android.ui.Currencies
import com.icost.android.ui.components.IosBillRow
import com.icost.android.ui.components.IosCircleIcon
import com.icost.android.ui.components.IosSegmented
import com.icost.android.ui.components.IcoTopBar
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt
import java.util.Calendar

/** 收支日历（原版首页右上角「收支日历」） */
@Composable
fun CalendarSheet(vm: AppVm, onClose: () -> Unit) {
    val sem = LocalIcoColors.current
    val symbol = Currencies.symbol(vm.settings.currency)
    var month by remember { mutableStateOf(System.currentTimeMillis()) }
    var selectedDay by remember { mutableStateOf<String?>(null) }

    val (from, to) = Fmt.monthRangeOf(month)
    val monthBills = remember(month, vm.bills) { vm.repo.bills(ledgerId = vm.currentLedger?.id ?: 0L, from = from, to = to) }
    val byDay = remember(monthBills) { monthBills.groupBy { Fmt.dayKey(it.date) } }

    val cal = Calendar.getInstance().apply {
        timeInMillis = month
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val firstDow = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val lead = (firstDow - Calendar.SUNDAY + 7) % 7

    Surface(color = if (sem.isDark) Color(0xFF1C1C1E) else Color.White) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("收支日历", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) {
                    Icon(Icons.Outlined.Close, "关闭", modifier = Modifier.size(20.dp))
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val c = Calendar.getInstance().apply { timeInMillis = month }
                IconButton(onClick = {
                    c.add(Calendar.MONTH, -1); month = c.timeInMillis
                }) { Text("‹", fontSize = 20.sp, color = sem.textSecondary) }
                Text(
                    "${c.get(Calendar.YEAR)}年${c.get(Calendar.MONTH) + 1}月",
                    fontSize = 15.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                )
                IconButton(onClick = {
                    c.add(Calendar.MONTH, 1); month = c.timeInMillis
                }) { Text("›", fontSize = 20.sp, color = sem.textSecondary) }
            }

            // 星期头
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                listOf("日", "一", "二", "三", "四", "五", "六").forEach {
                    Text(it, fontSize = 11.sp, color = sem.textSecondary,
                        textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }

            // 日期网格
            val rows = mutableListOf<List<Int?>>()
            var cur = mutableListOf<Int?>()
            repeat(lead) { cur.add(null) }
            for (d in 1..daysInMonth) {
                cur.add(d)
                if (cur.size == 7) { rows.add(cur); cur = mutableListOf() }
            }
            if (cur.isNotEmpty()) {
                while (cur.size < 7) cur.add(null)
                rows.add(cur)
            }

            Column(Modifier.padding(horizontal = 12.dp)) {
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth().height(52.dp)) {
                        row.forEach { d ->
                            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                                if (d != null) {
                                    val key = String.format(
                                        "%04d-%02d-%02d",
                                        Calendar.getInstance().apply { timeInMillis = month }.get(Calendar.YEAR),
                                        Calendar.getInstance().apply { timeInMillis = month }.get(Calendar.MONTH) + 1,
                                        d,
                                    )
                                    val dayBills = byDay[key] ?: emptyList()
                                    val hasExpense = dayBills.any { it.type == RecordType.EXPENSE }
                                    val hasIncome = dayBills.any { it.type == RecordType.INCOME }
                                    Column(
                                        Modifier.clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (selectedDay == key) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                                else Color.Transparent
                                            )
                                            .clickable { selectedDay = if (selectedDay == key) null else key }
                                            .padding(horizontal = 2.dp, vertical = 3.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            d.toString(), fontSize = 13.sp,
                                            fontWeight = if (dayBills.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                                            color = if (dayBills.isNotEmpty()) sem.textPrimary else sem.textSecondary,
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            if (hasExpense) Box(
                                                Modifier.size(4.dp).clip(CircleShape).background(sem.expense)
                                            )
                                            if (hasIncome) Box(
                                                Modifier.size(4.dp).clip(CircleShape).background(sem.income)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            val shown = if (selectedDay != null) byDay[selectedDay] ?: emptyList() else monthBills
            val e = shown.filter { it.type == RecordType.EXPENSE }.sumOf { it.amount }
            val i = shown.filter { it.type == RecordType.INCOME }.sumOf { it.amount }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("支出 ${symbol}${Fmt.money(e, 2)}", fontSize = 12.sp, color = sem.expense)
                Text("收入 ${symbol}${Fmt.money(i, 2)}", fontSize = 12.sp, color = sem.income)
                Spacer(Modifier.weight(1f))
                if (selectedDay != null) {
                    Text("查看全部", fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { selectedDay = null })
                }
            }
            androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxSize()) {
                val list = shown.take(30)
                items(list.size) { idx ->
                    IosBillRow(vm, list[idx])
                }
            }
        }
    }
}

/** 简单全屏容器（用于管理页统一外观） */
@Composable
fun FullScreenPage(title: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            IcoTopBar(title, onClose)
            content()
        }
    }
}
