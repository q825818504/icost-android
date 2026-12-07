package com.icost.android.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.FilterAlt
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.RecordType
import com.icost.android.ui.Currencies
import com.icost.android.ui.components.IosAvatar
import com.icost.android.ui.components.IosCircleIcon
import com.icost.android.ui.components.IosSegmented
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt
import kotlin.math.cos
import kotlin.math.sin

/**
 * 统计页 —— 照 App Store 截图 2：
 * 统计                              [头像]
 * [周|月|年|全部]  [范围] [筛选]
 *    ‹   2023年9月   ›
 * ┌ 收 支统计                       › ┐
 * │ 支出 ›     收入 ›                 │
 * │ ¥1,863.00  ¥5,000.00             │
 * │ 结余       日均支出                │
 * │ ¥3,137.00  ¥465.75               │
 * └───────────────────────────────┘
 * ┌ 支 出分类详情                     ┐
 * │        [环形图 + 百分比标注]       │
 * │           ¥1,863.00              │
 * │        [支出 | 收入]              │
 * └───────────────────────────────┘
 */
@Composable
fun StatsScreen(vm: AppVm) {
    val sem = LocalIcoColors.current
    val symbol = Currencies.symbol(vm.settings.currency)
    var type by remember { mutableStateOf(RecordType.EXPENSE) }

    val sums = remember(vm.categorySums, type) {
        vm.repo.categorySums(
            vm.currentLedger?.id ?: 0L, type,
            vm.range().first, vm.range().second,
        )
    }
    val total = sums.sumOf { it.total }
    val days = remember(vm.bills) {
        vm.bills.map { Fmt.dayKey(it.date) }.distinct().size.coerceAtLeast(1)
    }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 40.dp),
    ) {
        // 标题
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("统计", fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp)
                Spacer(Modifier.weight(1f))
                IosAvatar(30) { }
            }
        }

        // 分段 + 筛选
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IosSegmented(
                    options = listOf(
                        AppVm.RangeMode.WEEK to "周",
                        AppVm.RangeMode.MONTH to "月",
                        AppVm.RangeMode.YEAR to "年",
                    ),
                    selected = vm.rangeMode,
                    onSelect = { vm.applyRangeMode(it) },
                )
                FilterPill("全部") { }
                FilterPill("范围") { }
                Box(
                    Modifier.size(26.dp).clip(CircleShape).background(sem.cardBg2),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Outlined.FilterAlt, null, tint = sem.textSecondary, modifier = Modifier.size(14.dp)) }
            }
        }

        // 月份切换
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BlueCircleArrow(left = true) { vm.shiftRange(-1) }
                Text(
                    vm.rangeTitle(), fontSize = 18.sp, color = sem.textSecondary,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
                BlueCircleArrow(left = false) { vm.shiftRange(1) }
            }
        }

        // 收支统计卡
        item {
            Column(
                Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp)).background(sem.cardBg)
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IosCircleIcon(
                        com.icost.android.ui.IconLib.forKey("finance_money"),
                        Color(0xFFFFCC00), 18,
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("收支统计", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Outlined.ChevronRight, null, tint = sem.textTertiary,
                        modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatBox("支出", symbol + Fmt.money(vm.expense, 2), Modifier.weight(1f))
                    StatBox("收入", symbol + Fmt.money(vm.income, 2), Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatBox("结余", symbol + Fmt.money(vm.income - vm.expense, 2), Modifier.weight(1f))
                    StatBox("日均支出", symbol + Fmt.money(vm.expense / days, 2), Modifier.weight(1f))
                }
            }
        }

        // 分类详情
        item {
            Column(
                Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp)).background(sem.cardBg)
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IosCircleIcon(
                        com.icost.android.ui.IconLib.forKey("finance_pay"),
                        Color(0xFFFF9500), 18,
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        (if (type == RecordType.EXPENSE) "支出" else "收入") + "分类详情",
                        fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(6.dp))
                if (total <= 0) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center) {
                        Text("本期没有数据", fontSize = 12.sp, color = sem.textSecondary)
                    }
                } else {
                    DonutWithLabels(
                        parts = sums.take(8).map { s ->
                            val c = vm.categoryById(s.categoryId)
                            val color = runCatching {
                                Color(android.graphics.Color.parseColor(c?.colorHex ?: "#FF9500"))
                            }.getOrDefault(Color(0xFFFF9500))
                            Triple(c?.name ?: "其他", s.total, color)
                        },
                        total = total,
                        center = symbol + Fmt.money(total, 2),
                        modifier = Modifier.fillMaxWidth().aspectRatio(1.15f).padding(6.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        IosSegmented(
                            options = listOf(
                                RecordType.EXPENSE to "支出",
                                RecordType.INCOME to "收入",
                            ),
                            selected = type,
                            onSelect = { type = it },
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Spacer(Modifier.height(1.dp))
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, onClick: () -> Unit) {
    val sem = LocalIcoColors.current
    Box(
        Modifier.clip(RoundedCornerShape(8.dp)).background(sem.cardBg2)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) { Text(label, fontSize = 12.sp, color = sem.textSecondary) }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier) {
    val sem = LocalIcoColors.current
    Column(
        modifier.clip(RoundedCornerShape(10.dp)).background(sem.pageBg)
            .padding(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 17.sp, color = sem.textSecondary)
            Spacer(Modifier.width(3.dp))
            Icon(Icons.Outlined.ChevronRight, null, tint = sem.textTertiary,
                modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** 环形图 + 环外百分比标注（iCost 统计页样式） */
@Composable
private fun DonutWithLabels(
    parts: List<Triple<String, Double, Color>>,
    total: Double,
    center: String,
    modifier: Modifier = Modifier,
) {
    val sem = LocalIcoColors.current
    val measurer = rememberTextMeasurer()
    val labelColor = sem.textSecondary
    val centerColor = sem.textPrimary

    Canvas(modifier) {
        val stroke = size.minDimension * 0.13f
        val inset = size.minDimension * 0.20f
        val ringSize = Size(size.width - inset * 2, size.height - inset * 2)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = ringSize.width / 2f

        var start = -90f
        parts.forEach { (_, v, c) ->
            val sweep = if (total > 0) (v / total * 360f).toFloat() else 0f
            if (sweep > 0.8f) {
                drawArc(
                    color = c,
                    startAngle = start + 0.8f,
                    sweepAngle = (sweep - 1.6f).coerceAtLeast(0.5f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = ringSize,
                    style = Stroke(width = stroke),
                )
            }
            start += sweep
        }

        // 中心金额
        val ct = measurer.measure(
            AnnotatedString(center),
            style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = centerColor),
        )
        drawText(ct, topLeft = Offset(cx - ct.size.width / 2f, cy - ct.size.height / 2f))

        // 环外标注
        var angle = -90f
        parts.forEach { (name, v, _) ->
            val sweep = if (total > 0) (v / total * 360f).toFloat() else 0f
            val mid = Math.toRadians((angle + sweep / 2f).toDouble())
            val labelR = radius + stroke / 2f + 22.dp.toPx()
            val x = cx + (labelR * cos(mid)).toFloat()
            val y = cy + (labelR * sin(mid)).toFloat()
            val pct = if (total > 0) String.format("%.2f%%", v / total * 100) else ""
            val t = measurer.measure(
                AnnotatedString(pct + "\n" + name),
                style = TextStyle(fontSize = 8.sp, color = labelColor),
            )
            drawText(
                t,
                topLeft = Offset(
                    x - t.size.width / 2f,
                    y - t.size.height / 2f,
                ),
            )
            angle += sweep
        }
    }
}

/** 统计页的蓝色圆形翻页按钮（原版 #007AFF 实心圆 + 白色箭头） */
@Composable
private fun BlueCircleArrow(left: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(30.dp).clip(CircleShape).background(Color(0xFF007AFF))
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (left) Icons.Outlined.ChevronLeft else Icons.Outlined.ChevronRight,
            null, tint = Color.White, modifier = Modifier.size(20.dp),
        )
    }
}
