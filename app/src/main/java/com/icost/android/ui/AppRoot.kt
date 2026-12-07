package com.icost.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Bill
import com.icost.android.ui.assets.AssetsScreen
import com.icost.android.ui.bills.SearchScreen
import com.icost.android.ui.components.IosBottomBar
import com.icost.android.ui.components.IosTabItem
import com.icost.android.ui.home.HomeScreen
import com.icost.android.ui.manage.AccountScreen
import com.icost.android.ui.manage.AccountTemplateScreen
import com.icost.android.ui.manage.BudgetScreen
import com.icost.android.ui.manage.CategoryScreen
import com.icost.android.ui.manage.LedgerScreen
import com.icost.android.ui.manage.RecurringScreen
import com.icost.android.ui.manage.TagScreen
import com.icost.android.ui.mine.MineHubScreen
import com.icost.android.ui.record.RecordScreen
import com.icost.android.ui.savings.SavingsScreen
import com.icost.android.ui.settings.AboutScreen
import com.icost.android.ui.settings.IconGalleryScreen
import com.icost.android.ui.settings.ExportScreen
import com.icost.android.ui.settings.SettingsScreen
import com.icost.android.ui.stats.StatsScreen
import kotlinx.coroutines.launch

/** 全屏覆盖层（从各 Tab 或抽屉进入） */
sealed interface Layer {
    data class Record(val edit: Bill? = null) : Layer
    object Budgets : Layer
    object Savings : Layer
    object Search : Layer
    object Ledgers : Layer
    object Accounts : Layer
    object AccountTemplates : Layer
    object Categories : Layer
    object Tags : Layer
    object Recurring : Layer
    object Settings : Layer
    object Export : Layer
    object About : Layer
    object Mine : Layer
    object IconGallery : Layer
}

// 原版只有三个 tab：账本 / 资产 / 统计（「我的」内容收进左上角抽屉）
private val mainTabs = listOf(
    IosTabItem("ledger", "账本", Icons.Outlined.Article),
    IosTabItem("asset", "资产", Icons.Outlined.AccountBalanceWallet),
    IosTabItem("stats", "统计", Icons.Outlined.ShowChart),
)

@Composable
fun AppRoot(vm: AppVm) {
    var unlocked by remember(vm.settings.pinHash) {
        mutableStateOf(vm.settings.pinHash.isBlank())
    }
    if (!unlocked) {
        LockScreen(vm) { unlocked = true }
        return
    }

    var tab by remember { mutableStateOf(0) }
    var layer by remember { mutableStateOf<Layer?>(null) }
    var calendarOpen by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BackHandler(enabled = layer != null) { layer = null }
    BackHandler(enabled = layer == null && tab != 0) { tab = 0 }
    BackHandler(enabled = layer == null && tab == 0 && calendarOpen) { calendarOpen = false }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                vm = vm,
                onPickTab = { i -> tab = i; scope.launch { drawerState.close() } },
                onOpenLayer = { l -> layer = l; scope.launch { drawerState.close() } },
            )
        },
    ) {
        Scaffold(
            containerColor = com.icost.android.ui.theme.LocalIcoColors.current.pageBg,
            bottomBar = {
                IosBottomBar(mainTabs, tab) { tab = it }
            },
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) {
                when (tab) {
                    0 -> HomeScreen(
                        vm = vm,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onOpenRecord = { layer = Layer.Record() },
                        onOpenSearch = { layer = Layer.Search },
                        onOpenCalendar = { calendarOpen = true },
                        onEditBill = { layer = Layer.Record(it) },
                    )
                    1 -> AssetsScreen(
                        vm,
                        onOpenAccounts = { layer = Layer.AccountTemplates },
                        onOpenMore = { layer = Layer.Mine },
                    )
                    else -> StatsScreen(vm)
                }
            }
        }
    }

    if (calendarOpen) {
        CalendarSheet(vm, onClose = { calendarOpen = false })
    }

    when (val l = layer) {
        null -> Unit
        is Layer.Record -> RecordScreen(vm, l.edit, onClose = { layer = null })
        Layer.Budgets -> BudgetScreen(vm, onBack = { layer = null })
        Layer.Savings -> SavingsScreen(vm, onBack = { layer = null })
        Layer.Search -> SearchScreen(vm, onBack = { layer = null }, onEdit = { layer = Layer.Record(it) })
        Layer.Ledgers -> LedgerScreen(vm, onClose = { layer = null })
        Layer.Accounts -> AccountScreen(vm, onClose = { layer = null })
        Layer.AccountTemplates -> AccountTemplateScreen(
            vm,
            onCreated = { layer = null },
            onClose = { layer = null },
        )
        Layer.Categories -> CategoryScreen(vm, onClose = { layer = null })
        Layer.Tags -> TagScreen(vm, onClose = { layer = null })
        Layer.Recurring -> RecurringScreen(vm, onClose = { layer = null })
        Layer.Settings -> SettingsScreen(
            vm,
            onClose = { layer = null },
            onOpenExport = { layer = Layer.Export },
            onOpenAbout = { layer = Layer.About },
            onOpenIcons = { layer = Layer.IconGallery },
        )
        Layer.Export -> ExportScreen(vm, onClose = { layer = Layer.Settings })
        Layer.About -> AboutScreen(vm, onClose = { layer = Layer.Settings })
        Layer.IconGallery -> IconGalleryScreen(onClose = { layer = Layer.Settings })
        Layer.Mine -> MineHubScreen(
            vm = vm,
            onOpenBudgets = { layer = Layer.Budgets },
            onOpenSavings = { layer = Layer.Savings },
            onOpenSearch = { layer = Layer.Search },
            onOpenAccounts = { layer = Layer.Accounts },
            onOpenCategories = { layer = Layer.Categories },
            onOpenTags = { layer = Layer.Tags },
            onOpenRecurring = { layer = Layer.Recurring },
            onOpenLedgers = { layer = Layer.Ledgers },
            onOpenExport = { layer = Layer.Export },
            onOpenSettings = { layer = Layer.Settings },
            onOpenAbout = { layer = Layer.About },
        )
    }
}

