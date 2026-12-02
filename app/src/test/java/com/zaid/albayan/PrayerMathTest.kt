package com.zaid.albayan

import com.zaid.albayan.data.PrayerMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/**
 * His reported case: location Makkah (Fajr 05:22), device on Morocco time at 23:13.
 * The app showed 06:08:53 (raw wall-clock diff across zones); the correct remaining
 * was about 4:09, because 23:13 in Casablanca is 01:13 the next day in Riyadh.
 */
class PrayerMathTest {

    private val makkahTimes = listOf("05:22", "06:38", "12:15", "15:30", "17:50", "19:20")

    private fun instant(tzId: String, year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int = 0): Long =
        Calendar.getInstance(TimeZone.getTimeZone(tzId)).apply {
            set(year, month - 1, day, hour, minute, second)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    @Test
    fun makkahAt0113Riyadh_remainingIsExactly409() {
        // His case: device 23:13 Morocco (UTC+1) == 01:13 next day in Riyadh (UTC+3).
        // Anchored on the Riyadh wall clock so the test does not depend on the JVM tzdb.
        val now = instant("Asia/Riyadh", 2026, 12, 2, 1, 13, 0)
        val r = PrayerMath.compute(makkahTimes, now, "Asia/Riyadh")!!
        assertEquals(0, r.nextIndex) // Fajr
        assertFalse(r.isTomorrowFajr) // the timings list is for Riyadh's Dec 2 civil day
        assertEquals((4 * 3600L + 9 * 60L) * 1000L, r.remainingMillis)
    }

    @Test
    fun deviceZoneWouldReproduceTheOldBug() {
        // The v1.2.1 default-state bug: 05:22 Makkah read in the DEVICE zone instead of
        // Asia/Riyadh. Same instant (01:13 Riyadh == 22:13 UTC), device zone = UTC here;
        // on his Morocco device (UTC+1) this produced his 06:08:53 instead of ~4:09.
        val now = instant("Asia/Riyadh", 2026, 12, 2, 1, 13, 0)
        val r = PrayerMath.compute(makkahTimes, now, "UTC")!!
        assertEquals((7 * 3600L + 9 * 60L) * 1000L, r.remainingMillis)
    }

    @Test
    fun currentPrayerAndPastFlags() {
        // Riyadh 13:52:30 -> halfway between Dhuhr (12:15) and Asr (15:30)
        val now = instant("Asia/Riyadh", 2026, 12, 2, 13, 52, 30)
        val r = PrayerMath.compute(makkahTimes, now, "Asia/Riyadh")!!
        assertEquals(3, r.nextIndex) // Asr
        assertEquals(2, r.currentIndex) // Dhuhr is the current prayer
        assertEquals(listOf(true, true, true, false, false, false), r.pastFlags)
        assertEquals(0.5f, r.progressFraction, 0.01f)
    }

    @Test
    fun afterIsha_nextIsTomorrowFajr_currentIsIsha() {
        val now = instant("Asia/Riyadh", 2026, 12, 2, 21, 0, 0)
        val r = PrayerMath.compute(makkahTimes, now, "Asia/Riyadh")!!
        assertEquals(0, r.nextIndex)
        assertTrue(r.isTomorrowFajr)
        assertEquals(5, r.currentIndex) // Isha
        assertTrue(r.pastFlags.all { it })
        // 21:00 -> 05:22 tomorrow = 8h22m
        assertEquals((8 * 3600L + 22 * 60L) * 1000L, r.remainingMillis)
    }

    @Test
    fun beforeFajr_currentIsYesterdaysIsha() {
        val now = instant("Asia/Riyadh", 2026, 12, 2, 3, 0, 0)
        val r = PrayerMath.compute(makkahTimes, now, "Asia/Riyadh")!!
        assertEquals(0, r.nextIndex)
        assertFalse(r.isTomorrowFajr)
        assertEquals(5, r.currentIndex)
        assertEquals((2 * 3600L + 22 * 60L) * 1000L, r.remainingMillis)
    }

    @Test
    fun invalidTzFallsBackWithoutCrashing() {
        val now = instant("Asia/Riyadh", 2026, 12, 2, 13, 52, 30)
        val fallback = PrayerMath.compute(makkahTimes, now, "Not/AZone")!!
        assertTrue(fallback.nextIndex in 0..5)
        assertTrue(fallback.remainingMillis >= 0L)
    }

    @Test
    fun emptyListReturnsNull() {
        assertEquals(null, PrayerMath.compute(emptyList(), 0L, "Asia/Riyadh"))
    }
}

class QuranBundledTest {
    @Test
    fun parseAppliesSameCleaningAsOnlinePath() {
        // Sample shaped like the bundled asset: [[surah, [[nInSurah, global, page, text], ...]], ...]
        val json = """[[1,[[1,1,1,"﻿بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"]]],[2,[[1,8,2,"بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ الٓمٓ"]]],[9,[[1,1206,179,"بَرَٓاءَةٌ مِّنَ ٱللَّهِ وَرَسُولِهِۦٓ"]]]]"""
        val map = com.zaid.albayan.data.QuranBundled.parse(json)
        // Surah 1 ayah 1: basmala kept (part of the surah), BOM stripped
        assertEquals("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", map[1]!!.first().text)
        // Surah 2 ayah 1: prepended basmala stripped, like the online path
        assertEquals("الٓمٓ", map[2]!!.first().text)
        assertEquals(8, map[2]!!.first().globalNumber)
        assertEquals(2, map[2]!!.first().page)
        // Surah 9: no basmala, text untouched
        assertEquals("بَرَٓاءَةٌ مِّنَ ٱللَّهِ وَرَسُولِهِۦٓ", map[9]!!.first().text)
    }

    @Test
    fun parseCoversAllSurahsFromSample() {
        val json = """[[112,[[1,6222,604,"قُلْ هُوَ ٱللَّهُ أَحَدٌ"]]]]"""
        val map = com.zaid.albayan.data.QuranBundled.parse(json)
        assertEquals(1, map[112]!!.size)
        assertEquals(604, map[112]!!.first().page)
    }
}
