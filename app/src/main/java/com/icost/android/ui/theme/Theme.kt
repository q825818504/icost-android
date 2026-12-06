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
 * 语义色板 —— 完全取自 iOS / iCost 截图实测：
 * 浅色 背景白、分组底 #F2F2F7、卡片白、分割线 #E5E5EA、次要文字 #8E8E93
 * 深色 背景纯黑、卡片 #1C1C1E、次级卡片 #2C2C2E、分割线 #38383A
 */
data class IcoSemantic(
    val expense: Color,
    val income: Color,
    val transfer: Color,
    val cardBg: Color,
    val cardBg2: Color,      // 卡片内的次级块
    val groupedBg: Color,    // 分组列表底色
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val isDark: Boolean,
)

val LocalIcoColors = staticCompositionLocalOf {
    IcoSemantic(
        expense = Color(0xFFFF3B30),
        income = Color(0xFF34C759),
        transfer = Color(0xFF007AFF),
        cardBg = Color(0xFFFFFFFF),
        cardBg2 = Color(0xFFF2F2F7),
        groupedBg = Color(0xFFF2F2F7),
        divider = Color(0xFFE5E5EA),
        textPrimary = Color(0xFF000000),
        textSecondary = Color(0xFF8E8E93),
        textTertiary = Color(0xFFC7C7CC),
        isDark = false,
    )
}

/** iOS 系统色（分类图标底色等直接用这些） */
object IosColor {
    val red = Color(0xFFFF3B30)
    val orange = Color(0xFFFF9500)
    val yellow = Color(0xFFFFCC00)
    val green = Color(0xFF34C759)
    val mint = Color(0xFF00C7BE)
    val teal = Color(0xFF30B0C7)
    val cyan = Color(0xFF32ADE6)
    val blue = Color(0xFF007AFF)
    val indigo = Color(0xFF5856D6)
    val purple = Color(0xFFAF52DE)
    val pink = Color(0xFFFF2D55)
    val brown = Color(0xFFA2845E)
    val gray = Color(0xFF8E8E93)
    val darkGray = Color(0xFF636366)

    val palette = listOf(
        red, orange, yellow, green, mint, cyan, blue, indigo, purple, pink, brown, gray
    )

    fun of(hex: String): Color = runCatching { Color(android.graphics.Color.parseColor(hex)) }
        .getOrDefault(orange)
}

/**
 * iCost 排版：大标题 28 Bold / 卡片大数字 34 Bold / 正文 15 / 辅助 11
 * 数字统一 tabular 风格（这里用系统字体 + Medium 权重模拟）
 */
val IcoTypography = Typography(
    displayLarge = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    displayMedium = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 15.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    bodySmall = TextStyle(fontSize = 13.sp),
    labelMedium = TextStyle(fontSize = 12.sp),
    labelSmall = TextStyle(fontSize = 11.sp),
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
    // iCost 主色：浅色模式用橙色（可换主题），深色模式用系统的 #FF9F0A
    val accent = if (dark) themeColor.color else themeColor.color
    val scheme = if (dark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.20f),
            onPrimaryContainer = accent,
            secondary = accent,
            background = Color(0xFF000000),
            onBackground = Color(0xFFFFFFFF),
            surface = Color(0xFF1C1C1E),
            onSurface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFF2C2C2E),
            onSurfaceVariant = Color(0xFF8E8E93),
            outline = Color(0xFF38383A),
            error = Color(0xFFFF453A),
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.12f),
            onPrimaryContainer = accent,
            secondary = accent,
            background = Color(0xFFFFFFFF),
            onBackground = Color(0xFF000000),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF000000),
            surfaceVariant = Color(0xFFF2F2F7),
            onSurfaceVariant = Color(0xFF8E8E93),
            outline = Color(0xFFE5E5EA),
            error = Color(0xFFFF3B30),
        )
    }
    val sem = IcoSemantic(
        expense = if (dark) Color(0xFFFF453A) else Color(0xFFFF3B30),
        income = if (dark) Color(0xFF30D158) else Color(0xFF34C759),
        transfer = if (dark) Color(0xFF0A84FF) else Color(0xFF007AFF),
        cardBg = if (dark) Color(0xFF1C1C1E) else Color(0xFFFFFFFF),
        cardBg2 = if (dark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7),
        groupedBg = if (dark) Color(0xFF000000) else Color(0xFFF2F2F7),
        divider = if (dark) Color(0xFF38383A) else Color(0xFFE5E5EA),
        textPrimary = if (dark) Color(0xFFFFFFFF) else Color(0xFF000000),
        textSecondary = if (dark) Color(0xFF8E8E93) else Color(0xFF8E8E93),
        textTertiary = if (dark) Color(0xFF48484A) else Color(0xFFC7C7CC),
        isDark = dark,
    )
    androidx.compose.runtime.CompositionLocalProvider(LocalIcoColors provides sem) {
        MaterialTheme(colorScheme = scheme, typography = IcoTypography, content = content)
    }
}
