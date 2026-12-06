package com.icost.android

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.icost.android.data.Account
import com.icost.android.data.Bill
import com.icost.android.data.Budget
import com.icost.android.data.Category
import com.icost.android.data.CategorySum
import com.icost.android.data.DaySum
import com.icost.android.data.Ledger
import com.icost.android.data.RecordType
import com.icost.android.data.Repo
import com.icost.android.data.Tag
import com.icost.android.ui.DarkMode
import com.icost.android.ui.Settings
import com.icost.android.ui.SettingsStore
import com.icost.android.ui.ThemeColor
import com.icost.android.util.Fmt

class AppVm(app: Application) : AndroidViewModel(app) {

    val repo = Repo(app)
    private val store = SettingsStore(app)

    // ---------- 全局状态 ----------
    var settings by mutableStateOf(store.load())
        private set

    var ledgers by mutableStateOf<List<Ledger>>(emptyList())
        private set
    var currentLedger by mutableStateOf<Ledger?>(null)
        private set

    var accounts by mutableStateOf<List<Account>>(emptyList())
        private set
    var expenseCats by mutableStateOf<List<Category>>(emptyList())
        private set
    var incomeCats by mutableStateOf<List<Category>>(emptyList())
        private set
    var tags by mutableStateOf<List<Tag>>(emptyList())
        private set
    var budgets by mutableStateOf<List<Budget>>(emptyList())
        private set

    // 账期
    var anchor by mutableStateOf(System.currentTimeMillis())
        private set
    var rangeMode by mutableStateOf(RangeMode.MONTH)
        private set

    // 聚合结果
    var bills by mutableStateOf<List<Bill>>(emptyList())
        private set
    var expense by mutableStateOf(0.0)
        private set
    var income by mutableStateOf(0.0)
        private set
    var asset by mutableStateOf(0.0)
        private set
    var debt by mutableStateOf(0.0)
        private set
    var categorySums by mutableStateOf<List<CategorySum>>(emptyList())
        private set
    var daySums by mutableStateOf<List<DaySum>>(emptyList())
        private set
    var monthSums by mutableStateOf<List<DaySum>>(emptyList())
        private set

    enum class RangeMode(val label: String) { WEEK("周"), MONTH("月"), YEAR("年") }

    init {
        ensureLedger()
        applyRecurring()
        refresh()
    }

    /** 周期记账：把到期未生成的规则补记为真实账单 */
    private fun applyRecurring() {
        runCatching {
            val rules = repo.recurrings().filter { it.enabled }
            val now = System.currentTimeMillis()
            rules.forEach { r ->
                val cal = java.util.Calendar.getInstance().apply {
                    timeInMillis = if (r.lastRun > 0) r.lastRun else now
                }
                val due = java.util.Calendar.getInstance().apply {
                    timeInMillis = r.lastRun.takeIf { it > 0 } ?: (now - periodMillis(r.freq))
                }
                var fired = 0
                var guard = 0
                while (guard++ < 32) {
                    when (r.freq) {
                        "DAILY" -> due.add(java.util.Calendar.DAY_OF_MONTH, 1)
                        "WEEKLY" -> due.add(java.util.Calendar.WEEK_OF_YEAR, 1)
                        "YEARLY" -> due.add(java.util.Calendar.YEAR, 1)
                        else -> due.add(java.util.Calendar.MONTH, 1)
                    }
                    if (due.timeInMillis > now) break
                    val amount = r.amount
                    if (amount > 0) {
                        repo.saveBill(
                            com.icost.android.data.Bill(
                                ledgerId = r.ledgerId,
                                type = r.type,
                                amount = amount,
                                categoryId = r.categoryId,
                                accountId = r.accountId,
                                toAccountId = r.toAccountId,
                                toAmount = if (r.type == com.icost.android.data.RecordType.TRANSFER) amount else 0.0,
                                date = due.timeInMillis,
                                note = (if (r.note.isBlank()) "周期记账" else r.note),
                            )
                        )
                        fired++
                    }
                }
                if (fired > 0) {
                    repo.saveRecurring(r.copy(lastRun = now))
                } else if (r.lastRun == 0L) {
                    repo.saveRecurring(r.copy(lastRun = now))
                }
            }
        }
    }

    private fun periodMillis(freq: String): Long = when (freq) {
        "DAILY" -> 24L * 3600 * 1000
        "WEEKLY" -> 7L * 24 * 3600 * 1000
        "YEARLY" -> 365L * 24 * 3600 * 1000
        else -> 30L * 24 * 3600 * 1000
    }

    private fun ensureLedger() {
        if (ledgers.isEmpty()) {
            val ls = repo.ledgers(true)
            if (ls.isNotEmpty()) ledgers = ls
        }
        if (settings.currentLedgerId == 0L) {
            val first = repo.ledgers().firstOrNull() ?: repo.ledgers(true).firstOrNull()
            if (first != null) {
                settings = settings.copy(currentLedgerId = first.id)
                store.save(settings)
            }
        }
    }

    fun range(): Pair<Long, Long> = when (rangeMode) {
        RangeMode.WEEK -> Fmt.weekRangeOf(anchor, settings.weekStartMonday)
        RangeMode.MONTH -> Fmt.monthRangeOf(anchor)
        RangeMode.YEAR -> Fmt.yearRangeOf(anchor)
    }

    fun rangeTitle(): String = when (rangeMode) {
        RangeMode.WEEK -> {
            val (f, t) = range()
            "${Fmt.weekLabel(f)} - ${Fmt.weekLabel(t - 1)}"
        }
        RangeMode.MONTH -> Fmt.monthLabel(anchor)
        RangeMode.YEAR -> "${Fmt.monthLabel(anchor).substringBefore("年")}年"
    }

