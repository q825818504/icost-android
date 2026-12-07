package com.icost.android.ui.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Feature
import com.icost.android.ui.Currencies
import com.icost.android.ui.DarkMode
import com.icost.android.ui.IconLib
import com.icost.android.ui.ThemeColor
import com.icost.android.ui.components.IcoCard
import com.icost.android.ui.components.IcoTopBar
import com.icost.android.ui.components.PickRow
import com.icost.android.ui.components.SectionTitle
import com.icost.android.ui.components.SegmentedRow
import com.icost.android.ui.components.ThinDivider
import com.icost.android.ui.theme.LocalIcoColors
import com.icost.android.util.Fmt
import com.icost.android.util.Backup
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.runtime.rememberCoroutineScope
import com.icost.android.ui.update.UpdateChecker
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    vm: AppVm,
    onClose: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenIcons: () -> Unit = {},
) {
    val sem = LocalIcoColors.current
    var showCurrency by remember { mutableStateOf(false) }
    var showPin by remember { mutableStateOf(false) }

    Scaffold(topBar = { IcoTopBar("设置", onClose) }) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
        ) {
            // 已解锁提示
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.material3.Icon(
                    Icons.Outlined.Verified, null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("全部功能已解锁", fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary)
                    Text("无内购、无订阅、无广告，永久免费", fontSize = 11.sp, color = sem.textSecondary)
                }
            }

            SectionTitle("外观")
            IcoCard {
                Row(
                    Modifier.fillMaxWidth().clickable { onOpenIcons() }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(
                        Icons.Outlined.Palette, null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("原版图标库", fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text("760 个 · 免费", fontSize = 12.sp, color = sem.textSecondary)
                }
                ThinDivider()
                Text("主题色", fontSize = 12.sp, color = sem.textSecondary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    ThemeColor.entries.take(9).forEach { t ->
                        val on = vm.settings.themeColor == t
                        Box(
                            Modifier.size(28.dp).clip(CircleShape).background(t.color)
                                .clickable { vm.setTheme(t) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (on) androidx.compose.material3.Icon(
                                Icons.Outlined.Check, t.label,
                                tint = Color.White, modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(vm.settings.themeColor.label, fontSize = 11.sp, color = sem.textSecondary)
                ThinDivider()
                Spacer(Modifier.height(6.dp))
                Text("深色模式", fontSize = 12.sp, color = sem.textSecondary)
                Spacer(Modifier.height(6.dp))
                SegmentedRow(
                    options = DarkMode.entries.map { it to it.label },
                    selected = vm.settings.darkMode,
                    onSelect = { vm.setDarkMode(it) },
                )
            }

            SectionTitle("记账偏好")
            IcoCard {
                PickRow("默认货币", Currencies.byCode(vm.settings.currency).name) { showCurrency = true }
                ThinDivider()
                PickRow("小数位数", "${vm.settings.decimalDigits} 位") {
                    vm.setDecimals(if (vm.settings.decimalDigits >= 3) 0 else vm.settings.decimalDigits + 1)
                }
                ThinDivider()
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text("周一为一周起始", fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Switch(checked = vm.settings.weekStartMonday, onCheckedChange = {
                        vm.updateSettings { s -> s.copy(weekStartMonday = it) }
                    })
                }
                ThinDivider()
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text("首页显示资产总览", fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Switch(checked = vm.settings.showAssetOnHome, onCheckedChange = {
                        vm.updateSettings { s -> s.copy(showAssetOnHome = it) }
                    })
                }
            }

            SectionTitle("安全")
            IcoCard {
                Row(
                    Modifier.fillMaxWidth().clickable { showPin = true }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(Icons.Outlined.Lock, null,
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("应用锁（PIN）", fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text(
                        if (vm.settings.pinHash.isBlank()) "未开启" else "已开启",
                        fontSize = 12.sp, color = sem.textSecondary,
                    )
                }
            }

            SectionTitle("更新")
            IcoCard {
                var checking by remember { mutableStateOf(false) }
                var result by remember { mutableStateOf<UpdateChecker.CheckResult?>(null) }
                val scope = rememberCoroutineScope()
                Row(
                    Modifier.fillMaxWidth()
                        .clickable(enabled = !checking) {
                            checking = true
                            scope.launch {
                                result = UpdateChecker.check()
                                checking = false
                            }
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(
                        Icons.Outlined.SystemUpdate, null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("检查更新", fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text(
                        if (checking) "检查中…" else "v" + UpdateChecker.currentVersion(),
                        fontSize = 12.sp, color = sem.textSecondary,
                    )
                }
                result?.let { r ->
                    ThinDivider()
                    Column(Modifier.padding(vertical = 8.dp)) {
                        when {
                            r.error != null -> Text(
                                "检查失败：" + r.error, fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.error,
                            )
                            r.hasUpdate && r.latest != null -> {
                                val appCtx = LocalContext.current
                                Text(
                                    "发现新版本 " + r.latest!!.tag, fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                val plain = plainNotes(r.latest!!.notes)
                                if (plain.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        plain, fontSize = 11.sp,
                                        color = sem.textSecondary, maxLines = 8,
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                var dlPct by remember { mutableStateOf(-1) }
                                var dlMsg by remember { mutableStateOf("") }
                                val rel = r.latest!!
                                Button(
                                    enabled = dlPct < 0,
                                    onClick = {
                                        dlPct = 0
                                        dlMsg = ""
                                        scope.launch {
                                            try {
                                                val f = UpdateChecker.downloadApk(appCtx, rel) { pct ->
                                                    dlPct = pct
                                                }
                                                dlPct = 100
                                                dlMsg = "下载完成，正在打开安装器…"
                                                UpdateChecker.installApk(appCtx, f)
                                            } catch (e: Exception) {
                                                dlPct = -1
                                                dlMsg = "下载失败：" + (e.message ?: "未知错误")
                                            }
                                        }
                                    },
                                ) {
                                    Text(
                                        when {
                                            dlPct in 0..99 -> "下载中 $dlPct%"
                                            dlPct == 100 -> "已下载"
                                            else -> "下载并安装"
                                        }
                                    )
                                }
                                if (dlMsg.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        dlMsg, fontSize = 12.sp,
                                        color = if (dlMsg.startsWith("下载失败"))
                                            MaterialTheme.colorScheme.error else sem.textSecondary,
                                    )
                                }
                            }
                            else -> Text(
                                "已是最新版本（v" + r.current + "）", fontSize = 12.sp,
                                color = sem.textSecondary,
                            )
                        }
                    }
                }
            }

            SectionTitle("数据")
            IcoCard {
                Row(
                    Modifier.fillMaxWidth().clickable { onOpenExport() }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(Icons.Outlined.FileDownload, null,
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("导出 / 备份 / 恢复", fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text("CSV · JSON", fontSize = 12.sp, color = sem.textSecondary)
                }
            }

            SectionTitle("其他")
            IcoCard {
                Row(
                    Modifier.fillMaxWidth().clickable { onOpenAbout() }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(Icons.Outlined.Info, null,
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("关于 iCost", fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text("v" + com.icost.android.BuildConfig.VERSION_NAME, fontSize = 12.sp, color = sem.textSecondary)
                }
            }
            Spacer(Modifier.height(30.dp))
        }
    }

    if (showCurrency) {
        var q by remember { mutableStateOf("") }
        val list = remember(q) {
            if (q.isBlank()) Currencies.list
            else Currencies.list.filter { it.code.contains(q, true) || it.name.contains(q) }
        }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showCurrency = false },
            title = { Text("选择货币", fontSize = 16.sp) },
            text = {
                Column {
                    OutlinedTextField(value = q, onValueChange = { q = it },
                        placeholder = { Text("搜索") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    LazyColumn(Modifier.height(320.dp)) {
                        items(list, key = { it.code }) { c ->
                            Row(
                                Modifier.fillMaxWidth()
                                    .clickable { vm.setCurrency(c.code); showCurrency = false }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(c.symbol, fontSize = 14.sp, modifier = Modifier.width(34.dp))
                                Text(c.name, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                Text(c.code, fontSize = 11.sp, color = sem.textSecondary)
                                if (vm.settings.currency == c.code) {
                                    Spacer(Modifier.width(6.dp))
                                    androidx.compose.material3.Icon(Icons.Outlined.Check, null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showCurrency = false }) { Text("关闭") }
            },
        )
    }

    if (showPin) {
        var pin by remember { mutableStateOf("") }
        var pin2 by remember { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showPin = false },
            title = { Text("设置应用锁", fontSize = 16.sp) },
            text = {
                Column {
                    OutlinedTextField(
                        value = pin, onValueChange = { if (it.length <= 6) pin = it },
                        label = { Text("PIN（4-6 位数字）") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pin2, onValueChange = { if (it.length <= 6) pin2 = it },
                        label = { Text("再次输入") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (vm.settings.pinHash.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        androidx.compose.material3.TextButton(onClick = {
                            vm.updateSettings { s -> s.copy(pinHash = "") }
                            showPin = false
                        }) { Text("关闭应用锁", color = MaterialTheme.colorScheme.error) }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    if (pin.length >= 4 && pin == pin2) {
                        vm.updateSettings { s -> s.copy(pinHash = pin.hashCode().toString()) }
                        showPin = false
                    }
                }) { Text("保存") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showPin = false }) { Text("取消") }
            },
        )
    }
}

@Composable
fun ExportScreen(vm: AppVm, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val sem = LocalIcoColors.current
    var message by remember { mutableStateOf("") }

    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val csv = vm.repo.exportCsv(vm.currentLedger?.id ?: 0L)
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                message = "CSV 导出成功"
            }.onFailure { message = "导出失败：${it.message}" }
        }
    }
    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val json = Backup.export(vm)
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                message = "备份成功（${json.length / 1024} KB）"
            }.onFailure { message = "备份失败：${it.message}" }
        }
    }
    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val txt = ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: throw IllegalStateException("无法读取文件")
                val n = Backup.restore(vm, txt)
                vm.refresh()
                message = "恢复完成，导入 $n 条账单"
            }.onFailure { message = "恢复失败：${it.message}" }
        }
    }

    Scaffold(topBar = { IcoTopBar("导出与备份", onClose) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(horizontal = 12.dp)) {
            Spacer(Modifier.height(10.dp))
            IcoCard {
                ActionRow("导出 CSV 账单", "Excel / Numbers 可直接打开") {
                    csvLauncher.launch("icost_${Fmt.monthKey(System.currentTimeMillis())}.csv")
                }
                ThinDivider()
                ActionRow("完整备份（JSON）", "包含账本、账户、分类、账单、标签、预算") {
                    backupLauncher.launch("icost_backup_${System.currentTimeMillis()}.json")
                }
                ThinDivider()
                ActionRow("从备份恢复", "将覆盖本地数据，请谨慎操作") {
                    restoreLauncher.launch(arrayOf("application/json", "*/*"))
                }
            }
            if (message.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(message, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "提示：导出的 CSV 使用 UTF-8 编码；备份文件包含全部本地数据，可跨设备迁移。",
                fontSize = 11.sp, color = sem.textSecondary,
            )
        }
    }
}

@Composable
private fun ActionRow(title: String, sub: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 11.dp)) {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Text(sub, fontSize = 11.sp, color = LocalIcoColors.current.textSecondary)
    }
}

@Composable
fun AboutScreen(vm: AppVm, onClose: () -> Unit) {
    Scaffold(topBar = { IcoTopBar("关于", onClose) }) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(52.dp).clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("iCost", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("iCost for Android", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("版本 " + com.icost.android.BuildConfig.VERSION_NAME + " · 全功能解锁版", fontSize = 12.sp,
                        color = LocalIcoColors.current.textSecondary)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("功能一览（全部免费）", fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                color = LocalIcoColors.current.textSecondary)
            Spacer(Modifier.height(8.dp))
            IcoCard {
                Feature.unlockedList.forEachIndexed { i, s ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Icon(Icons.Outlined.Check, null,
                            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(s, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "本应用由 iCost 4.7.2（iOS）逐项重写为 Android 原生实现，数据完全存储在本机，" +
                    "不需要账号登录，不上传任何数据。原版通过 StoreKit 订阅/买断解锁的功能，" +
                    "在此版本全部默认可用，不存在任何付费墙。",
                fontSize = 12.sp, color = LocalIcoColors.current.textSecondary,
            )
            Spacer(Modifier.height(30.dp))
        }
    }
}

/** 把 Release 里的 Markdown 正文压成可读的纯文本（只取前几段） */
private fun plainNotes(raw: String): String {
    if (raw.isBlank()) return ""
    val lines = raw.lineSequence()
        .filterNot { it.trimStart().startsWith("```") }
        .map { line ->
            line.trimStart('#', '>', ' ', '-', '*', '|').trim()
        }
        .filter { it.isNotBlank() && !it.matches(Regex("^[-=]{3,}$")) }
        .take(12)
        .toList()
    return lines.joinToString("\n").take(360)
}
