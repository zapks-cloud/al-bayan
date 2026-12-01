package com.zaid.albayan.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaid.albayan.data.CountryEntry
import com.zaid.albayan.data.IslamicConstants
import com.zaid.albayan.data.QuranPageImages
import com.zaid.albayan.data.WorldLocations
import com.zaid.albayan.notify.NotifPrefs
import androidx.compose.material3.FilterChip as NotifChip
import com.zaid.albayan.data.repository.UserSettingsState
import com.zaid.albayan.ui.theme.AmiriFontFamily
import com.zaid.albayan.ui.theme.Emerald600

@Composable
fun SettingsScreen(
    settings: UserSettingsState,
    bookmarksCount: Int,
    favoriteSurahsCount: Int,
    onToggleDarkMode: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onSelectCalcMethod: (Int) -> Unit,
    onExportJsonToFile: () -> Unit,
    onImportJsonFromFile: () -> Unit,
    onRestoreDirectJson: (String) -> Unit,
    onFactoryReset: () -> Unit,
    readingStyle: String,
    onReadingStyleChange: (String) -> Unit,
    notifPrefs: NotifPrefs,
    onNotifPrefsChange: (NotifPrefs) -> Unit,
    onCheckUpdate: () -> Unit,
    versionName: String,
    onHijriAdjust: (Int) -> Unit = {},
    onHijriRolloverChange: (String) -> Unit = {},
    locationLabel: String = "",
    onRequestPreciseGps: () -> Unit = {},
    onCityPicked: (Double, Double, String, String) -> Unit = { _, _, _, _ -> }
) {
    var showFactoryResetDialog by remember { mutableStateOf(false) }
    var showPasteJsonDialog by remember { mutableStateOf(false) }
    var pastedJsonText by remember { mutableStateOf("") }
    var showLocationDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 145.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Theme & Notifications Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DarkMode, contentDescription = null, tint = Emerald600)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "الوضع الليلي",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "راحة للعين أثناء القراءة الليلية",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.isDarkMode,
                            onCheckedChange = { onToggleDarkMode() },
                            modifier = Modifier.testTag("dark_mode_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Emerald600)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "تنبيهات الأذان والأذكار اليومية",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "تذكير بدخول الوقت وأذكار الصباح والمساء",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.notificationsEnabled,
                            onCheckedChange = { onToggleNotifications(it) },
                            modifier = Modifier.testTag("notifications_switch")
                        )
                    }
                }
            }
        }

        // 2. Quran Font Size Adjustment with Live Preview
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FormatSize, contentDescription = null, tint = Emerald600)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "حجم خط المصحف الشريف: ${settings.quranFontSizeSp}sp",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Slider(
                        value = settings.quranFontSizeSp.toFloat(),
                        onValueChange = { onFontSizeChange(it.toInt()) },
                        valueRange = 18f..48f,
                        modifier = Modifier.fillMaxWidth().testTag("settings_font_slider")
                    )

                    Text(
                        text = "﴿ بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴾",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = settings.quranFontSizeSp.sp,
                            lineHeight = (settings.quranFontSizeSp + 14).sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 3. Quran Reading Style (Text or Page Images)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = Emerald600)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "نمط قراءة المصحف",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = readingStyle == QuranPageImages.STYLE_TEXT,
                            onClick = { onReadingStyleChange(QuranPageImages.STYLE_TEXT) },
                            label = { Text("نص (خط أميري)") },
                            modifier = Modifier.testTag("reading_style_text")
                        )
                        FilterChip(
                            selected = readingStyle == QuranPageImages.STYLE_IMAGES,
                            onClick = { onReadingStyleChange(QuranPageImages.STYLE_IMAGES) },
                            label = { Text("صور الصفحات") },
                            modifier = Modifier.testTag("reading_style_images")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "صور الصفحات تُحمَّل من الإنترنت عند الحاجة فقط، وعند انقطاع الاتصال يعود العرض إلى النص تلقائياً. الصور من مشروع quran-image لصاحبه agusibrahim:\n${QuranPageImages.REPO_URL}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 3b. Notifications: one switch per type
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = Emerald600)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("الإشعارات", style = MaterialTheme.typography.titleMedium)
                    }
                    @Composable
                    fun SwitchRow(label: String, sub: String, on: Boolean, tag: String, enabled: Boolean = true, set: (Boolean) -> Unit) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(label, style = MaterialTheme.typography.bodyLarge)
                                Text(sub, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = on, onCheckedChange = set, enabled = enabled, modifier = Modifier.testTag(tag))
                        }
                    }
                    SwitchRow("إشعار التلاوة", "أزرار تشغيل/إيقاف/التالي/السابق على شاشة القفل", notifPrefs.playback, "notif_playback", notifPrefs.master) {
                        onNotifPrefsChange(notifPrefs.copy(playback = it))
                    }
                    SwitchRow("تنبيه الصلاة", "قبل دخول وقت كل صلاة", notifPrefs.prayer, "notif_prayer", notifPrefs.master) {
                        onNotifPrefsChange(notifPrefs.copy(prayer = it))
                    }
                    if (notifPrefs.prayer && notifPrefs.master) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            listOf(0, 5, 10, 15, 30).forEach { m ->
                                NotifChip(
                                    selected = notifPrefs.prayerMinutesBefore == m,
                                    onClick = { onNotifPrefsChange(notifPrefs.copy(prayerMinutesBefore = m)) },
                                    label = { Text(if (m == 0) "عند الأذان" else "$m د") }
                                )
                            }
                        }
                    }
                    SwitchRow("حديث اليوم", "حديث نبوي كل صباح في الثامنة", notifPrefs.hadith, "notif_hadith", notifPrefs.master) {
                        onNotifPrefsChange(notifPrefs.copy(hadith = it))
                    }
                    SwitchRow("صوت الإشعار", "الصوت الافتراضي للهاتف، وإلا فالتنبيه صامت. لا موسيقى.", notifPrefs.sound, "notif_sound", notifPrefs.master) {
                        onNotifPrefsChange(notifPrefs.copy(sound = it))
                    }
                }
            }
        }

        // 3c. App update
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("تحديث التطبيق", style = MaterialTheme.typography.titleMedium)
                    Text("الإصدار الحالي: $versionName", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(
                        onClick = onCheckUpdate,
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        modifier = Modifier.fillMaxWidth().testTag("check_update_button")
                    ) { Text("التحقق من وجود تحديث") }
                }
            }
        }

        // 3d. Location: precise GPS + country -> city picker
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Emerald600)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("الموقع", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "الموقع الحالي: $locationLabel",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        "تُحسب المواقيت والعدّ التنازلي والتاريخ الهجري كلها بتوقيت الموقع المختار.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onRequestPreciseGps,
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        modifier = Modifier.fillMaxWidth().testTag("gps_precise_button")
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تحديد موقعي بدقة (GPS)")
                    }
                    OutlinedButton(
                        onClick = { showLocationDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("pick_city_button")
                    ) {
                        Text("اختيار الدولة ثم المدينة")
                    }
                }
            }
        }

        // 4. Prayer Calculation Method Selection
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Public, contentDescription = null, tint = Emerald600)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "طريقة حساب مواقيت الصلاة",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("تعديل التاريخ الهجري", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "لمواءمة إعلان بلدك (من -2 إلى +2 يوم)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { onHijriAdjust(settings.hijriAdjustment - 1) }, modifier = Modifier.testTag("hijri_minus")) { Text("-") }
                            Text(
                                if (settings.hijriAdjustment > 0) "+${settings.hijriAdjustment}" else "${settings.hijriAdjustment}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(onClick = { onHijriAdjust(settings.hijriAdjustment + 1) }, modifier = Modifier.testTag("hijri_plus")) { Text("+") }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("بداية اليوم الهجري", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "متى يتغيّر التاريخ الهجري المعروض",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.hijriRollover == "midnight",
                            onClick = { onHijriRolloverChange("midnight") },
                            label = { Text("عند منتصف الليل") },
                            modifier = Modifier.testTag("rollover_midnight")
                        )
                        FilterChip(
                            selected = settings.hijriRollover == "maghrib",
                            onClick = { onHijriRolloverChange("maghrib") },
                            label = { Text("عند المغرب") },
                            modifier = Modifier.testTag("rollover_maghrib")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    IslamicConstants.CALCULATION_METHODS.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCalcMethod(method.id) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.calcMethodId == method.id,
                                onClick = { onSelectCalcMethod(method.id) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = method.nameAr,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = method.regionAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Data Backup & Restore (JSON) + Factory Reset
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "إدارة البيانات والنسخ الاحتياطي",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "المحفوظات الحالية: $bookmarksCount آية • $favoriteSurahsCount سورة مفضلة",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = onExportJsonToFile,
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        modifier = Modifier.fillMaxWidth().testTag("export_json_button")
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تصدير نسخة احتياطية إلى ملف (JSON)")
                    }

                    OutlinedButton(
                        onClick = onImportJsonFromFile,
                        modifier = Modifier.fillMaxWidth().testTag("import_json_button")
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("استعادة البيانات من ملف (JSON)")
                    }

                    TextButton(
                        onClick = { showPasteJsonDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("أو لصق نص النسخة الاحتياطية (JSON) مباشرة")
                    }

                    OutlinedButton(
                        onClick = { showFactoryResetDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE11D48)),
                        modifier = Modifier.fillMaxWidth().testTag("factory_reset_button")
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إعادة ضبط المصنع ومسح جميع البيانات")
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        var stepCountry by remember { mutableStateOf<CountryEntry?>(null) }
        var locationQuery by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            title = {
                Text(if (stepCountry == null) "اختر الدولة" else "اختر المدينة — ${stepCountry?.nameAr ?: ""}")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = locationQuery,
                        onValueChange = { locationQuery = it },
                        placeholder = { Text("بحث...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("location_search_field")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.height(320.dp)) {
                        val country = stepCountry
                        if (country == null) {
                            items(WorldLocations.searchCountries(locationQuery), key = { it.nameAr }) { c ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { stepCountry = c; locationQuery = "" }
                                        .padding(vertical = 12.dp)
                                        .testTag("country_row"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(c.nameAr, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        } else {
                            items(WorldLocations.searchCities(country, locationQuery), key = { it.nameAr }) { city ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onCityPicked(city.lat, city.lng, "${city.nameAr}، ${country.nameAr}", city.tzId)
                                            showLocationDialog = false
                                        }
                                        .padding(vertical = 12.dp)
                                        .testTag("city_row"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(city.nameAr, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (stepCountry != null) {
                    TextButton(onClick = { stepCountry = null; locationQuery = "" }) { Text("رجوع للدول") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showPasteJsonDialog) {
        AlertDialog(
            onDismissRequest = { showPasteJsonDialog = false },
            title = { Text("استعادة من نص JSON") },
            text = {
                OutlinedTextField(
                    value = pastedJsonText,
                    onValueChange = { pastedJsonText = it },
                    placeholder = { Text("الصق محتوى ملف al-bayan-backup.json هنا...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreDirectJson(pastedJsonText)
                        showPasteJsonDialog = false
                    }
                ) {
                    Text("استعادة الآن")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasteJsonDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showFactoryResetDialog) {
        AlertDialog(
            onDismissRequest = { showFactoryResetDialog = false },
            title = { Text("تأكيد إعادة ضبط المصنع") },
            text = {
                Text("هل أنت متأكد من مسح جميع الآيات المحفوظة، السور المفضلة، سجل الأذكار، وإعادة الإعدادات للوضع الافتراضي؟")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onFactoryReset()
                        showFactoryResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                ) {
                    Text("نعم، مسح الكل")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFactoryResetDialog = false }) {
                    Text("تراجع")
                }
            }
        )
    }
}
