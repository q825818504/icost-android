package com.icost.android.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.icost.android.data.db.Db
import java.util.Calendar

/**
 * 数据仓库：统一封装 SQLite 访问。
 * 注意：账户 balance 为派生字段（= initial_balance + 所有账单影响），
 * 每次写账单/账户后调用 refreshBalances() 保持一致。
 */
class Repo(context: Context) {

    private val helper = Db(context.applicationContext)
    val db get() = helper.writableDatabase

    // ---------------- 账本 ----------------

    fun ledgers(includeArchived: Boolean = false): List<Ledger> {
        val where = if (includeArchived) "" else "WHERE archived=0"
        return db.rawQuery("SELECT * FROM ledger $where ORDER BY sort, id", null).map {
            Ledger(
                id = it.getLong(it.getColumnIndexOrThrow("id")),
                name = it.getString(it.getColumnIndexOrThrow("name")),
                currency = it.getString(it.getColumnIndexOrThrow("currency")),
                archived = it.getInt(it.getColumnIndexOrThrow("archived")) == 1,
                sort = it.getInt(it.getColumnIndexOrThrow("sort")),
                note = it.getString(it.getColumnIndexOrThrow("note")),
            )
        }
    }

    fun addLedger(name: String, currency: String = "CNY", note: String = ""): Long {
        val sort = db.rawQuery("SELECT IFNULL(MAX(sort),0)+1 FROM ledger", null).use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }
        return db.insert("ledger", null, ContentValues().apply {
            put("name", name); put("currency", currency); put("note", note); put("sort", sort)
        })
    }

    fun updateLedger(l: Ledger) {
        db.update("ledger", ContentValues().apply {
            put("name", l.name); put("currency", l.currency)
            put("archived", if (l.archived) 1 else 0); put("sort", l.sort); put("note", l.note)
        }, "id=?", arrayOf(l.id.toString()))
    }

    fun deleteLedger(id: Long) {
        db.delete("bill", "ledger_id=?", arrayOf(id.toString()))
        db.delete("budget", "ledger_id=?", arrayOf(id.toString()))
        db.delete("ledger", "id=?", arrayOf(id.toString()))
        refreshBalances()
    }

    fun copyLedger(id: Long): Long {
        val src = ledgers(true).firstOrNull { it.id == id } ?: return 0
        val nid = addLedger(src.name + " 副本", src.currency, src.note)
        // 复制分类
        categories(ledgerId = id).forEach { c ->
            val newParent = if (c.parentId == 0L) 0L else
                db.rawQuery("SELECT id FROM category WHERE ledger_id=? AND name=? AND parent_id=0", arrayOf(nid.toString(), parentsName(c.parentId))).use {
                    if (it.moveToFirst()) it.getLong(0) else 0L
                }
            db.insert("category", null, ContentValues().apply {
                put("name", c.name); put("parent_id", newParent); put("type", c.type.name)
                put("icon_key", c.iconKey); put("color_hex", c.colorHex); put("sort", c.sort)
                put("ledger_id", nid); put("budget", c.budget)
                put("is_color_icon", if (c.isColorIcon) 1 else 0)
            })
        }
        return nid
    }

    private fun parentsName(parentId: Long): String {
        return db.rawQuery("SELECT name FROM category WHERE id=?", arrayOf(parentId.toString())).use {
            if (it.moveToFirst()) it.getString(0) else ""
        }
    }

    // ---------------- 账户 ----------------

    fun accounts(includeArchived: Boolean = false): List<Account> {
        val where = if (includeArchived) "" else "WHERE archived=0"
        return db.rawQuery("SELECT * FROM account $where ORDER BY sort, id", null).map { c ->
            Account(
                id = c.getLong(c.getColumnIndexOrThrow("id")),
                name = c.getString(c.getColumnIndexOrThrow("name")),
                type = runCatching { AccountType.valueOf(c.getString(c.getColumnIndexOrThrow("type"))) }
                    .getOrDefault(AccountType.SAVING),
                bank = c.getString(c.getColumnIndexOrThrow("bank")),
                balance = c.getDouble(c.getColumnIndexOrThrow("balance")),
                initialBalance = c.getDouble(c.getColumnIndexOrThrow("initial_balance")),
                currency = c.getString(c.getColumnIndexOrThrow("currency")),
                creditLimit = c.getDouble(c.getColumnIndexOrThrow("credit_limit")),
                iconKey = c.getString(c.getColumnIndexOrThrow("icon_key")),
                colorHex = c.getString(c.getColumnIndexOrThrow("color_hex")),
                note = c.getString(c.getColumnIndexOrThrow("note")),
                includeInAssets = c.getInt(c.getColumnIndexOrThrow("include_in_assets")) == 1,
                archived = c.getInt(c.getColumnIndexOrThrow("archived")) == 1,
                sort = c.getInt(c.getColumnIndexOrThrow("sort")),
            )
        }
    }

    fun saveAccount(a: Account): Long {
        val cv = ContentValues().apply {
            put("name", a.name); put("type", a.type.name); put("bank", a.bank)
            put("initial_balance", a.initialBalance); put("currency", a.currency)
            put("credit_limit", a.creditLimit); put("icon_key", a.iconKey)
            put("color_hex", a.colorHex); put("note", a.note)
            put("include_in_assets", if (a.includeInAssets) 1 else 0)
            put("archived", if (a.archived) 1 else 0); put("sort", a.sort)
        }
        val id = if (a.id == 0L) {
            val sort = db.rawQuery("SELECT IFNULL(MAX(sort),0)+1 FROM account", null).use {
                if (it.moveToFirst()) it.getInt(0) else 0
            }
            cv.put("sort", sort)
            db.insert("account", null, cv)
        } else {
            db.update("account", cv, "id=?", arrayOf(a.id.toString()))
            a.id
        }
        refreshBalances()
        return id
    }

    fun deleteAccount(id: Long, withBills: Boolean) {
        if (withBills) db.delete("bill", "account_id=? OR to_account_id=?", arrayOf(id.toString(), id.toString()))
        db.delete("account", "id=?", arrayOf(id.toString()))
        refreshBalances()
    }

    fun refreshBalances() {
        db.execSQL(
            """
            UPDATE account SET balance = initial_balance
              + IFNULL((SELECT SUM(CASE b.type
                    WHEN 'INCOME' THEN b.amount
                    WHEN 'EXPENSE' THEN -b.amount
                    WHEN 'TRANSFER' THEN -b.amount
                    ELSE 0 END) FROM bill b WHERE b.account_id = account.id), 0)
              + IFNULL((SELECT SUM(b.to_amount) FROM bill b WHERE b.to_account_id = account.id AND b.to_account_id <> 0), 0)
            """.trimIndent()
        )
    }

    // ---------------- 分类 ----------------

    fun categories(type: RecordType? = null, ledgerId: Long? = null, onlyTop: Boolean = false): List<Category> {
        val sb = StringBuilder("SELECT * FROM category WHERE 1=1")
        val args = mutableListOf<String>()
        if (type != null) { sb.append(" AND type=?"); args.add(type.name) }
        if (ledgerId != null) { sb.append(" AND (ledger_id=0 OR ledger_id=?)"); args.add(ledgerId.toString()) }
        if (onlyTop) sb.append(" AND parent_id=0")
        sb.append(" ORDER BY parent_id, sort, id")
        return db.rawQuery(sb.toString(), args.toTypedArray()).map { c ->
            Category(
                id = c.getLong(c.getColumnIndexOrThrow("id")),
                name = c.getString(c.getColumnIndexOrThrow("name")),
                parentId = c.getLong(c.getColumnIndexOrThrow("parent_id")),
                type = runCatching { RecordType.valueOf(c.getString(c.getColumnIndexOrThrow("type"))) }
                    .getOrDefault(RecordType.EXPENSE),
                iconKey = c.getString(c.getColumnIndexOrThrow("icon_key")),
                colorHex = c.getString(c.getColumnIndexOrThrow("color_hex")),
                sort = c.getInt(c.getColumnIndexOrThrow("sort")),
                ledgerId = c.getLong(c.getColumnIndexOrThrow("ledger_id")),
                budget = c.getDouble(c.getColumnIndexOrThrow("budget")),
                isColorIcon = c.getInt(c.getColumnIndexOrThrow("is_color_icon")) == 1,
            )
        }
    }

    fun saveCategory(c: Category): Long {
        val cv = ContentValues().apply {
            put("name", c.name); put("parent_id", c.parentId); put("type", c.type.name)
            put("icon_key", c.iconKey); put("color_hex", c.colorHex); put("sort", c.sort)
            put("ledger_id", c.ledgerId); put("budget", c.budget)
            put("is_color_icon", if (c.isColorIcon) 1 else 0)
        }
        return if (c.id == 0L) {
            val sort = db.rawQuery("SELECT IFNULL(MAX(sort),0)+1 FROM category WHERE parent_id=?", arrayOf(c.parentId.toString())).use {
                if (it.moveToFirst()) it.getInt(0) else 0
            }
            cv.put("sort", sort)
            db.insert("category", null, cv)
        } else {
            db.update("category", cv, "id=?", arrayOf(c.id.toString()))
            c.id
        }
    }

    fun deleteCategory(id: Long, keepBills: Boolean) {
        val ids = mutableListOf(id)
        db.rawQuery("SELECT id FROM category WHERE parent_id=?", arrayOf(id.toString())).use {
            while (it.moveToNext()) ids.add(it.getLong(0))
        }
        val inClause = ids.joinToString(",")
        if (!keepBills) db.delete("bill", "category_id IN ($inClause)", null)
        else db.execSQL("UPDATE bill SET category_id=0 WHERE category_id IN ($inClause)")
        db.delete("category", "parent_id=?", arrayOf(id.toString()))
        db.delete("category", "id=?", arrayOf(id.toString()))
    }

    fun importTemplate(ledgerId: Long, groupIndex: Int): Int =
        helper.importTemplate(db, ledgerId, groupIndex)

    // ---------------- 标签 ----------------

    fun tags(): List<Tag> = db.rawQuery("SELECT * FROM tag ORDER BY id", null).map {
        Tag(it.getLong(0), it.getString(1), it.getString(2))
    }

    fun saveTag(t: Tag): Long = if (t.id == 0L) {
        db.insert("tag", null, ContentValues().apply { put("name", t.name); put("color_hex", t.colorHex) })
    } else {
        db.update("tag", ContentValues().apply { put("name", t.name); put("color_hex", t.colorHex) }, "id=?", arrayOf(t.id.toString()))
        t.id
    }

    fun deleteTag(id: Long) = db.delete("tag", "id=?", arrayOf(id.toString()))

    // ---------------- 账单 ----------------

    fun bills(
        ledgerId: Long? = null,
        from: Long? = null,
        to: Long? = null,
        type: RecordType? = null,
        accountId: Long? = null,
        categoryIds: List<Long>? = null,
        keyword: String? = null,
        limit: Int? = null,
    ): List<Bill> {
        val sb = StringBuilder("SELECT * FROM bill WHERE 1=1")
        val args = mutableListOf<String>()
        if (ledgerId != null && ledgerId > 0) { sb.append(" AND ledger_id=?"); args.add(ledgerId.toString()) }
        if (from != null) { sb.append(" AND date>=?"); args.add(from.toString()) }
        if (to != null) { sb.append(" AND date<?"); args.add(to.toString()) }
        if (type != null) { sb.append(" AND type=?"); args.add(type.name) }
        if (accountId != null) { sb.append(" AND (account_id=? OR to_account_id=?)"); args.add(accountId.toString()); args.add(accountId.toString()) }
        if (!categoryIds.isNullOrEmpty()) {
            sb.append(" AND category_id IN (").append(categoryIds.joinToString(",")).append(")")
        }
        if (!keyword.isNullOrBlank()) {
            sb.append(" AND note LIKE ?"); args.add("%$keyword%")
        }
        sb.append(" ORDER BY date DESC, id DESC")
        if (limit != null) sb.append(" LIMIT ").append(limit)
        return db.rawQuery(sb.toString(), args.toTypedArray()).map { it.toBill() }
    }

    private fun Cursor.toBill(): Bill = Bill(
        id = getLong(getColumnIndexOrThrow("id")),
        ledgerId = getLong(getColumnIndexOrThrow("ledger_id")),
        type = runCatching { RecordType.valueOf(getString(getColumnIndexOrThrow("type"))) }.getOrDefault(RecordType.EXPENSE),
        amount = getDouble(getColumnIndexOrThrow("amount")),
        categoryId = getLong(getColumnIndexOrThrow("category_id")),
        accountId = getLong(getColumnIndexOrThrow("account_id")),
        toAccountId = getLong(getColumnIndexOrThrow("to_account_id")),
        toAmount = getDouble(getColumnIndexOrThrow("to_amount")),
        date = getLong(getColumnIndexOrThrow("date")),
        note = getString(getColumnIndexOrThrow("note")),
        tagIds = getString(getColumnIndexOrThrow("tag_ids")),
        excludeFromBudget = getInt(getColumnIndexOrThrow("exclude_from_budget")) == 1,
        reimbursable = getInt(getColumnIndexOrThrow("reimbursable")) == 1,
        reimbursed = getInt(getColumnIndexOrThrow("reimbursed")) == 1,
        refunded = getInt(getColumnIndexOrThrow("refunded")) == 1,
        currency = getString(getColumnIndexOrThrow("currency")),
        rate = getDouble(getColumnIndexOrThrow("rate")),
        imagePath = getString(getColumnIndexOrThrow("image_path")),
        createdAt = getLong(getColumnIndexOrThrow("created_at")),
    )

    fun bill(id: Long): Bill? =
        db.rawQuery("SELECT * FROM bill WHERE id=?", arrayOf(id.toString())).use {
            if (it.moveToFirst()) it.toBill() else null
        }

    fun saveBill(b: Bill): Long {
        val cv = ContentValues().apply {
            put("ledger_id", b.ledgerId); put("type", b.type.name); put("amount", b.amount)
            put("category_id", b.categoryId); put("account_id", b.accountId)
            put("to_account_id", b.toAccountId); put("to_amount", b.toAmount)
            put("date", b.date); put("note", b.note); put("tag_ids", b.tagIds)
            put("exclude_from_budget", if (b.excludeFromBudget) 1 else 0)
            put("reimbursable", if (b.reimbursable) 1 else 0)
            put("reimbursed", if (b.reimbursed) 1 else 0)
            put("refunded", if (b.refunded) 1 else 0)
            put("currency", b.currency); put("rate", b.rate)
            put("image_path", b.imagePath); put("created_at", b.createdAt)
        }
        val id = if (b.id == 0L) db.insert("bill", null, cv)
        else { db.update("bill", cv, "id=?", arrayOf(b.id.toString())); b.id }
        refreshBalances()
        return id
    }

    fun deleteBill(id: Long) {
        db.delete("bill", "id=?", arrayOf(id.toString()))
        refreshBalances()
    }

    // ---------------- 预算 ----------------

    fun budgets(ledgerId: Long): List<Budget> =
        db.rawQuery("SELECT * FROM budget WHERE ledger_id=?", arrayOf(ledgerId.toString())).map {
            Budget(it.getLong(0), it.getLong(1), it.getLong(2), it.getDouble(3), it.getString(4))
        }

    fun saveBudget(b: Budget): Long {
        val cv = ContentValues().apply {
            put("ledger_id", b.ledgerId); put("category_id", b.categoryId)
            put("amount", b.amount); put("month", b.month)
        }
        return if (b.id == 0L) db.insert("budget", null, cv)
        else { db.update("budget", cv, "id=?", arrayOf(b.id.toString())); b.id }
    }

    fun deleteBudget(id: Long) = db.delete("budget", "id=?", arrayOf(id.toString()))

    // ---------------- 周期记账 ----------------

    fun recurrings(): List<Recurring> = db.rawQuery("SELECT * FROM recurring WHERE enabled=1", null).map { c ->
        Recurring(
            id = c.getLong(0), ledgerId = c.getLong(1),
            type = runCatching { RecordType.valueOf(c.getString(2)) }.getOrDefault(RecordType.EXPENSE),
            amount = c.getDouble(3), categoryId = c.getLong(4), accountId = c.getLong(5),
            toAccountId = c.getLong(6), note = c.getString(7), freq = c.getString(8),
            dayOfMonth = c.getInt(9), hour = c.getInt(10), minute = c.getInt(11),
            enabled = c.getInt(12) == 1, lastRun = c.getLong(13),
        )
    }

    fun saveRecurring(r: Recurring): Long {
        val cv = ContentValues().apply {
            put("ledger_id", r.ledgerId); put("type", r.type.name); put("amount", r.amount)
            put("category_id", r.categoryId); put("account_id", r.accountId)
            put("to_account_id", r.toAccountId); put("note", r.note); put("freq", r.freq)
            put("day_of_month", r.dayOfMonth); put("hour", r.hour); put("minute", r.minute)
            put("enabled", if (r.enabled) 1 else 0); put("last_run", r.lastRun)
        }
        return if (r.id == 0L) db.insert("recurring", null, cv)
        else { db.update("recurring", cv, "id=?", arrayOf(r.id.toString())); r.id }
    }

    fun deleteRecurring(id: Long) = db.delete("recurring", "id=?", arrayOf(id.toString()))

    // ---------------- 存钱计划 ----------------

    fun savings(): List<SavingsPlan> =
        db.rawQuery("SELECT * FROM savings ORDER BY id DESC", null).map { c ->
            SavingsPlan(
                id = c.getLong(0), name = c.getString(1), type = c.getString(2),
                targetAmount = c.getDouble(3), savedAmount = c.getDouble(4),
                startDate = c.getLong(5), endDate = c.getLong(6),
                iconKey = c.getString(7), colorHex = c.getString(8),
                freq = c.getString(9), accountId = c.getLong(10), note = c.getString(11),
            )
        }

    fun saveSavings(p: SavingsPlan): Long {
        val cv = ContentValues().apply {
            put("name", p.name); put("type", p.type)
            put("target_amount", p.targetAmount); put("saved_amount", p.savedAmount)
            put("start_date", p.startDate); put("end_date", p.endDate)
            put("icon_key", p.iconKey); put("color_hex", p.colorHex)
            put("freq", p.freq); put("account_id", p.accountId); put("note", p.note)
        }
        return if (p.id == 0L) db.insert("savings", null, cv)
        else { db.update("savings", cv, "id=?", arrayOf(p.id.toString())); p.id }
    }

    fun deleteSavings(id: Long) = db.delete("savings", "id=?", arrayOf(id.toString()))

    // ---------------- 统计 ----------------

    fun sumByType(ledgerId: Long, from: Long, to: Long): Pair<Double, Double> {
        var expense = 0.0
        var income = 0.0
        db.rawQuery(
            "SELECT type, SUM(amount) FROM bill WHERE ledger_id=? AND date>=? AND date<? AND refunded=0 GROUP BY type",
            arrayOf(ledgerId.toString(), from.toString(), to.toString())
        ).use {
            while (it.moveToNext()) {
                when (it.getString(0)) {
                    "EXPENSE" -> expense = it.getDouble(1)
                    "INCOME" -> income = it.getDouble(1)
                }
            }
        }
        return expense to income
    }

    fun categorySums(ledgerId: Long, type: RecordType, from: Long, to: Long): List<CategorySum> =
        db.rawQuery(
            """
            SELECT COALESCE(NULLIF(c.parent_id,0), c.id) AS cid, SUM(b.amount) AS s
            FROM bill b LEFT JOIN category c ON c.id = b.category_id
            WHERE b.ledger_id=? AND b.type=? AND b.date>=? AND b.date<? AND b.refunded=0
            GROUP BY cid ORDER BY s DESC
            """.trimIndent(),
            arrayOf(ledgerId.toString(), type.name, from.toString(), to.toString())
        ).map { CategorySum(it.getLong(0), it.getDouble(1)) }

    fun daySums(ledgerId: Long, from: Long, to: Long): List<DaySum> =
        db.rawQuery(
            """
            SELECT strftime('%Y-%m-%d', date/1000, 'unixepoch', 'localtime') d,
                   SUM(CASE WHEN type='EXPENSE' THEN amount ELSE 0 END),
                   SUM(CASE WHEN type='INCOME' THEN amount ELSE 0 END)
            FROM bill WHERE ledger_id=? AND date>=? AND date<? AND refunded=0
            GROUP BY d ORDER BY d
            """.trimIndent(),
            arrayOf(ledgerId.toString(), from.toString(), to.toString())
        ).map { DaySum(it.getString(0), it.getDouble(1), it.getDouble(2)) }

    fun monthSums(ledgerId: Long, months: Int): List<DaySum> {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, -(months - 1))
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        val from = cal.timeInMillis
        return db.rawQuery(
            """
            SELECT strftime('%Y-%m', date/1000, 'unixepoch', 'localtime') m,
                   SUM(CASE WHEN type='EXPENSE' THEN amount ELSE 0 END),
                   SUM(CASE WHEN type='INCOME' THEN amount ELSE 0 END)
            FROM bill WHERE ledger_id=? AND date>=? AND refunded=0
            GROUP BY m ORDER BY m
            """.trimIndent(),
            arrayOf(ledgerId.toString(), from.toString())
        ).map { DaySum(it.getString(0), it.getDouble(1), it.getDouble(2)) }
    }

    fun budgetSpent(ledgerId: Long, from: Long, to: Long, categoryId: Long): Double {
        val sql = if (categoryId == 0L)
            "SELECT IFNULL(SUM(amount),0) FROM bill WHERE ledger_id=? AND type='EXPENSE' AND date>=? AND date<? AND exclude_from_budget=0 AND refunded=0"
        else
            "SELECT IFNULL(SUM(amount),0) FROM bill b WHERE b.ledger_id=? AND b.type='EXPENSE' AND b.date>=? AND b.date<? AND b.exclude_from_budget=0 AND b.refunded=0 AND (b.category_id=? OR b.category_id IN (SELECT id FROM category WHERE parent_id=?))"
        val args = if (categoryId == 0L) arrayOf(ledgerId.toString(), from.toString(), to.toString())
        else arrayOf(ledgerId.toString(), from.toString(), to.toString(), categoryId.toString(), categoryId.toString())
        return db.rawQuery(sql, args).use { if (it.moveToFirst()) it.getDouble(0) else 0.0 }
    }

    /** 净资产 / 总负债（按所选币种原值，不换算） */
    fun assetTotals(): Pair<Double, Double> {
        var asset = 0.0
        var debt = 0.0
        accounts().forEach { a ->
            if (!a.includeInAssets) return@forEach
            when (a.type) {
                AccountType.CREDIT, AccountType.DEBT -> debt += -a.balance
                else -> asset += a.balance
            }
        }
        return asset to debt
    }

    /** 导出 CSV（供设置页分享） */
    fun exportCsv(ledgerId: Long): String {
        val sb = StringBuilder("日期,类型,金额,分类,账户,转入账户,备注,标签,不计预算,待报销\n")
        val cats = categories().associateBy { it.id }
        val accs = accounts(true).associateBy { it.id }
        bills(ledgerId = ledgerId).forEach { b ->
            val tagNames = b.tagIds.split(",").filter { it.isNotBlank() }
                .mapNotNull { id -> tags().firstOrNull { it.id.toString() == id }?.name }.joinToString(" ")
            sb.append(
                listOf(
                    fmtDate(b.date), typeLabel(b.type), "%.2f".format(b.amount),
                    cats[b.categoryId]?.name ?: "", accs[b.accountId]?.name ?: "",
                    accs[b.toAccountId]?.name ?: "", b.note, tagNames,
                    if (b.excludeFromBudget) "是" else "否",
                    if (b.reimbursable) "是" else "否",
                ).joinToString(",") { escapeCsv(it) }
            ).append("\n")
        }
        return sb.toString()
    }

    private fun escapeCsv(s: String): String =
        if (s.contains(',') || s.contains('"') || s.contains('\n')) "\"" + s.replace("\"", "\"\"") + "\"" else s

    fun typeLabel(t: RecordType) = when (t) {
        RecordType.EXPENSE -> "支出"
        RecordType.INCOME -> "收入"
        RecordType.TRANSFER -> "转账"
    }

    fun fmtDate(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return "%04d-%02d-%02d".format(
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun fmtDateTime(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return "%04d-%02d-%02d %02d:%02d".format(
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH),
            c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE)
        )
    }

    fun <T> Cursor.map(block: (Cursor) -> T): List<T> {
        val out = ArrayList<T>()
        use { while (it.moveToNext()) out.add(block(it)) }
        return out
    }
}
