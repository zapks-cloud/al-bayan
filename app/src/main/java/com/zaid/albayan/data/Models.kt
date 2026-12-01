package com.zaid.albayan.data

data class SurahMetadata(
    val number: Int,
    val nameAr: String,
    val nameEn: String,
    val ayahCount: Int,
    val isMakki: Boolean
)

data class ReciterItem(
    val id: Int,
    val name: String,
    val rewaya: String,
    val serverUrl: String,
    val surahList: List<Int>
)

data class AudioTrack(
    val id: String,
    val surahId: Int,
    val surahName: String,
    val reciterId: Int,
    val reciterName: String,
    val url: String
)

enum class RepeatMode {
    OFF, ALL, ONE
}

data class AyahItem(
    val numberInSurah: Int,
    val globalNumber: Int,
    val text: String,
    val page: Int = 0
)

data class PrayerTimeEntry(
    val key: String,
    val nameAr: String,
    val time24: String,
    val isNext: Boolean = false
)

data class PrayerScheduleState(
    val timings: List<PrayerTimeEntry> = emptyList(),
    val nextPrayerNameAr: String = "الفجر",
    val countdownFormatted: String = "--:--:--",
    val hijriDateFormatted: String = "1448 هـ",
    val locationLabel: String = "مكة المكرمة",
    val isTomorrowFajr: Boolean = false,
    val timezoneNote: String = ""
)

enum class AdhkarCategory(val titleAr: String, val iconUrl: String) {
    MORNING("أذكار الصباح", "https://www.google.com/s2/favicons?domain=sunnah.com&sz=64"),
    EVENING("أذكار المساء", "https://www.google.com/s2/favicons?domain=quran.com&sz=64"),
    SLEEP("أذكار النوم", "https://www.google.com/s2/favicons?domain=islamweb.net&sz=64")
}

data class DhikrItem(
    val id: Int,
    val category: AdhkarCategory,
    val arabicText: String,
    val targetCount: Int,
    val virtue: String
)

data class HadithItem(
    val id: Int,
    val arabicText: String,
    val narrator: String,
    val source: String
)

data class CalcMethodOption(
    val id: Int,
    val nameAr: String,
    val regionAr: String
)

enum class AppTab {
    DASHBOARD, QURAN, PRODUCTIVITY, SETTINGS
}

enum class QuranSubMode {
    AUDIO, READER
}

enum class ProductivitySubTab {
    ADHKAR, TASBIH, QIBLA, ZAKAT, PRAYERS
}
