package com.icost.android.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Bill
import com.icost.android.data.RecordType
import com.icost.android.ui.IconLib
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt

/** 单条账单行 */
@Composable
fun BillRow(
    vm: AppVm,
    bill: Bill,
    showDate: Boolean = false,
    onClick: () -> Unit = {},
) {
    val cat = vm.categoryById(bill.categoryId)
    val sem = LocalIcoColors.current
    val amountColor = when (bill.type) {
        RecordType.EXPENSE -> sem.expense
        RecordType.INCOME -> sem.income
        RecordType.TRANSFER -> sem.transfer
    }
    val sign = when (bill.type) {
        RecordType.EXPENSE -> "-"
        RecordType.INCOME -> "+"
        RecordType.TRANSFER -> ""
    }
    val title = when (bill.type) {
        RecordType.TRANSFER ->
            (vm.accountName(bill.accountId)) + " → " + vm.accountName(bill.toAccountId)
        else -> cat?.name ?: "未分类"
    }
    val sub = buildString {
        if (bill.type != RecordType.TRANSFER) {
            append(vm.accountName(bill.accountId))
        } else {
            append("转账")
        }
        if (bill.note.isNotBlank()) { append(" · "); append(bill.note) }
        val tags = vm.tagsOf(bill)
        if (tags.isNotEmpty()) { append(" · "); append(tags.joinToString(" ") { "#" + it.name }) }
    }

    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val colorHex = cat?.colorHex ?: "#FF8C42"
        val color = runCatching { androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(colorHex)) }
            .getOrDefault(sem.expense)
        if (bill.type == RecordType.TRANSFER) {
            IconBadge(IconLib.forKey("account_saving"), sem.transfer, 38, content = null)
        } else if (cat != null) {
            CategoryBadge(cat.iconKey, cat.colorHex, 40, useOriginalColor = cat.isColorIcon)
        } else {
            IconBadge(IconLib.forKey("other_more"), color, 38, content = null)
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false))
                if (bill.reimbursable) {
                    Spacer(Modifier.width(5.dp))
                    Text("待报销", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp))
                }
                if (bill.excludeFromBudget) {
                    Spacer(Modifier.width(5.dp))
                    Text("不计预算", fontSize = 10.sp, color = LocalIcoColors.current.textSecondary,
                        modifier = Modifier
                            .background(LocalIcoColors.current.divider, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp))
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                if (showDate) Fmt.friendlyDateTime(bill.date) + "  " + sub else sub,
                fontSize = 11.5.sp, color = LocalIcoColors.current.textSecondary, maxLines = 1,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                sign + Fmt.money(bill.amount, vm.settings.decimalDigits),
                fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = amountColor,
            )
            if (showDate) {
                Text(Fmt.timeLabel(bill.date), fontSize = 10.sp, color = LocalIcoColors.current.textSecondary)
            }
        }
    }
}
