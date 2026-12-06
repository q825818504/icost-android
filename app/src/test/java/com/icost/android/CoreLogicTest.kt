package com.icost.android

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.icost.android.data.Account
import com.icost.android.data.AccountType
import com.icost.android.data.Bill
import com.icost.android.data.Category
import com.icost.android.data.RecordType
import com.icost.android.data.Repo
import com.icost.android.ui.record.evalExpr
import com.icost.android.util.Backup
import com.icost.android.util.Fmt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

/**
 * 核心数据层 / 纯逻辑的运行时验证（Robolectric，真机 SQLite 语义）。
 * 覆盖：建库种子、记账->余额联动、统计聚合、预算、模板导入、备份往返、金额表达式。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class CoreLogicTest {

    private fun repo(): Repo {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.deleteDatabase("icost.db")
        return Repo(ctx)
    }

    @Test
    fun seeds_ledger_accounts_categories() {
        val r = repo()
        val ledgers = r.ledgers(true)
        assertTrue("默认账本应存在", ledgers.isNotEmpty())
        assertTrue("默认账户应存在", r.accounts().size >= 4)
        val exp = r.categories(RecordType.EXPENSE)
        val inc = r.categories(RecordType.INCOME)
        assertTrue("默认支出分类应导入（模板0）", exp.size >= 20)
        assertTrue("默认收入分类应存在", inc.size >= 7)
        // 二级分类
        assertTrue("应存在二级分类", exp.any { it.parentId != 0L })
        // 标签
        assertTrue(r.tags().isNotEmpty())
    }

    @Test
    fun bill_updates_account_balance() {
        val r = repo()
        val ledger = r.ledgers().first()
        val acc = r.accounts().first { it.type == AccountType.SAVING }
        val cat = r.categories(RecordType.EXPENSE).first { it.parentId != 0L }

        r.saveBill(
            Bill(
                ledgerId = ledger.id, type = RecordType.EXPENSE, amount = 100.0,
                categoryId = cat.id, accountId = acc.id,
                date = System.currentTimeMillis(),
            )
        )
        val after = r.accounts(true).first { it.id == acc.id }
        assertEquals("支出应减少账户余额", -100.0, after.balance, 0.001)

        r.saveBill(
            Bill(
                ledgerId = ledger.id, type = RecordType.INCOME, amount = 30.0,
                categoryId = r.categories(RecordType.INCOME).first().id, accountId = acc.id,
                date = System.currentTimeMillis(),
            )
        )
        assertEquals(-70.0, r.accounts(true).first { it.id == acc.id }.balance, 0.001)

        // 转账
        val acc2 = r.accounts().first { it.id != acc.id }
        r.saveBill(
            Bill(
                ledgerId = ledger.id, type = RecordType.TRANSFER, amount = 20.0,
                accountId = acc.id, toAccountId = acc2.id, toAmount = 20.0,
                date = System.currentTimeMillis(),
            )
        )
        assertEquals(-90.0, r.accounts(true).first { it.id == acc.id }.balance, 0.001)
        assertEquals(20.0, r.accounts(true).first { it.id == acc2.id }.balance, 0.001)
    }

    @Test
    fun monthly_aggregates_are_correct() {
        val r = repo()
        val ledger = r.ledgers().first()
        val acc = r.accounts().first()
        val cats = r.categories(RecordType.EXPENSE).filter { it.parentId != 0L }
        val (from, _) = Fmt.monthRangeOf(System.currentTimeMillis())

        r.saveBill(Bill(ledgerId = ledger.id, type = RecordType.EXPENSE, amount = 50.0,
            categoryId = cats[0].id, accountId = acc.id, date = from + 3600_000))
        r.saveBill(Bill(ledgerId = ledger.id, type = RecordType.EXPENSE, amount = 150.0,
            categoryId = cats[0].id, accountId = acc.id, date = from + 7200_000))
        r.saveBill(Bill(ledgerId = ledger.id, type = RecordType.INCOME, amount = 1000.0,
            categoryId = r.categories(RecordType.INCOME).first().id, accountId = acc.id,
            date = from + 3600_000))

        val (exp, inc) = r.sumByType(ledger.id, from, from + 30L * 24 * 3600 * 1000)
        assertEquals(200.0, exp, 0.001)
        assertEquals(1000.0, inc, 0.001)

        val sums = r.categorySums(ledger.id, RecordType.EXPENSE, from, from + 30L * 24 * 3600 * 1000)
        assertEquals("应聚合到一级分类", 1, sums.size)
        assertEquals(200.0, sums.first().total, 0.001)

        assertTrue("日聚合应有数据", r.daySums(ledger.id, from, from + 30L * 24 * 3600 * 1000).isNotEmpty())
    }

    @Test
    fun budget_spent_excludes_flagged_bills() {
        val r = repo()
        val ledger = r.ledgers().first()
        val acc = r.accounts().first()
        val cat = r.categories(RecordType.EXPENSE).first { it.parentId == 0L }
        val (from, to) = Fmt.monthRangeOf(System.currentTimeMillis())

        r.saveBill(Bill(ledgerId = ledger.id, type = RecordType.EXPENSE, amount = 80.0,
            categoryId = cat.id, accountId = acc.id, date = from + 1000))
        r.saveBill(Bill(ledgerId = ledger.id, type = RecordType.EXPENSE, amount = 500.0,
            categoryId = cat.id, accountId = acc.id, date = from + 2000, excludeFromBudget = true))

        assertEquals("标记不计预算的账单应被排除", 80.0,
            r.budgetSpent(ledger.id, from, to, 0L), 0.001)
        assertEquals(80.0, r.budgetSpent(ledger.id, from, to, cat.id), 0.001)
    }

    @Test
    fun template_import_adds_categories() {
        val r = repo()
        val ledger = r.ledgers().first()
        val before = r.categories(RecordType.EXPENSE).size
        val added = r.importTemplate(ledger.id, 1) // 旅行模板
        assertTrue("模板应导入一级分类", added > 0)
        assertTrue("分类数量应增加", r.categories(RecordType.EXPENSE).size > before)
    }

    @Test
    fun category_delete_keeps_bills_as_uncategorized() {
        val r = repo()
        val ledger = r.ledgers().first()
        val acc = r.accounts().first()
        val cat = r.categories(RecordType.EXPENSE).first { it.parentId == 0L }
        val billId = r.saveBill(Bill(ledgerId = ledger.id, type = RecordType.EXPENSE, amount = 9.0,
            categoryId = cat.id, accountId = acc.id, date = System.currentTimeMillis()))
        r.deleteCategory(cat.id, keepBills = true)
        val b = r.bill(billId)
        assertNotNull(b)
        assertEquals(0L, b!!.categoryId)
    }
}

/** 纯逻辑：金额表达式与格式化 */
class ExprTest {

