package com.zaid.albayan

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.zaid.albayan.notify.AppPermissions
import com.zaid.albayan.ui.components.UpdateSheet
import com.zaid.albayan.ui.screens.PermissionsOnboardingScreen
import com.zaid.albayan.update.UpdateChecker
import com.zaid.albayan.data.AppTab
import com.zaid.albayan.data.IslamicConstants
import com.zaid.albayan.service.AudioPlaybackController
import com.zaid.albayan.ui.components.AlBayanStartSplash
import com.zaid.albayan.ui.components.FullScreenPlayerOverlay
import com.zaid.albayan.ui.components.MiniPlayerBar
import com.zaid.albayan.ui.screens.DashboardScreen
import com.zaid.albayan.ui.screens.ProductivityScreen
import com.zaid.albayan.ui.screens.QuranScreen
import com.zaid.albayan.ui.screens.SettingsScreen
import com.zaid.albayan.ui.theme.AmiriFontFamily
import com.zaid.albayan.ui.theme.Emerald600
import com.zaid.albayan.ui.theme.IslamicGeometricBackground
import com.zaid.albayan.ui.theme.MyApplicationTheme
import com.zaid.albayan.viewmodel.AlBayanViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AlBayanViewModel = viewModel()
            val settings by vm.userSettings.collectAsStateWithLifecycle()

            val ctx = LocalContext.current
            var showStartSplash by remember { mutableStateOf(true) }
            var showOnboarding by remember { mutableStateOf(AppPermissions.shouldShowOnboarding(ctx)) }
            val availableUpdate by vm.availableUpdate.collectAsStateWithLifecycle()
            val apkDownloadPct by vm.apkDownloadPct.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) {
                delay(1300)
                showStartSplash = false
            }

            MyApplicationTheme(darkTheme = settings.isDarkMode) {
                IslamicGeometricBackground(isDark = settings.isDarkMode) {
                    AlBayanAppContent(vm = vm)
                }
                if (showOnboarding) {
                    PermissionsOnboardingScreen(onDone = {
                        AppPermissions.markHandled(ctx)
                        showOnboarding = false
                    })
                }
                // Update check runs once the main screen is in view (after splash and permissions page).
                LaunchedEffect(showStartSplash, showOnboarding) {
                    if (!showStartSplash && !showOnboarding) vm.checkForUpdate()
                }
                availableUpdate?.let { info ->
                    if (!showStartSplash && !showOnboarding) {
                        UpdateSheet(
                            info = info,
                            downloadPct = apkDownloadPct,
                            onUpdate = { vm.startApkDownload(info) },
                            onLater = { vm.dismissUpdate() }
                        )
                    }
                }
                AlBayanStartSplash(visible = showStartSplash)
            }
        }
    }
}

