package com.icost.android.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.ui.IconStore
import com.icost.android.ui.components.IcoTopBar
import com.icost.android.ui.theme.LocalIcoColors

/**
 * 原版图标库预览：展示从 IPA Assets.car 中提取的 760 个 iCost 图标。
 * 这是原版「彩色图标(PRO)」资源，本版免费开放。
 */
@Composable
fun IconGalleryScreen(onClose: () -> Unit) {
    val ctx = LocalContext.current
    val sem = LocalIcoColors.current
    var ready by remember { mutableStateOf(false) }
    var group by remember { mutableStateOf("全部") }

    LaunchedEffect(Unit) {
        IconStore.ensureLoaded(ctx)
        ready = true
    }

    val all = IconStore.all
    val groups = remember(all) { listOf("全部") + all.map { it.group }.distinct() }
    val shown = remember(all, group) {
        if (group == "全部") all else all.filter { it.group == group }
    }

    Scaffold(topBar = { IcoTopBar("原版图标库（${all.size}）", onClose) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).statusBarsPadding()) {
            Text(
                "从 Assets.car 提取的 iCost 原版图标，全部免费使用",
                fontSize = 12.sp, color = sem.textSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            // 分组筛选
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(groups.size) { i ->
                    val g = groups[i]
                    val on = group == g
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (on) androidx.compose.material3.MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                else sem.cardBg2
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .then(
                                Modifier.clickableNoRipple { group = g }
                            ),
                    ) {
                        Text(
                            g, fontSize = 12.sp,
                            color = if (on) androidx.compose.material3.MaterialTheme.colorScheme.primary else sem.textSecondary,
                            fontWeight = if (on) FontWeight.Medium else FontWeight.Normal,
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            if (!ready) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("加载中…", fontSize = 13.sp, color = sem.textSecondary)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(12.dp)) {
                    items((shown.size + 5) / 6) { ri ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            shown.drop(ri * 6).take(6).forEach { e ->
                                Column(
                                    Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Box(
                                        Modifier.size(48.dp).clip(CircleShape)
                                            .background(sem.pageBg),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        val bmp = IconStore.bitmap(ctx, e.index)
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp, contentDescription = e.title,
                                                modifier = Modifier.size(34.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        e.title.take(4), fontSize = 8.sp,
                                        color = sem.textSecondary, maxLines = 1,
                                    )
                                }
                            }
                            repeat(6 - shown.drop(ri * 6).take(6).size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 无涟漪点击（避免额外依赖） */
private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
    this.clickable(
        interactionSource = MutableInteractionSource(),
        indication = null,
        onClick = onClick,
    )
