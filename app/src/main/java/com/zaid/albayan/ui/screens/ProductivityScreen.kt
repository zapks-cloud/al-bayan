package com.zaid.albayan.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.zaid.albayan.data.AdhkarCategory
import com.zaid.albayan.data.IslamicConstants
import com.zaid.albayan.data.PrayerScheduleState
import com.zaid.albayan.data.ProductivitySubTab
import com.zaid.albayan.service.QiblaSensorController
import com.zaid.albayan.ui.theme.AmiriFontFamily
import com.zaid.albayan.ui.theme.Emerald500
import com.zaid.albayan.ui.theme.Emerald600
import com.zaid.albayan.ui.theme.Gold400
import com.zaid.albayan.ui.theme.Teal600
import java.util.Locale
import kotlin.math.abs

private fun triggerHapticPulse(context: Context, strong: Boolean = false) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(
                    if (strong) 90L else 35L,
                    if (strong) VibrationEffect.DEFAULT_AMPLITUDE else 120
                )
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(if (strong) 90L else 35L)
        }
    } catch (_: Exception) {
    }
}

private data class CityPreset(val name: String, val lat: Double, val lng: Double, val tz: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductivityScreen(
    subTab: ProductivitySubTab,
    selectedAdhkarCategory: AdhkarCategory,
    adhkarProgressMap: Map<Int, Int>,
    tasbihCount: Int,
    tasbihTarget: Int,
    qiblaSensorController: QiblaSensorController,
    deviceAzimuth: Float,
    hasHardwareCompass: Boolean,
    qiblaBearing: Float,
    prayerSchedule: PrayerScheduleState,
    onSubTabChange: (ProductivitySubTab) -> Unit,
    onAdhkarCategoryChange: (AdhkarCategory) -> Unit,
    onIncrementDhikr: (Int, Int) -> Unit,
    onResetDhikrItem: (Int) -> Unit,
    onResetAllAdhkar: () -> Unit,
    onIncrementTasbih: () -> Unit,
    onResetTasbih: () -> Unit,
    onSetTasbihTarget: (Int) -> Unit,
    onUpdateCityCoordinates: (Double, Double, String, String) -> Unit,
    onRequestGpsLocation: () -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var showResetAllDialog by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    DisposableEffect(subTab) {
        if (subTab == ProductivitySubTab.QIBLA) {
            qiblaSensorController.startListening()
        }
        onDispose {
            qiblaSensorController.stopListening()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("productivity_screen")
    ) {
        // Sub-Tab Selector Bar (Adhkar, Tasbih, Qibla, Zakat, Prayer Times)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val tabs = listOf(
                Triple(ProductivitySubTab.ADHKAR, "الأذكار", Icons.Default.WbSunny),
                Triple(ProductivitySubTab.TASBIH, "المسبحة", Icons.Default.TouchApp),
                Triple(ProductivitySubTab.QIBLA, "القبلة", Icons.Default.Explore),
                Triple(ProductivitySubTab.ZAKAT, "الزكاة", Icons.Default.CheckCircle),
                Triple(ProductivitySubTab.PRAYERS, "المواقيت", Icons.Default.AccessTime)
            )
            tabs.forEach { (tab, title, icon) ->
                val selected = subTab == tab
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSubTabChange(tab) }
                        .testTag("prod_tab_${tab.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) Emerald600 else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        when (subTab) {
            ProductivitySubTab.ADHKAR -> {
                val categoryItems = remember(selectedAdhkarCategory) {
                    IslamicConstants.ADHKAR_LIST.filter { it.category == selectedAdhkarCategory }
                }
                val totalRequired = categoryItems.sumOf { it.targetCount }.coerceAtLeast(1)
                val totalDone = categoryItems.sumOf { item ->
                    (adhkarProgressMap[item.id] ?: 0).coerceAtMost(item.targetCount)
                }
                val overallProgress = (totalDone.toFloat() / totalRequired.toFloat()).coerceIn(0f, 1f)

                Column(modifier = Modifier.fillMaxSize()) {
                    // Category Selector (Morning / Evening / Sleep)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdhkarCategory.entries.forEach { cat ->
                            val isSelected = cat == selectedAdhkarCategory
                            FilterChip(
                                selected = isSelected,
                                onClick = { onAdhkarCategoryChange(cat) },
                                label = { Text(cat.titleAr) },
                                leadingIcon = {
                                    AsyncImage(
                                        model = cat.iconUrl,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Overall Category Progress Header Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${selectedAdhkarCategory.titleAr} • الإنجاز ${(overallProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "إعادة ضبط الكل",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Emerald600,
                                    modifier = Modifier
                                        .clickable { showResetAllDialog = true }
                                        .testTag("reset_all_adhkar_btn")
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            if (showResetAllDialog) {
                                AlertDialog(
                                    onDismissRequest = { showResetAllDialog = false },
                                    title = { Text("إعادة ضبط الكل") },
                                    text = { Text("سيُصفر إنجاز كل الأذكار في هذا القسم. هل أنت متأكد؟") },
                                    confirmButton = {
                                        TextButton(onClick = { showResetAllDialog = false; onResetAllAdhkar() }) { Text("نعم، إعادة الضبط") }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showResetAllDialog = false }) { Text("إلغاء") }
                                    }
                                )
                            }
                            LinearProgressIndicator(
                                progress = { overallProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Emerald600,
                                trackColor = MaterialTheme.colorScheme.surface
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 145.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(categoryItems, key = { it.id }) { dhikr ->
                            val currentCount = adhkarProgressMap[dhikr.id] ?: 0
                            val isDone = currentCount >= dhikr.targetCount
                            val itemFraction = (currentCount.toFloat() / dhikr.targetCount.toFloat()).coerceIn(0f, 1f)

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (!isDone) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            triggerHapticPulse(context, strong = (currentCount + 1 == dhikr.targetCount))
                                            onIncrementDhikr(dhikr.id, dhikr.targetCount)
                                        }
                                    }
                                    .testTag("dhikr_card_${dhikr.id}"),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDone) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        text = dhikr.arabicText,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = AmiriFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "الفضل: ${dhikr.virtue}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    LinearProgressIndicator(
                                        progress = { itemFraction },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = if (isDone) Emerald500 else Teal600
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (isDone) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "مكتمل",
                                                    tint = Emerald600
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                            }
                                            Text(
                                                text = if (isDone) "اكتمل الذكر ($currentCount/${dhikr.targetCount})"
                                                else "اضغط للتسبيح ($currentCount من ${dhikr.targetCount})",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (isDone) Emerald600 else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { onResetDhikrItem(dhikr.id) }) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "إعادة ضبط الذكر"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ProductivitySubTab.TASBIH -> {
                var selectedPhrase by remember { mutableStateOf("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ") }
                val phrases = listOf(
                    "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
                    "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                    "اللَّهُ أَكْبَرُ كَبِيرًا",
                    "لَا إِلَهَ إِلَّا اللَّهُ",
                    "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ"
                )
                val progressFraction by animateFloatAsState(
                    targetValue = ((tasbihCount % tasbihTarget).toFloat() / tasbihTarget.toFloat()).coerceIn(0f, 1f),
                    animationSpec = tween(250),
                    label = "tasbih_ring"
                )
                val completedRounds = tasbihCount / tasbihTarget

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 145.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            phrases.forEach { phrase ->
                                FilterChip(
                                    selected = selectedPhrase == phrase,
                                    onClick = { selectedPhrase = phrase },
                                    label = {
                                        Text(
                                            text = phrase,
                                            fontFamily = AmiriFontFamily
                                        )
                                    }
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = selectedPhrase,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = AmiriFontFamily,
                                        textAlign = TextAlign.Center
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "الدورات المكتملة: $completedRounds • الهدف: $tasbihTarget",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                // Interactive Circular Tasbih Counter Button
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(220.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            val next = tasbihCount + 1
                                            val hitTarget = (next % tasbihTarget == 0)
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            triggerHapticPulse(context, strong = hitTarget)
                                            onIncrementTasbih()
                                        }
                                        .testTag("tasbih_increment_button")
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawCircle(
                                            color = Emerald500.copy(alpha = 0.14f),
                                            style = Stroke(width = 16.dp.toPx())
                                        )
                                        drawArc(
                                            brush = Brush.sweepGradient(listOf(Emerald600, Teal600, Gold400, Emerald600)),
                                            startAngle = -90f,
                                            sweepAngle = progressFraction * 360f,
                                            useCenter = false,
                                            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = tasbihCount.toString(),
                                            style = MaterialTheme.typography.displayLarge.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "اضغط للتسبيح",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Emerald600
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // Target Selector Chips (33, 99, 100, 1000)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "الهدف:",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    listOf(33, 99, 100, 1000).forEach { target ->
                                        FilterChip(
                                            selected = tasbihTarget == target,
                                            onClick = { onSetTasbihTarget(target) },
                                            label = { Text(target.toString()) },
                                            modifier = Modifier.testTag("tasbih_target_$target")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = onResetTasbih,
                                    modifier = Modifier.testTag("tasbih_reset_button")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("تصفير العداد")
                                }
                            }
                        }
                    }
                }
            }

            ProductivitySubTab.QIBLA -> {
                val animatedAzimuth by animateFloatAsState(
                    targetValue = deviceAzimuth,
                    animationSpec = tween(220),
                    label = "compass_azimuth"
                )
                val qiblaRelativeAngle = ((qiblaBearing - animatedAzimuth + 360f) % 360f)
                val angleDiff = abs(((qiblaBearing - animatedAzimuth + 540f) % 360f) - 180f)
                val isAlignedWithKaaba = angleDiff < 8f

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 145.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "بوصلة اتجاه القبلة الشريفة",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = AmiriFontFamily
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "زاوية القبلة من موقعك: %.1f° • اتجاه الجهاز: %.0f°",
                                        qiblaBearing,
                                        animatedAzimuth
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                // Compass Dial & Kaaba Pointer Canvas
                                Box(
                                    modifier = Modifier
                                        .size(250.dp)
                                        .testTag("qibla_compass_canvas"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val radius = size.minDimension / 2f
                                        val center = Offset(size.width / 2f, size.height / 2f)

                                        // Outer Ring
                                        drawCircle(
                                            color = if (isAlignedWithKaaba) Emerald500 else Teal600.copy(alpha = 0.4f),
                                            radius = radius - 8f,
                                            center = center,
                                            style = Stroke(width = if (isAlignedWithKaaba) 14f else 8f)
                                        )

                                        // Rotate dial ticks by -animatedAzimuth
                                        rotate(degrees = -animatedAzimuth, pivot = center) {
                                            for (deg in 0 until 360 step 15) {
                                                val isCardinal = deg % 90 == 0
                                                val tickLen = if (isCardinal) 22f else 12f
                                                rotate(degrees = deg.toFloat(), pivot = center) {
                                                    drawLine(
                                                        color = if (deg == 0) Color(0xFFE11D48) else Emerald600.copy(alpha = 0.6f),
                                                        start = Offset(center.x, center.y - radius + 16f),
                                                        end = Offset(center.x, center.y - radius + 16f + tickLen),
                                                        strokeWidth = if (isCardinal) 5f else 2.5f
                                                    )
                                                }
                                            }
                                        }

                                        // Rotate Qibla Arrow toward Makkah relative to device heading
                                        rotate(degrees = qiblaRelativeAngle, pivot = center) {
                                            val arrowPath = Path().apply {
                                                moveTo(center.x, center.y - radius + 34f)
                                                lineTo(center.x - 20f, center.y + 18f)
                                                lineTo(center.x, center.y - 4f)
                                                lineTo(center.x + 20f, center.y + 18f)
                                                close()
                                            }
                                            drawPath(
                                                path = arrowPath,
                                                brush = Brush.verticalGradient(listOf(Gold400, Emerald600))
                                            )
                                            drawCircle(
                                                color = Gold400,
                                                radius = 10f,
                                                center = Offset(center.x, center.y - radius + 28f)
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = if (isAlignedWithKaaba) Emerald600 else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.size(56.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "🕋",
                                                style = MaterialTheme.typography.headlineMedium
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isAlignedWithKaaba) Emerald600 else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = if (isAlignedWithKaaba) {
                                            "أنت الآن متجه نحو الكعبة المشرفة مباشرة"
                                        } else {
                                            "قم بتدوير الهاتف حتى يتطابق السهم الذهبي مع الأعلى"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isAlignedWithKaaba) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }

                                if (!hasHardwareCompass) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "معايرة يدوية لاتجاه البوصلة (للمحاكي):",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Slider(
                                        value = deviceAzimuth,
                                        onValueChange = { qiblaSensorController.setManualSimulatedHeading(it) },
                                        valueRange = 0f..360f,
                                        modifier = Modifier.fillMaxWidth().testTag("qibla_manual_slider")
                                    )
                                }
                            }
                        }
                    }

                    // City / GPS Location Selector for Qibla & Prayer Calculations
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "الموقع الجغرافي لحساب القبلة والمواقيت",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Button(
                                    onClick = onRequestGpsLocation,
                                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("موقعي GPS", maxLines = 1, softWrap = false)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                val presetCities = listOf(
                                    CityPreset("مكة المكرمة", 21.4225, 39.8262, "Asia/Riyadh"),
                                    CityPreset("المدينة المنورة", 24.4672, 39.6112, "Asia/Riyadh"),
                                    CityPreset("الرياض", 24.7136, 46.6753, "Asia/Riyadh"),
                                    CityPreset("القاهرة", 30.0444, 31.2357, "Africa/Cairo"),
                                    CityPreset("الرباط", 34.0209, -6.8416, "Africa/Casablanca"),
                                    CityPreset("الدار البيضاء", 33.5731, -7.5898, "Africa/Casablanca"),
                                    CityPreset("إسطنبول", 41.0082, 28.9784, "Europe/Istanbul")
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    presetCities.forEach { city ->
                                        FilterChip(
                                            selected = prayerSchedule.locationLabel == city.name,
                                            onClick = { onUpdateCityCoordinates(city.lat, city.lng, city.name, city.tz) },
                                            label = { Text(city.name, maxLines = 1) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ProductivitySubTab.ZAKAT -> {
                com.zaid.albayan.ui.components.ZakatCalculatorSection(
                    onShowMessage = onShowMessage
                )
            }

            ProductivitySubTab.PRAYERS -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 145.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "التاريخ الهجري: ${prayerSchedule.hijriDateFormatted}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "الموقع: ${prayerSchedule.locationLabel} • المتبقي للصلاة القادمة (${prayerSchedule.nextPrayerNameAr}): ${prayerSchedule.countdownFormatted}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    items(prayerSchedule.timings, key = { it.key }) { entry ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (entry.isNext) Emerald600 else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = if (entry.isNext) Color.White else Emerald600
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = entry.nameAr,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = AmiriFontFamily
                                        ),
                                        color = if (entry.isNext) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (entry.isNext) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color.White.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = "الصلاة القادمة",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = entry.time24,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (entry.isNext) Color.White else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
