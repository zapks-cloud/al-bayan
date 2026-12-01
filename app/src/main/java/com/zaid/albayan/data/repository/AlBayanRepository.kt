package com.zaid.albayan.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zaid.albayan.data.local.AdhkarProgressEntity
import com.zaid.albayan.data.local.AlBayanDao
import com.zaid.albayan.data.local.BookmarkEntity
import com.zaid.albayan.data.local.FavoriteHadithEntity
import com.zaid.albayan.data.local.FavoriteSurahEntity
import com.zaid.albayan.data.local.RecentActivityEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "al_bayan_prefs")

data class UserSettingsState(
    val isDarkMode: Boolean = false,
    val quranFontSizeSp: Int = 26,
    val calcMethodId: Int = 4,
    val notificationsEnabled: Boolean = true,
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val readingStyle: String = "text",
    val hijriAdjustment: Int = 0,
    /** "midnight" (default) or "maghrib": when the displayed Hijri day rolls over. */
    val hijriRollover: String = "midnight"
)

/** Persisted location choice; the timezone keeps countdown, prayer times and Hijri date on one basis. */
data class SavedLocation(
    val lat: Double = 21.4225,
    val lng: Double = 39.8262,
    val label: String = "مكة المكرمة",
    val tzId: String = "Asia/Riyadh"
)

