package com.zaid.albayan.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.zaid.albayan.R
import com.zaid.albayan.data.AdhkarCategory
import com.zaid.albayan.data.AppTab
import com.zaid.albayan.data.IslamicConstants
import com.zaid.albayan.data.PrayerScheduleState
import com.zaid.albayan.data.PrayerTimeEntry
import com.zaid.albayan.data.ProductivitySubTab
import com.zaid.albayan.data.local.BookmarkEntity
import com.zaid.albayan.data.local.RecentActivityEntity
import com.zaid.albayan.ui.theme.AmiriFontFamily
import com.zaid.albayan.ui.theme.Emerald500
import com.zaid.albayan.ui.theme.Emerald600
import com.zaid.albayan.ui.theme.Emerald800
import com.zaid.albayan.ui.theme.Gold400
import com.zaid.albayan.ui.theme.Teal600
import java.util.Calendar

@Composable
fun DashboardScreen(
    prayerSchedule: PrayerScheduleState,
    recentActivities: List<RecentActivityEntity>,
    bookmarks: List<BookmarkEntity>,
    favoriteHadithIds: Set<Int>,
    lastRead: Pair<Int, Int>?,
    onContinueReading: () -> Unit,
    onHadithCopied: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onNavigateToQuranSurah: (Int, Boolean) -> Unit,
    onNavigateToProductivity: (ProductivitySubTab, AdhkarCategory?) -> Unit,
    onToggleFavoriteHadith: (Int) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onNavigateTab: (AppTab) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val isMorning = currentHour in 5..16

    // Time-aware greeting: morning / midday / evening / night, each with a fitting line.
    val (greetingTitle, greetingLine) = when (currentHour) {
        in 5..11 -> "صباح الخير والبركة" to "«اللَّهُمَّ بِكَ أَصْبَحْنَا وَبِكَ أَمْسَيْنَا»"
        in 12..16 -> "طاب يومك بذكر الله" to "﴿ فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ ﴾"
        in 17..20 -> "مساء السكينة والطمأنينة" to "﴿ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ﴾"
        else -> "ليلة هادئة بذكر الرحمن" to "«بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا»"
    }

    val dailyHadith = remember {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        IslamicConstants.HADITHS[dayOfYear % IslamicConstants.HADITHS.size]
    }
    val dailyHadithNumber = remember {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        (dayOfYear % IslamicConstants.HADITHS.size) + 1
    }
    val wirdSurah = remember {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        IslamicConstants.SURAHS[dayOfYear % IslamicConstants.SURAHS.size]
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Section with Time-Aware Greeting & Mosque Artwork
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_mosque_1794166752669),
                        contentDescription = "خلفية المسجد",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Emerald800.copy(alpha = 0.88f),
                                        Teal600.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = IslamicConstants.FAVICON_ALADHAN,
                                        contentDescription = "التقويم الهجري",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = prayerSchedule.hijriDateFormatted,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }

                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clickable { onRequestLocationPermission() }
                                    .testTag("sync_location_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "تحديث الموقع",
                                        tint = Gold400,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = prayerSchedule.locationLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = greetingTitle,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = greetingLine,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    color = Gold400
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. Next Prayer Countdown, Progress Ring & 6-Prayer Row
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("next_prayer_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = Emerald500,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "الصلاة القادمة: ${prayerSchedule.nextPrayerNameAr}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = prayerSchedule.countdownFormatted,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Progress ring from the previous prayer to the next one.
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(64.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = prayerSchedule.progressToNext,
                                modifier = Modifier.fillMaxSize(),
                                color = Emerald600,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeWidth = 6.dp
                            )
                            Text(
                                text = "${(prayerSchedule.progressToNext * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 6 Prayer Times Row: past (✓), current («الآن»), next (filled), tomorrow's Fajr («غداً»)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        prayerSchedule.timings.forEach { entry ->
                            PrayerChip(
                                entry = entry,
                                showTomorrow = prayerSchedule.isTomorrowFajr && entry.key == "Fajr",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 3. Quick Action Grid 2x2 (equal heights): Adhkar, Tasbih, Qibla, Zakat
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionCard(
                        title = "أذكار اليوم",
                        subtitle = "الصباح والمساء",
                        icon = Icons.Default.WbSunny,
                        accentColor = Emerald600,
                        onClick = {
                            onNavigateToProductivity(
                                ProductivitySubTab.ADHKAR,
                                if (isMorning) AdhkarCategory.MORNING else AdhkarCategory.EVENING
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("quick_card_adhkar")
                    )
                    QuickActionCard(
                        title = "المسبحة",
                        subtitle = "تسبيح إلكتروني",
                        icon = Icons.Default.TouchApp,
                        accentColor = Teal600,
                        onClick = {
                            onNavigateToProductivity(ProductivitySubTab.TASBIH, null)
                        },
                        modifier = Modifier.weight(1f).testTag("quick_card_tasbih")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionCard(
                        title = "القبلة",
                        subtitle = "اتجاه الكعبة",
                        icon = Icons.Default.Explore,
                        accentColor = Color(0xFF0E7490),
                        onClick = {
                            onNavigateToProductivity(ProductivitySubTab.QIBLA, null)
                        },
                        modifier = Modifier.weight(1f).testTag("quick_card_qibla")
                    )
                    QuickActionCard(
                        title = "حاسبة الزكاة",
                        subtitle = "حساب النصاب 2.5%",
                        icon = Icons.Default.Calculate,
                        accentColor = Color(0xFFD97706),
                        onClick = {
                            onNavigateToProductivity(ProductivitySubTab.ZAKAT, null)
                        },
                        modifier = Modifier.weight(1f).testTag("quick_card_zakat")
                    )
                }
            }
        }

        // 4. Daily Hadith Card (number + grade + copy/share/favorite)
        item {
            val isFav = favoriteHadithIds.contains(dailyHadith.id)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_hadith_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = IslamicConstants.FAVICON_SUNNAH,
                                contentDescription = "الحديث النبوي",
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "حديث اليوم",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "حديث رقم $dailyHadithNumber من ${IslamicConstants.HADITHS.size} • الدرجة: ${dailyHadith.grade}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    clipboard.setText(
                                        AnnotatedString("${dailyHadith.arabicText}\n— ${dailyHadith.narrator} (${dailyHadith.source})")
                                    )
                                    onHadithCopied()
                                },
                                modifier = Modifier.testTag("copy_hadith_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "نسخ الحديث"
                                )
                            }
                            IconButton(
                                onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "${dailyHadith.arabicText}\n— ${dailyHadith.narrator} (${dailyHadith.source})"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "مشاركة الحديث"))
                                },
                                modifier = Modifier.testTag("share_hadith_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "مشاركة الحديث"
                                )
                            }
                            IconButton(
                                onClick = { onToggleFavoriteHadith(dailyHadith.id) },
                                modifier = Modifier.testTag("favorite_hadith_button")
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "حفظ الحديث في المفضلة",
                                    tint = if (isFav) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Text(
                        text = dailyHadith.arabicText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = AmiriFontFamily
                        ),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Text(
                        text = "${dailyHadith.narrator} • ${dailyHadith.source}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 5. Recent Activity: real last-reading position + continue button
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = Emerald500
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "النشاط الأخير",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "فتح المصحف",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { onNavigateTab(AppTab.QURAN) }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val lastReadSurah = lastRead?.let { (surahId, _) ->
                        IslamicConstants.SURAHS.firstOrNull { it.number == surahId }
                    }
                    if (lastRead != null && lastReadSurah != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                                .clickable { onContinueReading() }
                                .padding(14.dp)
                                .testTag("continue_reading_card"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "آخر موضع قراءة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "سورة ${lastReadSurah.nameAr} • الآية ${lastRead.second}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Emerald600
                            ) {
                                Text(
                                    text = "تابع القراءة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                        if (recentActivities.isNotEmpty()) Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (recentActivities.isEmpty() && lastReadSurah == null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .clickable { onNavigateToQuranSurah(1, true) }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "ابدأ بتلاوة سورة الفاتحة",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "استمع لأشهر القراء أو اقرأ التفسير الميسر",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.PlayCircleFilled,
                                contentDescription = "بدء التلاوة",
                                tint = Emerald600,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    } else {
                        recentActivities.take(3).forEach { act ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable { onNavigateToQuranSurah(act.surahId, act.isAudio) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (act.isAudio) Icons.Default.PlayCircleFilled else Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = Emerald600,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = act.titleAr,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = AmiriFontFamily
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = act.subtitleAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Bookmarks Preview (short empty state + open-Mushaf button; last 3 otherwise)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = Emerald500
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "الآيات المحفوظة (${bookmarks.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (bookmarks.isEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "لا آيات محفوظة بعد",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Emerald600,
                                modifier = Modifier
                                    .clickable { onNavigateTab(AppTab.QURAN) }
                                    .testTag("open_mushaf_button")
                            ) {
                                Text(
                                    text = "افتح المصحف",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    } else {
                        bookmarks.take(3).forEach { b ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable { onNavigateToQuranSurah(b.surahId, false) }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "سورة ${b.surahNameAr} • الآية ${b.ayahNumber}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    coil.compose.AsyncImage(
                                        model = com.zaid.albayan.data.QuranAyahImages.ayahUrl(b.surahId, b.ayahNumber),
                                        contentDescription = "سورة ${b.surahNameAr} الآية ${b.ayahNumber}",
                                        contentScale = androidx.compose.ui.layout.ContentScale.FillWidth,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                IconButton(onClick = { onRemoveBookmark(b.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "حذف العلامة المرجعية"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Wird of the Day (fills the empty space with a suggested daily reading)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wird_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = null,
                                tint = Emerald600
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ورد اليوم المقترح",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "سورة ${wirdSurah.nameAr} • ${wirdSurah.ayahCount} آية",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Emerald600,
                        modifier = Modifier
                            .clickable { onNavigateToQuranSurah(wirdSurah.number, false) }
                            .testTag("open_wird_button")
                    ) {
                        Text(
                            text = "افتح السورة",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerChip(
    entry: PrayerTimeEntry,
    showTomorrow: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = when {
        entry.isNext -> Emerald600
        entry.isCurrent -> Gold400.copy(alpha = 0.30f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }
    val nameColor = when {
        entry.isNext -> Color.White
        entry.isPast -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val timeColor = when {
        entry.isNext -> Color.White
        entry.isPast -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.onSurface
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (entry.isPast && !entry.isNext) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "انقضت",
                        tint = Emerald600.copy(alpha = 0.8f),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                }
                Text(
                    text = entry.nameAr,
                    style = MaterialTheme.typography.labelMedium,
                    color = nameColor,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = entry.time24,
                style = MaterialTheme.typography.labelLarge,
                color = timeColor
            )
            Text(
                text = when {
                    showTomorrow -> "غداً"
                    entry.isCurrent && !entry.isNext -> "الآن"
                    else -> ""
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (entry.isNext) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 1
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(132.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
