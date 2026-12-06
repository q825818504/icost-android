package com.icost.android.ui.update

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * 远程更新：GitHub Releases。
 *
 * 两条通道，互为兜底（GitHub 匿名 API 有 60 次/小时/IP 限制，实测会命中 403）：
 *   1) API   : GET /repos/{owner}/{repo}/releases/latest         （带 asset 元数据）
 *   2) 免 API: GET /releases/latest 跟随 302 取 tag              （只拿版本号）
 *              GET /releases/expanded_assets/{tag} 抓 .apk 链接   （拿下载地址）
 *
 * 下载：DownloadManager → 外部私有目录 → FileProvider → 系统安装器
 */
object UpdateChecker {

    const val OWNER = "q825818504"
    const val REPO = "icost-android"
    private const val BASE = "https://github.com/$OWNER/$REPO"
    private const val API = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"
    private const val UA = "iCost-Android"

    data class ReleaseInfo(
        val tag: String,
        val name: String,
        val notes: String,
        val apkUrl: String,
        val apkName: String,
        val sizeBytes: Long,
        val publishedAt: String,
        val htmlUrl: String,
        val fromFallback: Boolean = false,
    )

    data class CheckResult(
        val hasUpdate: Boolean,
        val current: String,
        val latest: ReleaseInfo?,
        val error: String? = null,
    )

    fun currentVersion(): String = com.icost.android.BuildConfig.VERSION_NAME

    /** 在线检查（协程中调用）。先 API，失败自动走免 API 通道。 */
    suspend fun check(): CheckResult = withContext(Dispatchers.IO) {
        val cur = currentVersion()

        // ---- 通道 1：GitHub API ----
        val apiResult = runCatching { checkViaApi(cur) }.getOrNull()
        if (apiResult != null) return@withContext apiResult

        // ---- 通道 2：免 API（跟随 302 + 抓资产页）----
        val tag = runCatching { latestTagViaRedirect() }.getOrNull()
            ?: return@withContext CheckResult(false, cur, null, "无法连接 GitHub（可能是网络或速率限制）")

        val apkUrl = runCatching { scrapeApkUrl(tag) }.getOrNull()
            ?: "$BASE/releases/download/$tag/iCost-4.7.2-android-unlocked.apk"

        val info = ReleaseInfo(
            tag = tag,
            name = "iCost $tag",
            notes = "",
            apkUrl = apkUrl,
            apkName = apkUrl.substringAfterLast("/"),
            sizeBytes = 0L,
            publishedAt = "",
            htmlUrl = "$BASE/releases/tag/$tag",
            fromFallback = true,
        )
        val newer = compareVersion(tag, cur) > 0
        CheckResult(newer, cur, info, null)
    }

    private fun checkViaApi(cur: String): CheckResult? {
        val conn = (URL(API).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "$UA/$cur")
        }
        val code = conn.responseCode
        if (code !in 200..299) {
            conn.disconnect()
            return null
        }
        val text = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        val obj = JSONObject(text)
        val tag = obj.optString("tag_name", "")
        if (tag.isBlank()) return null

        var apkUrl = ""
        var apkName = "icost-update.apk"
        var size = 0L
        val assets = obj.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                val n = a.optString("name", "")
                if (n.endsWith(".apk", true)) {
                    apkUrl = a.optString("browser_download_url", "")
                    apkName = n
                    size = a.optLong("size", 0)
                    break
                }
            }
        }
        val info = ReleaseInfo(
            tag = tag,
            name = obj.optString("name", tag),
            notes = obj.optString("body", ""),
            apkUrl = apkUrl,
            apkName = apkName,
            sizeBytes = size,
            publishedAt = obj.optString("published_at", ""),
            htmlUrl = obj.optString("html_url", "$BASE/releases/tag/$tag"),
        )
        return CheckResult(compareVersion(tag, cur) > 0 && apkUrl.isNotBlank(), cur, info, null)
    }

    /** 免 API：GET /releases/latest 不跟随重定向，从 Location 取 tag */
    private fun latestTagViaRedirect(): String? {
        val conn = (URL("$BASE/releases/latest").openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            connectTimeout = 12000
            readTimeout = 15000
            setRequestProperty("User-Agent", UA)
        }
        val code = conn.responseCode
        val loc = conn.getHeaderField("Location")
        conn.disconnect()
        if (code !in 300..399 || loc.isNullOrBlank()) return null
        val tag = loc.substringAfterLast("/tag/").trim()
        return tag.ifBlank { null }
    }

    /** 免 API：从资产列表片段里抓 .apk 下载地址 */
    private fun scrapeApkUrl(tag: String): String? {
        val url = "$BASE/releases/expanded_assets/$tag"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 20000
            setRequestProperty("User-Agent", UA)
        }
        if (conn.responseCode !in 200..299) { conn.disconnect(); return null }
        val html = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        val m = Regex("/$OWNER/$REPO/releases/download/[^\"'<>\\s]+\\.apk").find(html)
        return m?.value?.let { "https://github.com$it" }
    }

    /** 版本比较：v4.7.2.1 vs 4.7.2-android → 按数字段比较 */
    fun compareVersion(a: String, b: String): Int {
        fun segs(s: String): List<Int> =
            Regex("\\d+").findAll(s).map { it.value.toIntOrNull() ?: 0 }.toList()
        val sa = segs(a)
        val sb = segs(b)
        val n = maxOf(sa.size, sb.size)
        for (i in 0 until n) {
            val x = sa.getOrElse(i) { 0 }
            val y = sb.getOrElse(i) { 0 }
            if (x != y) return if (x > y) 1 else -1
        }
        return 0
    }

    /** 用系统 DownloadManager 下载 APK，完成后触发安装 */
    fun download(context: Context, info: ReleaseInfo, onDone: (String) -> Unit = {}) {
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "updates")
        if (!dir.exists()) dir.mkdirs()
        val target = File(dir, info.apkName.ifBlank { "icost-update.apk" })
        if (target.exists()) target.delete()

        val req = DownloadManager.Request(Uri.parse(info.apkUrl)).apply {
            setTitle("iCost ${info.tag}")
            setDescription("正在下载更新…")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationUri(Uri.fromFile(target))
            setMimeType("application/vnd.android.package-archive")
            setAllowedOverMetered(true)
            setAllowedOverRoaming(true)
        }
        val id = dm.enqueue(req)

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                if (intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1) == id) {
                    runCatching { ctx.unregisterReceiver(this) }
                    if (target.exists() && target.length() > 1024) {
                        install(ctx, target)
                        onDone("下载完成，正在安装")
                    } else {
                        onDone("下载失败，请到 Release 页面手动下载")
                    }
                }
            }
        }
        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(receiver, filter)
        }
    }

    fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openReleasePage(context: Context, url: String = BASE) {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