@Composable
private fun DrawerContent(
    vm: AppVm,
    onPickTab: (Int) -> Unit,
    onOpenLayer: (Layer) -> Unit,
) {
    val sem = com.icost.android.ui.theme.LocalIcoColors.current
    ModalDrawerSheet(
        drawerContainerColor = if (sem.isDark) Color(0xFF1C1C1E) else Color.White,
        modifier = Modifier.width(286.dp),
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 10.dp).verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(46.dp))
            // 当前账本卡片
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenLayer(Layer.Ledgers) }
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(36.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.MenuBook, null, tint = Color.White,
                        modifier = Modifier.size(19.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(vm.currentLedger?.name ?: "账本", fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold)
                    Text("${vm.ledgers.size} 个账本 · 点击切换", fontSize = 11.sp,
                        color = sem.textSecondary)
                }
            }

            // 账本列表（直接切换）
            vm.ledgers.forEach { l ->
                val on = l.id == vm.currentLedger?.id
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp))
                        .background(if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f) else Color.Transparent)
                        .clickable { vm.setLedger(l.id); onOpenLayer(Layer.Ledgers) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(6.dp).clip(CircleShape)
                            .background(if (on) MaterialTheme.colorScheme.primary else sem.textTertiary)
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        l.name, fontSize = 14.sp, modifier = Modifier.weight(1f),
                        color = if (on) MaterialTheme.colorScheme.primary else sem.textPrimary,
                    )
                    if (on) Icon(Icons.Outlined.Check, null,
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                }
            }

            DrawerGroupTitle("主要板块")
            DrawerItem("账本", Icons.Outlined.Article) { onPickTab(0) }
            DrawerItem("资产", Icons.Outlined.AccountBalanceWallet) { onPickTab(1) }
            DrawerItem("统计", Icons.Outlined.ShowChart) { onPickTab(2) }
            DrawerItem("我的", Icons.Outlined.Person) { onOpenLayer(Layer.Mine) }

            DrawerGroupTitle("更多功能")
            DrawerItem("预算", Icons.Outlined.PieChart) { onOpenLayer(Layer.Budgets) }
            DrawerItem("存钱计划", Icons.Outlined.Savings) { onOpenLayer(Layer.Savings) }
            DrawerItem("账单搜索", Icons.Outlined.Search) { onOpenLayer(Layer.Search) }
            DrawerItem("账户管理", Icons.Outlined.AccountBalanceWallet) { onOpenLayer(Layer.Accounts) }
            DrawerItem("分类管理", Icons.Outlined.Category) { onOpenLayer(Layer.Categories) }
            DrawerItem("标签管理", Icons.Outlined.Label) { onOpenLayer(Layer.Tags) }
            DrawerItem("周期记账", Icons.Outlined.Repeat) { onOpenLayer(Layer.Recurring) }
            DrawerItem("设置", Icons.Outlined.Settings) { onOpenLayer(Layer.Settings) }
            DrawerItem("关于", Icons.Outlined.Info) { onOpenLayer(Layer.About) }
            Spacer(Modifier.height(36.dp))
        }
    }
}

@Composable
private fun DrawerGroupTitle(text: String) {
    Text(
        text, fontSize = 11.sp,
        color = com.icost.android.ui.theme.LocalIcoColors.current.textSecondary,
        modifier = Modifier.padding(start = 12.dp, top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun DrawerItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    val sem = com.icost.android.ui.theme.LocalIcoColors.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = sem.textPrimary, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 15.sp, color = sem.textPrimary)
    }
}
