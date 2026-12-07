package com.icost.android.ui

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

/**
 * iCost 原版图标库（从 IPA 的 Assets.car 中提取，760 个）。
 *
 * 提取路径：Assets.car → CoreUI rendition → LZFSE 解压 → 294×294 2×2 图集 → 切分 → WebP 120px。
 * 这是原版「彩色图标(PRO)」那一套资源。
 */
object IconStore {

    data class Entry(
        val index: Int,
        val file: String,
        val name: String,
        val title: String,
        val group: String,
    )

    private var loaded = false
    private var entries: List<Entry> = emptyList()
    private val byName = HashMap<String, Int>()
    private val cache = ConcurrentHashMap<Int, ImageBitmap>()
    private val lineCache = ConcurrentHashMap<Int, ImageBitmap>()

    val all: List<Entry>
        get() = entries

    val groups: List<String>
        get() = entries.map { it.group }.distinct()

    fun ensureLoaded(ctx: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            runCatching {
                val txt = ctx.assets.open("icons/index.json").bufferedReader().use { it.readText() }
                val arr = JSONArray(txt)
                val list = ArrayList<Entry>(arr.length())
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        Entry(
                            index = o.optInt("i", i),
                            file = o.optString("file"),
                            name = o.optString("name"),
                            title = o.optString("title"),
                            group = o.optString("group"),
                        )
                    )
                }
                entries = list
                list.forEach { byName.putIfAbsent(it.name, it.index) }
                loaded = true
            }
        }
    }

    fun indexOfName(name: String): Int? = byName[name]

    fun entry(index: Int): Entry? = entries.getOrNull(index)

    /** 按 index 取位图（带内存缓存） */
    fun bitmap(ctx: Context, index: Int): ImageBitmap? {
        cache[index]?.let { return it }
        ensureLoaded(ctx)
        val e = entries.getOrNull(index) ?: return null
        return runCatching {
            ctx.assets.open("icons/${e.file}").use { ins ->
                BitmapFactory.decodeStream(ins)?.asImageBitmap()
            }
        }.getOrNull()?.also { cache[index] = it }
    }

    /** 按 iconTypes 的 imageName 取位图 */
    fun bitmapByName(ctx: Context, imageName: String): ImageBitmap? {
        ensureLoaded(ctx)
        val i = indexOfName(imageName) ?: return null
        return bitmap(ctx, i)
    }

    /** 线性（白色描边）版本：由彩色图标的深色描边层派生，用于还原原版 UI 样式 */
    fun lineBitmap(ctx: Context, index: Int): ImageBitmap? {
        lineCache[index]?.let { return it }
        ensureLoaded(ctx)
        return runCatching {
            ctx.assets.open("icons_line/ln_%03d.webp".format(index)).use { ins ->
                BitmapFactory.decodeStream(ins)?.asImageBitmap()
            }
        }.getOrNull()?.also { lineCache[index] = it }
    }

    fun lineBitmapByName(ctx: Context, imageName: String): ImageBitmap? {
        ensureLoaded(ctx)
        val i = indexOfName(imageName) ?: return null
        return lineBitmap(ctx, i)
    }

    fun groupEntries(group: String): List<Entry> = entries.filter { it.group == group }
}
