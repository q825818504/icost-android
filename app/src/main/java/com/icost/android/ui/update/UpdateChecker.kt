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
 * 远程更新：从 GitHub Releases 检查 / 下载 / 安装新版本。
 *
 * - 检查：GET https://api.github.com/repos/{owner}/{repo}/releases/latest
 * - 比较：tag_name 形如 v4.7.2.1，按段比较
 * - 下载：DownloadManager 落盘到 app 外部私有目录
 * - 安装：FileProvider + ACTION_VIEW（需 REQUEST_INSTALL_PACKAGES）
 */
object UpdateChecker {

    const val OWNER = "q825818504"
    const val REPO = "icost-android"
    private const val API = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"
    private const val PAGE = "https://github.com/$OWNER/$REPO"

    data class ReleaseInfo(
        val tag: String,
        val name: String,
        val notes: String,
        val apkUrl: String,
        val apkName: String,
        val sizeBytes: Long,
        val publishedAt: String,
        val htmlUrl: String,
    )

    data class CheckResult(
        val hasUpdate: Boolean,
        val current: String,
        val latest: ReleaseInfo?,
        val error: String? = null,
    )

    /** 当前版本号（与 build.gradle 的 versionName 对齐） */
    fun currentVersion(): String = BuildConfigVersion.VERSION_NAME

    private object BuildConfigVersion {
        const val VERSION_NAME = com.icost.android.BuildConfig.VERSION_NAME
    }

    /** 在线检查最新 Release（协程中调用） */
    suspend fun check(includePrerelease: Boolean = false): CheckResult = withContext(Dispatchers.IO) {
        val cur = currentVersion()
        try {
            val conn = (URL(if (includePrerelease) "https://api.github.com/repos/$OWNER/$REPO/releases" else API)
                .openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 20000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "iCost-Android/$cur")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext CheckResult(false, cur, null, "GitHub 返回 HTTP $code")
            }
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val obj: JSONObject = if (includePrerelease) {
                val arr = org.json.JSONArray(text)
                if (arr.length() == 0) return@withContext CheckResult(false, cur, null, "暂无发布版本")
                arr.getJSONObject(0)
            } else JSONObject(text)

            val tag = obj.optString("tag_name", "")
            val name = obj.optString("name", tag)
            val notes = obj.optString("body", "")
            val published = obj.optString("published_at", "")
            val html = obj.optString("html_url", PAGE)
            val assets = obj.optJSONArray("assets")
            var apkUrl = ""
            var apkName = "icost-update.apk"
            var size = 0L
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
            val info = ReleaseInfo(tag, name, notes, apkUrl, apkName, size, published, html)
            val newer = compareVersion(tag, cur) > 0 && apkUrl.isNotBlank()
            CheckResult(newer, cur, info, null)
        } catch (e: Exception) {
            CheckResult(false, cur, null, e.message ?: e.javaClass.simpleName)
        }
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

        // 注册一次性完成广播
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                if (intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1) == id) {
                    runCatching { ctx.unregisterReceiver(this) }
                    if (target.exists()) {
                        install(ctx, target)
                        onDone("下载完成，正在安装")
                    } else {
                        onDone("下载失败")
                    }
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
                Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(receiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
        }
    }

    /** 触发系统安装器 */
    fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openReleasePage(context: Context, url: String = PAGE) {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
