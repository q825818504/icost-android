package com.icost.android.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Bill
import com.icost.android.data.RecordType
import com.icost.android.ui.IconLib
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt
import java.io.File

/**
 * iCost 账单行 —— 尺寸取自 1242×2208 原图实测：
 *   图标 40pt 彩色圆 + 白色填充图形
 *   分类名 20pt Bold / 时间·备注 15pt 灰 / 金额 20pt Medium / 账户 15pt 灰
 *   行内垂直留白 14dp
 */
@Composable
fun IosBillRow(
    vm: AppVm,
    bill: Bill,
    onClick: () -> Unit = {},
    showDayLabel: Boolean = false,
) {
    val sem = LocalIcoColors.current
    val cat = vm.categoryById(bill.categoryId)
    val symbol = com.icost.android.ui.Currencies.symbol(vm.settings.currency)

    val isIncome = bill.type == RecordType.INCOME
    val amountColor = when {
        isIncome -> sem.income
        bill.type == RecordType.EXPENSE -> sem.textPrimary
        else -> sem.transfer
    }
    val sign = when (bill.type) {
        RecordType.EXPENSE -> "-"
        RecordType.INCOME -> "+"
        RecordType.TRANSFER -> ""
    }
    val title = when (bill.type) {
        RecordType.TRANSFER ->
            "${vm.accountName(bill.accountId)} → ${vm.accountName(bill.toAccountId)}"
        else -> cat?.name ?: "未分类"
    }
    val iconColor = if (bill.type == RecordType.TRANSFER) sem.transfer
    else com.icost.android.ui.theme.IcoPalette.of(cat?.colorHex ?: "#F0604F")

    Row(
        Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        IosCircleIcon(
            icon = if (bill.type == RecordType.TRANSFER) IconLib.forKey("account_saving")
            else IconLib.forKey(cat?.iconKey ?: "other_more"),
            color = iconColor,
            size = 40,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    color = sem.textPrimary,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (bill.reimbursable) {
                    Spacer(Modifier.width(6.dp))
                    IosPill("待报销", sem.deepTeal, filled = true, fontSize = 12)
                }
                if (bill.excludeFromBudget) {
                    Spacer(Modifier.width(5.dp))
                    IosPill("不计预算", sem.textSecondary, fontSize = 12)
                }
            }
            if (bill.note.isNotBlank() || true) {
                Spacer(Modifier.height(3.dp))
                val sub = buildString {
                    append(Fmt.timeLabel(bill.date))
                    if (bill.note.isNotBlank()) { append(" · "); append(bill.note) }
                }
                Text(
                    sub, fontSize = 15.sp, color = sem.textSecondary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            // 图片缩略图（原版 39pt 圆角 6dp，间距 4dp）
            val imgs = bill.imagePath.split(",").filter { it.isNotBlank() }
            if (imgs.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    imgs.take(3).forEach { path -> ThumbImage(path) }
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                sign + symbol + Fmt.money(bill.amount, 2).removePrefix(symbol),
                fontSize = 20.sp, fontWeight = FontWeight.Medium, color = amountColor,
                maxLines = 1,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                if (bill.type == RecordType.TRANSFER) "转账"
                else vm.accountName(bill.accountId),
                fontSize = 15.sp, color = sem.textSecondary, maxLines = 1,
            )
        }
    }
}

@Composable
private fun ThumbImage(path: String) {
    val bmp = androidx.compose.runtime.remember(path) {
        runCatching {
            val f = File(path)
            if (f.exists()) android.graphics.BitmapFactory.decodeFile(path)?.asImageBitmap() else null
        }.getOrNull()
    }
    if (bmp != null) {
        Image(
            bitmap = bmp, contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(39.dp).clip(RoundedCornerShape(6.dp)),
        )
    } else {
        Box(
            Modifier.size(39.dp).clip(RoundedCornerShape(6.dp)).background(LocalIcoColors.current.cardBg2),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Image, null, tint = LocalIcoColors.current.textTertiary,
                modifier = Modifier.size(15.dp))
        }
    }
}

/** 日期分组标题：`09/08 星期五` …… `支出: ¥305.00 ⌄`（原版 15pt 灰） */
@Composable
fun IosDayHeader(
    dayLabel: String,
    expense: Double,
    income: Double,
    symbol: String,
    collapsed: Boolean,
    onToggle: () -> Unit,
) {
    val sem = LocalIcoColors.current
    Row(
        Modifier.fillMaxWidth().clickable { onToggle() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(dayLabel, fontSize = 15.sp, color = sem.textSecondary, fontWeight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        if (expense > 0) {
            Text("支出: ${symbol}${Fmt.money(expense, 2)}", fontSize = 14.sp, color = sem.textSecondary)
        }
        if (income > 0) {
            Spacer(Modifier.width(8.dp))
            Text("收入: ${symbol}${Fmt.money(income, 2)}", fontSize = 14.sp, color = sem.textSecondary)
        }
        Spacer(Modifier.width(3.dp))
        Icon(
            if (collapsed) Icons.Outlined.ExpandMore else Icons.Outlined.ExpandLess,
            null, tint = sem.textSecondary, modifier = Modifier.size(16.dp),
        )
    }
}
