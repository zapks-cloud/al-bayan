package com.zaid.albayan.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zaid.albayan.R
import com.zaid.albayan.data.AudioTrack
import com.zaid.albayan.data.AyahItem
import com.zaid.albayan.data.IslamicConstants
import com.zaid.albayan.data.RepeatMode
import com.zaid.albayan.service.AudioEngineState
import com.zaid.albayan.service.AudioPlaybackController
import com.zaid.albayan.ui.theme.AmiriFontFamily
import com.zaid.albayan.ui.theme.Emerald500
import com.zaid.albayan.ui.theme.Emerald600
import com.zaid.albayan.ui.theme.Teal600
import java.util.Locale

fun formatDurationMs(ms: Int): String {
    if (ms <= 0) return "00:00"
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

@Composable
fun MiniPlayerBar(
    audioState: AudioEngineState,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = audioState.currentTrack ?: return
    var showVolumeSlider by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable { onExpand() }
            .testTag("mini_player_bar"),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            val fraction = if (audioState.durationMs > 0) {
                (audioState.progressMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f)
            } else 0f

            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = Emerald500,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(listOf(Emerald600, Teal600))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = IslamicConstants.FAVICON_MP3QURAN,
                            contentDescription = "أيقونة التلاوة",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.surahName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${track.reciterName} • ${formatDurationMs(audioState.progressMs)} / ${formatDurationMs(audioState.durationMs)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { AudioPlaybackController.prevTrack() },
                        modifier = Modifier.testTag("mini_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "السابق"
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = Emerald600,
                        modifier = Modifier
                            .size(44.dp)
                            .clickable { AudioPlaybackController.togglePlayPause() }
                            .testTag("mini_play_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (audioState.isBuffering) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (audioState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { AudioPlaybackController.nextTrack() },
                        modifier = Modifier.testTag("mini_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "التالي"
                        )
                    }

                    IconButton(
                        onClick = { showVolumeSlider = !showVolumeSlider },
                        modifier = Modifier.testTag("mini_volume_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "مستوى الصوت"
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showVolumeSlider) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الصوت",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Slider(
                        value = audioState.volume,
                        onValueChange = { AudioPlaybackController.setVolume(it) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FullScreenPlayerOverlay(
    audioState: AudioEngineState,
    readerAyahs: List<AyahItem>,
    quranFontSizeSp: Int,
    onClose: () -> Unit,
    onSelectQueueTrack: (AudioTrack) -> Unit,
    onRequestSurahText: (Int) -> Unit
) {
    BackHandler { onClose() }

    val track = audioState.currentTrack ?: return
    var activePanel by remember { mutableStateOf<String?>(null) } // "QUEUE" or "READER"

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("full_screen_player"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_fullscreen_player_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "إغلاق المشغل",
                        modifier = Modifier.size(32.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "المشغل الصوتي المتقدم",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (audioState.sleepTimerRemainingSec != null) {
                        val min = audioState.sleepTimerRemainingSec / 60
                        val sec = audioState.sleepTimerRemainingSec % 60
                        Text(
                            text = String.format(Locale.US, "مؤقت النوم: %02d:%02d", min, sec),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = {
                            activePanel = if (activePanel == "READER") null else {
                                onRequestSurahText(track.surahId)
                                "READER"
                            }
                        },
                        modifier = Modifier.testTag("toggle_player_reader_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "عرض آيات السورة",
                            tint = if (activePanel == "READER") Emerald500 else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = {
                            activePanel = if (activePanel == "QUEUE") null else "QUEUE"
                        },
                        modifier = Modifier.testTag("toggle_player_queue_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = "قائمة التشغيل",
                            tint = if (activePanel == "QUEUE") Emerald500 else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (activePanel == null) {
                // Album Artwork Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_mosque_1794166752669),
                            contentDescription = "غلاف التلاوة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.75f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(20.dp)
                        ) {
                            Text(
                                text = track.surahName,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = track.reciterName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            )
                        }
                    }
                }
            } else if (activePanel == "QUEUE") {
                val activeQueue = AudioPlaybackController.getActiveQueue()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (audioState.isShuffle) "قائمة التشغيل (عشوائي)" else "قائمة التشغيل (${activeQueue.size} سورة)",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(activeQueue, key = { it.id }) { item ->
                                val isCurrent = item.id == track.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isCurrent) Emerald500.copy(alpha = 0.2f) else Color.Transparent
                                        )
                                        .clickable { onSelectQueueTrack(item) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${item.surahId}. ${item.surahName}",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = item.reciterName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Quick Text Reader inside Full-Screen Player
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    )
                ) {
                    LazyColumn(modifier = Modifier.padding(16.dp)) {
                        items(readerAyahs, key = { it.numberInSurah }) { ayah ->
                            coil.compose.AsyncImage(
                                model = com.zaid.albayan.data.QuranAyahImages.ayahUrl(track.surahId, ayah.numberInSurah),
                                contentDescription = "الآية ${ayah.numberInSurah}",
                                contentScale = androidx.compose.ui.layout.ContentScale.FillWidth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Seek Slider & Timestamps
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = audioState.progressMs.toFloat(),
                    onValueChange = { AudioPlaybackController.seekTo(it.toInt()) },
                    valueRange = 0f..audioState.durationMs.coerceAtLeast(1).toFloat(),
                    modifier = Modifier.fillMaxWidth().testTag("player_seek_slider")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatDurationMs(audioState.progressMs),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = formatDurationMs(audioState.durationMs),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            if (audioState.errorMessage != null) {
                Text(
                    text = audioState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Primary Playback Controls (Shuffle, Prev, Play/Pause, Next, Repeat)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { AudioPlaybackController.toggleShuffle() },
                    modifier = Modifier.testTag("player_shuffle_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "تبديل العشوائي",
                        tint = if (audioState.isShuffle) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { AudioPlaybackController.prevTrack() },
                    modifier = Modifier.size(52.dp).testTag("player_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "السابق",
                        modifier = Modifier.size(34.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Emerald600,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .size(72.dp)
                        .clickable { AudioPlaybackController.togglePlayPause() }
                        .testTag("player_play_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (audioState.isBuffering) {
                            CircularProgressIndicator(color = Color.White)
                        } else {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "تشغيل أو إيقاف",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { AudioPlaybackController.nextTrack() },
                    modifier = Modifier.size(52.dp).testTag("player_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "التالي",
                        modifier = Modifier.size(34.dp)
                    )
                }

                IconButton(
                    onClick = { AudioPlaybackController.toggleRepeatMode() },
                    modifier = Modifier.testTag("player_repeat_button")
                ) {
                    Icon(
                        imageVector = if (audioState.repeatMode == RepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                        contentDescription = "وضع التكرار",
                        tint = if (audioState.repeatMode != RepeatMode.OFF) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Speed & Sleep Timer Controls
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = Emerald500,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "سرعة التلاوة:",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { speed ->
                            FilterChip(
                                selected = audioState.playbackRate == speed,
                                onClick = { AudioPlaybackController.setPlaybackRate(speed) },
                                label = { Text("${speed}x") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bedtime,
                            contentDescription = null,
                            tint = Emerald500,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "مؤقت النوم:",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        val timerOptions = listOf(null to "إيقاف", 15 to "15 د", 30 to "30 د", 60 to "60 د")
                        timerOptions.forEach { (mins, label) ->
                            val isSelected = if (mins == null) {
                                audioState.sleepTimerRemainingSec == null
                            } else {
                                val remMin = (audioState.sleepTimerRemainingSec ?: 0) / 60
                                remMin in (mins - 5)..mins
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = { AudioPlaybackController.setSleepTimerMinutes(mins) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }
    }
}