@Composable
fun AlBayanAppContent(vm: AlBayanViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val currentTab by vm.currentTab.collectAsStateWithLifecycle()
    val quranSubMode by vm.quranSubMode.collectAsStateWithLifecycle()
    val productivitySubTab by vm.productivitySubTab.collectAsStateWithLifecycle()
    val selectedAdhkarCategory by vm.selectedAdhkarCategory.collectAsStateWithLifecycle()
    val isFullScreenPlayerOpen by vm.isFullScreenPlayerOpen.collectAsStateWithLifecycle()

    val audioState by vm.audioState.collectAsStateWithLifecycle()
    val settings by vm.userSettings.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val favoriteSurahs by vm.favoriteSurahs.collectAsStateWithLifecycle()
    val favoriteHadithIds by vm.favoriteHadithIds.collectAsStateWithLifecycle()
    val recentActivities by vm.recentActivities.collectAsStateWithLifecycle()
    val adhkarProgressMap by vm.adhkarProgressMap.collectAsStateWithLifecycle()

    val reciters by vm.reciters.collectAsStateWithLifecycle()
    val selectedReciter by vm.selectedReciter.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val reciterSearchQuery by vm.reciterSearchQuery.collectAsStateWithLifecycle()
    val selectedReaderSurah by vm.selectedReaderSurah.collectAsStateWithLifecycle()
    val readerAyahs by vm.readerAyahs.collectAsStateWithLifecycle()
    val isReaderLoading by vm.isReaderLoading.collectAsStateWithLifecycle()
    val readerError by vm.readerError.collectAsStateWithLifecycle()
    val activeTafseerModal by vm.activeTafseerModal.collectAsStateWithLifecycle()

    val prayerSchedule by vm.prayerSchedule.collectAsStateWithLifecycle()
    val lastReadPosition by vm.lastReadPosition.collectAsStateWithLifecycle()
    val pendingScrollAyah by vm.pendingScrollAyah.collectAsStateWithLifecycle()
    val qiblaBearing by vm.qiblaBearing.collectAsStateWithLifecycle()
    val deviceAzimuth by vm.qiblaSensorController.azimuthDegrees.collectAsStateWithLifecycle()
    val hasHardwareCompass by vm.qiblaSensorController.hasHardwareSensor.collectAsStateWithLifecycle()
    val statusBannerMessage by vm.statusBannerMessage.collectAsStateWithLifecycle()

    // Handle back navigation on secondary tabs
    if (currentTab != AppTab.DASHBOARD && !isFullScreenPlayerOpen) {
        BackHandler {
            vm.selectTab(AppTab.DASHBOARD)
        }
    }

    LaunchedEffect(statusBannerMessage) {
        val msg = statusBannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusMessage()
        }
    }

    // Location runtime permission launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            vm.requestDeviceLocationAndSync()
            vm.showStatusMessage("تم تحديث مواقيت الصلاة واتجاه القبلة حسب موقعك")
        } else {
            vm.showStatusMessage("تم استخدام توقيت مكة المكرمة الافتراضي")
        }
    }

    // Storage Access Framework JSON Export Launcher
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = vm.generateBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    vm.showStatusMessage("تم حفظ ملف النسخة الاحتياطية بنجاح")
                } catch (e: Exception) {
                    vm.showStatusMessage("تعذر كتابة الملف، تم نسخ JSON إلى الحافظة")
                }
            }
        }
    }

    // Storage Access Framework JSON Import Launcher
    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val text = context.contentResolver.openInputStream(uri)
                        ?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() }
                    if (!text.isNullOrBlank()) {
                        vm.restoreFromBackupJson(text)
                    }
                } catch (e: Exception) {
                    vm.showStatusMessage("تعذر قراءة ملف النسخة الاحتياطية")
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Emerald600.copy(alpha = 0.14f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AsyncImage(
                                        model = IslamicConstants.FAVICON_QURAN,
                                        contentDescription = "شعار البيان",
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "البَيان",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        IconButton(
                            onClick = { vm.toggleDarkMode() },
                            modifier = Modifier.testTag("header_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (settings.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "تبديل المظهر",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    MiniPlayerBar(
                        audioState = audioState,
                        onExpand = { vm.setFullScreenPlayerOpen(true) }
                    )

                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        tonalElevation = 8.dp
                    ) {
                        val navItems = listOf(
                            Triple(AppTab.DASHBOARD, "الرئيسية", Icons.Default.Home),
                            Triple(AppTab.QURAN, "القرآن", Icons.Default.MenuBook),
                            Triple(AppTab.PRODUCTIVITY, "الأذكار والقبلة", Icons.Default.Explore),
                            Triple(AppTab.SETTINGS, "الإعدادات", Icons.Default.Settings)
                        )
                        navItems.forEach { (tab, label, icon) ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Emerald600,
                                    selectedTextColor = Emerald600,
                                    indicatorColor = Emerald600.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    AppTab.DASHBOARD -> {
                        DashboardScreen(
                            prayerSchedule = prayerSchedule,
                            recentActivities = recentActivities,
                            bookmarks = bookmarks,
                            favoriteHadithIds = favoriteHadithIds,
                            lastRead = lastReadPosition,
                            onContinueReading = { vm.continueReading() },
                            onHadithCopied = { vm.showStatusMessage("تم نسخ الحديث") },
                            onRequestLocationPermission = {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            onNavigateToQuranSurah = { surahId, isAudio ->
                                val meta = IslamicConstants.SURAHS.firstOrNull { it.number == surahId }
                                    ?: IslamicConstants.SURAHS.first()
                                if (isAudio) {
                                    vm.playSurahForCurrentReciter(meta)
                                    vm.selectTab(AppTab.QURAN)
                                } else {
                                    vm.openSurahInReader(meta)
                                }
                            },
                            onNavigateToProductivity = { subTab, category ->
                                vm.setProductivitySubTab(subTab)
                                if (category != null) {
                                    vm.setSelectedAdhkarCategory(category)
                                }
                                vm.selectTab(AppTab.PRODUCTIVITY)
                            },
                            onToggleFavoriteHadith = { vm.toggleFavoriteHadith(it) },
                            onRemoveBookmark = { vm.removeBookmark(it) },
                            onNavigateTab = { vm.selectTab(it) }
                        )
                    }

                    AppTab.QURAN -> {
                        QuranScreen(
                            subMode = quranSubMode,
                            reciters = reciters,
                            selectedReciter = selectedReciter,
                            searchQuery = searchQuery,
                            reciterSearchQuery = reciterSearchQuery,
                            favoriteSurahs = favoriteSurahs,
                            bookmarks = bookmarks,
                            selectedReaderSurah = selectedReaderSurah,
                            readerAyahs = readerAyahs,
                            isReaderLoading = isReaderLoading,
                            readerError = readerError,
                            onRetryReader = { vm.loadSurahText(selectedReaderSurah.number) },
                            quranFontSizeSp = settings.quranFontSizeSp,
                            activeTafseerModal = activeTafseerModal,
                            currentPlayingSurahId = audioState.currentTrack?.surahId,
                            onSubModeChange = { vm.setQuranSubMode(it) },
                            onSelectReciter = { vm.selectReciter(it) },
                            onSearchQueryChange = { vm.setSearchQuery(it) },
                            onReciterSearchQueryChange = { vm.setReciterSearchQuery(it) },
                            onPlaySurah = { vm.playSurahForCurrentReciter(it) },
                            onOpenSurahInReader = { vm.openSurahInReader(it) },
                            onToggleFavoriteSurah = { vm.toggleFavoriteSurah(it) },
                            onSelectReaderSurah = { vm.loadSurahText(it) },
                            onFontSizeChange = { vm.setQuranFontSize(it) },
                            onAyahClick = { surah, ayah -> vm.openAyahTafseer(surah, ayah) },
                            onToggleBookmark = { surah, ayah -> vm.toggleBookmark(surah, ayah) },
                            onDismissTafseerModal = { vm.dismissTafseerModal() },
                            readingStyle = settings.readingStyle,
                            onShowMessage = { vm.showStatusMessage(it) },
                            scrollToAyah = pendingScrollAyah,
                            onScrollHandled = { vm.consumePendingScrollAyah() }
                        )
                    }

                    AppTab.PRODUCTIVITY -> {
                        ProductivityScreen(
                            subTab = productivitySubTab,
                            selectedAdhkarCategory = selectedAdhkarCategory,
                            adhkarProgressMap = adhkarProgressMap,
                            tasbihCount = settings.tasbihCount,
                            tasbihTarget = settings.tasbihTarget,
                            qiblaSensorController = vm.qiblaSensorController,
                            deviceAzimuth = deviceAzimuth,
                            hasHardwareCompass = hasHardwareCompass,
                            qiblaBearing = qiblaBearing,
                            prayerSchedule = prayerSchedule,
                            onSubTabChange = { vm.setProductivitySubTab(it) },
                            onAdhkarCategoryChange = { vm.setSelectedAdhkarCategory(it) },
                            onIncrementDhikr = { id, target -> vm.incrementDhikr(id, target) },
                            onResetDhikrItem = { vm.resetDhikrItem(it) },
                            onResetAllAdhkar = { vm.resetAllAdhkar() },
                            onIncrementTasbih = { vm.incrementTasbih() },
                            onResetTasbih = { vm.resetTasbih() },
                            onSetTasbihTarget = { vm.setTasbihTarget(it) },
                            onUpdateCityCoordinates = { lat, lng, city, tz ->
                                vm.updateCoordinates(lat, lng, city, tz)
                            },
                            onRequestGpsLocation = {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            onShowMessage = { vm.showStatusMessage(it) }
                        )
                    }

                    AppTab.SETTINGS -> {
                        SettingsScreen(
                            settings = settings,
                            bookmarksCount = bookmarks.size,
                            favoriteSurahsCount = favoriteSurahs.size,
                            onToggleDarkMode = { vm.toggleDarkMode() },
                            onToggleNotifications = { vm.setNotificationsEnabled(it) },
                            onFontSizeChange = { vm.setQuranFontSize(it) },
                            onSelectCalcMethod = { vm.setCalculationMethod(it) },
                            onExportJsonToFile = {
                                scope.launch {
                                    val json = vm.generateBackupJson()
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("al-bayan-backup", json))
                                    try {
                                        exportJsonLauncher.launch("al-bayan-backup.json")
                                    } catch (e: Exception) {
                                        vm.showStatusMessage("تم نسخ النسخة الاحتياطية (JSON) إلى الحافظة")
                                    }
                                }
                            },
                            onImportJsonFromFile = {
                                try {
                                    importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                } catch (e: Exception) {
                                    vm.showStatusMessage("استخدم خيار لصق JSON مباشرة")
                                }
                            },
                            onRestoreDirectJson = { vm.restoreFromBackupJson(it) },
                            onFactoryReset = { vm.factoryReset() },
                            readingStyle = settings.readingStyle,
                            onReadingStyleChange = { vm.setReadingStyle(it) },
                            notifPrefs = vm.notifPrefs.collectAsStateWithLifecycle().value,
                            onNotifPrefsChange = { vm.setNotifPrefs(it) },
                            onCheckUpdate = { vm.checkForUpdate(manual = true) },
                            onHijriAdjust = { vm.setHijriAdjustment(it) },
                            onHijriRolloverChange = { vm.setHijriRollover(it) },
                            locationLabel = prayerSchedule.locationLabel,
                            onRequestPreciseGps = {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            onCityPicked = { lat, lng, label, tz ->
                                vm.updateCoordinates(lat, lng, label, tz)
                            },
                            versionName = try {
                                context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
                            } catch (_: Exception) { "" }
                        )
                    }
                }
            }
        }

        // Full-Screen Player Overlay
        AnimatedVisibility(
            visible = isFullScreenPlayerOpen && audioState.currentTrack != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            FullScreenPlayerOverlay(
                audioState = audioState,
                readerAyahs = readerAyahs,
                quranFontSizeSp = settings.quranFontSizeSp,
                onClose = { vm.setFullScreenPlayerOpen(false) },
                onSelectQueueTrack = { track ->
                    AudioPlaybackController.playTrackWithQueue(track, audioState.queue)
                },
                onRequestSurahText = { surahId ->
                    vm.loadSurahText(surahId)
                }
            )
        }
    }
}
