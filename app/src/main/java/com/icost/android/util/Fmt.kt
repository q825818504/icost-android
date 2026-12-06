package com.icost.android.util

import java.util.Calendar
import java.util.Locale

object Fmt {

    /** 金额格式化：千分位 + 可选小数 */
    fun money(v: Double, digits: Int = 2, symbol: String = ""): String {
        val neg = v < 0
        val abs = kotlin.math.abs(v)
        val s = String.format(Locale.US, "%,.${digits}f", abs)
        return (if (neg) "-" else "") + symbol + s
    }

    /** 紧凑金额：1.2万 / 3.4亿，用于卡片大数字 */
    fun compact(v: Double, symbol: String = ""): String {
        val a = kotlin.math.abs(v)
        val sign = if (v < 0) "-" else ""
        return when {
            a >= 100_000_000 -> sign + symbol + String.format(Locale.US, "%.2f亿", a / 100_000_000)
            a >= 10_000 -> sign + symbol + String.format(Locale.US, "%.2f万", a / 10_000)
            else -> money(v, if (a % 1.0 == 0.0) 0 else 2, symbol)
        }
    }

    fun dateLabel(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        val now = Calendar.getInstance()
        val sameYear = c.get(Calendar.YEAR) == now.get(Calendar.YEAR)
        val doy = dayOfYear(c)
        val doyNow = dayOfYear(now)
        return when {
            sameYear && doy == doyNow -> "今天"
            sameYear && doy == doyNow - 1 -> "昨天"
            sameYear && doy == doyNow - 2 -> "前天"
            else -> "${c.get(Calendar.MONTH) + 1}月${c.get(Calendar.DAY_OF_MONTH)}日"
        }
    }

    fun dayOfYear(c: Calendar): Int = c.get(Calendar.DAY_OF_YEAR) + c.get(Calendar.YEAR) * 366

    fun monthLabel(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return "${c.get(Calendar.YEAR)}年${c.get(Calendar.MONTH) + 1}月"
    }

    fun monthKey(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return "%04d-%02d".format(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1)
    }

    fun weekLabel(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return "${c.get(Calendar.MONTH) + 1}月${c.get(Calendar.DAY_OF_MONTH)}日"
    }

    fun timeLabel(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return "%02d:%02d".format(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
    }

    fun weekday(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return when (c.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "周一"; Calendar.TUESDAY -> "周二"; Calendar.WEDNESDAY -> "周三"
            Calendar.THURSDAY -> "周四"; Calendar.FRIDAY -> "周五"; Calendar.SATURDAY -> "周六"
            else -> "周日"
        }
    }

    /** 月份区间：返回 [起, 止) */
    fun monthRange(year: Int, month0: Int): Pair<Long, Long> {
        val c = Calendar.getInstance()
        c.set(year, month0, 1, 0, 0, 0)
        c.set(Calendar.MILLISECOND, 0)
        val from = c.timeInMillis
        c.add(Calendar.MONTH, 1)
        return from to c.timeInMillis
    }

    fun monthRangeOf(ms: Long): Pair<Long, Long> {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return monthRange(c.get(Calendar.YEAR), c.get(Calendar.MONTH))
    }

    fun dayRangeOf(ms: Long): Pair<Long, Long> {
        val c = Calendar.getInstance().apply {
            timeInMillis = ms
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val from = c.timeInMillis
        c.add(Calendar.DAY_OF_MONTH, 1)
        return from to c.timeInMillis
    }

    fun yearRangeOf(ms: Long): Pair<Long, Long> {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return monthRange(c.get(Calendar.YEAR), 0).first to monthRange(c.get(Calendar.YEAR), 11).second
    }

    fun weekRangeOf(ms: Long, mondayFirst: Boolean): Pair<Long, Long> {
        val c = Calendar.getInstance().apply {
            timeInMillis = ms
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val dow = c.get(Calendar.DAY_OF_WEEK)
        val delta = if (mondayFirst) {
            if (dow == Calendar.SUNDAY) -6 else Calendar.MONDAY - dow
        } else {
            Calendar.SUNDAY - dow
        }
        c.add(Calendar.DAY_OF_MONTH, delta)
        val from = c.timeInMillis
        c.add(Calendar.DAY_OF_MONTH, 7)
        return from to c.timeInMillis
    }

    fun now(): Long = System.currentTimeMillis()

    /** 分组键：2023-09-08 */
    fun dayKey(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return "%04d-%02d-%02d".format(
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)
        )
    }

    /** 首页分组标题：09/08 星期五 */
    fun dayTitle(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return "%02d/%02d %s".format(
            c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH), weekday(ms)
        )
    }

    /** 2023年9月 */
    fun yearMonthCn(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return "${c.get(Calendar.YEAR)}年${c.get(Calendar.MONTH) + 1}月"
    }

    /** 2023年10月3日 */
    fun dateCn(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return "${c.get(Calendar.YEAR)}年${c.get(Calendar.MONTH) + 1}月${c.get(Calendar.DAY_OF_MONTH)}日"
    }

    /** 2023年09月（预算页风格） */
    fun yearMonth2(ms: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ms }
        return "%04d年%02d月".format(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1)
    }

    /** 友好日期时间：今天 12:30 / 昨天 09:00 / 3月5日 18:20 */
    fun friendlyDateTime(ms: Long): String = dateLabel(ms) + " " + timeLabel(ms)
}
