package com.icost.android.ui.manage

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.icost.android.data.Budget
import com.icost.android.data.Category
import com.icost.android.data.RecordType
import com.icost.android.ui.Currencies
import com.icost.android.ui.IconLib
import com.icost.android.ui.components.IosBackTitle
import com.icost.android.ui.components.IosCircleIcon
import com.icost.android.ui.components.IosProgress
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt

/**
 * 预算页 —— 照 App Store 截图 6：
 * < 账本        月 ▾            更多
 * ┌ 2023年09月 ⌄        设为默认  合计预算 ┐
 * │ 支出总预算                            │
 * │ ¥3,500.00 ✏                          │
 * │ 已用 ¥1,863.00      可用 ¥1,637.00    │
 * └──────────────────────────────────────┘
 * ┌ [icon] 餐饮 26%          剩余 1,477.00 › ┐
 * │ [██████              ]                  │
 * │ 预算 2,000.00 | 支出 523.00             │
 * └─────────────────────────────────────────┘
 */
@Composable
fun BudgetScreen(vm: AppVm, onBack: () -> Unit) {
    val sem = LocalIcoColors.current
    val symbol = Currencies.symbol(vm.settings.currency)
    val lid = vm.currentLedger?.id ?: 0L
    val (from, to) = Fmt.monthRangeOf(System.currentTimeMillis())

    val totalBudget = vm.budgets.firstOrNull { it.categoryId == 0L }?.amount ?: 0.0
    val spentAll = vm.repo.budgetSpent(lid, from, to, 0L)

    val topCats = vm.topCategories(RecordType.EXPENSE)
    val catBudgetMap = vm.budgets.filter { it.categoryId != 0L }.associateBy { it.categoryId }

    var editingTotal by remember { mutableStateOf(false) }
    var editingCat by remember { mutableStateOf<Category?>(null) }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 40.dp),
    ) {
        // 顶部栏
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IosBackTitle("账本", onBack)
                Spacer(Modifier.weight(1f))
                Row(
                    Modifier.clip(RoundedCornerShape(8.dp)).background(sem.cardBg2)
                        .clickable { }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("月", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Icon(Icons.Outlined.KeyboardArrowDown, null, tint = sem.textSecondary,
                        modifier = Modifier.size(14.dp))
                }
                Spacer(Modifier.weight(1f))
                Text("更多", fontSize = 15.sp, color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { })
            }
        }

        // 总预算卡
        item {
            Column(
                Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp)).background(sem.cardBg2)
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Fmt.yearMonth2(System.currentTimeMillis()) + " ⌄",
                        fontSize = 11.sp, color = sem.textSecondary)
                    Spacer(Modifier.weight(1f))
                    Text("设为默认", fontSize = 11.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(10.dp))
                    Text("合计预算", fontSize = 11.sp, color = sem.textSecondary)
                }
                Spacer(Modifier.height(8.dp))
                Text("支出总预算", fontSize = 11.sp, color = sem.textSecondary)
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (totalBudget > 0) symbol + Fmt.money(totalBudget, 2) else "未设置",
                        fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp,
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Outlined.Edit, "修改", tint = sem.textSecondary,
                        modifier = Modifier.size(15.dp).clickable { editingTotal = true })
                }
                Spacer(Modifier.height(8.dp))
                Row {
                    Text("已用", fontSize = 11.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(4.dp))
                    Text(symbol + Fmt.money(spentAll, 2), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(18.dp))
                    Text("可用", fontSize = 11.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        symbol + Fmt.money((totalBudget - spentAll).coerceAtLeast(0.0), 2),
                        fontSize = 11.sp, fontWeight = FontWeight.Medium,
                        color = if (spentAll > totalBudget) sem.expense else sem.textPrimary,
                    )
                }
            }
        }

        // 分类预算
        topCats.forEach { cat ->
            item(key = cat.id) {
                val b = catBudgetMap[cat.id]
                val amount = b?.amount ?: 0.0
                val spent = vm.repo.budgetSpent(lid, from, to, cat.id)
                val ratio = if (amount > 0) (spent / amount).toFloat().coerceIn(0f, 1f) else 0f
                val color = runCatching { Color(android.graphics.Color.parseColor(cat.colorHex)) }
                    .getOrDefault(MaterialTheme.colorScheme.primary)
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp)).background(sem.cardBg)
                        .clickable { editingCat = cat }
                        .padding(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IosCircleIcon(IconLib.forKey(cat.iconKey), color, 32)
                        Spacer(Modifier.width(9.dp))
                        Text(cat.name, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        if (amount > 0) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${(ratio * 100).toInt()}%",
                                fontSize = 12.sp, fontWeight = FontWeight.Medium,
                                color = Color(0xFFFF9500),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            if (amount > 0) "剩余 " + Fmt.money((amount - spent).coerceAtLeast(0.0), 2)
                            else "剩余 0.00",
                            fontSize = 11.sp, color = sem.textSecondary,
                        )
                        Icon(Icons.Outlined.ChevronRight, null, tint = sem.textTertiary,
                            modifier = Modifier.size(15.dp))
                    }
                    Spacer(Modifier.height(7.dp))
                    IosProgress(ratio, if (spent > amount && amount > 0) sem.expense else Color(0xFFFF9500), 5)
                    Spacer(Modifier.height(6.dp))
                    Row {
                        Text("预算", fontSize = 10.5.sp, color = sem.textSecondary)
                        Spacer(Modifier.width(3.dp))
                        Text(
                            if (amount > 0) Fmt.money(amount, 2) else "未设置",
                            fontSize = 10.5.sp, color = sem.textSecondary,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("支出", fontSize = 10.5.sp, color = sem.textSecondary)
                        Spacer(Modifier.width(3.dp))
                        Text(Fmt.money(spent, 2), fontSize = 10.5.sp, color = sem.textSecondary)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(20.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                IosBackTitle("返回账本", onBack)
            }
        }
    }

    if (editingTotal) {
        BudgetEditDialog(
            title = "支出总预算",
            initial = totalBudget,
            onCancel = { editingTotal = false },
            onSave = { v ->
                vm.saveBudget(
                    (vm.budgets.firstOrNull { it.categoryId == 0L } ?: Budget(ledgerId = lid))
                        .copy(ledgerId = lid, categoryId = 0L, amount = v)
                )
                editingTotal = false
            },
        )
    }
    editingCat?.let { cat ->
        BudgetEditDialog(
            title = "${cat.name} 预算",
            initial = catBudgetMap[cat.id]?.amount ?: 0.0,
            onCancel = { editingCat = null },
            onSave = { v ->
                vm.saveBudget(
                    (catBudgetMap[cat.id] ?: Budget(ledgerId = lid, categoryId = cat.id))
                        .copy(ledgerId = lid, categoryId = cat.id, amount = v)
                )
                editingCat = null
            },
        )
    }
}

@Composable
private fun BudgetEditDialog(
    title: String,
    initial: Double,
    onCancel: () -> Unit,
    onSave: (Double) -> Unit,
) {
    var text by remember { mutableStateOf(if (initial > 0) initial.toString() else "") }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(title, fontSize = 16.sp) },
        text = {
            OutlinedTextField(
                value = text, onValueChange = { text = it },
                label = { Text("预算金额") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(text.toDoubleOrNull() ?: 0.0) }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("取消") } },
    )
}
