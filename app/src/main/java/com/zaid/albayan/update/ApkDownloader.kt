package com.zaid.albayan.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

/** Downloads the release APK into the app cache and launches the system installer. */
object ApkDownloader {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun targetFile(context: Context, versionName: String): File =
        File(File(context.cacheDir, "apk"), "al-bayan-$versionName.apk")

    /**
     * Downloads [url] to the cache. [onProgress] gets 0..100 (-1 when size unknown).
     * Returns the file, or null on any failure (caller falls back to opening the browser).
     */
    suspend fun download(context: Context, url: String, versionName: String, onProgress: (Int) -> Unit): File? =
        withContext(Dispatchers.IO) {
            val out = targetFile(context, versionName)
            try {
                out.parentFile?.mkdirs()
                val req = Request.Builder().url(url).build()
                client.newCall(req).execute().use { r ->
                    if (!r.isSuccessful) return@withContext null
                    val body = r.body ?: return@withContext null
                    val total = body.contentLength()
                    val tmp = File(out.parentFile, out.name + ".part")
                    body.byteStream().use { ins ->
                        tmp.outputStream().use { fos ->
                            val buf = ByteArray(64 * 1024)
                            var got = 0L
                            var lastPct = -1
                            while (true) {
                                val n = ins.read(buf)
                                if (n < 0) break
                                fos.write(buf, 0, n)
                                got += n
                                if (total > 0) {
                                    val pct = ((got * 100) / total).toInt()
                                    if (pct != lastPct) { lastPct = pct; onProgress(pct) }
                                } else onProgress(-1)
                            }
                        }
                    }
                    if (total > 0 && out.length() == 0L) { /* renamed below */ }
                    if (!tmp.renameTo(out)) { tmp.copyTo(out, overwrite = true); tmp.delete() }
                    if (total > 0 && out.length() != total) { out.delete(); return@withContext null }
                    if (out.length() < 100_000) { out.delete(); return@withContext null } // not an APK
                    out
                }
            } catch (_: Exception) {
                out.delete()
                null
            }
        }

    fun installIntent(context: Context, apk: File): Intent {
        val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".apkprovider", apk)
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun browserIntent(url: String): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
