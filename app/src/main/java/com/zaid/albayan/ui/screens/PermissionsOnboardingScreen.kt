package com.zaid.albayan.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.zaid.albayan.notify.AppPermissions
import com.zaid.albayan.ui.theme.AmiriFontFamily
import com.zaid.albayan.ui.theme.Emerald600

private data class PermItem(val key: String, val icon: ImageVector, val title: String, val body: String)

private val ITEMS = listOf(
    PermItem(
        AppPermissions.NOTIFICATIONS, Icons.Default.Notifications, "الإشعارات",
        "لتنبيهك قبل كل صلاة، ولحديث اليوم، ولعرض أزرار التحكم بالتلاوة على شاشة القفل."
    ),
    PermItem(
        AppPermissions.LOCATION, Icons.Default.LocationOn, "الموقع",
        "لحساب مواقيت الصلاة واتجاه القبلة بدقة لمدينتك. لا يُرسل موقعك لأي جهة غير خدمة المواقيت."
    ),
    PermItem(
        AppPermissions.BACKGROUND, Icons.Default.BatteryChargingFull, "التشغيل في الخلفية",
        "لتستمر التلاوة دون انقطاع عند إغلاق الشاشة أو الخروج من التطبيق، وتصل التنبيهات في وقتها."
    )
)

/** One-time permissions page shown after the start screen. Re-reads real permission state on every resume. */
@Composable
fun PermissionsOnboardingScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) refresh++ }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        com.zaid.albayan.notify.ReminderNotifications.rescheduleAll(context)
        refresh++
    }
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { refresh++ }

    @Suppress("UNUSED_EXPRESSION") refresh
    val granted = AppPermissions.ALL.associateWith { AppPermissions.isGranted(context, it) }
    val items = ITEMS.filter { it.key != AppPermissions.NOTIFICATIONS || Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU }

    fun request(key: String) {
        when (key) {
            AppPermissions.NOTIFICATIONS -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            AppPermissions.LOCATION -> locationLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
            AppPermissions.BACKGROUND -> try {
                context.startActivity(
                    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${context.packageName}"))
                )
            } catch (_: Exception) {
                try { context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) } catch (_: Exception) {}
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("permissions_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Text(
            "أذونات التطبيق",
            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "ليعمل «البَيان» كما ينبغي نحتاج إلى هذه الأذونات. يمكنك تغييرها في أي وقت من إعدادات الهاتف.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        items.forEach { item ->
            val ok = granted[item.key] == true
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(item.icon, contentDescription = null, tint = Emerald600)
                        Spacer(Modifier.width(10.dp))
                        Text(item.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (ok) Icon(Icons.Default.CheckCircle, contentDescription = "مفعّل", tint = Emerald600)
                    }
                    Text(item.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (!ok) {
                        Button(
                            onClick = { request(item.key) },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                            modifier = Modifier.fillMaxWidth().testTag("perm_allow_${item.key}")
                        ) { Text("السماح") }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        val allOk = items.all { granted[it.key] == true }
        if (allOk) {
            Button(
                onClick = onDone,
                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                modifier = Modifier.fillMaxWidth().testTag("perm_continue")
            ) { Text("متابعة") }
        } else {
            OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth().testTag("perm_skip")) { Text("متابعة بدون السماح الآن") }
        }
    }
}
