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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Account
import com.icost.android.data.AccountType
import com.icost.android.ui.IconLib
import com.icost.android.ui.components.IcoTopBar
import com.icost.android.ui.components.IosCircleIcon
import com.icost.android.ui.theme.LocalIcoColors

/** 账户模板（对应原版「选择类型」页里的预设账户） */
data class AccountTemplate(
    val name: String,
    val type: AccountType,
    val color: String,
    val icon: String,
    val credit: Boolean = false,
    val bank: String = "",
    val creditLimit: Double = 0.0,
)

/**
 * 选择类型 —— 对照真机截图：
 *   < 资产        选择类型
 *   资金账户                       ⌄
 *   ┌──────────────────────────┐
 *   │ ◉ 现金钱包            ›   │
 *   │ ◉ 储蓄卡              ›   │
 *   │ ◉ 支付宝              ›   │
 *   └──────────────────────────┘
 *   信用账户                       ⌄
 */
@Composable
fun AccountTemplateScreen(
    vm: AppVm,
    onCreated: () -> Unit,
    onClose: () -> Unit,
) {
    val sem = LocalIcoColors.current

    val fundTemplates = listOf(
        AccountTemplate("现金钱包", AccountType.CASH, "#F6AA51", "account_cash"),
        AccountTemplate("储蓄卡", AccountType.SAVING, "#F6AA51", "account_saving"),
        AccountTemplate("支付宝", AccountType.SAVING, "#1677FF", "account_saving", bank = "支付宝"),
        AccountTemplate("余额宝", AccountType.INVEST, "#FF6B3D", "finance_invest", bank = "余额宝"),
        AccountTemplate("余利宝", AccountType.INVEST, "#1E88E5", "finance_invest", bank = "余利宝"),
        AccountTemplate("小荷包", AccountType.INVEST, "#F56C2D", "finance_save", bank = "小荷包"),
        AccountTemplate("蚂蚁财富", AccountType.INVEST, "#1677FF", "finance_invest", bank = "蚂蚁财富"),
        AccountTemplate("微信钱包", AccountType.SAVING, "#07C160", "account_saving", bank = "微信钱包"),
        AccountTemplate("微信零钱通", AccountType.INVEST, "#FAC74E", "finance_save", bank = "微信零钱通"),
        AccountTemplate("腾讯理财通", AccountType.INVEST, "#1E88E5", "finance_invest", bank = "腾讯理财通"),
        AccountTemplate("QQ钱包", AccountType.SAVING, "#111111", "account_saving", bank = "QQ钱包"),
        AccountTemplate("抖音钱包", AccountType.SAVING, "#161823", "account_saving", bank = "抖音钱包"),
        AccountTemplate("多多钱包", AccountType.SAVING, "#E02E24", "account_saving", bank = "多多钱包"),
    )

    val creditTemplates = listOf(
        AccountTemplate("花呗", AccountType.CREDIT, "#1677FF", "account_credit", credit = true, bank = "蚂蚁花呗"),
        AccountTemplate("京东白条", AccountType.CREDIT, "#E1251B", "account_credit", credit = true, bank = "京东金条"),
        AccountTemplate("招行信用卡", AccountType.CREDIT, "#E60012", "account_credit", credit = true, bank = "招商银行"),
        AccountTemplate("中信信用卡", AccountType.CREDIT, "#E60012", "account_credit", credit = true, bank = "中信银行"),
        AccountTemplate("工行信用卡", AccountType.CREDIT, "#C7000B", "account_credit", credit = true, bank = "工商银行"),
        AccountTemplate("美团月付", AccountType.CREDIT, "#FFD100", "account_credit", credit = true, bank = "美团月付"),
        AccountTemplate("抖音月付", AccountType.CREDIT, "#161823", "account_credit", credit = true, bank = "抖音月付"),
    )

    Scaffold(
        topBar = { IcoTopBar("选择类型", onClose) },
        containerColor = sem.pageBg,
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad).statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 30.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("资金账户", fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = sem.textPrimary)
                    Spacer(Modifier.weight(1f))
                    Text("⌄", fontSize = 15.sp, color = sem.textSecondary)
                }
            }
            item { TemplateGroup(fundTemplates) { tpl -> create(vm, tpl); onCreated() } }

            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("信用账户", fontSize = 18.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = sem.textPrimary)
                    Spacer(Modifier.weight(1f))
                    Text("⌄", fontSize = 15.sp, color = sem.textSecondary)
                }
            }
            item { TemplateGroup(creditTemplates) { tpl -> create(vm, tpl); onCreated() } }

            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("自定义", fontSize = 18.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = sem.textPrimary)
                }
            }
            item {
                TemplateGroup(
                    listOf(
                        AccountTemplate("自定义储蓄账户", AccountType.SAVING, "#5D6D7E", "account_saving"),
                        AccountTemplate("自定义信用卡", AccountType.CREDIT, "#F0604F", "account_credit", credit = true),
                        AccountTemplate("自定义投资账户", AccountType.INVEST, "#9B7EDE", "finance_invest"),
                        AccountTemplate("自定义负债账户", AccountType.DEBT, "#C97B63", "finance_loan"),
                        AccountTemplate("自定义外部账户", AccountType.EXTERNAL, "#708090", "account_external"),
                    )
                ) { tpl -> create(vm, tpl); onCreated() }
            }
        }
    }
}

private fun create(vm: AppVm, tpl: AccountTemplate) {
    vm.saveAccount(
        Account(
            name = tpl.name,
            type = tpl.type,
            bank = tpl.bank,
            colorHex = tpl.color,
            iconKey = tpl.icon,
            includeInAssets = tpl.type != AccountType.EXTERNAL,
        )
    )
}

@Composable
private fun TemplateGroup(items: List<AccountTemplate>, onPick: (AccountTemplate) -> Unit) {
    val sem = LocalIcoColors.current
    Column(
        Modifier.padding(horizontal = 12.dp).fillMaxWidth()
            .clip(RoundedCornerShape(14.dp)).background(sem.cardBg),
    ) {
        items.forEachIndexed { i, tpl ->
            Row(
                Modifier.fillMaxWidth().clickable { onPick(tpl) }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IosCircleIcon(
                    IconLib.forKey(tpl.icon),
                    com.icost.android.ui.theme.IcoPalette.of(tpl.color),
                    42,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    tpl.name, fontSize = 20.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = sem.textPrimary, modifier = Modifier.weight(1f),
                )
                Text("›", fontSize = 18.sp, color = sem.textSecondary)
            }
            if (i < items.size - 1) {
                Box(
                    Modifier.fillMaxWidth().padding(start = 68.dp)
                        .height(0.6.dp).background(sem.divider)
                )
            }
        }
    }
}
