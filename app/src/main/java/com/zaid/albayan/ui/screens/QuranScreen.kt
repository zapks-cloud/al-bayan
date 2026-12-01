package com.zaid.albayan.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zaid.albayan.data.AyahItem
import com.zaid.albayan.data.IslamicConstants
import com.zaid.albayan.data.QuranSubMode
import com.zaid.albayan.data.ReciterItem
import com.zaid.albayan.data.SurahMetadata
import com.zaid.albayan.data.local.BookmarkEntity
import com.zaid.albayan.data.local.FavoriteSurahEntity
import com.zaid.albayan.ui.theme.AmiriFontFamily
import com.zaid.albayan.ui.theme.Emerald500
import com.zaid.albayan.ui.theme.Emerald600
import com.zaid.albayan.ui.theme.Emerald800
import com.zaid.albayan.ui.theme.Gold400
import com.zaid.albayan.ui.theme.Teal600
import com.zaid.albayan.viewmodel.TafseerModalState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    subMode: QuranSubMode,
    reciters: List<ReciterItem>,
    selectedReciter: ReciterItem,
    searchQuery: String,
    reciterSearchQuery: String,
    favoriteSurahs: List<FavoriteSurahEntity>,
    bookmarks: List<BookmarkEntity>,
    selectedReaderSurah: SurahMetadata,
    readerAyahs: List<AyahItem>,
    isReaderLoading: Boolean,
    readerError: String? = null,
    onRetryReader: () -> Unit = {},
    quranFontSizeSp: Int,
    activeTafseerModal: TafseerModalState?,
    currentPlayingSurahId: Int?,
    onSubModeChange: (QuranSubMode) -> Unit,
    onSelectReciter: (ReciterItem) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onReciterSearchQueryChange: (String) -> Unit,
    onPlaySurah: (SurahMetadata) -> Unit,
    onOpenSurahInReader: (SurahMetadata) -> Unit,
    onToggleFavoriteSurah: (SurahMetadata) -> Unit,
    onSelectReaderSurah: (Int) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onAyahClick: (SurahMetadata, AyahItem) -> Unit,
    onToggleBookmark: (SurahMetadata, AyahItem) -> Unit,
    onDismissTafseerModal: () -> Unit,
    onShowMessage: (String) -> Unit,
    readingStyle: String = com.zaid.albayan.data.QuranPageImages.STYLE_TEXT,
    scrollToAyah: Int? = null,
    onScrollHandled: () -> Unit = {}
) {
    val context = LocalContext.current
    var showReciterDropdown by remember { mutableStateOf(false) }
    var showOnlyFavorites by remember { mutableStateOf(false) }
    var showFontSliderInReader by remember { mutableStateOf(false) }
    var imagesFailed by remember(selectedReaderSurah.number, readingStyle) { mutableStateOf(false) }
    val imageMode = readingStyle == com.zaid.albayan.data.QuranPageImages.STYLE_IMAGES && !imagesFailed && readerAyahs.any { it.page > 0 }

    val favoriteSurahIds = remember(favoriteSurahs) {
        favoriteSurahs.map { it.surahId }.toSet()
    }
    val bookmarkedKeys = remember(bookmarks) {
        bookmarks.map { it.id }.toSet()
    }

    val filteredSurahs = remember(searchQuery, showOnlyFavorites, favoriteSurahIds) {
        IslamicConstants.SURAHS.filter { s ->
            val matchesQuery = searchQuery.isBlank() ||
                s.nameAr.contains(searchQuery.trim()) ||
                s.nameEn.contains(searchQuery.trim(), ignoreCase = true) ||
                s.number.toString() == searchQuery.trim()
            val matchesFav = !showOnlyFavorites || favoriteSurahIds.contains(s.number)
            matchesQuery && matchesFav
        }
    }

    val filteredReciters = remember(reciters, reciterSearchQuery) {
        if (reciterSearchQuery.isBlank()) reciters
        else reciters.filter { it.name.contains(reciterSearchQuery.trim()) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quran_screen")
    ) {
        // Mode Switcher Bar (Audio vs Reader)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ModeButton(
                title = "الاستماع للتلاوة",
                icon = Icons.Default.Headphones,
                selected = subMode == QuranSubMode.AUDIO,
                onClick = { onSubModeChange(QuranSubMode.AUDIO) },
                modifier = Modifier.weight(1f).testTag("quran_mode_audio_btn")
            )
            ModeButton(
                title = "قارئ المصحف والتفسير",
                icon = Icons.Default.MenuBook,
                selected = subMode == QuranSubMode.READER,
                onClick = { onSubModeChange(QuranSubMode.READER) },
                modifier = Modifier.weight(1f).testTag("quran_mode_reader_btn")
            )
        }

        if (subMode == QuranSubMode.AUDIO) {
            // Sticky Reciter Dropdown & Search Filter
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showReciterDropdown = !showReciterDropdown }
                            .padding(vertical = 4.dp)
                            .testTag("reciter_selector_header"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Emerald600.copy(alpha = 0.14f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = Emerald600
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "القارئ المختار من ${reciters.size} قرّاء",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = selectedReciter.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Icon(
                            imageVector = if (showReciterDropdown) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "تغيير القارئ"
                        )
                    }

                    AnimatedVisibility(visible = showReciterDropdown) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            OutlinedTextField(
                                value = reciterSearchQuery,
                                onValueChange = onReciterSearchQueryChange,
                                placeholder = { Text("ابحث عن اسم القارئ...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reciter_search_input")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 200.dp)
                            ) {
                                items(filteredReciters, key = { it.id }) { reciter ->
                                    val isSelected = reciter.id == selectedReciter.id
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) Emerald500.copy(alpha = 0.18f) else Color.Transparent
                                            )
                                            .clickable {
                                                onSelectReciter(reciter)
                                                showReciterDropdown = false
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = reciter.name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                        Text(
                                            text = reciter.rewaya,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Surah Search & Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("ابحث عن سورة بالاسم أو الرقم...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "مسح البحث")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("surah_search_input")
                )

                FilterChip(
                    selected = showOnlyFavorites,
                    onClick = { showOnlyFavorites = !showOnlyFavorites },
                    label = { Text("المفضلة") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (showOnlyFavorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.testTag("filter_favorites_chip")
                )
            }

            // Virtualized 114 Surahs List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("surah_virtualized_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 145.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val isFav = favoriteSurahIds.contains(surah.number)
                    val isPlayingThis = currentPlayingSurahId == surah.number

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlaySurah(surah) }
                            .testTag("surah_card_${surah.number}"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isPlayingThis) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isPlayingThis) Emerald600 else MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = surah.number.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isPlayingThis) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "سورة ${surah.nameAr}",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = AmiriFontFamily
                                        )
                                    )
                                    Text(
                                        text = "${if (surah.isMakki) "مكية" else "مدنية"} • ${surah.ayahCount} آية",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onToggleFavoriteSurah(surah) },
                                    modifier = Modifier.testTag("fav_surah_btn_${surah.number}")
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "مفضلة",
                                        tint = if (isFav) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onOpenSurahInReader(surah) },
                                    modifier = Modifier.testTag("read_surah_btn_${surah.number}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MenuBook,
                                        contentDescription = "قراءة السورة",
                                        tint = Teal600
                                    )
                                }
                                IconButton(
                                    onClick = { onPlaySurah(surah) },
                                    modifier = Modifier.testTag("play_surah_btn_${surah.number}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayCircleFilled,
                                        contentDescription = "تشغيل السورة",
                                        tint = Emerald600,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Quran Mushaf Reader Mode
            Column(modifier = Modifier.fillMaxSize()) {
                // Horizontal Surah Selector Strip + Font Size Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(IslamicConstants.SURAHS, key = { it.number }) { surah ->
                            val isSelected = surah.number == selectedReaderSurah.number
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectReaderSurah(surah.number) },
                                label = {
                                    Text(
                                        text = "${surah.number}. ${surah.nameAr}",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 16.sp
                                    )
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (!imageMode) IconButton(
                        onClick = { showFontSliderInReader = !showFontSliderInReader },
                        modifier = Modifier.testTag("reader_font_size_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatSize,
                            contentDescription = "حجم الخط",
                            tint = Emerald600
                        )
                    }
                }

                AnimatedVisibility(visible = showFontSliderInReader && !imageMode) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "حجم الخط: ${quranFontSizeSp}sp",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Slider(
                                value = quranFontSizeSp.toFloat(),
                                onValueChange = { onFontSizeChange(it.toInt()) },
                                valueRange = 18f..48f,
                                modifier = Modifier.weight(1f).testTag("reader_font_slider")
                            )
                        }
                    }
                }

                // Surah Ornamental Header Banner
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(Emerald800, Teal600)))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "سورة ${selectedReaderSurah.nameAr}",
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = AmiriFontFamily,
                                        color = Color.White
                                    )
                                )
                                Text(
                                    text = "${if (selectedReaderSurah.isMakki) "مكية" else "مدنية"} • ${selectedReaderSurah.ayahCount} آية • اضغط على أي آية للتفسير الميسر",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Gold400
                                )
                            }
                            Button(
                                onClick = { onPlaySurah(selectedReaderSurah) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f))
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("استماع", color = Color.White, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }

                if (isReaderLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Emerald600)
                    }
                } else if (readerError != null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = readerError,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onRetryReader,
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                                modifier = Modifier.testTag("reader_retry_button")
                            ) { Text("إعادة المحاولة") }
                        }
                    }
                } else if (imageMode) {
                    com.zaid.albayan.ui.components.QuranPageImageReader(
                        surah = selectedReaderSurah,
                        ayahs = readerAyahs,
                        onAyahClick = onAyahClick,
                        onFirstImageFailed = {
                            imagesFailed = true
                            onShowMessage("تعذر تحميل صور المصحف، عُرض النص بدلاً منها.")
                        }
                    )
                } else {
                    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
                    androidx.compose.runtime.LaunchedEffect(scrollToAyah, readerAyahs) {
                        val target = scrollToAyah
                        if (target != null && readerAyahs.isNotEmpty()) {
                            val idx = readerAyahs.indexOfFirst { it.numberInSurah == target }
                            if (idx >= 0) {
                                val headerOffset = if (selectedReaderSurah.number != 1 && selectedReaderSurah.number != 9) 1 else 0
                                listState.scrollToItem((idx + headerOffset).coerceAtLeast(0))
                            }
                            onScrollHandled()
                        }
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("quran_reader_ayah_list"),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 145.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (selectedReaderSurah.number != 1 && selectedReaderSurah.number != 9) {
                            item {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = AmiriFontFamily,
                                        textAlign = TextAlign.Center
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                )
                            }
                        }

                        items(readerAyahs, key = { it.numberInSurah }) { ayah ->
                            val isBookmarked = bookmarkedKeys.contains("${selectedReaderSurah.number}:${ayah.numberInSurah}")
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAyahClick(selectedReaderSurah, ayah) }
                                    .testTag("ayah_item_${ayah.numberInSurah}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isBookmarked) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = "الآية ${ayah.numberInSurah}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Row {
                                            IconButton(
                                                onClick = { onToggleBookmark(selectedReaderSurah, ayah) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                    contentDescription = "حفظ الآية",
                                                    tint = if (isBookmarked) Emerald600 else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = "${ayah.text} ${com.zaid.albayan.data.QuranText.ayahMarker(ayah.numberInSurah)}",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = quranFontSizeSp.sp,
                                            lineHeight = (quranFontSizeSp + 18).sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Ayah Interaction & Tafseer Al-Muyassar Bottom Sheet Modal
    if (activeTafseerModal != null) {
        val modal = activeTafseerModal
        val isBookmarked = bookmarkedKeys.contains("${modal.surah.number}:${modal.ayah.numberInSurah}")

        ModalBottomSheet(
            onDismissRequest = onDismissTafseerModal,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = IslamicConstants.FAVICON_QURAN,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "سورة ${modal.surah.nameAr} • الآية ${modal.ayah.numberInSurah}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    )
                ) {
                    Text(
                        text = modal.ayah.text,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = AmiriFontFamily,
                            lineHeight = 40.sp
                        ),
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Buttons Row: Bookmark, Copy, Share
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onToggleBookmark(modal.surah, modal.ayah) },
                        modifier = Modifier.weight(1f).testTag("modal_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isBookmarked) "محفوظة" else "حفظ")
                    }

                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText(
                                "Ayah",
                                "${modal.ayah.text} [سورة ${modal.surah.nameAr}: ${modal.ayah.numberInSurah}]"
                            )
                            clipboard.setPrimaryClip(clip)
                            onShowMessage("تم نسخ الآية الكريمة إلى الحافظة")
                        },
                        modifier = Modifier.weight(1f).testTag("modal_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("نسخ")
                    }

                    OutlinedButton(
                        onClick = {
                            val shareText = "${modal.ayah.text}\n[سورة ${modal.surah.nameAr}: ${modal.ayah.numberInSurah}]\n\nالتفسير الميسر:\n${modal.tafseerText}"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "مشاركة الآية والتفسير"))
                        },
                        modifier = Modifier.weight(1f).testTag("modal_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مشاركة")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "التفسير الميسر:",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (modal.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Emerald600)
                    }
                } else {
                    Text(
                        text = modal.tafseerText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Emerald600 else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
