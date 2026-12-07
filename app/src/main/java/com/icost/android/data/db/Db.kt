package com.icost.android.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.icost.android.data.AccountType
import com.icost.android.data.RecordType
import org.json.JSONArray
import java.util.Calendar

class Db(private val context: Context) : SQLiteOpenHelper(context, NAME, null, VERSION) {

    companion object {
        const val NAME = "icost.db"
        const val VERSION = 2
    }

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(false)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE ledger(
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              name TEXT NOT NULL,
              currency TEXT NOT NULL DEFAULT 'CNY',
              archived INTEGER NOT NULL DEFAULT 0,
              sort INTEGER NOT NULL DEFAULT 0,
              note TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE account(
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              name TEXT NOT NULL,
              type TEXT NOT NULL DEFAULT 'SAVING',
              bank TEXT NOT NULL DEFAULT '',
              balance REAL NOT NULL DEFAULT 0,
              initial_balance REAL NOT NULL DEFAULT 0,
              currency TEXT NOT NULL DEFAULT 'CNY',
              credit_limit REAL NOT NULL DEFAULT 0,
              icon_key TEXT NOT NULL DEFAULT 'account_saving',
              color_hex TEXT NOT NULL DEFAULT '#FF8C42',
              note TEXT NOT NULL DEFAULT '',
              include_in_assets INTEGER NOT NULL DEFAULT 1,
              archived INTEGER NOT NULL DEFAULT 0,
              sort INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE category(
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              name TEXT NOT NULL,
              parent_id INTEGER NOT NULL DEFAULT 0,
              type TEXT NOT NULL DEFAULT 'EXPENSE',
              icon_key TEXT NOT NULL DEFAULT 'icon_28',
              color_hex TEXT NOT NULL DEFAULT '#FF8C42',
              sort INTEGER NOT NULL DEFAULT 0,
              ledger_id INTEGER NOT NULL DEFAULT 0,
              budget REAL NOT NULL DEFAULT 0,
              is_color_icon INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE bill(
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              ledger_id INTEGER NOT NULL,
              type TEXT NOT NULL,
              amount REAL NOT NULL DEFAULT 0,
              category_id INTEGER NOT NULL DEFAULT 0,
              account_id INTEGER NOT NULL DEFAULT 0,
              to_account_id INTEGER NOT NULL DEFAULT 0,
              to_amount REAL NOT NULL DEFAULT 0,
              date INTEGER NOT NULL,
              note TEXT NOT NULL DEFAULT '',
              tag_ids TEXT NOT NULL DEFAULT '',
              exclude_from_budget INTEGER NOT NULL DEFAULT 0,
              reimbursable INTEGER NOT NULL DEFAULT 0,
              reimbursed INTEGER NOT NULL DEFAULT 0,
              refunded INTEGER NOT NULL DEFAULT 0,
              currency TEXT NOT NULL DEFAULT 'CNY',
              rate REAL NOT NULL DEFAULT 1,
              image_path TEXT NOT NULL DEFAULT '',
              created_at INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_bill_date ON bill(date)")
        db.execSQL("CREATE INDEX idx_bill_ledger ON bill(ledger_id)")
        db.execSQL("CREATE INDEX idx_bill_account ON bill(account_id)")
        db.execSQL("CREATE INDEX idx_bill_category ON bill(category_id)")
        db.execSQL("CREATE TABLE tag(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, color_hex TEXT NOT NULL DEFAULT '#8C8C8C')")
        db.execSQL(
            """
            CREATE TABLE budget(
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              ledger_id INTEGER NOT NULL,
              category_id INTEGER NOT NULL DEFAULT 0,
              amount REAL NOT NULL DEFAULT 0,
              month TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE recurring(
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              ledger_id INTEGER NOT NULL,
              type TEXT NOT NULL DEFAULT 'EXPENSE',
              amount REAL NOT NULL DEFAULT 0,
              category_id INTEGER NOT NULL DEFAULT 0,
              account_id INTEGER NOT NULL DEFAULT 0,
              to_account_id INTEGER NOT NULL DEFAULT 0,
              note TEXT NOT NULL DEFAULT '',
              freq TEXT NOT NULL DEFAULT 'MONTHLY',
              day_of_month INTEGER NOT NULL DEFAULT 1,
              hour INTEGER NOT NULL DEFAULT 9,
              minute INTEGER NOT NULL DEFAULT 0,
              enabled INTEGER NOT NULL DEFAULT 1,
              last_run INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        seedCore(db)
        createSavings(db)
    }

    private fun createSavings(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS savings(
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              name TEXT NOT NULL,
              type TEXT NOT NULL DEFAULT 'FLEX',
              target_amount REAL NOT NULL DEFAULT 0,
              saved_amount REAL NOT NULL DEFAULT 0,
              start_date INTEGER NOT NULL DEFAULT 0,
              end_date INTEGER NOT NULL DEFAULT 0,
              icon_key TEXT NOT NULL DEFAULT 'saving_home',
              color_hex TEXT NOT NULL DEFAULT '#FF453A',
              freq TEXT NOT NULL DEFAULT '',
              account_id INTEGER NOT NULL DEFAULT 0,
              note TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // 结构化升级点，保留数据
        if (oldVersion < 2) {
            createSavings(db)
        }
    }

    // ---------------- 种子数据 ----------------

    private fun seedCore(db: SQLiteDatabase) {
        // 账本
        val ledgerId = insert(db, "ledger", ContentValues().apply {
            put("name", "日常账本")
            put("currency", "CNY")
            put("sort", 0)
        })

        // 账户（支付宝 / 微信 用外部账户风格命名，保持 iCost 习惯）
        val accounts = listOf(
            Triple("现金", AccountType.CASH, 0.0),
            Triple("支付宝", AccountType.SAVING, 0.0),
            Triple("微信钱包", AccountType.SAVING, 0.0),
            Triple("招商银行", AccountType.SAVING, 0.0),
        )
        accounts.forEachIndexed { i, (n, t, b) ->
            insert(db, "account", ContentValues().apply {
                put("name", n)
                put("type", t.name)
                put("balance", b)
                put("icon_key", when (t) {
                    AccountType.CASH -> "account_cash"
                    AccountType.CREDIT -> "account_credit"
                    else -> "account_saving"
                })
                put("color_hex", accountPalette[i % accountPalette.size])
                put("sort", i)
            })
        }

        // 收入分类
        val incomeCats = listOf("工资", "奖金", "兼职", "投资收益", "红包", "报销", "其他收入")
        incomeCats.forEachIndexed { i, n ->
            insert(db, "category", ContentValues().apply {
                put("name", n)
                put("type", RecordType.INCOME.name)
                put("icon_key", "income_${i + 1}")
                put("color_hex", incomePalette[i % incomePalette.size])
                put("sort", i)
            })
        }
        // 支出分类（从预设模板导入）
        importTemplate(db, ledgerId, 0)

        // 标签
        listOf("旅行", "工作", "家庭", "可报销").forEachIndexed { i, n ->
            insert(db, "tag", ContentValues().apply {
                put("name", n)
                put("color_hex", tagPalette[i % tagPalette.size])
            })
        }
    }

    /** 导入第 groupIndex 套预设分类模板（见 assets/presetCategory.json） */
    fun importTemplate(db: SQLiteDatabase, ledgerId: Long, groupIndex: Int): Int {
        val json = readAsset("presetCategory.json") ?: return 0
        val root = JSONArray(json)
        if (groupIndex < 0 || groupIndex >= root.length()) return 0
        val group = root.getJSONArray(groupIndex)
        val top = group.getJSONArray(0)
        var order = currentMaxSort(db, RecordType.EXPENSE)
        for (i in 0 until top.length()) {
            val c = top.getJSONObject(i)
            val name = c.optString("title", "分类")
            val img = c.optString("imageName", "icon_28")
            val parentId = insert(db, "category", ContentValues().apply {
                put("name", name)
                put("type", RecordType.EXPENSE.name)
                put("icon_key", img)
                put("color_hex", expensePalette[i % expensePalette.size])
                put("sort", order++)
                put("ledger_id", ledgerId)
            })
            val subs = c.optJSONArray("subTypes")
            if (subs != null) {
                for (j in 0 until subs.length()) {
                    val s = subs.getJSONObject(j)
                    insert(db, "category", ContentValues().apply {
                        put("name", s.optString("title", "子分类"))
                        put("parent_id", parentId)
                        put("type", RecordType.EXPENSE.name)
                        put("icon_key", s.optString("imageName", img))
                        put("color_hex", expensePalette[i % expensePalette.size])
                        put("sort", j)
                        put("ledger_id", ledgerId)
                    })
                }
            }
        }
        return top.length()
    }

    private fun currentMaxSort(db: SQLiteDatabase, type: RecordType): Int {
        db.rawQuery("SELECT IFNULL(MAX(sort),0) FROM category WHERE type=? AND parent_id=0", arrayOf(type.name)).use {
            return if (it.moveToFirst()) it.getInt(0) + 1 else 0
        }
    }

    private fun readAsset(name: String): String? = runCatching {
        context.assets.open(name).bufferedReader().use { it.readText() }
    }.getOrNull()

    private fun insert(db: SQLiteDatabase, table: String, cv: ContentValues): Long =
        db.insert(table, null, cv)

    // 调色板（取自 iCost 原图实测的分类图标底色）
    val expensePalette = listOf(
        "#F0604F", "#F4776B", "#F6AA51", "#FAC74E", "#395B64", "#4E8098",
        "#66A182", "#8CB369", "#B5651D", "#8E6C88", "#5D6D7E", "#4164BA",
        "#5AA9E6", "#9B7EDE", "#E56B8C", "#57C4A3", "#A8A33A", "#C97B63",
        "#708090", "#D9A441", "#EF5441", "#E88A5B", "#7BA05B", "#6D8B96", "#B08BBB"
    )
    val incomePalette = listOf("#34C759", "#57C4A3", "#66A182", "#8CB369", "#30B27A", "#2E9E6B", "#1E7A54")
    val accountPalette = listOf("#4164BA", "#F0604F", "#395B64", "#9B7EDE", "#E56B8C", "#5D6D7E", "#F6AA51")
    val tagPalette = listOf("#999999", "#4164BA", "#F0604F", "#66A182", "#F6AA51", "#9B7EDE")

    fun seedHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
}
