package com.icost.android.ui.mine

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.ui.components.IosAvatar
import com.icost.android.ui.components.IosGroupCard
import com.icost.android.ui.components.IosDivider
import com.icost.android.ui.components.IosPill
import com.icost.android.ui.components.IosSectionHeader
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt

/** 「我的」Tab：数据概览 + 全部管理入口（iOS 设置页风格分组卡片） */
@Composable
fun MineHubScreen(
    vm: AppVm,
    onOpenBudgets: () -> Unit,
    onOpenSavings: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenTags: () -> Unit,
    onOpenRecurring: () -> Unit,
    onOpenLedgers: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val sem = LocalIcoColors.current
    val symbol = com.icost.android.ui.Currencies.symbol(vm.settings.currency)
    val billCount = vm.repo.bills(ledgerId = vm.currentLedger?.id ?: 0L).size

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // 顶部
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("我的", fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp)
                Spacer(Modifier.weight(1f))
                IosAvatar(30) { onOpenSettings() }
            }
        }

        // 概览卡
        item {
            Column(
                Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("数据概览", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    IosPill("全部功能已解锁", Color.White, filled = false, fontSize = 9)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "¥" + Fmt.money(vm.asset - vm.debt, 2),
                    color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp,
                )
                Text("净资产", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                Spacer(Modifier.height(12.dp))
                Row {
                    MiniStat("账单", "$billCount", Modifier.weight(1f))
                    MiniStat("账户", "${vm.accounts.size}", Modifier.weight(1f))
                    MiniStat("账本", "${vm.ledgers.size}", Modifier.weight(1f))
                    MiniStat("分类", "${vm.expenseCats.size}", Modifier.weight(1f))
                }
            }
        }

        item { IosSectionHeader("记账", showChevron = false) }
        item {
            Column(Modifier.padding(horizontal = 12.dp)) {
                IosGroupCard {
                    MenuRow("预算", "支出总预算与分类预算", Icons.Outlined.PieChart) { onOpenBudgets() }
                    IosDivider()
                    MenuRow("存钱计划", "定额 / 灵活存钱", Icons.Outlined.Savings) { onOpenSavings() }
                    IosDivider()
                    MenuRow("账单搜索", "多条件筛选", Icons.Outlined.Search) { onOpenSearch() }
                    IosDivider()
                    MenuRow("周期记账", "按日 / 周 / 月 / 年自动记账", Icons.Outlined.Repeat) { onOpenRecurring() }
                }
            }
        }

        item { IosSectionHeader("管理", showChevron = false) }
        item {
            Column(Modifier.padding(horizontal = 12.dp)) {
                IosGroupCard {
                    MenuRow("账户管理", "${vm.accounts.size} 个账户", Icons.Outlined.AccountBalanceWallet) { onOpenAccounts() }
                    IosDivider()
                    MenuRow("分类管理", "${vm.expenseCats.count { it.parentId == 0L }} 个一级分类", Icons.Outlined.Category) { onOpenCategories() }
                    IosDivider()
                    MenuRow("标签管理", "${vm.tags.size} 个标签", Icons.Outlined.Label) { onOpenTags() }
                    IosDivider()
                    MenuRow("账本管理", vm.currentLedger?.name ?: "账本", Icons.Outlined.MenuBook) { onOpenLedgers() }
                }
            }
        }

        item { IosSectionHeader("其他", showChevron = false) }
        item {
            Column(Modifier.padding(horizontal = 12.dp)) {
                IosGroupCard {
                    MenuRow("数据导出与备份", "CSV · JSON", Icons.Outlined.FileDownload) { onOpenExport() }
                    IosDivider()
                    MenuRow("设置", "主题 · 货币 · 应用锁", Icons.Outlined.Settings) { onOpenSettings() }
                    IosDivider()
                    MenuRow("关于 iCost", "v" + com.icost.android.BuildConfig.VERSION_NAME, Icons.Outlined.Info) { onOpenAbout() }
                }
            }
        }

        item {
            Spacer(Modifier.height(12.dp))
            Text(
                "本版本已移除全部付费限制：无内购、无订阅、无广告，所有功能免费使用。",
                fontSize = 11.sp, color = sem.textSecondary,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            )
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
    }
}

@Composable
private fun MenuRow(title: String, sub: String, icon: ImageVector, onClick: () -> Unit) {
    val sem = LocalIcoColors.current
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 17.sp)
            Text(sub, fontSize = 13.sp, color = sem.textSecondary)
        }
        Icon(Icons.Outlined.ChevronRight, null, tint = sem.textTertiary,
            modifier = Modifier.size(16.dp))
    }
}
