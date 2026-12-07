package com.icost.android.ui.assets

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
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Account
import com.icost.android.data.AccountType
import com.icost.android.ui.Currencies
import com.icost.android.ui.IconLib
import com.icost.android.ui.components.IosAvatar
import com.icost.android.ui.components.IosCircleIcon
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt

/**
 * 资产页 —— 按用户提供的真机截图（1290×2796）逐条对齐：
 *
 *  ⊕            ⋯  [头像]
 *  资产
 *  ┌────────────────────────────┐
 *  │ 净资产 👁                    │
 *  │ -¥5,730.48                 │
 *  │ 总资产 ¥2,691.50  总负债 ¥8,421.98 │
 *  └────────────────────────────┘
 *  ┌──────────┐ ┌──────────┐
 *  │↓ 总借入   │ │↑ 总借出   │
 *  │¥5,235.86 │ │¥0.00     │
 *  └──────────┘ └──────────┘
 *  资金账户 (4)        余额: ¥2,691.50 ⌄
 *  ┌────────────────────────────┐
 *  │ ◉ 微信余额          ¥651.32 │
 *  │   微信钱包                  │
 *  ├────────────────────────────┤
 *  │ ◉ 零钱通 [不计入]  ¥1,200.19│
 *  └────────────────────────────┘
 *  信用账户 (5)        欠款: ¥3,186.12 ⌄
 *  ┌────────────────────────────┐
 *  │ ◉ 花呗            -¥2,475.79│
 *  │   [蚂蚁花呗] 18天后还款       │
 *  │                可用额度: ¥5,524.21 │
 *  └────────────────────────────┘
 */
