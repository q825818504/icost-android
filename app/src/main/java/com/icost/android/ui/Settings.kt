package com.icost.android.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color

/** 主题色方案（对应原版的多套主题） */
enum class ThemeColor(val label: String, val seed: Long) {
    ORANGE("元气橙", 0xFFFF8C42),
    RED("活力红", 0xFFE5383B),
    PINK("樱花粉", 0xFFE56B6F),
    PURPLE("暮山紫", 0xFF8E7DBE),
    BLUE("深海蓝", 0xFF4A6FA5),
    TEAL("薄荷绿", 0xFF2A9D8F),
    GREEN("原野绿", 0xFF43AA8B),
    BROWN("咖啡棕", 0xFF8D6E63),
    GRAY("石墨灰", 0xFF577590);

    val color: Color get() = Color(seed)
}

enum class DarkMode(val label: String) { SYSTEM("跟随系统"), LIGHT("浅色"), DARK("深色") }

data class Settings(
    val currentLedgerId: Long = 0L,
    val themeColor: ThemeColor = ThemeColor.ORANGE,
    val darkMode: DarkMode = DarkMode.SYSTEM,
    val currency: String = "CNY",
    val weekStartMonday: Boolean = true,
    val decimalDigits: Int = 2,
    val pinHash: String = "",
    val showCents: Boolean = true,
    val recordHaptic: Boolean = true,
    val firstRun: Boolean = true,
    val showAssetOnHome: Boolean = true,
    val keypadStyle: Int = 1,
)

/** 轻量设置存储。所有"高级/专业"开关默认开启，无任何付费限制。 */
class SettingsStore(context: Context) {
    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("icost_settings", Context.MODE_PRIVATE)

    fun load(): Settings = Settings(
        currentLedgerId = sp.getLong("ledger", 0L),
        themeColor = runCatching { ThemeColor.valueOf(sp.getString("theme", "ORANGE")!!) }
            .getOrDefault(ThemeColor.ORANGE),
        darkMode = runCatching { DarkMode.valueOf(sp.getString("dark", "SYSTEM")!!) }
            .getOrDefault(DarkMode.SYSTEM),
        currency = sp.getString("currency", "CNY") ?: "CNY",
        weekStartMonday = sp.getBoolean("weekMonday", true),
        decimalDigits = sp.getInt("decimals", 2),
        pinHash = sp.getString("pin", "") ?: "",
        showCents = sp.getBoolean("cents", true),
        recordHaptic = sp.getBoolean("haptic", true),
        firstRun = sp.getBoolean("firstRun", true),
        showAssetOnHome = sp.getBoolean("assetHome", true),
        keypadStyle = sp.getInt("keypad", 1),
    )

    fun save(s: Settings) {
        sp.edit()
            .putLong("ledger", s.currentLedgerId)
            .putString("theme", s.themeColor.name)
            .putString("dark", s.darkMode.name)
            .putString("currency", s.currency)
            .putBoolean("weekMonday", s.weekStartMonday)
            .putInt("decimals", s.decimalDigits)
            .putString("pin", s.pinHash)
            .putBoolean("cents", s.showCents)
            .putBoolean("haptic", s.recordHaptic)
            .putBoolean("firstRun", s.firstRun)
            .putBoolean("assetHome", s.showAssetOnHome)
            .putInt("keypad", s.keypadStyle)
            .apply()
    }
}

/** 货币（源自 IPA 内 rate.json 的真实币种表，CNY 为基准） */
object Currencies {
    data class C(val code: String, val name: String, val symbol: String)

    val list = listOf(
        C("CNY", "人民币", "¥"), C("USD", "美元", "$"), C("EUR", "欧元", "€"),
        C("JPY", "日元", "¥"), C("GBP", "英镑", "£"), C("HKD", "港币", "HK$"),
        C("TWD", "新台币", "NT$"), C("KRW", "韩元", "₩"), C("AUD", "澳元", "A$"),
        C("CAD", "加元", "C$"), C("SGD", "新加坡元", "S$"), C("CHF", "瑞士法郎", "CHF"),
        C("THB", "泰铢", "฿"), C("MYR", "林吉特", "RM"), C("RUB", "卢布", "₽"),
        C("INR", "印度卢比", "₹"), C("BRL", "雷亚尔", "R$"), C("NZD", "新西兰元", "NZ$"),
        C("MOP", "澳门元", "MOP$"), C("PHP", "菲律宾比索", "₱"), C("VND", "越南盾", "₫"),
        C("IDR", "印尼盾", "Rp"), C("AED", "迪拉姆", "د.إ"), C("SAR", "里亚尔", "﷼"),
        C("TRY", "里拉", "₺"), C("ZAR", "兰特", "R"), C("SEK", "瑞典克朗", "kr"),
        C("NOK", "挪威克朗", "kr"), C("DKK", "丹麦克朗", "kr"), C("PLN", "兹罗提", "zł"),
        C("MXN", "墨西哥比索", "Mex$"), C("ARS", "阿根廷比索", "AR$"), C("CLP", "智利比索", "CLP$"),
        C("EGP", "埃及镑", "E£"), C("NGN", "奈拉", "₦"), C("PKR", "巴基斯坦卢比", "₨"),
        C("BDT", "塔卡", "৳"), C("LKR", "斯里兰卡卢比", "Rs"), C("MMK", "缅元", "K"),
        C("KHR", "瑞尔", "៛"), C("LAK", "基普", "₭"), C("MNT", "图格里克", "₮"),
        C("KZT", "坚戈", "₸"), C("UAH", "格里夫纳", "₴"), C("CZK", "捷克克朗", "Kč"),
        C("HUF", "福林", "Ft"), C("RON", "列伊", "lei"), C("ILS", "新谢克尔", "₪"),
        C("QAR", "卡塔尔里亚尔", "QR"), C("KWD", "科威特第纳尔", "KD"), C("BHD", "巴林第纳尔", "BD"),
        C("OMR", "阿曼里亚尔", "OMR"), C("JOD", "约旦第纳尔", "JD"), C("LBP", "黎巴嫩镑", "L£"),
        C("ISK", "冰岛克朗", "kr"), C("BGN", "列弗", "лв"), C("HRK", "库纳", "kn"),
        C("RSD", "第纳尔", "дин"), C("GEL", "拉里", "₾"), C("AMD", "德拉姆", "֏"),
        C("AZN", "马纳特", "₼"), C("BYN", "白俄罗斯卢布", "Br"), C("UZS", "苏姆", "so'm"),
    )

    fun byCode(code: String): C = list.firstOrNull { it.code == code } ?: list[0]
    fun symbol(code: String): String = byCode(code).symbol
}
