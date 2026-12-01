package com.zaid.albayan.notify

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.zaid.albayan.MainActivity
import com.zaid.albayan.R
import com.zaid.albayan.data.IslamicConstants
import java.util.Calendar

/** User choices for the app's notifications. Stored in SharedPreferences so alarms can read them without the UI. */
data class NotifPrefs(
    val master: Boolean = true,
    val playback: Boolean = true,
    val prayer: Boolean = true,
    val prayerMinutesBefore: Int = 10,
    val hadith: Boolean = true,
    val hadithHour: Int = 8,
    /** false = silent notification (default). true = the phone's normal notification sound. Never music. */
    val sound: Boolean = false
)

object ReminderPrefs {
    private const val FILE = "al_bayan_notifications"
    private fun sp(c: Context) = c.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun load(c: Context): NotifPrefs {
        val p = sp(c)
        return NotifPrefs(
            master = p.getBoolean("master", true),
            playback = p.getBoolean("playback", true),
            prayer = p.getBoolean("prayer", true),
            prayerMinutesBefore = p.getInt("prayer_before", 10),
            hadith = p.getBoolean("hadith", true),
            hadithHour = p.getInt("hadith_hour", 8),
            sound = p.getBoolean("sound", false)
        )
    }

    fun save(c: Context, n: NotifPrefs) {
        sp(c).edit()
            .putBoolean("master", n.master).putBoolean("playback", n.playback)
            .putBoolean("prayer", n.prayer).putInt("prayer_before", n.prayerMinutesBefore)
            .putBoolean("hadith", n.hadith).putInt("hadith_hour", n.hadithHour)
            .putBoolean("sound", n.sound)
            .apply()
    }

    /**
     * Latest prayer times as "key|nameAr|HH:mm" lines plus the IANA timezone they
     * belong to, saved whenever the app refreshes them. The zone matters: alarms
     * must fire at the absolute instant of the prayer, not at the same wall-clock
     * reading on a device set to another zone.
     */
    fun saveTimings(c: Context, lines: List<String>, tzId: String = java.util.TimeZone.getDefault().id) {
        sp(c).edit()
            .putString("timings", lines.joinToString("\n"))
            .putString("timings_tz", tzId)
            .apply()
    }

    fun loadTimings(c: Context): List<Triple<String, String, String>> =
        sp(c).getString("timings", "").orEmpty().lines().mapNotNull {
            val p = it.split("|")
            if (p.size == 3) Triple(p[0], p[1], p[2]) else null
        }

    fun loadTimingsTz(c: Context): String =
        sp(c).getString("timings_tz", null) ?: java.util.TimeZone.getDefault().id
}

object ReminderNotifications {
    const val CHANNEL_PRAYER_QUIET = "al_bayan_prayer_quiet"
    const val CHANNEL_PRAYER_SOUND = "al_bayan_prayer_sound"
    const val CHANNEL_HADITH_QUIET = "al_bayan_hadith_quiet"
    const val CHANNEL_HADITH_SOUND = "al_bayan_hadith_sound"
    const val CHANNEL_UPDATE = "al_bayan_update"

    const val ACTION_PRAYER = "com.zaid.albayan.ACTION_PRAYER_REMINDER"
    const val ACTION_HADITH = "com.zaid.albayan.ACTION_HADITH_OF_DAY"
    private const val HADITH_REQUEST = 7000
    private val PRAYER_KEYS = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")

