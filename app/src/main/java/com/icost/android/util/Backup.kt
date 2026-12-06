package com.icost.android.util

import android.content.ContentValues
import com.icost.android.AppVm
import com.icost.android.data.Account
import com.icost.android.data.AccountType
import com.icost.android.data.Bill
import com.icost.android.data.Budget
import com.icost.android.data.Category
import com.icost.android.data.Ledger
import com.icost.android.data.RecordType
import com.icost.android.data.Tag
import org.json.JSONArray
import org.json.JSONObject

/** 完整数据备份 / 恢复（JSON） */
object Backup {

    private const val VERSION = 1

    fun export(vm: AppVm): String {
        val root = JSONObject()
        root.put("app", "iCost-Android")
        root.put("version", VERSION)
        root.put("exportedAt", System.currentTimeMillis())

        root.put("ledgers", JSONArray().apply {
            vm.repo.ledgers(true).forEach { l ->
                put(JSONObject().apply {
                    put("id", l.id); put("name", l.name); put("currency", l.currency)
                    put("archived", l.archived); put("sort", l.sort); put("note", l.note)
                })
            }
        })
        root.put("accounts", JSONArray().apply {
            vm.repo.accounts(true).forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id); put("name", a.name); put("type", a.type.name)
                    put("bank", a.bank); put("initialBalance", a.initialBalance)
                    put("currency", a.currency); put("creditLimit", a.creditLimit)
                    put("iconKey", a.iconKey); put("colorHex", a.colorHex); put("note", a.note)
                    put("includeInAssets", a.includeInAssets); put("archived", a.archived)
                    put("sort", a.sort)
                })
            }
        })
        root.put("categories", JSONArray().apply {
            vm.repo.categories().forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id); put("name", c.name); put("parentId", c.parentId)
                    put("type", c.type.name); put("iconKey", c.iconKey); put("colorHex", c.colorHex)
                    put("sort", c.sort); put("ledgerId", c.ledgerId); put("budget", c.budget)
                    put("isColorIcon", c.isColorIcon)
                })
            }
        })
        root.put("tags", JSONArray().apply {
            vm.repo.tags().forEach { t ->
                put(JSONObject().apply { put("id", t.id); put("name", t.name); put("colorHex", t.colorHex) })
            }
        })
        root.put("budgets", JSONArray().apply {
            vm.repo.ledgers(true).forEach { l ->
                vm.repo.budgets(l.id).forEach { b ->
                    put(JSONObject().apply {
                        put("id", b.id); put("ledgerId", b.ledgerId)
                        put("categoryId", b.categoryId); put("amount", b.amount); put("month", b.month)
                    })
                }
            }
        })
        root.put("bills", JSONArray().apply {
            vm.repo.bills().forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id); put("ledgerId", b.ledgerId); put("type", b.type.name)
                    put("amount", b.amount); put("categoryId", b.categoryId)
                    put("accountId", b.accountId); put("toAccountId", b.toAccountId)
                    put("toAmount", b.toAmount); put("date", b.date); put("note", b.note)
                    put("tagIds", b.tagIds); put("excludeFromBudget", b.excludeFromBudget)
                    put("reimbursable", b.reimbursable); put("reimbursed", b.reimbursed)
                    put("refunded", b.refunded); put("currency", b.currency)
                    put("rate", b.rate); put("createdAt", b.createdAt)
                })
            }
        })
        return root.toString(1)
    }

    /** 覆盖式恢复；返回导入的账单条数 */
    fun restore(vm: AppVm, json: String): Int {
        val root = JSONObject(json)
        val db = vm.repo.db
        db.beginTransaction()
        try {
            listOf("bill", "budget", "tag", "category", "account", "ledger").forEach {
                db.delete(it, null, null)
            }
            root.optJSONArray("ledgers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.insert("ledger", null, ContentValues().apply {
                        put("id", o.getLong("id")); put("name", o.getString("name"))
                        put("currency", o.optString("currency", "CNY"))
                        put("archived", if (o.optBoolean("archived")) 1 else 0)
                        put("sort", o.optInt("sort")); put("note", o.optString("note"))
                    })
                }
            }
            root.optJSONArray("accounts")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.insert("account", null, ContentValues().apply {
                        put("id", o.getLong("id")); put("name", o.getString("name"))
                        put("type", o.optString("type", AccountType.SAVING.name))
                        put("bank", o.optString("bank"))
                        put("initial_balance", o.optDouble("initialBalance"))
                        put("currency", o.optString("currency", "CNY"))
                        put("credit_limit", o.optDouble("creditLimit"))
                        put("icon_key", o.optString("iconKey", "account_saving"))
                        put("color_hex", o.optString("colorHex", "#FF8C42"))
                        put("note", o.optString("note"))
                        put("include_in_assets", if (o.optBoolean("includeInAssets", true)) 1 else 0)
                        put("archived", if (o.optBoolean("archived")) 1 else 0)
                        put("sort", o.optInt("sort"))
                    })
                }
            }
            root.optJSONArray("categories")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.insert("category", null, ContentValues().apply {
                        put("id", o.getLong("id")); put("name", o.getString("name"))
                        put("parent_id", o.optLong("parentId"))
                        put("type", o.optString("type", RecordType.EXPENSE.name))
                        put("icon_key", o.optString("iconKey", "icon_28"))
                        put("color_hex", o.optString("colorHex", "#FF8C42"))
                        put("sort", o.optInt("sort")); put("ledger_id", o.optLong("ledgerId"))
                        put("budget", o.optDouble("budget"))
                        put("is_color_icon", if (o.optBoolean("isColorIcon")) 1 else 0)
                    })
                }
            }
            root.optJSONArray("tags")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.insert("tag", null, ContentValues().apply {
                        put("id", o.getLong("id")); put("name", o.getString("name"))
                        put("color_hex", o.optString("colorHex", "#8C8C8C"))
                    })
                }
            }
            root.optJSONArray("budgets")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.insert("budget", null, ContentValues().apply {
                        put("id", o.getLong("id")); put("ledger_id", o.getLong("ledgerId"))
                        put("category_id", o.optLong("categoryId"))
                        put("amount", o.optDouble("amount")); put("month", o.optString("month"))
                    })
                }
            }
            var count = 0
            root.optJSONArray("bills")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.insert("bill", null, ContentValues().apply {
                        put("id", o.getLong("id")); put("ledger_id", o.getLong("ledgerId"))
                        put("type", o.optString("type", RecordType.EXPENSE.name))
                        put("amount", o.optDouble("amount"))
                        put("category_id", o.optLong("categoryId"))
                        put("account_id", o.optLong("accountId"))
                        put("to_account_id", o.optLong("toAccountId"))
                        put("to_amount", o.optDouble("toAmount"))
                        put("date", o.getLong("date")); put("note", o.optString("note"))
                        put("tag_ids", o.optString("tagIds"))
                        put("exclude_from_budget", if (o.optBoolean("excludeFromBudget")) 1 else 0)
                        put("reimbursable", if (o.optBoolean("reimbursable")) 1 else 0)
                        put("reimbursed", if (o.optBoolean("reimbursed")) 1 else 0)
                        put("refunded", if (o.optBoolean("refunded")) 1 else 0)
                        put("currency", o.optString("currency", "CNY"))
                        put("rate", o.optDouble("rate", 1.0))
                        put("created_at", o.optLong("createdAt"))
                    })
                    count++
                }
            }
            db.setTransactionSuccessful()
            vm.repo.refreshBalances()
            return count
        } finally {
            db.endTransaction()
        }
    }
}
