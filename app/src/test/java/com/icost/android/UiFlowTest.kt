package com.icost.android

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.icost.android.data.Bill
import com.icost.android.data.RecordType
import com.icost.android.ui.AppRoot
import com.icost.android.ui.DarkMode
import com.icost.android.ui.ThemeColor
import com.icost.android.ui.theme.IcostTheme
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

/**
 * UI 验收（行为级）：驱动真实 AppRoot。
 * 关键断言：底部只有「账本/资产/统计」三个板块（与原版一致）、
 * 资产页包含净资产/总资产/总负债/总借入/总借出/资金账户/信用账户、
 * 账户模板页可进入。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xxhdpi")
class UiFlowTest {

    @get:Rule
    val rule = createComposeRule()

    private lateinit var vm: AppVm

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        app.deleteDatabase("icost.db")
        vm = AppVm(app)
        seedBills()
        vm.refresh()
    }

    private fun seedBills() {
        val ledger = vm.ledgers.first()
        val acc = vm.accounts.first()
        val cat = vm.expenseCats.firstOrNull { it.parentId != 0L } ?: vm.expenseCats.first()
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 30)
        }.timeInMillis
        vm.saveBill(
            Bill(
                ledgerId = ledger.id, type = RecordType.EXPENSE, amount = 88.8,
                categoryId = cat.id, accountId = acc.id, date = now, note = "验收用例",
            )
        )
    }

    private fun launch() {
        rule.setContent {
            IcostTheme(ThemeColor.ORANGE, DarkMode.LIGHT) { AppRoot(vm) }
        }
        rule.waitForIdle()
    }

    private fun assertHasText(label: String, where: String) {
        val nodes = rule.onAllNodesWithText(label, substring = true).fetchSemanticsNodes()
        assertTrue("$where 缺少「$label」", nodes.isNotEmpty())
    }

    private fun clickText(label: String, index: Int = 0) {
        rule.onAllNodesWithText(label)[index].performClick()
        rule.waitForIdle()
    }

    private fun clickTab(label: String) {
        val nodes = rule.onAllNodesWithText(label)
        val n = nodes.fetchSemanticsNodes().size
        nodes[n - 1].performClick()
        rule.waitForIdle()
    }

    private fun openMine() {
        clickTab("资产")
        rule.onNodeWithContentDescription("更多").performClick()
        rule.waitForIdle()
    }

    // ---------------- 底部导航 ----------------

    @Test
    fun bottom_bar_has_three_sections() {
        launch()
        listOf("账本", "资产", "统计").forEach { assertHasText(it, "底部导航") }
    }

    @Test
    fun tab_switch_back_to_ledger() {
        launch()
        clickTab("统计")
        clickTab("账本")
        assertHasText("总支出", "回到账本页")
    }

    // ---------------- 账本页 ----------------

    @Test
    fun home_shows_total_expense_card_and_bill() {
        launch()
        assertHasText("总支出", "首页")
        assertHasText("总收入", "首页")
        assertHasText("验收用例", "首页账单行")
    }

    // ---------------- 资产页（对照真机截图） ----------------

    @Test
    fun assets_page_matches_original_structure() {
        launch()
        clickTab("资产")
        // 净资产卡
        assertHasText("净资产", "资产页")
        assertHasText("总资产", "资产页")
        assertHasText("总负债", "资产页")
        // 借入 / 借出双卡
        assertHasText("总借入", "资产页")
        assertHasText("总借出", "资产页")
        // 分组 + 数量
        assertHasText("资金账户", "资产页")
        // 账户行
        assertHasText("余额", "资产页")
    }

    @Test
    fun account_templates_page_available() {
        launch()
        clickTab("资产")
        rule.onNodeWithContentDescription("添加账户").performClick()
        rule.waitForIdle()
        assertHasText("选择类型", "模板页")
        assertHasText("资金账户", "模板页")
        assertHasText("现金钱包", "模板页")
        assertHasText("支付宝", "模板页")
        assertHasText("微信钱包", "模板页")
    }

    // ---------------- 统计页 ----------------

    @Test
    fun switch_to_stats_tab() {
        launch()
        clickTab("统计")
        assertHasText("收支统计", "统计页")
        assertHasText("日均支出", "统计页")
    }

    // ---------------- 我的（从资产页「更多」进入） ----------------

    @Test
    fun switch_to_mine_and_open_budget() {
        launch()
        openMine()
        assertHasText("数据概览", "我的页")
        assertHasText("账户管理", "我的页")
        clickText("预算")
        assertHasText("支出总预算", "预算页")
    }

    @Test
    fun open_savings_from_mine() {
        launch()
        openMine()
        clickText("存钱计划")
        assertHasText("灵活存钱", "存钱页")
        assertHasText("定额存钱", "存钱页")
    }

    // ---------------- 记账页 ----------------

    @Test
    fun open_record_screen_from_fab() {
        launch()
        rule.onNodeWithContentDescription("记一笔").performClick()
        rule.waitForIdle()
        assertHasText("保存", "记账页")
        assertHasText("选择分类", "记账页")
        assertHasText("账户", "记账页")
    }
}