    fun hasPermission(c: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun ensureChannels(c: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        fun ch(id: String, name: String, quiet: Boolean) {
            val channel = NotificationChannel(
                id, name,
                if (quiet) NotificationManager.IMPORTANCE_LOW else NotificationManager.IMPORTANCE_DEFAULT
            )
            if (quiet) channel.setSound(null, null)
            nm.createNotificationChannel(channel)
        }
        ch(CHANNEL_PRAYER_QUIET, "تنبيهات الصلاة (صامتة)", true)
        ch(CHANNEL_PRAYER_SOUND, "تنبيهات الصلاة (بصوت الإشعارات)", false)
        ch(CHANNEL_HADITH_QUIET, "حديث اليوم (صامت)", true)
        ch(CHANNEL_HADITH_SOUND, "حديث اليوم (بصوت الإشعارات)", false)
        ch(CHANNEL_UPDATE, "تحديثات التطبيق", true)
    }

    private fun post(c: Context, id: Int, channel: String, title: String, text: String, big: Boolean = false) {
        if (!hasPermission(c)) return
        ensureChannels(c)
        val open = PendingIntent.getActivity(
            c, id, Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val b = NotificationCompat.Builder(c, channel)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        if (big) b.setStyle(NotificationCompat.BigTextStyle().bigText(text))
        try { NotificationManagerCompat.from(c).notify(id, b.build()) } catch (_: SecurityException) {}
    }

    fun notifyUpdateAvailable(c: Context, versionName: String) =
        post(c, 9100, CHANNEL_UPDATE, "تحديث جديد للبيان", "الإصدار $versionName متاح الآن")

    private fun alarmPending(c: Context, action: String, req: Int, key: String? = null, name: String? = null): PendingIntent {
        val i = Intent(c, ReminderReceiver::class.java).setAction(action)
        if (key != null) i.putExtra("key", key).putExtra("name", name)
        return PendingIntent.getBroadcast(c, req, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    /** Next occurrence of [hour]:[minute] wall time IN THE LOCATION'S zone, minus [minusMinutes]. */
    private fun nextAt(hour: Int, minute: Int, minusMinutes: Int, tzId: String = java.util.TimeZone.getDefault().id): Long {
        val tz = try { java.util.TimeZone.getTimeZone(tzId) } catch (_: Exception) { java.util.TimeZone.getDefault() }
        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, -minusMinutes)
        }
        if (cal.timeInMillis <= System.currentTimeMillis() + 1000) cal.add(Calendar.DAY_OF_YEAR, 1)
        return cal.timeInMillis
    }

    /** (Re)schedules every alarm from the saved choices. Inexact alarms, so no exact-alarm permission is needed. */
    fun rescheduleAll(c: Context) {
        val app = c.applicationContext
        val am = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prefs = ReminderPrefs.load(app)
        val on = prefs.master && hasPermission(app)

        val timings = ReminderPrefs.loadTimings(app)
        val timingsTz = ReminderPrefs.loadTimingsTz(app)
        PRAYER_KEYS.forEachIndexed { idx, key ->
            val pi = alarmPending(app, ACTION_PRAYER, 7100 + idx, key)
            am.cancel(pi)
            val t = timings.firstOrNull { it.first == key }
            if (on && prefs.prayer && t != null) {
                val hm = t.third.split(":")
                val h = hm.getOrNull(0)?.toIntOrNull(); val m = hm.getOrNull(1)?.toIntOrNull()
                if (h != null && m != null) {
                    val pi2 = alarmPending(app, ACTION_PRAYER, 7100 + idx, key, t.second)
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextAt(h, m, prefs.prayerMinutesBefore, timingsTz), pi2)
                }
            }
        }

        val hp = alarmPending(app, ACTION_HADITH, HADITH_REQUEST)
        am.cancel(hp)
        if (on && prefs.hadith) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextAt(prefs.hadithHour, 0, 0), hp)
        }
    }

    fun todaysHadith() = IslamicConstants.HADITHS.let { it[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % it.size] }

    fun handleFire(c: Context, intent: Intent) {
        val prefs = ReminderPrefs.load(c)
        if (!prefs.master) return
        when (intent.action) {
            ACTION_PRAYER -> if (prefs.prayer) {
                val name = intent.getStringExtra("name") ?: "الصلاة"
                val text = if (prefs.prayerMinutesBefore > 0) "بقي ${prefs.prayerMinutesBefore} دقيقة على أذان $name" else "حان الآن وقت صلاة $name"
                post(c, 7100 + PRAYER_KEYS.indexOf(intent.getStringExtra("key")).coerceAtLeast(0),
                    if (prefs.sound) CHANNEL_PRAYER_SOUND else CHANNEL_PRAYER_QUIET, "مواقيت الصلاة", text)
            }
            ACTION_HADITH -> if (prefs.hadith) {
                val h = todaysHadith()
                post(c, HADITH_REQUEST, if (prefs.sound) CHANNEL_HADITH_SOUND else CHANNEL_HADITH_QUIET,
                    "حديث اليوم", "${h.arabicText}\n${h.narrator} • ${h.source}", big = true)
            }
        }
        rescheduleAll(c)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent != null) ReminderNotifications.handleFire(context, intent)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED || intent?.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            ReminderNotifications.rescheduleAll(context)
        }
    }
}
