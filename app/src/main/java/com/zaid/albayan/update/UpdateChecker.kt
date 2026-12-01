package com.zaid.albayan.update

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val notes: String,
    val releaseUrl: String,
    val apkUrl: String = ""
)

/** Reads update.json from the project repository and compares versionCode with the installed app. */
object UpdateChecker {
    const val MANIFEST_URL = "https://raw.githubusercontent.com/zapks-cloud/al-bayan/main/update.json"
    const val RELEASES_URL = "https://github.com/zapks-cloud/al-bayan/releases/latest"

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    fun parse(json: String): UpdateInfo {
        val o = JSONObject(json)
        return UpdateInfo(
            versionCode = o.getInt("versionCode"),
            versionName = o.optString("versionName", ""),
            notes = o.optString("notes", ""),
            releaseUrl = o.optString("releaseUrl", RELEASES_URL).ifBlank { RELEASES_URL },
            apkUrl = o.optString("apkUrl", "")
        )
    }

    fun isNewer(info: UpdateInfo, installedCode: Int): Boolean = info.versionCode > installedCode

    @Suppress("DEPRECATION")
    fun installedVersionCode(context: Context): Int = try {
        val pi = context.packageManager.getPackageInfo(context.packageName, 0)
        if (android.os.Build.VERSION.SDK_INT >= 28) pi.longVersionCode.toInt() else pi.versionCode
    } catch (_: Exception) { 0 }

    /** The newer release, or null when up to date or when the check fails (offline, rate limit). */
    suspend fun check(context: Context): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            // GitHub's raw CDN caches each URL for up to 5 minutes; a unique query string busts it.
            val url = "$MANIFEST_URL?ts=${System.currentTimeMillis()}"
            val req = Request.Builder().url(url).header("Cache-Control", "no-cache").build()
            client.newCall(req).execute().use { r ->
                if (!r.isSuccessful) return@withContext null
                val info = parse(r.body?.string() ?: return@withContext null)
                if (isNewer(info, installedVersionCode(context))) info else null
            }
        } catch (_: Exception) {
            null
        }
    }
}
