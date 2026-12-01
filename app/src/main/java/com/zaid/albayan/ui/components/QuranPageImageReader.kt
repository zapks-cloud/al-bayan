package com.zaid.albayan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectTapGestures
import coil.compose.SubcomposeAsyncImage
import com.zaid.albayan.data.AyahItem
import com.zaid.albayan.data.QuranPageImages
import com.zaid.albayan.data.QuranPageMap
import com.zaid.albayan.data.SurahMetadata
import com.zaid.albayan.ui.theme.Emerald600

/**
 * The surah as Mushaf page images (one image per page, scaled to the screen width). A tap on an ayah opens the
 * same action sheet as the text view. [onFirstImageFailed] is called when the first page cannot be loaded (offline
 * with no cache), and the caller then shows the text view.
 */
@Composable
fun QuranPageImageReader(
    surah: SurahMetadata,
    ayahs: List<AyahItem>,
    onAyahClick: (SurahMetadata, AyahItem) -> Unit,
    onFirstImageFailed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pages = remember(ayahs) {
        val ps = ayahs.map { it.page }.filter { it > 0 }
        if (ps.isEmpty()) emptyList() else (ps.min()..ps.max()).toList()
    }
    var pageMap by remember(surah.number) { mutableStateOf<QuranPageMap?>(null) }
    LaunchedEffect(surah.number) { pageMap = QuranPageImages.loadMap(context) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("quran_reader_page_images"),
        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 145.dp)
    ) {
        items(pages, key = { it }) { page ->
            val ratio = QuranPageImages.DEFAULT_WIDTH.toFloat() / QuranPageImages.DEFAULT_HEIGHT
            SubcomposeAsyncImage(
                model = QuranPageImages.pageUrl(page),
                contentDescription = "صفحة $page من المصحف",
                contentScale = ContentScale.FillWidth,
                onError = { if (page == pages.first()) onFirstImageFailed() },
                loading = {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Emerald600)
                    }
                },
                error = {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                        Text("تعذر تحميل الصفحة $page", color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(ratio)
                    .testTag("quran_page_image_$page")
                    .pointerInput(page, pageMap, ayahs) {
                        detectTapGestures { offset ->
                            val m = pageMap
                            val w = size.width.toFloat()
                            val h = size.height.toFloat()
                            val hit = if (m != null && w > 0 && h > 0) {
                                QuranPageImages.ayahAt(
                                    m, surah.number, ayahs, page,
                                    offset.x / w * m.viewportWidth, offset.y / h * m.viewportHeight
                                )
                            } else {
                                // No coordinates yet (offline): the tap opens the first ayah of this page.
                                ayahs.firstOrNull { it.page == page }
                            }
                            if (hit != null) onAyahClick(surah, hit)
                        }
                    }
            )
            Spacer(Modifier.height(6.dp))
        }
    }
}
