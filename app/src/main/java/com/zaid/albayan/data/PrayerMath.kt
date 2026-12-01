package com.zaid.albayan.data

import java.util.Calendar
import java.util.TimeZone

/**
 * Pure prayer-countdown math, free of Android types so it is unit-testable.
 *
 * Prayer times arrive as wall-clock "HH:mm" strings in the LOCATION's timezone
 * (the AlAdhan API returns them for the location's civil day). All candidates are
 * therefore built in that zone, never the device zone: mixing the two was the bug
 * where a Morocco-time device counted down to Makkah's Fajr as if it were local.
 */
data class PrayerMathResult(
    /** Index into the input list of the upcoming prayer (0 = first entry, usually Fajr). */
    val nextIndex: Int,
    /** True when every prayer for the location's current day has passed; next is tomorrow's first entry. */
    val isTomorrowFajr: Boolean,
    /** Milliseconds from now until the next prayer (absolute instant, zone-independent). */
    val remainingMillis: Long,
    /** 0..1 progress from the previous prayer to the next one. */
    val progressFraction: Float,
    /** Index of the prayer whose time has most recently started (the "current" prayer). */
    val currentIndex: Int,
    /** Per entry: true when its time today has already passed. */
    val pastFlags: List<Boolean>
)

object PrayerMath {

    fun compute(time24List: List<String>, nowMillis: Long, tzId: String): PrayerMathResult? {
        if (time24List.isEmpty()) return null
        val tz = try {
            TimeZone.getTimeZone(tzId)
        } catch (_: Exception) {
            TimeZone.getDefault()
        }

        fun at(time24: String, dayOffset: Int): Long {
            val parts = time24.split(":")
            val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
            return Calendar.getInstance(tz).apply {
                if (dayOffset != 0) add(Calendar.DAY_OF_YEAR, dayOffset)
                set(Calendar.HOUR_OF_DAY, h)
                set(Calendar.MINUTE, m)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        val todayMillis = time24List.map { at(it, 0) }

        var nextIndex = -1
        for (i in todayMillis.indices) {
            if (todayMillis[i] > nowMillis) {
                nextIndex = i
                break
            }
        }
        val isTomorrow = nextIndex == -1
        if (isTomorrow) nextIndex = 0

        val target = if (isTomorrow) at(time24List.first(), 1) else todayMillis[nextIndex]
        val prev = when {
            isTomorrow -> todayMillis.last()
            nextIndex == 0 -> at(time24List.last(), -1)
            else -> todayMillis[nextIndex - 1]
        }

        val currentIndex = if (isTomorrow || nextIndex == 0) time24List.lastIndex else nextIndex - 1
        val past = todayMillis.map { it <= nowMillis }
        val span = (target - prev).coerceAtLeast(1L)
        val progress = ((nowMillis - prev).toDouble() / span.toDouble()).toFloat().coerceIn(0f, 1f)

        return PrayerMathResult(
            nextIndex = nextIndex,
            isTomorrowFajr = isTomorrow,
            remainingMillis = (target - nowMillis).coerceAtLeast(0L),
            progressFraction = progress,
            currentIndex = currentIndex,
            pastFlags = past
        )
    }
}
