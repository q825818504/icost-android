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
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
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
 * 资产页 —— 严格对照 App Store 截图 3（920×1518 实测）：
 *
 *   ⊕(蓝)  资产                                [头像]
 *   ┌──────────────────────────────────────┐
 *   │ 净资产 👁                              │  白色卡片 r=12
 *   │ ¥39,837.00            36sp Bold       │
 *   │ 总资产 ¥42,558.00   总负债 ¥2,721.00   │  17sp 灰
 *   └──────────────────────────────────────┘
 *   资金账户                      余额: ¥42,458.00 ⌄   18sp Bold / 15sp 灰
 *   ┌──────────────────────────────────────┐
 *   │ ◉ 支付宝                     ¥924.00 │  ← 一整张卡片
 *   │    支付宝                             │
 *   ├──────────────────────────────────────┤  ← 内部分隔线（左缩进 60）
 *   │ ◉ 招商银行                ¥39,334.00 │
 *   │    622X XXXX XXXX XX88                │
 *   │    储蓄卡                              │
 *   └──────────────────────────────────────┘
 */
@Composable
fun AssetsScreen(
    vm: AppVm,
    onOpenAccounts: () -> Unit,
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
    val totalAsset = fundAccounts.sumOf { it.balance }
    val totalDebt = kotlin.math.abs(creditAccounts.sumOf { it.balance })

    fun amount(v: Double): String =
        if (hideAmount) "****" else symbol + Fmt.money(v, 2)

    LazyColumn(
        Modifier.fillMaxSize().background(sem.pageBg).statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        // ---------- 顶部 ----------
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(28.dp).clip(CircleShape)
                        .background(Color(0xFF007AFF))
                        .clickable { onOpenAccounts() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Add, "添加账户", tint = Color.White,
                        modifier = Modifier.size(19.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text("资产", fontSize = 30.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.6).sp, color = sem.textPrimary)
                Spacer(Modifier.weight(1f))
                IosAvatar(32) { onOpenAccounts() }
            }
            Spacer(Modifier.height(8.dp))
        }

        // ---------- 净资产卡 ----------
        item {
            Column(
                Modifier.padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(sem.cardBg)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("净资产", fontSize = 17.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        if (hideAmount) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        "隐藏金额",
                        tint = sem.textSecondary,
                        modifier = Modifier.size(18.dp)
                            .clickable { hideAmount = !hideAmount },
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    amount(totalAsset - totalDebt),
                    fontSize = 36.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.4).sp, color = sem.textPrimary,
                )
                Spacer(Modifier.height(10.dp))
                Row {
                    Text("总资产", fontSize = 17.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(6.dp))
                    Text(amount(totalAsset), fontSize = 17.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(20.dp))
                    Text("总负债", fontSize = 17.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(6.dp))
                    Text(amount(totalDebt), fontSize = 17.sp, color = sem.textSecondary)
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // ---------- 资金账户 ----------
        if (fundAccounts.isNotEmpty()) {
            item {
                GroupHeader(
                    title = "资金账户",
                    trailing = "余额: " + amount(fundAccounts.sumOf { it.balance }),
                    open = fundOpen,
                ) { fundOpen = !fundOpen }
            }
            if (fundOpen) {
                item {
                    Column(
                        Modifier.padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(sem.cardBg),
                    ) {
                        fundAccounts.forEachIndexed { i, a ->
                            AccountRow(a, amount(a.balance)) { onOpenAccounts() }
                            if (i < fundAccounts.size - 1) {
                                Box(
                                    Modifier.fillMaxWidth().padding(start = 62.dp)
                                        .height(0.6.dp).background(sem.divider)
                                )
                            }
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
                    trailing = "欠款: " + amount(totalDebt),
                    open = creditOpen,
                ) { creditOpen = !creditOpen }
            }
            if (creditOpen) {
                item {
                    Column(
                        Modifier.padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(sem.cardBg),
                    ) {
                        creditAccounts.forEachIndexed { i, a ->
                            CreditRow(vm, a, amount(a.balance), amount(
                                (a.creditLimit + a.balance).coerceAtLeast(0.0)
                            )) { onOpenAccounts() }
                            if (i < creditAccounts.size - 1) {
                                Box(
                                    Modifier.fillMaxWidth().padding(start = 62.dp)
                                        .height(0.6.dp).background(sem.divider)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 分组标题：左 18sp Bold，右 15sp 灰 + 折叠箭头 */
@Composable
private fun GroupHeader(
    title: String,
    trailing: String,
    open: Boolean,
    onToggle: () -> Unit,
) {
    val sem = LocalIcoColors.current
    Row(
        Modifier.fillMaxWidth().clickable { onToggle() }
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = sem.textPrimary)
        Spacer(Modifier.weight(1f))
        Text(trailing, fontSize = 15.sp, color = sem.textSecondary)
        Spacer(Modifier.width(3.dp))
        Text(
            if (open) "⌄" else "›",
            fontSize = 15.sp, color = sem.textSecondary,
        )
    }
}

/** 资产账户行：图标 40 + 名称/副标题（多行）+ 右侧金额（垂直居中） */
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
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosCircleIcon(IconLib.forKey(a.iconKey), color, 40)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                a.name, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = sem.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            if (a.bank.isNotBlank() && a.bank != a.name) {
                Text(a.bank, fontSize = 15.sp, color = sem.textSecondary, maxLines = 1)
            }
            if (a.type != AccountType.CASH && a.type != AccountType.EXTERNAL) {
                Text(a.type.label, fontSize = 14.sp, color = sem.textSecondary, maxLines = 1)
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            amountText, fontSize = 20.sp, fontWeight = FontWeight.Medium,
            color = sem.textPrimary, maxLines = 1,
        )
    }
}

/** 信用账户行：右侧金额 + 可用额度两行 */
@Composable
private fun CreditRow(
    vm: AppVm,
    a: Account,
    amountText: String,
    availableText: String,
    onClick: () -> Unit,
) {
    val sem = LocalIcoColors.current
    val color = com.icost.android.ui.theme.IcoPalette.of(a.colorHex)
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosCircleIcon(IconLib.forKey(a.iconKey), color, 40)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                a.name, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = sem.textPrimary, maxLines = 1,
            )
            if (a.bank.isNotBlank() && a.bank != a.name) {
                Text(a.bank, fontSize = 15.sp, color = sem.textSecondary, maxLines = 1)
            }
            Text(
                "[信用卡] " + settleHint(a),
                fontSize = 14.sp, color = sem.textSecondary, maxLines = 1,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                amountText, fontSize = 20.sp, fontWeight = FontWeight.Medium,
                color = sem.textPrimary, maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text("可用额度: " + availableText, fontSize = 14.sp, color = sem.textSecondary)
        }
    }
}

/** 距离账单日的提示，比如「1天后出账」 */
private fun settleHint(a: Account): String {
    val day = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH)
    val billDay = 1
    val days = if (day < billDay) billDay - day else 31 - day + billDay
    return "${days}天后出账"
}
