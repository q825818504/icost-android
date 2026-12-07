package com.icost.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBackIosNew
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.ui.theme.LocalIcoColors

/**
 * iOS / iCost 风格基础组件。
 * 尺寸按 App Store 截图实测：卡片圆角 14、页面边距 16、图标底 40、行高 56。
 */

/** 白色（深色下 #1C1C1E）圆角卡片 */
@Composable
fun IosCard(
    modifier: Modifier = Modifier,
    radius: Int = 12,
    color: Color? = null,
    onClick: (() -> Unit)? = null,
    padding: Int = 14,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sem = LocalIcoColors.current
    var m = modifier.fillMaxWidth()
    if (onClick != null) m = m.clickable { onClick() }
    Box(
        m.clip(RoundedCornerShape(radius.dp))
            .background(color ?: sem.cardBg)
    ) {
        Column(Modifier.padding(horizontal = padding.dp, vertical = padding.dp), content = content)
    }
}

/** 卡片内次级块（浅灰 / #2C2C2E） */
@Composable
fun IosInnerBox(
    modifier: Modifier = Modifier,
    radius: Int = 10,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sem = LocalIcoColors.current
    Column(
        modifier.clip(RoundedCornerShape(radius.dp)).background(sem.cardBg2)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        content = content,
    )
}

/** 页面大标题栏：左 操作 / 标题 / 右 操作 */
@Composable
fun IosPageHeader(
    title: String,
    left: (@Composable () -> Unit)? = null,
    right: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (left != null) left()
        Text(
            title,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp,
            modifier = Modifier.padding(start = if (left != null) 8.dp else 0.dp),
        )
        Spacer(Modifier.weight(1f))
        right?.invoke()
    }
}

/** 圆形彩色图标（iCost 的分类/账户图标就是这种：彩色底 + 白色图形） */
@Composable
fun IosCircleIcon(
    icon: ImageVector,
    color: Color,
    size: Int = 40,
    solid: Boolean = true,
) {
    Box(
        Modifier.size(size.dp).clip(CircleShape)
            .background(if (solid) color else color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon, null,
            tint = if (solid) Color.White else color,
            modifier = Modifier.size((size * 0.5).dp),
        )
    }
}

/** 分组标题行（左标题 + 右汇总/箭头） */
@Composable
fun IosSectionHeader(
    title: String,
    trailingText: String = "",
    showChevron: Boolean = true,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val sem = LocalIcoColors.current
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = sem.textPrimary)
        Spacer(Modifier.weight(1f))
        if (trailing != null) {
            trailing()
        } else {
            if (trailingText.isNotBlank()) {
                Text(trailingText, fontSize = 12.sp, color = sem.textSecondary)
            }
            if (showChevron) {
                Icon(Icons.Outlined.ChevronRight, null, tint = sem.textTertiary,
                    modifier = Modifier.size(16.dp))
            }
        }
    }
}

/** 胶囊标签 */
@Composable
fun IosPill(
    text: String,
    color: Color,
    filled: Boolean = false,
    fontSize: Int = 10,
) {
    val sem = LocalIcoColors.current
    Box(
        Modifier.clip(RoundedCornerShape(5.dp))
            .background(if (filled) color else color.copy(alpha = 0.14f))
            .padding(horizontal = 5.dp, vertical = 1.5.dp),
    ) {
        Text(
            text, fontSize = fontSize.sp,
            color = if (filled) Color.White else color,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** iOS 分段控件（周/月/年） */
@Composable
fun <T> IosSegmented(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sem = LocalIcoColors.current
    Row(
        modifier.clip(RoundedCornerShape(10.dp)).background(sem.cardBg2).padding(3.dp),
    ) {
        options.forEach { (v, label) ->
            val on = v == selected
            Box(
                Modifier.clip(RoundedCornerShape(8.dp))
                    .background(if (on) (if (sem.isDark) Color(0xFF3A3A3A) else Color.White) else Color.Transparent)
                    .clickable { onSelect(v) }
                    .padding(horizontal = 20.dp, vertical = 9.dp),
            ) {
                Text(
                    label, fontSize = 17.sp,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (on) sem.textPrimary else sem.textSecondary,
                )
            }
        }
    }
}

/** 筛选胶囊（筛选器样式：深灰底 + 文字 + 箭头） */
@Composable
fun IosFilterChip(
    label: String,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    val sem = LocalIcoColors.current
    Box(
        Modifier.clip(RoundedCornerShape(8.dp))
            .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else sem.cardBg2)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            label, fontSize = 12.sp,
            color = if (active) MaterialTheme.colorScheme.primary else sem.textSecondary,
            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
        )
    }
}

/** 细进度条 */
@Composable
fun IosProgress(
    progress: Float,
    color: Color,
    height: Int = 6,
    trackColor: Color? = null,
) {
    val sem = LocalIcoColors.current
    Box(
        Modifier.fillMaxWidth().height(height.dp).clip(RoundedCornerShape((height / 2).dp))
            .background(trackColor ?: sem.cardBg2),
    ) {
        Box(
            Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(height.dp)
                .clip(RoundedCornerShape((height / 2).dp))
                .background(color),
        )
    }
}

/** 返回按钮（iOS 样式：< 标题） */
@Composable
fun IosBackTitle(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.clickable { onClick() }.padding(vertical = 4.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.ArrowBackIosNew, null,
            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(text, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
    }
}

/** 头像占位（原版右上角头像） */
@Composable
fun IosAvatar(size: Int = 30, onClick: (() -> Unit)? = null) {
    val sem = LocalIcoColors.current
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(sem.cardBg2)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .border(0.5.dp, sem.divider, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text("🙂", fontSize = (size * 0.5).sp)
    }
}

/** 空态 */
@Composable
fun IosEmpty(text: String) {
    val sem = LocalIcoColors.current
    Box(Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
        Text(text, fontSize = 13.sp, color = sem.textSecondary)
    }
}

/** 单行信息行（左标题 + 右值 + 箭头） */
@Composable
fun IosRow(
    title: String,
    value: String = "",
    icon: ImageVector? = null,
    iconColor: Color? = null,
    chevron: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val sem = LocalIcoColors.current
    Row(
        Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = iconColor ?: MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(11.dp))
        }
        Text(title, fontSize = 15.sp, modifier = Modifier.weight(1f),
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (value.isNotBlank()) {
            Text(value, fontSize = 13.sp, color = sem.textSecondary)
        }
        if (chevron) {
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Outlined.ChevronRight, null, tint = sem.textTertiary,
                modifier = Modifier.size(16.dp))
        }
    }
}

/** 分组卡片：iOS 风格（一组行放在一个圆角卡里，带分割线） */
@Composable
fun IosGroupCard(
    modifier: Modifier = Modifier,
    radius: Int = 12,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sem = LocalIcoColors.current
    Column(
        modifier.clip(RoundedCornerShape(radius.dp)).background(sem.cardBg),
        content = content,
    )
}

/** 卡片内分割线（左缩进 14） */
@Composable
fun IosDivider(indent: Int = 14) {
    val sem = LocalIcoColors.current
    Box(
        Modifier.fillMaxWidth().padding(start = indent.dp)
            .height(0.6.dp).background(sem.divider)
    )
}
