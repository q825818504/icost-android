package com.icost.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.icost.android.ui.DarkMode
import com.icost.android.ui.ThemeColor

/**
 * iCost 实测色板（从 App Store 1242×2208 原图逐像素采样）：
 *
 * 浅色：页面底 #F4F4F4 · 卡片 #FFFFFF · 主文字 #000000 · 次文字 #999999
 *      分隔线 #ECECEC · 卡片内次级 #F0F0F0
 *      珊瑚红 #EF5441 / 图标红 #F0604F · 橙 #F6AA51 · 金 #FAC74E · 深青 #395B64
 * 深色：页面底 #111111 · 卡片 #1C1C1C · 次级 #232323 · 次文字 #666666 · 高亮红 #FD7C64
 */
data class IcoSemantic(
    val expense: Color,
    val income: Color,
    val transfer: Color,
    val cardBg: Color,
    val cardBg2: Color,      // 卡片内次级块
    val pageBg: Color,       // 页面底色（分组列表底）
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val red: Color,          // 原版珊瑚红
    val orange: Color,
    val gold: Color,
    val deepTeal: Color,
    val isDark: Boolean,
)

val LocalIcoColors = staticCompositionLocalOf {
    IcoSemantic(
        expense = Color(0xFFEF5441),
        income = Color(0xFF34C759),
        transfer = Color(0xFF007AFF),
        cardBg = Color(0xFFFFFFFF),
        cardBg2 = Color(0xFFF0F0F0),
        pageBg = Color(0xFFF4F4F4),
        divider = Color(0xFFECECEC),
        textPrimary = Color(0xFF000000),
        textSecondary = Color(0xFF999999),
        textTertiary = Color(0xFFBFBFBF),
        red = Color(0xFFEF5441),
        orange = Color(0xFFF6AA51),
        gold = Color(0xFFFAC74E),
        deepTeal = Color(0xFF395B64),
        isDark = false,
    )
}

/** 原版分类图标底色（从截图中同一分类的圆形取样） */
object IcoPalette {
    val red = Color(0xFFF0604F)
    val coral = Color(0xFFF4776B)
    val orange = Color(0xFFF6AA51)
    val gold = Color(0xFFFAC74E)
    val deepTeal = Color(0xFF395B64)
    val teal = Color(0xFF4E8098)
    val green = Color(0xFF66A182)
    val sage = Color(0xFF8CB369)
    val brown = Color(0xFFB5651D)
    val plum = Color(0xFF8E6C88)
    val slate = Color(0xFF5D6D7E)
    val blue = Color(0xFF4164BA)
    val sky = Color(0xFF5AA9E6)
    val purple = Color(0xFF9B7EDE)
    val pink = Color(0xFFE56B8C)
    val mint = Color(0xFF57C4A3)
    val olive = Color(0xFFA8A33A)
    val clay = Color(0xFFC97B63)
    val steel = Color(0xFF708090)
    val mustard = Color(0xFFD9A441)

    val list = listOf(
        red, coral, orange, gold, deepTeal, teal, green, sage,
        brown, plum, slate, blue, sky, purple, pink, mint,
        olive, clay, steel, mustard,
    )

    /** 兼容旧的 hex 字符串入口 */
    fun of(hex: String): Color =
        runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(red)
}

val IcoTypography = Typography(
    displayLarge = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp),
    displayMedium = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
    headlineMedium = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 17.sp),
    bodyMedium = TextStyle(fontSize = 15.sp),
    bodySmall = TextStyle(fontSize = 14.sp),
    labelMedium = TextStyle(fontSize = 13.sp),
    labelSmall = TextStyle(fontSize = 12.sp),
)

@Composable
fun IcostTheme(
    themeColor: ThemeColor,
    darkMode: DarkMode,
    content: @Composable () -> Unit,
) {
    val dark = when (darkMode) {
        DarkMode.SYSTEM -> isSystemInDarkTheme()
        DarkMode.LIGHT -> false
        DarkMode.DARK -> true
    }
    val accent = themeColor.color
    val scheme = if (dark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.22f),
            onPrimaryContainer = accent,
            secondary = accent,
            background = Color(0xFF000000),
            onBackground = Color(0xFFFFFFFF),
            surface = Color(0xFF2C2C2E),
            onSurface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFF3A3A3C),
            onSurfaceVariant = Color(0xFF888888),
            outline = Color(0xFF3A3A3C),
            error = Color(0xFFFD7C64),
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.12f),
            onPrimaryContainer = accent,
            secondary = accent,
            background = Color(0xFFF4F4F4),
            onBackground = Color(0xFF000000),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF000000),
            surfaceVariant = Color(0xFFF0F0F0),
            onSurfaceVariant = Color(0xFF999999),
            outline = Color(0xFFECECEC),
            error = Color(0xFFEF5441),
        )
    }
    val sem = IcoSemantic(
        expense = if (dark) Color(0xFFFD7C64) else Color(0xFFEF5441),
        income = if (dark) Color(0xFF30D158) else Color(0xFF34C759),
        transfer = if (dark) Color(0xFF5AA9E6) else Color(0xFF007AFF),
        cardBg = if (dark) Color(0xFF2C2C2E) else Color(0xFFFFFFFF),
        cardBg2 = if (dark) Color(0xFF3A3A3C) else Color(0xFFF0F0F0),
        pageBg = if (dark) Color(0xFF000000) else Color(0xFFF4F4F4),
        divider = if (dark) Color(0xFF3A3A3C) else Color(0xFFECECEC),
        textPrimary = if (dark) Color(0xFFFFFFFF) else Color(0xFF000000),
        textSecondary = if (dark) Color(0xFF888888) else Color(0xFF999999),
        textTertiary = if (dark) Color(0xFF555555) else Color(0xFFBFBFBF),
        red = if (dark) Color(0xFFFD7C64) else Color(0xFFEF5441),
        orange = Color(0xFFF6AA51),
        gold = Color(0xFFFAC74E),
        deepTeal = Color(0xFF395B64),
        isDark = dark,
    )
    androidx.compose.runtime.CompositionLocalProvider(LocalIcoColors provides sem) {
        MaterialTheme(colorScheme = scheme, typography = IcoTypography, content = content)
    }
}
