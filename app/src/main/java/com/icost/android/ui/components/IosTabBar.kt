package com.icost.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.ui.theme.LocalIcoColors

/**
 * iCost 底部 Tab Bar（iOS UITabBar 尺寸规范）：
 *   高 49dp + 导航栏安全区，顶部 0.5dp 分割线，
 *   图标 24dp / 文字 10sp，选中用主色（浅色 #FF9500 / 深色 #FF9F0A），未选中 #8E8E93。
 */
data class IosTabItem(
    val key: String,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun IosBottomBar(
    items: List<IosTabItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val sem = LocalIcoColors.current
    val accent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    Column(
        Modifier.fillMaxWidth()
            .background(if (sem.isDark) Color(0xFF1C1C1C) else Color.White)
    ) {
        // 顶部细分隔线
        Box(
            Modifier.fillMaxWidth().height(0.5.dp)
                .background(if (sem.isDark) Color(0xFF38383A) else Color(0xFFE5E5EA))
        )
        Row(
            Modifier.fillMaxWidth().height(49.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { i, item ->
                val on = i == selected
                Column(
                    Modifier.weight(1f).clickable { onSelect(i) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        item.icon, item.label,
                        tint = if (on) accent else Color(0xFF8E8E93),
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        item.label,
                        fontSize = 10.sp,
                        fontWeight = if (on) FontWeight.Medium else FontWeight.Normal,
                        color = if (on) accent else Color(0xFF8E8E93),
                    )
                }
            }
        }
        Spacer(Modifier.navigationBarsPadding())
    }
}
