package com.icost.android.ui.manage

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.icost.android.AppVm
import com.icost.android.data.Category
import com.icost.android.data.RecordType
import com.icost.android.ui.IconLib
import com.icost.android.ui.components.CategoryBadge
import com.icost.android.ui.components.ConfirmDialog
import com.icost.android.ui.components.IcoTopBar
import com.icost.android.ui.components.SectionTitle
import com.icost.android.ui.components.SegmentedRow
import com.icost.android.ui.theme.LocalIcoColors

private val templateNames = listOf(
    "默认", "旅行", "宝宝", "汽车", "装修", "宠物", "婚礼", "礼物", "办公"
)

@Composable
fun CategoryScreen(vm: AppVm, onClose: () -> Unit) {
    var type by remember { mutableStateOf(RecordType.EXPENSE) }
    var editing by remember { mutableStateOf<Category?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Category?>(null) }
    var showTemplate by remember { mutableStateOf(false) }

    val all = if (type == RecordType.EXPENSE) vm.expenseCats else vm.incomeCats
    val tops = all.filter { it.parentId == 0L }

    Scaffold(
        topBar = {
            IcoTopBar("分类管理", onClose) {
                IconButton(onClick = { showTemplate = true }) {
                    Icon(Icons.Outlined.Download, "导入模板", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { creating = true }) { Icon(Icons.Outlined.Add, "新建") }
            }
        },
        floatingActionButton = {
            Button(onClick = { creating = true }, shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Outlined.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("新建分类")
            }
        },
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)) {
                SegmentedRow(
                    options = listOf(RecordType.EXPENSE to "支出", RecordType.INCOME to "收入"),
                    selected = type,
                    onSelect = { type = it },
                )
                Spacer(Modifier.weight(1f))
                Text("${tops.size} 个一级 · ${all.size - tops.size} 个二级",
                    fontSize = 11.sp, color = LocalIcoColors.current.textSecondary)
            }
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
                items(tops, key = { it.id }) { c ->
                    val kids = all.filter { it.parentId == c.id }
                    Row(
                        Modifier.fillMaxWidth().clickable { editing = c }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CategoryBadge(c.iconKey, c.colorHex, 38)
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            if (kids.isNotEmpty()) {
                                Text(kids.joinToString("、") { it.name }, fontSize = 11.sp,
                                    color = LocalIcoColors.current.textSecondary, maxLines = 1)
                            }
                        }
                        IconButton(onClick = { deleting = c }) {
                            Icon(Icons.Outlined.Delete, "删除",
                                tint = LocalIcoColors.current.textSecondary,
                                modifier = Modifier.size(17.dp))
                        }
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    if (creating) {
        CategoryEditDialog(
            cat = Category(name = "", type = type, ledgerId = vm.currentLedger?.id ?: 0L),
            parentOptions = tops,
            isNew = true,
            onCancel = { creating = false },
            onDone = { vm.saveCategory(it); creating = false },
        )
    }
    editing?.let { c ->
        CategoryEditDialog(
            cat = c,
            parentOptions = tops.filter { it.id != c.id },
            isNew = false,
            onCancel = { editing = null },
            onDone = { vm.saveCategory(it); editing = null },
        )
    }
    deleting?.let { c ->
        ConfirmDialog(
            title = "删除分类",
            message = "删除「${c.name}」后，使用该分类的账单将变为未分类。",
            confirmText = "删除", danger = true,
            onConfirm = { vm.deleteCategory(c.id, true) },
            onDismiss = { deleting = null },
        )
    }
    if (showTemplate) {
        AlertDialog(
            onDismissRequest = { showTemplate = false },
            title = { Text("导入预设分类模板", fontSize = 16.sp) },
            text = {
                Column {
                    Text("会向当前账本追加该模板的一级/二级分类。", fontSize = 12.sp,
                        color = LocalIcoColors.current.textSecondary)
                    Spacer(Modifier.height(6.dp))
                    templateNames.forEachIndexed { i, n ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                vm.importTemplate(i)
                                showTemplate = false
                            }.padding(vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(n + " 模板", fontSize = 14.sp, modifier = Modifier.weight(1f))
                            Text("导入", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showTemplate = false }) { Text("关闭") } },
        )
    }
}

@Composable
private fun CategoryEditDialog(
    cat: Category,
    parentOptions: List<Category>,
    isNew: Boolean,
    onCancel: () -> Unit,
    onDone: (Category) -> Unit,
) {
    var name by remember { mutableStateOf(cat.name) }
    var parent by remember { mutableStateOf(cat.parentId) }
    var icon by remember { mutableStateOf(cat.iconKey) }
    var color by remember { mutableStateOf(cat.colorHex) }
    var pickGroup by remember { mutableStateOf(IconLib.groups.first()) }

    Surface(color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            IcoTopBar(if (isNew) "新建分类" else "编辑分类", onCancel, actions = {
                TextButton(onClick = {
                    if (name.isNotBlank()) onDone(cat.copy(name = name.trim(), parentId = parent, iconKey = icon, colorHex = color))
                }) { Text("保存", fontWeight = FontWeight.SemiBold) }
            })
            Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("分类名称") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (parentOptions.isNotEmpty()) {
                    SectionTitle("父分类（留空为一级分类）")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterPill("无", parent == 0L) { parent = 0L }
                        parentOptions.take(6).forEach { p ->
                            FilterPill(p.name, parent == p.id) { parent = p.id }
                        }
                    }
                }
                SectionTitle("图标")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconLib.groups.take(8).forEach { g ->
                        FilterPill(g, pickGroup == g) { pickGroup = g }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.weight(1f)) {
                    val opts = IconLib.catalog.filter { it.group == pickGroup }
                    items(opts.chunked(6).size) { ri ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            opts.chunked(6)[ri].forEach { o ->
                                val on = icon == o.key
                                Box(
                                    Modifier.size(46.dp).clip(CircleShape)
                                        .background(
                                            if (on) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .clickable { icon = o.key },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(o.icon, o.label,
                                        tint = if (on) Color.White else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(10.dp)) }
                    item {
                        Text("颜色", fontSize = 12.sp, color = LocalIcoColors.current.textSecondary)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconLib.palette.take(14).forEach { hex ->
                                val c = runCatching { Color(android.graphics.Color.parseColor(hex)) }
                                    .getOrDefault(Color.Gray)
                                Box(
                                    Modifier.size(26.dp).clip(CircleShape).background(c)
                                        .clickable { color = hex },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (color == hex) Text("✓", color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(30.dp)) }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(8.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surface
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            label, fontSize = 12.sp,
            color = if (selected) MaterialTheme.colorScheme.primary else LocalIcoColors.current.textSecondary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}
