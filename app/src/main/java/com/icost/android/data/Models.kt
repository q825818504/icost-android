package com.icost.android.data

/** 记账类型 */
enum class RecordType { EXPENSE, INCOME, TRANSFER }

/** 账户类型 */
enum class AccountType {
    CASH,      // 现金
    SAVING,    // 储蓄卡
    CREDIT,    // 信用卡
    INVEST,    // 投资/理财
    DEBT,      // 借入/负债
    EXTERNAL;  // 外部账户

    val label: String
        get() = when (this) {
            CASH -> "现金"
            SAVING -> "储蓄"
            CREDIT -> "信用卡"
            INVEST -> "理财"
            DEBT -> "负债"
            EXTERNAL -> "外部账户"
        }

    /** 是否计入净资产 */
    val inAsset: Boolean
        get() = this != EXTERNAL
}

data class Ledger(
    val id: Long = 0,
    val name: String,
    val currency: String = "CNY",
    val archived: Boolean = false,
    val sort: Int = 0,
    val note: String = "",
)

data class Account(
    val id: Long = 0,
    val name: String,
    val type: AccountType = AccountType.SAVING,
    val bank: String = "",
    val balance: Double = 0.0,
    val initialBalance: Double = 0.0,
    val currency: String = "CNY",
    val creditLimit: Double = 0.0,
    val iconKey: String = "account_saving",
    val colorHex: String = "#FF8C42",
    val note: String = "",
    val includeInAssets: Boolean = true,
    val archived: Boolean = false,
    val sort: Int = 0,
)

data class Category(
    val id: Long = 0,
    val name: String,
    val parentId: Long = 0L,
    val type: RecordType = RecordType.EXPENSE,
    val iconKey: String = "icon_28",
    val colorHex: String = "#FF8C42",
    val sort: Int = 0,
    val ledgerId: Long = 0L,       // 0 = 全局分类
    val budget: Double = 0.0,      // 分类月度预算
    val isColorIcon: Boolean = false, // 彩色图标（原版 PRO 功能，此处默认可用）
) {
    val isTop: Boolean get() = parentId == 0L
}

data class Bill(
    val id: Long = 0,
    val ledgerId: Long,
    val type: RecordType,
    val amount: Double,
    val categoryId: Long = 0L,
    val accountId: Long = 0L,
    val toAccountId: Long = 0L,
    val toAmount: Double = 0.0,
    val date: Long,
    val note: String = "",
    val tagIds: String = "",          // 逗号分隔的标签 id
    val excludeFromBudget: Boolean = false,
    val reimbursable: Boolean = false,
    val reimbursed: Boolean = false,
    val refunded: Boolean = false,
    val currency: String = "CNY",
    val rate: Double = 1.0,
    val imagePath: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

data class Tag(val id: Long = 0, val name: String, val colorHex: String = "#8C8C8C")

data class Budget(
    val id: Long = 0,
    val ledgerId: Long,
    val categoryId: Long = 0L,   // 0 = 总预算
    val amount: Double = 0.0,
    val month: String = "",      // yyyy-MM，空 = 每月重复
)

data class Recurring(
    val id: Long = 0,
    val ledgerId: Long,
    val type: RecordType,
    val amount: Double,
    val categoryId: Long,
    val accountId: Long,
    val toAccountId: Long = 0L,
    val note: String = "",
    val freq: String = "MONTHLY", // DAILY / WEEKLY / MONTHLY / YEARLY
    val dayOfMonth: Int = 1,
    val hour: Int = 9,
    val minute: Int = 0,
    val enabled: Boolean = true,
    val lastRun: Long = 0L,
)

/** 存钱计划（对应原版「定额存钱 / 灵活存钱」） */
data class SavingsPlan(
    val id: Long = 0,
    val name: String,
    val type: String = "FLEX",       // FIXED 定额 / FLEX 灵活
    val targetAmount: Double = 0.0,
    val savedAmount: Double = 0.0,
    val startDate: Long = 0L,
    val endDate: Long = 0L,
    val iconKey: String = "saving_home",
    val colorHex: String = "#FF453A",
    val freq: String = "",           // 定额存钱：每周/每月
    val accountId: Long = 0L,
    val note: String = "",
) {
    val progress: Float
        get() = if (targetAmount <= 0) 0f else (savedAmount / targetAmount).toFloat().coerceIn(0f, 1f)
    val remain: Double get() = (targetAmount - savedAmount).coerceAtLeast(0.0)
}

/** 首页/报表用的聚合结果 */
data class CategorySum(val categoryId: Long, val total: Double)
data class AccountSum(val accountId: Long, val total: Double)
data class DaySum(val day: String, val expense: Double, val income: Double)