class AlBayanRepository(
    private val context: Context,
    private val dao: AlBayanDao
) {
    companion object {
        private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        private val KEY_FONT_SIZE = intPreferencesKey("quran_font_size")
        private val KEY_CALC_METHOD = intPreferencesKey("calc_method_id")
        private val KEY_NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        private val KEY_TASBIH_COUNT = intPreferencesKey("tasbih_count")
        private val KEY_TASBIH_TARGET = intPreferencesKey("tasbih_target")
        private val KEY_READING_STYLE = stringPreferencesKey("quran_reading_style")
        private val KEY_HIJRI_ADJUST = intPreferencesKey("hijri_adjustment_days")
        private val KEY_HIJRI_ROLLOVER = stringPreferencesKey("hijri_rollover")
        private val KEY_LOC_LAT = stringPreferencesKey("location_lat")
        private val KEY_LOC_LNG = stringPreferencesKey("location_lng")
        private val KEY_LOC_LABEL = stringPreferencesKey("location_label")
        private val KEY_LOC_TZ = stringPreferencesKey("location_tz")
        private val KEY_LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        private val KEY_LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
    }

    val settingsFlow: Flow<UserSettingsState> = context.dataStore.data.map { prefs ->
        UserSettingsState(
            isDarkMode = prefs[KEY_DARK_MODE] ?: false,
            quranFontSizeSp = prefs[KEY_FONT_SIZE] ?: 26,
            calcMethodId = prefs[KEY_CALC_METHOD] ?: 4,
            notificationsEnabled = prefs[KEY_NOTIFICATIONS] ?: true,
            tasbihCount = prefs[KEY_TASBIH_COUNT] ?: 0,
            tasbihTarget = prefs[KEY_TASBIH_TARGET] ?: 33,
            readingStyle = prefs[KEY_READING_STYLE] ?: "text",
            hijriAdjustment = (prefs[KEY_HIJRI_ADJUST] ?: 0).coerceIn(-2, 2),
            hijriRollover = if (prefs[KEY_HIJRI_ROLLOVER] == "maghrib") "maghrib" else "midnight"
        )
    }

    /** Last chosen location; defaults to Makkah (Asia/Riyadh), matching the app's initial label. */
    val locationFlow: Flow<SavedLocation> = context.dataStore.data.map { prefs ->
        SavedLocation(
            lat = prefs[KEY_LOC_LAT]?.toDoubleOrNull() ?: 21.4225,
            lng = prefs[KEY_LOC_LNG]?.toDoubleOrNull() ?: 39.8262,
            label = prefs[KEY_LOC_LABEL] ?: "مكة المكرمة",
            tzId = prefs[KEY_LOC_TZ] ?: "Asia/Riyadh"
        )
    }

    suspend fun setLocation(lat: Double, lng: Double, label: String, tzId: String) {
        context.dataStore.edit {
            it[KEY_LOC_LAT] = lat.toString()
            it[KEY_LOC_LNG] = lng.toString()
            it[KEY_LOC_LABEL] = label
            it[KEY_LOC_TZ] = tzId
        }
    }

    /** (surahId, ayahNumber) of the last position read, or null before any reading. */
    val lastReadFlow: Flow<Pair<Int, Int>?> = context.dataStore.data.map { prefs ->
        val s = prefs[KEY_LAST_READ_SURAH]
        val a = prefs[KEY_LAST_READ_AYAH]
        if (s != null && a != null) s to a else null
    }

    suspend fun setLastRead(surahId: Int, ayahNumber: Int) {
        context.dataStore.edit {
            it[KEY_LAST_READ_SURAH] = surahId
            it[KEY_LAST_READ_AYAH] = ayahNumber
        }
    }

    val bookmarksFlow: Flow<List<BookmarkEntity>> = dao.getAllBookmarks()
    val favoriteSurahsFlow: Flow<List<FavoriteSurahEntity>> = dao.getAllFavoriteSurahs()
    val favoriteHadithsFlow: Flow<List<FavoriteHadithEntity>> = dao.getAllFavoriteHadiths()
    val recentActivitiesFlow: Flow<List<RecentActivityEntity>> = dao.getRecentActivities()
    val adhkarProgressFlow: Flow<List<AdhkarProgressEntity>> = dao.getAllAdhkarProgress()

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DARK_MODE] = enabled }
    }

    suspend fun setQuranFontSize(sizeSp: Int) {
        context.dataStore.edit { it[KEY_FONT_SIZE] = sizeSp.coerceIn(18, 48) }
    }

    suspend fun setHijriAdjustment(days: Int) {
        context.dataStore.edit { it[KEY_HIJRI_ADJUST] = days.coerceIn(-2, 2) }
    }

    suspend fun setHijriRollover(mode: String) {
        context.dataStore.edit { it[KEY_HIJRI_ROLLOVER] = if (mode == "maghrib") "maghrib" else "midnight" }
    }

    suspend fun setReadingStyle(style: String) {
        context.dataStore.edit { it[KEY_READING_STYLE] = if (style == "images") "images" else "text" }
    }

    suspend fun setCalcMethod(methodId: Int) {
        context.dataStore.edit { it[KEY_CALC_METHOD] = methodId }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_NOTIFICATIONS] = enabled }
    }

    suspend fun updateTasbih(count: Int, target: Int) {
        context.dataStore.edit {
            it[KEY_TASBIH_COUNT] = count
            it[KEY_TASBIH_TARGET] = target
        }
    }

    suspend fun toggleBookmark(surahId: Int, surahNameAr: String, ayahNumber: Int, ayahText: String): Boolean {
        val id = "$surahId:$ayahNumber"
        val current = dao.getAllBookmarksOnce()
        val exists = current.any { it.id == id }
        if (exists) {
            dao.deleteBookmark(id)
            return false
        } else {
            dao.insertBookmark(
                BookmarkEntity(
                    id = id,
                    surahId = surahId,
                    surahNameAr = surahNameAr,
                    ayahNumber = ayahNumber,
                    ayahText = ayahText
                )
            )
            return true
        }
    }

    suspend fun removeBookmark(id: String) {
        dao.deleteBookmark(id)
    }

    suspend fun toggleFavoriteSurah(surahId: Int, surahNameAr: String) {
        val current = dao.getAllFavoriteSurahsOnce()
        if (current.any { it.surahId == surahId }) {
            dao.deleteFavoriteSurah(surahId)
        } else {
            dao.insertFavoriteSurah(FavoriteSurahEntity(surahId = surahId, surahNameAr = surahNameAr))
        }
    }

    suspend fun toggleFavoriteHadith(hadithId: Int) {
        val current = dao.getAllFavoriteHadithsOnce()
        if (current.any { it.hadithId == hadithId }) {
            dao.deleteFavoriteHadith(hadithId)
        } else {
            dao.insertFavoriteHadith(FavoriteHadithEntity(hadithId = hadithId))
        }
    }

    suspend fun recordActivity(surahId: Int, titleAr: String, subtitleAr: String, isAudio: Boolean) {
        val prefix = if (isAudio) "AUDIO" else "READ"
        dao.insertRecentActivity(
            RecentActivityEntity(
                id = "${prefix}_$surahId",
                titleAr = titleAr,
                subtitleAr = subtitleAr,
                surahId = surahId,
                isAudio = isAudio
            )
        )
    }

    suspend fun updateDhikrProgress(dhikrId: Int, count: Int) {
        dao.upsertAdhkarProgress(AdhkarProgressEntity(dhikrId = dhikrId, currentCount = count))
    }

    suspend fun resetAdhkarProgress() {
        dao.resetAllAdhkarProgress()
    }

    suspend fun exportBackupJson(): String {
        val settings = settingsFlow.first()
        val bookmarks = dao.getAllBookmarksOnce()
        val favSurahs = dao.getAllFavoriteSurahsOnce()
        val favHadiths = dao.getAllFavoriteHadithsOnce()
        val adhkar = dao.getAllAdhkarProgressOnce()

        val root = JSONObject()
        root.put("app", "Al-Bayan")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val settingsObj = JSONObject().apply {
            put("isDarkMode", settings.isDarkMode)
            put("quranFontSizeSp", settings.quranFontSizeSp)
            put("calcMethodId", settings.calcMethodId)
            put("notificationsEnabled", settings.notificationsEnabled)
            put("tasbihCount", settings.tasbihCount)
            put("tasbihTarget", settings.tasbihTarget)
            put("hijriAdjustment", settings.hijriAdjustment)
            put("hijriRollover", settings.hijriRollover)
        }
        root.put("settings", settingsObj)

        val loc = locationFlow.first()
        root.put("location", JSONObject().apply {
            put("lat", loc.lat)
            put("lng", loc.lng)
            put("label", loc.label)
            put("tzId", loc.tzId)
        })

        val bookmarksArr = JSONArray()
        bookmarks.forEach { b ->
            bookmarksArr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("surahId", b.surahId)
                    put("surahNameAr", b.surahNameAr)
                    put("ayahNumber", b.ayahNumber)
                    put("ayahText", b.ayahText)
                    put("timestamp", b.timestamp)
                }
            )
        }
        root.put("bookmarks", bookmarksArr)

        val favSurahsArr = JSONArray()
        favSurahs.forEach { s ->
            favSurahsArr.put(
                JSONObject().apply {
                    put("surahId", s.surahId)
                    put("surahNameAr", s.surahNameAr)
                }
            )
        }
        root.put("favoriteSurahs", favSurahsArr)

        val favHadithsArr = JSONArray()
        favHadiths.forEach { h -> favHadithsArr.put(h.hadithId) }
        root.put("favoriteHadiths", favHadithsArr)

        val adhkarArr = JSONArray()
        adhkar.forEach { a ->
            adhkarArr.put(
                JSONObject().apply {
                    put("dhikrId", a.dhikrId)
                    put("currentCount", a.currentCount)
                }
            )
        }
        root.put("adhkarProgress", adhkarArr)

        return root.toString(2)
    }

    suspend fun restoreFromBackupJson(jsonString: String): Boolean {
        return try {
            val root = JSONObject(jsonString)
            val settingsObj = root.optJSONObject("settings")
            if (settingsObj != null) {
                setDarkMode(settingsObj.optBoolean("isDarkMode", false))
                setQuranFontSize(settingsObj.optInt("quranFontSizeSp", 26))
                setCalcMethod(settingsObj.optInt("calcMethodId", 4))
                setNotificationsEnabled(settingsObj.optBoolean("notificationsEnabled", true))
                updateTasbih(
                    settingsObj.optInt("tasbihCount", 0),
                    settingsObj.optInt("tasbihTarget", 33)
                )
                if (settingsObj.has("hijriAdjustment")) setHijriAdjustment(settingsObj.optInt("hijriAdjustment"))
                if (settingsObj.has("hijriRollover")) setHijriRollover(settingsObj.optString("hijriRollover"))
            }

            val locObj = root.optJSONObject("location")
            if (locObj != null) {
                setLocation(
                    locObj.optDouble("lat", 21.4225),
                    locObj.optDouble("lng", 39.8262),
                    locObj.optString("label", "مكة المكرمة"),
                    locObj.optString("tzId", "Asia/Riyadh")
                )
            }

            val bookmarksArr = root.optJSONArray("bookmarks")
            if (bookmarksArr != null) {
                dao.clearBookmarks()
                for (i in 0 until bookmarksArr.length()) {
                    val obj = bookmarksArr.getJSONObject(i)
                    dao.insertBookmark(
                        BookmarkEntity(
                            id = obj.optString("id"),
                            surahId = obj.optInt("surahId"),
                            surahNameAr = obj.optString("surahNameAr"),
                            ayahNumber = obj.optInt("ayahNumber"),
                            ayahText = obj.optString("ayahText"),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }

            val favSurahsArr = root.optJSONArray("favoriteSurahs")
            if (favSurahsArr != null) {
                dao.clearFavoriteSurahs()
                for (i in 0 until favSurahsArr.length()) {
                    val obj = favSurahsArr.getJSONObject(i)
                    dao.insertFavoriteSurah(
                        FavoriteSurahEntity(
                            surahId = obj.optInt("surahId"),
                            surahNameAr = obj.optString("surahNameAr")
                        )
                    )
                }
            }

            val favHadithsArr = root.optJSONArray("favoriteHadiths")
            if (favHadithsArr != null) {
                dao.clearFavoriteHadiths()
                for (i in 0 until favHadithsArr.length()) {
                    dao.insertFavoriteHadith(FavoriteHadithEntity(hadithId = favHadithsArr.getInt(i)))
                }
            }

            val adhkarArr = root.optJSONArray("adhkarProgress")
            if (adhkarArr != null) {
                dao.resetAllAdhkarProgress()
                for (i in 0 until adhkarArr.length()) {
                    val obj = adhkarArr.getJSONObject(i)
                    dao.upsertAdhkarProgress(
                        AdhkarProgressEntity(
                            dhikrId = obj.optInt("dhikrId"),
                            currentCount = obj.optInt("currentCount")
                        )
                    )
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun factoryResetAllData() {
        dao.clearBookmarks()
        dao.clearFavoriteSurahs()
        dao.clearFavoriteHadiths()
        dao.clearRecentActivities()
        dao.resetAllAdhkarProgress()
        context.dataStore.edit { it.clear() }
    }
}