    fun applyRangeMode(m: RangeMode) {
        rangeMode = m
        refresh()
    }

    fun shiftRange(step: Int) {
        val c = java.util.Calendar.getInstance().apply { timeInMillis = anchor }
        when (rangeMode) {
            RangeMode.WEEK -> c.add(java.util.Calendar.DAY_OF_MONTH, 7 * step)
            RangeMode.MONTH -> c.add(java.util.Calendar.MONTH, step)
            RangeMode.YEAR -> c.add(java.util.Calendar.YEAR, step)
        }
        anchor = c.timeInMillis
        refresh()
    }

    fun refresh() {
        ledgers = repo.ledgers(true)
        val cur = ledgers.firstOrNull { it.id == settings.currentLedgerId }
            ?: ledgers.firstOrNull { !it.archived }
            ?: ledgers.firstOrNull()
        currentLedger = cur
        if (cur != null && cur.id != settings.currentLedgerId) {
            settings = settings.copy(currentLedgerId = cur.id)
            store.save(settings)
        }

        accounts = repo.accounts()
        expenseCats = repo.categories(RecordType.EXPENSE, cur?.id)
        incomeCats = repo.categories(RecordType.INCOME, cur?.id)
        tags = repo.tags()

        val (from, to) = range()
        val lid = cur?.id ?: 0L
        bills = repo.bills(ledgerId = lid, from = from, to = to)
        val (e, i) = repo.sumByType(lid, from, to)
        expense = e
        income = i
        val (a, d) = repo.assetTotals()
        asset = a
        debt = d
        categorySums = repo.categorySums(lid, RecordType.EXPENSE, from, to)
        daySums = repo.daySums(lid, from, to)
        monthSums = repo.monthSums(lid, 12)
        budgets = if (lid > 0) repo.budgets(lid) else emptyList()
    }

    // ---------- 设置 ----------

    fun updateSettings(block: (Settings) -> Settings) {
        settings = block(settings)
        store.save(settings)
        refresh()
    }

    fun setTheme(t: ThemeColor) = updateSettings { it.copy(themeColor = t) }
    fun setDarkMode(d: DarkMode) = updateSettings { it.copy(darkMode = d) }
    fun setLedger(id: Long) = updateSettings { it.copy(currentLedgerId = id) }
    fun setCurrency(code: String) = updateSettings { it.copy(currency = code) }
    fun setDecimals(n: Int) = updateSettings { it.copy(decimalDigits = n) }

    // ---------- 账单 ----------

    fun saveBill(b: Bill): Long {
        val id = repo.saveBill(b)
        refresh()
        return id
    }

    fun deleteBill(id: Long) {
        repo.deleteBill(id)
        refresh()
    }

    // ---------- 账户 ----------

    fun saveAccount(a: Account) {
        repo.saveAccount(a)
        refresh()
    }

    fun deleteAccount(id: Long, withBills: Boolean) {
        repo.deleteAccount(id, withBills)
        refresh()
    }

    // ---------- 分类 ----------

    fun saveCategory(c: Category) {
        repo.saveCategory(c)
        refresh()
    }

    fun deleteCategory(id: Long, keepBills: Boolean) {
        repo.deleteCategory(id, keepBills)
        refresh()
    }

    fun importTemplate(group: Int): Int {
        val lid = currentLedger?.id ?: 0L
        val n = repo.importTemplate(lid, group)
        refresh()
        return n
    }

    // ---------- 标签 ----------

    fun saveTag(t: Tag) { repo.saveTag(t); refresh() }
    fun deleteTag(id: Long) { repo.deleteTag(id); refresh() }

    // ---------- 预算 ----------

    fun saveBudget(b: Budget) { repo.saveBudget(b); refresh() }
    fun deleteBudget(id: Long) { repo.deleteBudget(id); refresh() }

    fun budgetSpent(categoryId: Long): Double {
        val lid = currentLedger?.id ?: 0L
        val (from, to) = Fmt.monthRangeOf(System.currentTimeMillis())
        return repo.budgetSpent(lid, from, to, categoryId)
    }

    // ---------- 查询辅助 ----------

    fun accountName(id: Long): String = accounts.firstOrNull { it.id == id }?.name ?: "未选择"
    fun accountById(id: Long): Account? = accounts.firstOrNull { it.id == id }
    fun categoryById(id: Long): Category? =
        (expenseCats + incomeCats).firstOrNull { it.id == id }

    fun categoryName(id: Long): String = categoryById(id)?.name ?: "未分类"

    /** 分类树：一级 + 其二级 */
    fun childrenOf(cat: Category): List<Category> =
        (if (cat.type == RecordType.EXPENSE) expenseCats else incomeCats).filter { it.parentId == cat.id }

    fun topCategories(type: RecordType): List<Category> =
        (if (type == RecordType.EXPENSE) expenseCats else incomeCats).filter { it.parentId == 0L }

    fun tagsOf(b: Bill): List<Tag> {
        if (b.tagIds.isBlank()) return emptyList()
        val ids = b.tagIds.split(",").mapNotNull { it.trim().toLongOrNull() }.toSet()
        return tags.filter { it.id in ids }
    }

    /** 当前账本月度预算使用情况 */
    fun monthBudgetUsage(): Pair<Double, Double> {
        val totalBudget = budgets.firstOrNull { it.categoryId == 0L }?.amount ?: 0.0
        val (from, to) = Fmt.monthRangeOf(System.currentTimeMillis())
        val lid = currentLedger?.id ?: 0L
        val spent = repo.budgetSpent(lid, from, to, 0L)
        return totalBudget to spent
    }
}
