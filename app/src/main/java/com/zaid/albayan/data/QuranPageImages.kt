package com.zaid.albayan.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/** One tappable block of a Quran page image, in the pixel space of the 1080 x 1745 page. */
data class PageBlock(
    val surah: Int,
    val ayah: Int,
    val blok: Int,
    val top: Int,
    val left: Int,
    val width: Int,
    val height: Int
) {
    fun contains(x: Float, y: Float): Boolean =
        x >= left && x <= left + width && y >= top && y <= top + height
}

/** Block coordinates for every ayah (the repository's map.json), grouped by surah. */
class QuranPageMap(
    val viewportWidth: Int,
    val viewportHeight: Int,
    private val blocksBySurah: Map<Int, List<PageBlock>>
) {
    fun blocksOf(surah: Int): List<PageBlock> = blocksBySurah[surah].orEmpty()
}

/**
 * Quran page images from https://github.com/agusibrahim/quran-image, loaded from the jsDelivr CDN
 * (never bundled in the app). The CDN URL is pinned to one commit so the app does not change if the
 * repository does. Only used when the user picks "Page images" in Settings.
 */
object QuranPageImages {
    const val STYLE_TEXT = "text"
    const val STYLE_IMAGES = "images"

    const val REPO_URL = "https://github.com/agusibrahim/quran-image"
    private const val COMMIT = "df1ca931ca6e83f8ff6b2d3a9308406e11994d00"
    private const val FOLDER = "md"   // Madinah mushaf, 604 pages
    private const val BASE = "https://cdn.jsdelivr.net/gh/agusibrahim/quran-image@$COMMIT/$FOLDER"

    const val PAGE_COUNT = 604
    const val DEFAULT_WIDTH = 1080
    const val DEFAULT_HEIGHT = 1745

    fun pageUrl(page: Int): String = "$BASE/${page.coerceIn(1, PAGE_COUNT).toString().padStart(3, '0')}.png"
    fun mapUrl(): String = "$BASE/map.json"

    fun parseMap(json: String): QuranPageMap {
        val root = JSONObject(json)
        val data = root.getJSONArray("data")
        val grouped = HashMap<Int, MutableList<PageBlock>>()
        for (i in 0 until data.length()) {
            val o = data.getJSONObject(i)
            val b = PageBlock(
                o.getInt("surah"), o.getInt("ayah"), o.optInt("blok", 1),
                o.getInt("top"), o.getInt("left"), o.getInt("width"), o.getInt("height")
            )
            grouped.getOrPut(b.surah) { mutableListOf() }.add(b)
        }
        return QuranPageMap(
            root.optInt("viewportWidth", DEFAULT_WIDTH),
            root.optInt("viewportHeight", DEFAULT_HEIGHT),
            grouped
        )
    }

    private var cached: QuranPageMap? = null
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    /** The coordinates map: memory, then a file in the app cache, then the CDN. Null when offline and never fetched. */
    suspend fun loadMap(context: Context): QuranPageMap? = withContext(Dispatchers.IO) {
        cached?.let { return@withContext it }
        val file = File(context.cacheDir, "quran_md_map_${COMMIT.take(8)}.json")
        try {
            if (file.exists()) {
                return@withContext parseMap(file.readText()).also { cached = it }
            }
        } catch (_: Exception) {
            file.delete()
        }
        try {
            val req = Request.Builder().url(mapUrl()).build()
            client.newCall(req).execute().use { r ->
                if (!r.isSuccessful) return@withContext null
                val body = r.body?.string() ?: return@withContext null
                val parsed = parseMap(body)
                runCatching { file.writeText(body) }
                cached = parsed
                parsed
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * The ayah under a tap on [page]. (x, y) are in the 1080 x 1745 pixel space of the page image.
     * The map has no page numbers, so the candidates are the ayahs whose first line is on this page (from the
     * alquran.cloud page field), plus the later blocks of the previous page's last ayah when it runs over.
     * Returns null when the tap is on a frame, header, or an ayah of another surah.
     */
    fun ayahAt(map: QuranPageMap, surah: Int, ayahs: List<AyahItem>, page: Int, x: Float, y: Float): AyahItem? {
        val onPage = ayahs.filter { it.page == page }
        val blocks = map.blocksOf(surah)
        val candidates = ArrayList<Pair<AyahItem, PageBlock>>()
        for (a in onPage) blocks.filter { it.ayah == a.numberInSurah }.forEach { candidates.add(a to it) }
        val prev = ayahs.lastOrNull { it.page == page - 1 }
        if (prev != null && onPage.isNotEmpty()) {
            val firstTop = candidates.minOfOrNull { it.second.top } ?: Int.MAX_VALUE
            blocks.filter { it.ayah == prev.numberInSurah && it.blok >= 2 && it.top <= firstTop }
                .forEach { candidates.add(prev to it) }
        }
        return candidates.firstOrNull { it.second.contains(x, y) }?.first
    }
}
