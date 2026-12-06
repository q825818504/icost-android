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
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
 * 资产页 —— 照 App Store 截图 3：
 * [+] 资产 [头像]
 * ┌ 净资产 👁 / ¥39,837.00 / 总资产 · 总负债 ┐
 * 资金账户            余额: ¥42,458.00 ⌄
 *   [卡片] 支付宝  支付宝          ¥924.00
 * 信用账户            欠款: ¥2,721.00 ⌄
 *   [卡片] 中信银行 625X…  [信用卡]1天后出账   -¥2,721.00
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
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 40.dp),
    ) {
        // 顶部
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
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
                Spacer(Modifier.width(10.dp))
                Text("资产", fontSize = 28.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp)
                Spacer(Modifier.weight(1f))
                IosAvatar(30) { onOpenAccounts() }
            }
        }

        // 净资产卡
        item {
            Column(
                Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp)).background(sem.cardBg2)
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("净资产", fontSize = 12.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(5.dp))
                    Icon(
                        if (hideAmount) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        null, tint = sem.textSecondary,
                        modifier = Modifier.size(13.dp).clickable { hideAmount = !hideAmount },
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    amount(totalAsset - totalDebt),
                    fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp,
                )
                Spacer(Modifier.height(8.dp))
                Row {
                    Text("总资产", fontSize = 12.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(4.dp))
                    Text(amount(totalAsset), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(16.dp))
                    Text("总负债", fontSize = 12.sp, color = sem.textSecondary)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        amount(totalDebt), fontSize = 12.sp, fontWeight = FontWeight.Medium,
                        color = if (totalDebt > 0) sem.expense else sem.textPrimary,
                    )
                }
            }
        }

        // 资金账户
        if (fundAccounts.isNotEmpty()) {
            item {
                GroupHeader(
                    title = "资金账户",
                    trailing = "余额: " + amount(fundAccounts.sumOf { it.balance }),
                    expanded = fundOpen,
                ) { fundOpen = !fundOpen }
            }
            if (fundOpen) {
                fundAccounts.forEach { a ->
                    item(key = "f${a.id}") { AccountCard(vm, a, amount(a.balance)) { onOpenAccounts() } }
                }
            }
        }

        // 信用账户
        if (creditAccounts.isNotEmpty()) {
            item {
                GroupHeader(
                    title = "信用账户",
                    trailing = "欠款: " + amount(totalDebt),
                    expanded = creditOpen,
                ) { creditOpen = !creditOpen }
            }
            if (creditOpen) {
                creditAccounts.forEach { a ->
                    item(key = "c${a.id}") {
                        AccountCard(
                            vm, a, amount(a.balance),
                            sub3 = creditSub(a),
                            footer = if (a.creditLimit > 0)
                                "可用额度: " + amount(a.creditLimit + a.balance) else "",
                        ) { onOpenAccounts() }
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

private fun creditSub(a: Account): String {
    if (a.creditLimit <= 0) return ""
    val day = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH)
    val billDay = 1
    val days = if (day < billDay) billDay - day else 31 - day + billDay
    return "1天后出账".replace("1", days.toString())
}

@Composable
private fun GroupHeader(title: String, trailing: String, expanded: Boolean, onClick: () -> Unit) {
    val sem = LocalIcoColors.current
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        Text(trailing, fontSize = 11.sp, color = sem.textSecondary)
        Spacer(Modifier.width(2.dp))
        Icon(Icons.Outlined.KeyboardArrowDown, null, tint = sem.textTertiary,
            modifier = Modifier.size(15.dp))
    }
}

@Composable
private fun AccountCard(
    vm: AppVm,
    a: Account,
    amountText: String,
    sub3: String = "",
    footer: String = "",
    onClick: () -> Unit,
) {
    val sem = LocalIcoColors.current
    val color = runCatching { Color(android.graphics.Color.parseColor(a.colorHex)) }
        .getOrDefault(MaterialTheme.colorScheme.primary)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp)).background(sem.cardBg)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IosCircleIcon(IconLib.forKey(a.iconKey), color, 38)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(a.name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                if (a.bank.isNotBlank()) {
                    Text(a.bank, fontSize = 11.sp, color = sem.textSecondary)
                }
                val line3 = when {
                    sub3.isNotBlank() -> sub3
                    a.type == AccountType.CREDIT -> "信用卡"
                    else -> a.type.label
                }
                if (line3.isNotBlank()) {
                    Text(line3, fontSize = 10.5.sp, color = sem.textSecondary)
                }
            }
            Text(
                amountText,
                fontSize = 15.sp, fontWeight = FontWeight.Medium,
                color = if (a.balance < 0) sem.textPrimary else sem.textPrimary,
            )
        }
        if (footer.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(footer, fontSize = 10.5.sp, color = sem.textSecondary)
            }
        }
    }
}