@Composable
fun AssetsScreen(
    vm: AppVm,
    onOpenAccounts: () -> Unit,
    onOpenMore: () -> Unit = {},
) {
    val sem = LocalIcoColors.current
    val symbol = Currencies.symbol(vm.settings.currency)
    var hideAmount by remember { mutableStateOf(false) }
    var fundOpen by remember { mutableStateOf(true) }
    var creditOpen by remember { mutableStateOf(true) }

    val fundAccounts = vm.accounts.filter {
        it.includeInAssets && it.type != AccountType.CREDIT && it.type != AccountType.DEBT
    }
    val creditAccounts = vm.accounts.filter {
        it.type == AccountType.CREDIT || it.type == AccountType.DEBT
    }
    val debtAccounts = vm.accounts.filter { it.type == AccountType.DEBT }
    val totalAsset = fundAccounts.sumOf { it.balance }
    val totalDebt = kotlin.math.abs(creditAccounts.sumOf { it.balance })
    val borrowIn = kotlin.math.abs(debtAccounts.sumOf { it.balance })
    val borrowOut = 0.0

    fun amount(v: Double): String =
        if (hideAmount) "****" else symbol + Fmt.money(v, 2)

    LazyColumn(
        Modifier.fillMaxSize().background(sem.pageBg).statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // ---------- 顶部 ----------
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(26.dp).clip(CircleShape)
                        .background(Color(0xFF0A84FF))
                        .clickable { onOpenAccounts() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Add, "添加账户", tint = Color.White,
                        modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.size(26.dp).clip(CircleShape)
                        .background(Color(0xFF0A84FF))
                        .clickable { onOpenMore() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.MoreHoriz, "更多", tint = Color.White,
                        modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                IosAvatar(32) { onOpenMore() }
            }
        }
        item {
            Text(
                "资产", fontSize = 32.sp, fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp, color = sem.textPrimary,
                modifier = Modifier.padding(start = 16.dp, top = 6.dp, bottom = 6.dp),
            )
        }

        // ---------- 净资产卡 ----------
        item {
            Column(
                Modifier.padding(horizontal = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(sem.cardBg)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("净资产", fontSize = 17.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        if (hideAmount) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        "隐藏金额", tint = sem.textSecondary,
                        modifier = Modifier.size(18.dp).clickable { hideAmount = !hideAmount },
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    amount(totalAsset - totalDebt),
                    fontSize = 38.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.5).sp, color = sem.textPrimary,
                )
                Spacer(Modifier.height(10.dp))
                Row {
                    Text("总资产", fontSize = 15.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(6.dp))
                    Text(amount(totalAsset), fontSize = 15.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(18.dp))
                    Text("总负债", fontSize = 15.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(6.dp))
                    Text(amount(totalDebt), fontSize = 15.sp, color = sem.textSecondary)
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        // ---------- 总借入 / 总借出 ----------
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BorrowCard(
                    label = "总借入",
                    value = amount(borrowIn),
                    up = false,
                    modifier = Modifier.weight(1f),
                )
                BorrowCard(
                    label = "总借出",
                    value = amount(borrowOut),
                    up = true,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(14.dp))
        }

        // ---------- 资金账户 ----------
        if (fundAccounts.isNotEmpty()) {
            item {
                GroupHeader(
                    title = "资金账户",
                    count = fundAccounts.size,
                    trailing = "余额: " + amount(fundAccounts.sumOf { it.balance }),
                    open = fundOpen,
                ) { fundOpen = !fundOpen }
            }
            if (fundOpen) {
                item {
                    Column(
                        Modifier.padding(horizontal = 12.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(sem.cardBg),
                    ) {
                        fundAccounts.forEachIndexed { i, a ->
                            AccountRow(a, amount(a.balance)) { onOpenAccounts() }
                            if (i < fundAccounts.size - 1) DividerRow()
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
        }

        // ---------- 信用账户 ----------
        if (creditAccounts.isNotEmpty()) {
            item {
                GroupHeader(
                    title = "信用账户",
                    count = creditAccounts.size,
                    trailing = "欠款: " + amount(totalDebt),
                    open = creditOpen,
                ) { creditOpen = !creditOpen }
            }
            if (creditOpen) {
                item {
                    Column(
                        Modifier.padding(horizontal = 12.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(sem.cardBg),
                    ) {
                        creditAccounts.forEachIndexed { i, a ->
                            CreditRow(
                                a, amount(a.balance),
                                amount((a.creditLimit + a.balance).coerceAtLeast(0.0)),
                            ) { onOpenAccounts() }
                            if (i < creditAccounts.size - 1) DividerRow()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DividerRow() {
    val sem = LocalIcoColors.current
    Box(
        Modifier.fillMaxWidth().padding(start = 66.dp).height(0.6.dp).background(sem.divider)
    )
}

/** 总借入 / 总借出：图标圆 + 标签 + 金额 */
@Composable
private fun BorrowCard(
    label: String,
    value: String,
    up: Boolean,
    modifier: Modifier = Modifier,
) {
    val sem = LocalIcoColors.current
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).background(sem.cardBg)
            .padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(30.dp).clip(CircleShape)
                    .background(if (up) Color(0xFF34C759) else sem.cardBg2),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (up) Icons.Outlined.ArrowUpward else Icons.Outlined.ArrowDownward,
                    null,
                    tint = if (up) Color.White else sem.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(label, fontSize = 15.sp, color = sem.textSecondary)
        }
        Spacer(Modifier.height(8.dp))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Medium, color = sem.textPrimary)
    }
}

/** 分组标题：`资金账户 (4)` + 右侧汇总 + 折叠箭头 */
@Composable
private fun GroupHeader(
    title: String,
    count: Int,
    trailing: String,
    open: Boolean,
    onToggle: () -> Unit,
) {
    val sem = LocalIcoColors.current
    Row(
        Modifier.fillMaxWidth().clickable { onToggle() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = sem.textPrimary)
        Spacer(Modifier.width(6.dp))
        Text("($count)", fontSize = 16.sp, color = sem.textSecondary)
        Spacer(Modifier.weight(1f))
        Text(trailing, fontSize = 15.sp, color = sem.textSecondary)
        Spacer(Modifier.width(4.dp))
        Text(if (open) "⌄" else "›", fontSize = 15.sp, color = sem.textSecondary)
    }
}

/** 资产账户行 */
@Composable
private fun AccountRow(
    a: Account,
    amountText: String,
    onClick: () -> Unit,
) {
    val sem = LocalIcoColors.current
    val color = com.icost.android.ui.theme.IcoPalette.of(a.colorHex)
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosCircleIcon(IconLib.forKey(a.iconKey), color, 42)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    a.name, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    color = sem.textPrimary, maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (!a.includeInAssets) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier.clip(RoundedCornerShape(4.dp)).background(sem.cardBg2)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text("不计入", fontSize = 12.sp, color = sem.textSecondary)
                    }
                }
            }
            if (a.bank.isNotBlank() && a.bank != a.name) {
                Text(a.bank, fontSize = 15.sp, color = sem.textSecondary, maxLines = 1)
            } else if (a.type != AccountType.CASH) {
                Text(a.type.label, fontSize = 15.sp, color = sem.textSecondary, maxLines = 1)
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(amountText, fontSize = 20.sp, fontWeight = FontWeight.Medium, color = sem.textPrimary)
    }
}

/** 信用账户行：右侧金额 + 可用额度两行 */
@Composable
private fun CreditRow(
    a: Account,
    amountText: String,
    availableText: String,
    onClick: () -> Unit,
) {
    val sem = LocalIcoColors.current
    val color = com.icost.android.ui.theme.IcoPalette.of(a.colorHex)
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosCircleIcon(IconLib.forKey(a.iconKey), color, 42)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                a.name, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = sem.textPrimary, maxLines = 1,
            )
            Text(
                (if (a.bank.isNotBlank()) "[" + a.bank + "] " else "") + settleHint(a),
                fontSize = 15.sp, color = sem.textSecondary, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                amountText, fontSize = 20.sp, fontWeight = FontWeight.Medium,
                color = if (a.balance < 0) sem.textPrimary else sem.textPrimary,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text("可用额度: " + availableText, fontSize = 14.sp, color = sem.textSecondary)
        }
    }
}

/** 「N天后还款」 */
private fun settleHint(a: Account): String {
    val day = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH)
    val billDay = 1
    val days = if (day < billDay) billDay - day else 31 - day + billDay
    return "${days}天后还款"
}
