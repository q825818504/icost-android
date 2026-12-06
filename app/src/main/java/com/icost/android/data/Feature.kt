package com.icost.android.data

/**
 * 功能权限层。
 *
 * 原版 iCost（iOS）通过 StoreKit2 订阅 / 永久买断（isPremiumEnabled、updateQualifyWithStoreKit2ProductIds）
 * 控制一批功能；本安卓移植版**彻底移除付费限制**：
 *  - 无内购、无订阅、无试用期、无广告；
 *  - 原版 PRO 限制项（彩色图标、无限账本、高级报表、导出、多币种、周期记账、密码锁…）全部默认开放；
 *  - 不存在"免费版上限"（账本数 / 账单数 / 账户数 / 分类数 / 导出次数均不限）。
 *
 * 这里保留一个常量开关，仅为代码可读性：任何地方都无需再判断付费状态。
 */
object Feature {

    /** 始终为 true —— 没有任何付费门控。 */
    const val ALL_UNLOCKED: Boolean = true

    /** 原版需要 PRO 的能力，这里全部可用的清单（用于「关于」页展示）。 */
    val unlockedList: List<String> = listOf(
        "无限账本 / 多账本并行",
        "无限账户与信用卡管理",
        "自定义分类 / 二级分类 / 排序",
        "线性图标 + 彩色图标 + Emoji 图标全集",
        "多币种与汇率",
        "预算与分类预算",
        "周期记账（每天 / 每周 / 每月 / 每年）",
        "统计报表：分类占比、趋势、资产分布",
        "CSV / 数据导出与备份还原",
        "应用锁（PIN）",
        "主题配色与深色模式",
        "全部标签与筛选能力",
    )

    /** 兼容旧调用点：永远视为已购买。 */
    fun isPro(): Boolean = true
}
