package com.zaid.albayan.notify

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.core.content.ContextCompat

/** The three things the permissions page asks for, and the one-time "handled" record. */
object AppPermissions {
    const val NOTIFICATIONS = "notifications"
    const val LOCATION = "location"
    const val BACKGROUND = "background"
    val ALL = listOf(NOTIFICATIONS, LOCATION, BACKGROUND)

    private const val FILE = "al_bayan_permissions"
    private fun sp(c: Context) = c.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun isGranted(c: Context, key: String): Boolean = when (key) {
        NOTIFICATIONS -> ReminderNotifications.hasPermission(c)
        LOCATION -> ContextCompat.checkSelfPermission(c, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(c, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        BACKGROUND -> (c.getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(c.packageName)
        else -> true
    }

    fun missing(c: Context): List<String> = ALL.filter { !isGranted(c, it) }

    /**
     * Show the page when something is missing and the user has not already been through it,
     * or when a permission they had granted was revoked since.
     */
    fun shouldShowOnboarding(c: Context): Boolean {
        val miss = missing(c)
        if (miss.isEmpty()) return false
        val p = sp(c)
        if (!p.getBoolean("handled", false)) return true
        val grantedBefore = p.getStringSet("granted_at_handled", emptySet()).orEmpty()
        return miss.any { it in grantedBefore }
    }

    /** Called when the user leaves the page: remember it was handled and what was granted at that time. */
    fun markHandled(c: Context) {
        sp(c).edit().putBoolean("handled", true)
            .putStringSet("granted_at_handled", ALL.filter { isGranted(c, it) }.toSet()).apply()
    }
}