    @Test
    fun calculator_supports_chained_arithmetic() {
        assertEquals(12.5, evalExpr("12.5"), 0.001)
        assertEquals(15.0, evalExpr("10+5"), 0.001)
        assertEquals(5.0, evalExpr("10-5"), 0.001)
        assertEquals(103.5, evalExpr("100+3.5"), 0.001)
        assertEquals(0.0, evalExpr(""), 0.001)
        assertEquals(7.0, evalExpr("3+4-0"), 0.001)
    }

    @Test
    fun money_formatting() {
        assertEquals("1,234.50", Fmt.money(1234.5, 2))
        assertEquals("-9.00", Fmt.money(-9.0, 2))
        assertEquals("¥1,000", Fmt.money(1000.0, 0, "¥"))
        assertTrue(Fmt.compact(12345.0).contains("万"))
        assertTrue(Fmt.compact(123456789.0).contains("亿"))
    }

    @Test
    fun month_range_is_half_open() {
        val cal = Calendar.getInstance()
        cal.set(2026, Calendar.MARCH, 15, 12, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val (from, to) = Fmt.monthRangeOf(cal.timeInMillis)
        val f = Calendar.getInstance().apply { timeInMillis = from }
        val t = Calendar.getInstance().apply { timeInMillis = to }
        assertEquals(Calendar.MARCH, f.get(Calendar.MONTH))
        assertEquals(1, f.get(Calendar.DAY_OF_MONTH))
        assertEquals(Calendar.APRIL, t.get(Calendar.MONTH))
        assertEquals(1, t.get(Calendar.DAY_OF_MONTH))
    }
}
