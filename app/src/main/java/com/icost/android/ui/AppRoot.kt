package com.icost.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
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
import com.icost.android.ui.home.HomeScreen
import com.icost.android.ui.manage.AccountScreen
import com.icost.android.ui.manage.BudgetScreen
import com.icost.android.ui.manage.CategoryScreen
import com.icost.android.ui.manage.LedgerScreen
import com.icost.android.ui.manage.RecurringScreen
import com.icost.android.ui.manage.TagScreen
import com.icost.android.ui.record.RecordScreen
import com.icost.android.ui.savings.SavingsScreen
import com.icost.android.ui.settings.AboutScreen
import com.icost.android.ui.settings.ExportScreen
import com.icost.android.ui.settings.SettingsScreen
import com.icost.android.ui.stats.StatsScreen
import kotlinx.coroutines.launch

/** 主区域页面（从侧边抽屉进入） */
sealed interface Route {
    object Home : Route
    object Stats : Route
    object Assets : Route
    object Savings : Route
    object Budget : Route
    object Search : Route
}

/** 全屏覆盖层 */
sealed interface Layer {
    data class Record(val edit: Bill? = null) : Layer
    object Ledgers : Layer
    object Accounts : Layer
    object Categories : Layer
    object Tags : Layer
    object Recurring : Layer
    object Settings : Layer
    object Export : Layer
    object About : Layer
}

@Composable
fun AppRoot(vm: AppVm) {
    var unlocked by remember(vm.settings.pinHash) {
        mutableStateOf(vm.settings.pinHash.isBlank())
    }
    if (!unlocked) {
        LockScreen(vm) { unlocked = true }
        return
    }

    var route by remember { mutableStateOf<Route>(Route.Home) }
    var layer by remember { mutableStateOf<Layer?>(null) }
    var calendarOpen by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BackHandler(enabled = layer != null) { layer = null }
    BackHandler(enabled = layer == null && route != Route.Home) { route = Route.Home }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                vm = vm,
                current = route,
                onPick = { r ->
                    route = r
                    scope.launch { drawerState.close() }
                },
                onOpenLayer = { l ->
                    layer = l
                    scope.launch { drawerState.close() }
                },
            )
        },
    ) {
        Box(Modifier.fillMaxSize()) {
            when (route) {
                Route.Home -> HomeScreen(
                    vm = vm,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onOpenRecord = { layer = Layer.Record() },
                    onOpenSearch = { route = Route.Search },
                    onOpenCalendar = { calendarOpen = true },
                    onEditBill = { layer = Layer.Record(it) },
                )
                Route.Stats -> StatsScreen(vm, onBack = { route = Route.Home })
                Route.Assets -> AssetsScreen(
                    vm,
                    onBack = { route = Route.Home },
                    onOpenAccounts = { layer = Layer.Accounts },
                )
                Route.Savings -> SavingsScreen(vm, onBack = { route = Route.Home })
                Route.Budget -> BudgetScreen(vm, onBack = { route = Route.Home })
                Route.Search -> SearchScreen(
                    vm,
                    onBack = { route = Route.Home },
                    onEdit = { layer = Layer.Record(it) },
                )
            }
        }
    }

    if (calendarOpen) {
        CalendarSheet(vm, onClose = { calendarOpen = false })
    }

    when (val l = layer) {
        null -> Unit
        is Layer.Record -> RecordScreen(vm, l.edit, onClose = { layer = null })
        Layer.Ledgers -> LedgerScreen(vm, onClose = { layer = null })
        Layer.Accounts -> AccountScreen(vm, onClose = { layer = null })
        Layer.Categories -> CategoryScreen(vm, onClose = { layer = null })
        Layer.Tags -> TagScreen(vm, onClose = { layer = null })
        Layer.Recurring -> RecurringScreen(vm, onClose = { layer = null })
        Layer.Settings -> SettingsScreen(
            vm,
            onClose = { layer = null },
            onOpenExport = { layer = Layer.Export },
            onOpenAbout = { layer = Layer.About },
        )
        Layer.Export -> ExportScreen(vm, onClose = { layer = Layer.Settings })
        Layer.About -> AboutScreen(vm, onClose = { layer = Layer.Settings })
    }
}

@Composable
private fun DrawerContent(
    vm: AppVm,
    current: Route,
    onPick: (Route) -> Unit,
    onOpenLayer: (Layer) -> Unit,
) {
    val sem = com.icost.android.ui.theme.LocalIcoColors.current
    ModalDrawerSheet(
        drawerContainerColor = if (sem.isDark) Color(0xFF1C1C1E) else Color.White,
        modifier = Modifier.width(288.dp),
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 10.dp).verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(48.dp))
            // 账本切换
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
                    Text("共 ${vm.ledgers.size} 个账本", fontSize = 11.sp, color = sem.textSecondary)
                }
            }

            DrawerGroupTitle("记账")
            DrawerItem("账本明细", Icons.Outlined.Wallet, current == Route.Home) { onPick(Route.Home) }
            DrawerItem("统计", Icons.Outlined.ShowChart, current == Route.Stats) { onPick(Route.Stats) }
            DrawerItem("资产", Icons.Outlined.AccountBalanceWallet, current == Route.Assets) { onPick(Route.Assets) }
            DrawerItem("预算", Icons.Outlined.PieChart, current == Route.Budget) { onPick(Route.Budget) }
            DrawerItem("存钱计划", Icons.Outlined.Savings, current == Route.Savings) { onPick(Route.Savings) }
            DrawerItem("账单搜索", Icons.Outlined.Search, current == Route.Search) { onPick(Route.Search) }

            DrawerGroupTitle("管理")
            DrawerItem("账户管理", Icons.Outlined.AccountBalanceWallet, false) { onOpenLayer(Layer.Accounts) }
            DrawerItem("分类管理", Icons.Outlined.Category, false) { onOpenLayer(Layer.Categories) }
            DrawerItem("标签管理", Icons.Outlined.Label, false) { onOpenLayer(Layer.Tags) }
            DrawerItem("周期记账", Icons.Outlined.Repeat, false) { onOpenLayer(Layer.Recurring) }
            DrawerItem("账本管理", Icons.Outlined.MenuBook, false) { onOpenLayer(Layer.Ledgers) }

            DrawerGroupTitle("其他")
            DrawerItem("设置", Icons.Outlined.Settings, false) { onOpenLayer(Layer.Settings) }
            DrawerItem("关于", Icons.Outlined.Info, false) { onOpenLayer(Layer.About) }
            Spacer(Modifier.height(40.dp))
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
private fun DrawerItem(label: String, icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val sem = com.icost.android.ui.theme.LocalIcoColors.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(if (active) primary.copy(alpha = 0.12f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (active) primary else sem.textPrimary,
            modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            label, fontSize = 15.sp,
            color = if (active) primary else sem.textPrimary,
            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
            modifier = Modifier.weight(1f),
        )
        if (active) {
            Icon(Icons.Outlined.Check, null, tint = primary, modifier = Modifier.size(15.dp))
        }
    }
}
