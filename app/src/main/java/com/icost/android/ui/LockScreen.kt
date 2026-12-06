package com.icost.android.ui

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.ui.theme.LocalIcoColors

/** 应用锁（PIN 解锁）——原版属于付费/高级功能，本版免费开放 */
@Composable
fun LockScreen(vm: AppVm, onUnlock: () -> Unit) {
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val sem = LocalIcoColors.current

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(70.dp))
        Icon(Icons.Outlined.Lock, null, tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(14.dp))
        Text("iCost 已加锁", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(
            if (error) "PIN 不正确，请重试" else "请输入 PIN 解锁",
            fontSize = 12.5.sp,
            color = if (error) MaterialTheme.colorScheme.error else sem.textSecondary,
        )
        Spacer(Modifier.height(26.dp))
        // PIN 圆点
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(maxOf(input.length, 4).coerceAtMost(6)) { i ->
                Box(
                    Modifier.size(13.dp).clip(CircleShape)
                        .background(
                            if (i < input.length) MaterialTheme.colorScheme.primary
                            else sem.divider
                        ),
                )
            }
        }
        Spacer(Modifier.height(34.dp))
        // 键盘
        listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "⌫"),
        ).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                row.forEach { k ->
                    if (k.isBlank()) {
                        Spacer(Modifier.size(74.dp).padding(6.dp))
                    } else {
                        Box(
                            Modifier.padding(6.dp).size(74.dp).clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable {
                                    error = false
                                    when (k) {
                                        "⌫" -> if (input.isNotEmpty()) input = input.dropLast(1)
                                        else -> {
                                            if (input.length < 6) {
                                                input += k
                                                val h = input.hashCode().toString()
                                                if (h == vm.settings.pinHash) onUnlock()
                                                else if (input.length >= 4) {
                                                    val h4 = input.hashCode().toString()
                                                    if (h4 == vm.settings.pinHash) onUnlock()
                                                }
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(k, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            "忘记 PIN？清除应用数据可重置（会丢失本地账本）",
            fontSize = 10.5.sp, color = sem.textSecondary,
        )
    }
}
