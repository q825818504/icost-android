package com.icost.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.ui.IconLib
import com.icost.android.ui.theme.LocalIcoColors

/** 通用白卡片容器 */
@Composable
fun IcoCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    val m = if (onClick != null) modifier.clickable { onClick() } else modifier
    Surface(
        modifier = m.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = LocalIcoColors.current.cardBg,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) { content() }
    }
}

/** 分区标题 */
@Composable
fun SectionTitle(text: String, trailing: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = LocalIcoColors.current.textSecondary,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

/** 圆形图标徽章（分类/账户通用） */
@Composable
fun IconBadge(
    icon: ImageVector,
    color: Color,
    size: Int = 40,
    content: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = Modifier.size(size.dp).clip(CircleShape).background(color.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        if (content != null) content()
        else Icon(icon, null, tint = color, modifier = Modifier.size((size * 0.55).dp))
    }
}

@Composable
fun EmojiBadge(emoji: String, color: Color, size: Int = 40) {
    Box(
        modifier = Modifier.size(size.dp).clip(CircleShape).background(color.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, fontSize = (size * 0.5).sp)
    }
}

/**
 * 分类图标：
 *  - 默认用 iCost 原版线性图标（白色描边 + 分类色圆底），与 iOS 版一致
 *  - useOriginalColor = true 时用原版彩色图标（原 PRO 的「彩色图标」）
 *  - 都取不到时退回 Material 线性图标
 */
@Composable
fun CategoryBadge(
    iconKey: String,
    colorHex: String,
    size: Int = 40,
    emoji: String? = null,
    useOriginalColor: Boolean = false,
) {
    val color = runCatching { Color(android.graphics.Color.parseColor(colorHex)) }
        .getOrDefault(Color(0xFFF0604F))
    if (emoji != null) {
        EmojiBadge(emoji, color, size)
        return
    }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    if (useOriginalColor) {
        val bmp = androidx.compose.runtime.remember(iconKey) {
            com.icost.android.ui.IconStore.bitmapByName(ctx, iconKey)
        }
        if (bmp != null) {
            Box(
                modifier = Modifier.size(size.dp).clip(CircleShape)
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.foundation.Image(
                    bitmap = bmp, contentDescription = null,
                    modifier = Modifier.size((size * 0.72).dp),
                )
            }
            return
        }
    }
    // 原版线性图标：白色描边直接放在饱和色圆底上
    val line = androidx.compose.runtime.remember(iconKey) {
        com.icost.android.ui.IconStore.lineBitmapByName(ctx, iconKey)
    }
    if (line != null) {
        Box(
            modifier = Modifier.size(size.dp).clip(CircleShape).background(color),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.foundation.Image(
                bitmap = line, contentDescription = null,
                modifier = Modifier.size((size * 0.66).dp),
            )
        }
        return
    }
    IconBadge(IconLib.forKey(iconKey), color, size, content = null)
}

/** 空状态 */
@Composable
fun EmptyView(text: String, icon: ImageVector? = null) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = LocalIcoColors.current.textSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(44.dp))
            Spacer(Modifier.height(10.dp))
        }
        Text(text, color = LocalIcoColors.current.textSecondary, fontSize = 13.sp,
            textAlign = TextAlign.Center)
    }
}

/** 顶部栏（带返回） */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IcoTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    TopAppBar(
        title = { Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Outlined.ArrowBack, "返回", modifier = Modifier.size(22.dp))
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
        ),
    )
}

/** 确认弹窗 */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "确定",
    dismissText: String = "取消",
    danger: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold) },
        text = { Text(message, fontSize = 14.sp) },
        confirmButton = {
            TextButton(onClick = { onConfirm(); onDismiss() }) {
                Text(confirmText, color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissText) } },
        shape = RoundedCornerShape(20.dp),
    )
}

/** 选择项行 */
@Composable
fun PickRow(
    label: String,
    value: String,
    selected: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 15.sp, modifier = Modifier.weight(1f))
        if (trailing != null) trailing()
        else Text(value, fontSize = 14.sp, color = LocalIcoColors.current.textSecondary)
        Spacer(Modifier.width(6.dp))
        if (selected) Icon(Icons.Outlined.Check, null, tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp))
    }
}

/** 分隔线 */
@Composable
fun ThinDivider() {
    Box(
        Modifier.fillMaxWidth().height(0.6.dp)
            .background(LocalIcoColors.current.divider)
    )
}

/** 水平选项条（周/月/年） */
@Composable
fun <T> SegmentedRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    Row(
        modifier = Modifier.clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEach { (v, label) ->
            val on = v == selected
            Box(
                modifier = Modifier.clip(RoundedCornerShape(8.dp))
                    .background(if (on) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onSelect(v) }
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Text(
                    label,
                    fontSize = 12.sp,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (on) MaterialTheme.colorScheme.primary else LocalIcoColors.current.textSecondary,
                )
            }
        }
    }
}

/** 全屏占位（加载中） */
@Composable
fun FullBox(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}
