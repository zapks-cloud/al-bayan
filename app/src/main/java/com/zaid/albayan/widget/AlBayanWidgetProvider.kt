package com.zaid.albayan.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.zaid.albayan.MainActivity
import com.zaid.albayan.R

class AlBayanWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private const val PREFS_NAME = "al_bayan_widget_prefs"
        private const val KEY_NEXT_PRAYER = "next_prayer_text"
        private const val KEY_HIJRI_DATE = "hijri_date_text"
        private const val KEY_LAST_SURAH = "last_surah_text"

        fun syncWidgetData(
            context: Context,
            nextPrayerText: String? = null,
            hijriDateText: String? = null,
            lastSurahText: String? = null
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().apply {
                if (nextPrayerText != null) putString(KEY_NEXT_PRAYER, nextPrayerText)
                if (hijriDateText != null) putString(KEY_HIJRI_DATE, hijriDateText)
                if (lastSurahText != null) putString(KEY_LAST_SURAH, lastSurahText)
                apply()
            }
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, AlBayanWidgetProvider::class.java))
            for (id in ids) {
                updateSingleWidget(context, manager, id)
            }
        }

        fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val nextPrayer = prefs.getString(KEY_NEXT_PRAYER, "الصلاة القادمة: الفجر (04:55)")
            val hijriDate = prefs.getString(KEY_HIJRI_DATE, "28 جمادى الأولى 1448 هـ")
            val lastSurah = prefs.getString(KEY_LAST_SURAH, "اضغط لفتح المصحف الشريف أو متابعة التلاوة")

            val views = RemoteViews(context.packageName, R.layout.widget_al_bayan)
            views.setTextViewText(R.id.widget_next_prayer, nextPrayer)
            views.setTextViewText(R.id.widget_hijri_date, hijriDate)
            views.setTextViewText(R.id.widget_last_surah, lastSurah)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun requestPinHomeWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val appWidgetManager = context.getSystemService(AppWidgetManager::class.java)
                if (appWidgetManager != null && appWidgetManager.isRequestPinAppWidgetSupported) {
                    val provider = ComponentName(context, AlBayanWidgetProvider::class.java)
                    return appWidgetManager.requestPinAppWidget(provider, null, null)
                }
            }
            return false
        }
    }
}
