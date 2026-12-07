package com.icost.android.ui.savings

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.SavingsPlan
import com.icost.android.ui.Currencies
import com.icost.android.ui.IconLib
import com.icost.android.ui.components.IosAvatar
import com.icost.android.ui.components.IosBackTitle
import com.icost.android.ui.components.IosCircleIcon
import com.icost.android.ui.components.IosPill
import com.icost.android.ui.components.IosProgress
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt

/**
 * 存钱计划 —— 照 App Store 截图 4：
 * 存钱                                  [头像]
 * [ 定额存钱 ] [ 灵活存钱 ]
 * 我的计划
 * ┌ [icon] 提前还房贷 💰 灵活存钱            ›
 * │        2022年10月3日 - 2024年10月3日
 * │        目标金额: ¥500,000.00
 * │        ┌ ● 已存金额 ┬ ● 剩余未存 ┐
 * │        │ ¥100,000  │ ¥400,000  │
 * │        └───────────┴───────────┘
 * │        [=====           ] 20.00%
 * └────────────────────────────────────
 */
@Composable
fun SavingsScreen(vm: AppVm, onBack: () -> Unit) {
    val sem = LocalIcoColors.current
    val symbol = Currencies.symbol(vm.settings.currency)
    var tab by remember { mutableStateOf(1) } // 0 定额 1 灵活
    var plans by remember { mutableStateOf(vm.repo.savings()) }
    var editing by remember { mutableStateOf<SavingsPlan?>(null) }
    var creating by remember { mutableStateOf(false) }

    val shown = plans.filter { (it.type == "FIXED") == (tab == 0) }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 40.dp),
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("存钱", fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp)
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.size(28.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary).clickable { creating = true },
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Outlined.Add, "新建计划", tint = Color.White, modifier = Modifier.size(19.dp)) }
                Spacer(Modifier.width(8.dp))
                IosAvatar(30) { }
            }
        }

        // 分段：定额 / 灵活
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(0 to "定额存钱", 1 to "灵活存钱").forEach { (i, label) ->
                    val on = tab == i
                    Row(
                        Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                            .background(if (on) (if (sem.isDark) Color(0xFF2C2C2E) else Color.White) else sem.cardBg2)
                            .clickable { tab = i }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(24.dp).clip(CircleShape).background(
                                if (on) MaterialTheme.colorScheme.primary else sem.textTertiary
                            ),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Outlined.Savings, null, tint = Color.White, modifier = Modifier.size(13.dp)) }
                        Spacer(Modifier.width(7.dp))
                        Text(
                            label, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                            color = if (on) sem.textPrimary else sem.textSecondary,
                        )
                    }
                }
            }
        }

        item {
            Text(
                "我的计划", fontSize = 13.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 6.dp),
            )
        }

        if (shown.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(vertical = 50.dp), contentAlignment = Alignment.Center) {
                    Text("还没有${if (tab == 0) "定额" else "灵活"}存钱计划",
                        fontSize = 13.sp, color = sem.textSecondary)
                }
            }
        }

        shown.forEach { p ->
            item(key = p.id) { PlanCard(p, symbol, onClick = { editing = p }) }
        }

        item {
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                IosBackTitle("返回账本", onBack)
            }
        }
    }

    if (creating || editing != null) {
        PlanDialog(
            plan = editing ?: SavingsPlan(name = "", type = if (tab == 0) "FIXED" else "FLEX"),
            isNew = editing == null,
            onCancel = { creating = false; editing = null },
            onSave = { p ->
                vm.repo.saveSavings(p)
                plans = vm.repo.savings()
                creating = false; editing = null
            },
            onDelete = if (editing != null) {
                {
                    vm.repo.deleteSavings(editing!!.id)
                    plans = vm.repo.savings()
                    editing = null
                }
            } else null,
        )
    }
}

