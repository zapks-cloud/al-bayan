package com.zaid.albayan.data

import android.content.Context
import org.json.JSONArray

/**
 * The full Uthmani Quran text bundled in assets (quran_uthmani.json, ~1.4 MB,
 * captured from api.alquran.cloud /quran/quran-uthmani), so the Mushaf reader
 * works with no internet. Format: [[surahNumber, [[numberInSurah, globalNumber, page, text], ...]], ...].
 * The same basmala-cleanup rule as the online path (QuranText.cleanAyahText) is
 * applied at load time, so offline and online text are identical.
 */
object QuranBundled {

    @Volatile
    private var cache: Map<Int, List<AyahItem>>? = null

    /** Parses the bundled JSON. Pure for unit testing. */
    fun parse(json: String): Map<Int, List<AyahItem>> {
        val root = JSONArray(json)
        val map = HashMap<Int, List<AyahItem>>(root.length())
        for (i in 0 until root.length()) {
            val surahArr = root.getJSONArray(i)
            val surahNumber = surahArr.getInt(0)
            val ayahsArr = surahArr.getJSONArray(1)
            val ayahs = ArrayList<AyahItem>(ayahsArr.length())
            for (j in 0 until ayahsArr.length()) {
                val a = ayahsArr.getJSONArray(j)
                val nInSurah = a.getInt(0)
                ayahs.add(
                    AyahItem(
                        numberInSurah = nInSurah,
                        globalNumber = a.getInt(1),
                        text = QuranText.cleanAyahText(surahNumber, nInSurah, a.getString(3).trim { it == '﻿' }),
                        page = a.getInt(2)
                    )
                )
            }
            map[surahNumber] = ayahs
        }
        return map
    }

    private fun loadAll(context: Context): Map<Int, List<AyahItem>> {
        cache?.let { return it }
        synchronized(this) {
            cache?.let { return it }
            val json = context.assets.open("quran_uthmani.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val parsed = parse(json)
            cache = parsed
            return parsed
        }
    }

    /** The surah's ayahs from the bundled text, or null when unavailable/mismatched. */
    fun surahAyahs(context: Context, surahId: Int, expectedCount: Int): List<AyahItem>? {
        return try {
            val ayahs = loadAll(context)[surahId]
            if (ayahs != null && ayahs.size == expectedCount && ayahs.all { it.text.isNotBlank() }) ayahs else null
        } catch (_: Exception) {
            null
        }
    }
}
