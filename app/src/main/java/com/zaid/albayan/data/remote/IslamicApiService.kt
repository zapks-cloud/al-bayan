package com.zaid.albayan.data.remote

import com.zaid.albayan.data.AyahItem
import com.zaid.albayan.data.IslamicConstants
import com.zaid.albayan.data.PrayerTimeEntry
import com.zaid.albayan.data.ReciterItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class IslamicRemoteDataSource {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    suspend fun fetchReciters(): List<ReciterItem> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("https://www.mp3quran.net/api/v3/reciters?language=ar")
                .build()
            client.newCall(req).execute().use { response ->
                if (!response.isSuccessful) return@withContext IslamicConstants.DEFAULT_RECITERS
                val body = response.body?.string() ?: return@withContext IslamicConstants.DEFAULT_RECITERS
                val root = JSONObject(body)
                val arr = root.optJSONArray("reciters") ?: return@withContext IslamicConstants.DEFAULT_RECITERS
                val list = mutableListOf<ReciterItem>()
                val limit = minOf(arr.length(), 60)
                for (i in 0 until limit) {
                    val obj = arr.getJSONObject(i)
                    val moshafArr = obj.optJSONArray("moshaf")
                    if (moshafArr != null && moshafArr.length() > 0) {
                        val moshaf = moshafArr.getJSONObject(0)
                        val server = moshaf.optString("server", "")
                        val rewaya = moshaf.optString("name", "حفص عن عاصم")
                        val surahStr = moshaf.optString("surah_list", "")
                        val surahIds = surahStr.split(",")
                            .mapNotNull { it.trim().toIntOrNull() }
                            .ifEmpty { (1..114).toList() }
                        if (server.isNotBlank()) {
                            list.add(
                                ReciterItem(
                                    id = obj.optInt("id", i + 1),
                                    name = obj.optString("name", "قارئ"),
                                    rewaya = rewaya,
                                    serverUrl = if (server.endsWith("/")) server else "$server/",
                                    surahList = surahIds
                                )
                            )
                        }
                    }
                }
                if (list.isEmpty()) IslamicConstants.DEFAULT_RECITERS else list
            }
        } catch (e: Exception) {
            IslamicConstants.DEFAULT_RECITERS
        }
    }

    suspend fun fetchSurahAyahs(surahId: Int): List<AyahItem> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("https://api.alquran.cloud/v1/surah/$surahId")
                .build()
            client.newCall(req).execute().use { response ->
                if (!response.isSuccessful) return@withContext IslamicConstants.getFallbackSurahAyahs(surahId)
                val body = response.body?.string() ?: return@withContext IslamicConstants.getFallbackSurahAyahs(surahId)
                val root = JSONObject(body)
                val data = root.optJSONObject("data") ?: return@withContext IslamicConstants.getFallbackSurahAyahs(surahId)
                val ayahsArr = data.optJSONArray("ayahs") ?: return@withContext IslamicConstants.getFallbackSurahAyahs(surahId)
                val result = mutableListOf<AyahItem>()
                for (i in 0 until ayahsArr.length()) {
                    val item = ayahsArr.getJSONObject(i)
                    result.add(
                        AyahItem(
                            numberInSurah = item.optInt("numberInSurah", i + 1),
                            globalNumber = item.optInt("number", i + 1),
                            text = item.optString("text", ""),
                            page = item.optInt("page", 0)
                        )
                    )
                }
                if (result.isEmpty()) IslamicConstants.getFallbackSurahAyahs(surahId) else result
            }
        } catch (e: Exception) {
            IslamicConstants.getFallbackSurahAyahs(surahId)
        }
    }

    suspend fun fetchAyahTafseer(surahId: Int, ayahNumber: Int): String = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("https://api.alquran.cloud/v1/ayah/$surahId:$ayahNumber/editions/ar.muyassar")
                .build()
            client.newCall(req).execute().use { response ->
                if (!response.isSuccessful) return@withContext "تعذر جلب التفسير حالياً، يرجى التحقق من الاتصال بالإنترنت."
                val body = response.body?.string() ?: return@withContext "لا يتوفر تفسير لهذه الآية."
                val root = JSONObject(body)
                val dataArr = root.optJSONArray("data")
                if (dataArr != null && dataArr.length() > 0) {
                    return@withContext dataArr.getJSONObject(0).optString("text", "")
                }
                val dataObj = root.optJSONObject("data")
                dataObj?.optString("text") ?: "لا يتوفر تفسير حالياً."
            }
        } catch (e: Exception) {
            "تعذر الاتصال بخادم التفسير الميسر. تحقق من اتصالك بالشبكة."
        }
    }

    data class PrayerApiResult(
        val timings: List<PrayerTimeEntry>,
        val hijriDate: String
    )

    suspend fun fetchPrayerTimings(lat: Double, lng: Double, method: Int): PrayerApiResult = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("https://api.aladhan.com/v1/timings?latitude=$lat&longitude=$lng&method=$method")
                .build()
            client.newCall(req).execute().use { response ->
                if (!response.isSuccessful) return@withContext defaultPrayerResult()
                val body = response.body?.string() ?: return@withContext defaultPrayerResult()
                val root = JSONObject(body)
                val data = root.optJSONObject("data") ?: return@withContext defaultPrayerResult()
                val timingsObj = data.optJSONObject("timings") ?: return@withContext defaultPrayerResult()
                val dateObj = data.optJSONObject("date")
                val hijriObj = dateObj?.optJSONObject("hijri")
                val hijriDay = hijriObj?.optString("day", "15") ?: "15"
                val hijriMonth = hijriObj?.optJSONObject("month")?.optString("ar", "رمضان") ?: "رمضان"
                val hijriYear = hijriObj?.optString("year", "1448") ?: "1448"
                val hijriFormatted = "$hijriDay $hijriMonth $hijriYear هـ"

                val keys = listOf(
                    "Fajr" to "الفجر",
                    "Sunrise" to "الشروق",
                    "Dhuhr" to "الظهر",
                    "Asr" to "العصر",
                    "Maghrib" to "المغرب",
                    "Isha" to "العشاء"
                )
                val list = keys.map { (k, ar) ->
                    val raw = timingsObj.optString(k, "05:00").substringBefore(" ").trim()
                    PrayerTimeEntry(key = k, nameAr = ar, time24 = raw)
                }
                PrayerApiResult(timings = list, hijriDate = hijriFormatted)
            }
        } catch (e: Exception) {
            defaultPrayerResult()
        }
    }

    private fun defaultPrayerResult(): PrayerApiResult {
        return PrayerApiResult(
            timings = listOf(
                PrayerTimeEntry("Fajr", "الفجر", "04:55"),
                PrayerTimeEntry("Sunrise", "الشروق", "06:12"),
                PrayerTimeEntry("Dhuhr", "الظهر", "12:18"),
                PrayerTimeEntry("Asr", "العصر", "15:42"),
                PrayerTimeEntry("Maghrib", "المغرب", "18:24"),
                PrayerTimeEntry("Isha", "العشاء", "19:54")
            ),
            hijriDate = "28 جمادى الأولى 1448 هـ"
        )
    }
}