@Composable
private fun PlanCard(p: SavingsPlan, symbol: String, onClick: () -> Unit) {
    val sem = LocalIcoColors.current
    val color = runCatching { Color(android.graphics.Color.parseColor(p.colorHex)) }
        .getOrDefault(Color(0xFFFF453A))
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(14.dp)).background(sem.cardBg)
            .clickable { onClick() }
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IosCircleIcon(IconLib.forKey(p.iconKey), color, 38)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(p.name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(5.dp))
                    Text("💰", fontSize = 12.sp)
                    Spacer(Modifier.width(4.dp))
                    IosPill(
                        if (p.type == "FIXED") "定额存钱" + (if (p.freq.isNotBlank()) " " + p.freq else "") else "灵活存钱",
                        sem.textSecondary,
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    "${Fmt.dateCn(p.startDate)} - ${Fmt.dateCn(p.endDate)}",
                    fontSize = 10.5.sp, color = sem.textSecondary,
                )
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = sem.textTertiary,
                modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text("目标金额: ${symbol}${Fmt.money(p.targetAmount, 2)}",
            fontSize = 11.sp, color = sem.textSecondary)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(sem.cardBg2)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFFFCC00)))
                        Spacer(Modifier.width(4.dp))
                        Text("已存金额", fontSize = 10.sp, color = sem.textSecondary)
                    }
                    Text("${symbol}${Fmt.money(p.savedAmount, 2)}",
                        fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(sem.cardBg2)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(5.dp).clip(CircleShape).background(sem.textTertiary))
                        Spacer(Modifier.width(4.dp))
                        Text("剩余未存", fontSize = 10.sp, color = sem.textSecondary)
                    }
                    Text("${symbol}${Fmt.money(p.remain, 2)}",
                        fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                IosProgress(p.progress, Color(0xFF34C759), 6)
            }
            Spacer(Modifier.width(10.dp))
            Text("${"%.2f".format(p.progress * 100)}%", fontSize = 10.sp, color = sem.textSecondary)
        }
    }
}

@Composable
private fun PlanDialog(
    plan: SavingsPlan,
    isNew: Boolean,
    onCancel: () -> Unit,
    onSave: (SavingsPlan) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var name by remember { mutableStateOf(plan.name) }
    var target by remember { mutableStateOf(if (plan.targetAmount > 0) plan.targetAmount.toString() else "") }
    var saved by remember { mutableStateOf(if (plan.savedAmount > 0) plan.savedAmount.toString() else "") }
    var freq by remember { mutableStateOf(if (plan.freq.isBlank()) "每月" else plan.freq) }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(if (isNew) "新建存钱计划" else "编辑计划", fontSize = 16.sp) },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it },
                    label = { Text("计划名称") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = target, onValueChange = { target = it },
                    label = { Text("目标金额") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = saved, onValueChange = { saved = it },
                    label = { Text("已存金额") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth())
                if (plan.type == "FIXED") {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("每周", "每月").forEach { f ->
                            Box(
                                Modifier.clip(RoundedCornerShape(8.dp))
                                    .background(if (freq == f) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else LocalIcoColors.current.cardBg2)
                                    .clickable { freq = f }
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                            ) { Text(f, fontSize = 12.sp) }
                        }
                    }
                }
                if (onDelete != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.clickable { onDelete() }) {
                        Icon(Icons.Outlined.Delete, null,
                            tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("删除计划", fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    val now = System.currentTimeMillis()
                    onSave(
                        plan.copy(
                            name = name.trim(),
                            targetAmount = target.toDoubleOrNull() ?: 0.0,
                            savedAmount = saved.toDoubleOrNull() ?: 0.0,
                            freq = if (plan.type == "FIXED") freq else "",
                            startDate = if (plan.startDate == 0L) now else plan.startDate,
                            endDate = if (plan.endDate == 0L) now + 365L * 24 * 3600 * 1000 else plan.endDate,
                        )
                    )
                }
            }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("取消") } },
    )
}
