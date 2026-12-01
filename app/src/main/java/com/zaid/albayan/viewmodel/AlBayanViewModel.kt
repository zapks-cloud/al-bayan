package com.zaid.albayan.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zaid.albayan.data.AdhkarCategory
import com.zaid.albayan.data.AppTab
import com.zaid.albayan.data.AudioTrack
import com.zaid.albayan.data.AyahItem
import com.zaid.albayan.data.IslamicConstants
import com.zaid.albayan.data.PrayerScheduleState
import com.zaid.albayan.notify.NotifPrefs
import com.zaid.albayan.notify.ReminderNotifications
import com.zaid.albayan.notify.ReminderPrefs
import com.zaid.albayan.update.ApkDownloader
import com.zaid.albayan.update.UpdateChecker
import com.zaid.albayan.update.UpdateInfo
import com.zaid.albayan.data.PrayerTimeEntry
import com.zaid.albayan.data.ProductivitySubTab
import com.zaid.albayan.data.QuranSubMode
import com.zaid.albayan.data.ReciterItem
import com.zaid.albayan.data.SurahMetadata
import com.zaid.albayan.data.local.AlBayanDatabase
import com.zaid.albayan.data.local.BookmarkEntity
import com.zaid.albayan.data.local.FavoriteSurahEntity
import com.zaid.albayan.data.local.RecentActivityEntity
import com.zaid.albayan.data.remote.IslamicRemoteDataSource
import com.zaid.albayan.data.repository.AlBayanRepository
import com.zaid.albayan.data.repository.UserSettingsState
import com.zaid.albayan.service.AudioEngineState
import com.zaid.albayan.service.AudioPlaybackController
import com.zaid.albayan.service.QiblaSensorController
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

data class TafseerModalState(
    val surah: SurahMetadata,
    val ayah: AyahItem,
    val isLoading: Boolean = true,
    val tafseerText: String = ""
)

class AlBayanViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AlBayanDatabase.getDatabase(application)
    private val repository = AlBayanRepository(application, database.dao())
    private val remoteDataSource = IslamicRemoteDataSource()
    val qiblaSensorController = QiblaSensorController(application)

    // Navigation & Modal States
    private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _quranSubMode = MutableStateFlow(QuranSubMode.AUDIO)
    val quranSubMode: StateFlow<QuranSubMode> = _quranSubMode.asStateFlow()

    private val _productivitySubTab = MutableStateFlow(ProductivitySubTab.ADHKAR)
    val productivitySubTab: StateFlow<ProductivitySubTab> = _productivitySubTab.asStateFlow()

    private val _selectedAdhkarCategory = MutableStateFlow(AdhkarCategory.MORNING)
    val selectedAdhkarCategory: StateFlow<AdhkarCategory> = _selectedAdhkarCategory.asStateFlow()

    private val _isFullScreenPlayerOpen = MutableStateFlow(false)
    val isFullScreenPlayerOpen: StateFlow<Boolean> = _isFullScreenPlayerOpen.asStateFlow()

    // Audio Store State
    val audioState: StateFlow<AudioEngineState> = AudioPlaybackController.state

    // User Store (Persisted via Room + DataStore)
    val userSettings: StateFlow<UserSettingsState> = repository.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserSettingsState()
    )

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarksFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val favoriteSurahs: StateFlow<List<FavoriteSurahEntity>> = repository.favoriteSurahsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val favoriteHadithIds: StateFlow<Set<Int>> = repository.favoriteHadithsFlow
        .map { list -> list.map { it.hadithId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val recentActivities: StateFlow<List<RecentActivityEntity>> = repository.recentActivitiesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val adhkarProgressMap: StateFlow<Map<Int, Int>> = repository.adhkarProgressFlow
        .map { list -> list.associate { it.dhikrId to it.currentCount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Quran Audio & Reader States
    private val _reciters = MutableStateFlow<List<ReciterItem>>(IslamicConstants.DEFAULT_RECITERS)
    val reciters: StateFlow<List<ReciterItem>> = _reciters.asStateFlow()

    private val _selectedReciter = MutableStateFlow<ReciterItem>(IslamicConstants.DEFAULT_RECITERS.first())
    val selectedReciter: StateFlow<ReciterItem> = _selectedReciter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _reciterSearchQuery = MutableStateFlow("")
    val reciterSearchQuery: StateFlow<String> = _reciterSearchQuery.asStateFlow()

    private val _selectedReaderSurah = MutableStateFlow(IslamicConstants.SURAHS.first())
    val selectedReaderSurah: StateFlow<SurahMetadata> = _selectedReaderSurah.asStateFlow()

    private val _readerAyahs = MutableStateFlow<List<AyahItem>>(IslamicConstants.getFallbackSurahAyahs(1))
    val readerAyahs: StateFlow<List<AyahItem>> = _readerAyahs.asStateFlow()

    private val _readerError = MutableStateFlow<String?>(null)
    val readerError: StateFlow<String?> = _readerError.asStateFlow()

    private var readerJob: Job? = null

    private val _isReaderLoading = MutableStateFlow(false)
    val isReaderLoading: StateFlow<Boolean> = _isReaderLoading.asStateFlow()

    private val _activeTafseerModal = MutableStateFlow<TafseerModalState?>(null)
    val activeTafseerModal: StateFlow<TafseerModalState?> = _activeTafseerModal.asStateFlow()

    // Prayer Schedule & Location State
    private val _userCoordinates = MutableStateFlow(IslamicConstants.MAKKAH_LAT to IslamicConstants.MAKKAH_LNG)
    val userCoordinates: StateFlow<Pair<Double, Double>> = _userCoordinates.asStateFlow()

    private val _qiblaBearing = MutableStateFlow(
        QiblaSensorController.calculateQiblaBearing(IslamicConstants.MAKKAH_LAT, IslamicConstants.MAKKAH_LNG)
    )
    val qiblaBearing: StateFlow<Float> = _qiblaBearing.asStateFlow()

    private val _prayerSchedule = MutableStateFlow(PrayerScheduleState())
    val prayerSchedule: StateFlow<PrayerScheduleState> = _prayerSchedule.asStateFlow()

    /** IANA timezone id of the selected location; the device zone for GPS. */
    private val _locationTzId = MutableStateFlow(java.util.TimeZone.getDefault().id)

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val _notifPrefs = MutableStateFlow(ReminderPrefs.load(application))
    val notifPrefs: StateFlow<NotifPrefs> = _notifPrefs.asStateFlow()

    fun setNotifPrefs(prefs: NotifPrefs) {
        _notifPrefs.value = prefs
        ReminderPrefs.save(getApplication(), prefs)
        ReminderNotifications.rescheduleAll(getApplication())
        if (!prefs.master || !prefs.playback) {
            com.zaid.albayan.service.MediaNotificationHelper.cancelNotification(getApplication())
        }
    }

    private val _availableUpdate = MutableStateFlow<UpdateInfo?>(null)
    val availableUpdate: StateFlow<UpdateInfo?> = _availableUpdate.asStateFlow()
    private var updateCheckedThisLaunch = false

    /** Checks update.json. [manual] = from Settings: always runs and reports "up to date". */
    fun checkForUpdate(manual: Boolean = false) {
        if (!manual && updateCheckedThisLaunch) return
        updateCheckedThisLaunch = true
        viewModelScope.launch {
            val info = UpdateChecker.check(getApplication())
            _availableUpdate.value = info
            if (manual && info == null) _statusBannerMessage.value = "أنت تستخدم أحدث إصدار"
        }
    }

    fun dismissUpdate() { _availableUpdate.value = null }

    /** null = idle, 0..100 = downloading percent (-1 unknown size), Int.MIN_VALUE = failed. */
    private val _apkDownloadPct = MutableStateFlow<Int?>(null)
    val apkDownloadPct: StateFlow<Int?> = _apkDownloadPct.asStateFlow()

    /** Downloads the release APK in-app, then launches the system installer. Falls back to the browser on failure. */
    fun startApkDownload(info: UpdateInfo) {
        if (_apkDownloadPct.value != null) return
        val app = getApplication<Application>()
        viewModelScope.launch {
            _apkDownloadPct.value = 0
            val url = info.apkUrl.ifBlank {
                "https://github.com/zapks-cloud/al-bayan/releases/download/v${info.versionName}/al-bayan-${info.versionName}.apk"
            }
            val file = ApkDownloader.download(app, url, info.versionName) { p -> _apkDownloadPct.value = p }
            _apkDownloadPct.value = null
            if (file != null) {
                dismissUpdate()
                try {
                    app.startActivity(ApkDownloader.installIntent(app, file))
                } catch (_: Exception) {
                    app.startActivity(ApkDownloader.browserIntent(info.releaseUrl))
                }
            } else {
                _statusBannerMessage.value = "تعذر تنزيل الحزمة داخل التطبيق، سيُفتح المتصفح"
                kotlinx.coroutines.delay(1400)
                dismissUpdate()
                try { app.startActivity(ApkDownloader.browserIntent(info.releaseUrl)) } catch (_: Exception) {}
            }
        }
    }

    init {
        AudioPlaybackController.attachContext(application)
        ReminderNotifications.rescheduleAll(application)
        loadReciters()
        loadSurahText(1)
        refreshPrayerTimings()
        startPrayerCountdownTicker()
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun setQuranSubMode(mode: QuranSubMode) {
        _quranSubMode.value = mode
    }

    fun setProductivitySubTab(subTab: ProductivitySubTab) {
        _productivitySubTab.value = subTab
    }

    fun setSelectedAdhkarCategory(category: AdhkarCategory) {
        _selectedAdhkarCategory.value = category
    }

    fun setFullScreenPlayerOpen(open: Boolean) {
        _isFullScreenPlayerOpen.value = open
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setReciterSearchQuery(query: String) {
        _reciterSearchQuery.value = query
    }

    fun selectReciter(reciter: ReciterItem) {
        _selectedReciter.value = reciter
    }

    fun clearStatusMessage() {
        _statusBannerMessage.value = null
    }

    fun showStatusMessage(msg: String) {
        _statusBannerMessage.value = msg
    }

    private fun loadReciters() {
        viewModelScope.launch {
            val fetched = remoteDataSource.fetchReciters()
            _reciters.value = fetched
            if (fetched.isNotEmpty()) {
                _selectedReciter.value = fetched.first()
            }
        }
    }

    fun playSurahForCurrentReciter(surah: SurahMetadata) {
        val reciter = _selectedReciter.value
        val fullQueue = IslamicConstants.SURAHS.map { s ->
            val formattedId = String.format(Locale.US, "%03d", s.number)
            AudioTrack(
                id = "${reciter.id}-${s.number}",
                surahId = s.number,
                surahName = "سورة ${s.nameAr}",
                reciterId = reciter.id,
                reciterName = reciter.name,
                url = "${reciter.serverUrl}$formattedId.mp3"
            )
        }
        val targetTrack = fullQueue.firstOrNull { it.surahId == surah.number } ?: fullQueue.first()
        AudioPlaybackController.playTrackWithQueue(targetTrack, fullQueue)

        viewModelScope.launch {
            repository.recordActivity(
                surahId = surah.number,
                titleAr = "سورة ${surah.nameAr}",
                subtitleAr = "تلاوة: ${reciter.name}",
                isAudio = true
            )
        }
    }

    fun openSurahInReader(surah: SurahMetadata) {
        _selectedReaderSurah.value = surah
        _quranSubMode.value = QuranSubMode.READER
        _currentTab.value = AppTab.QURAN
        loadSurahText(surah.number)
        viewModelScope.launch {
            repository.recordActivity(
                surahId = surah.number,
                titleAr = "سورة ${surah.nameAr}",
                subtitleAr = "قراءة المصحف الشريف",
                isAudio = false
            )
        }
    }

    fun loadSurahText(surahId: Int) {
        val meta = IslamicConstants.SURAHS.firstOrNull { it.number == surahId } ?: IslamicConstants.SURAHS.first()
        _selectedReaderSurah.value = meta
        // Cancel any older load so a slow earlier response can never overwrite a newer surah.
        readerJob?.cancel()
        readerJob = viewModelScope.launch {
            _isReaderLoading.value = true
            _readerError.value = null
            if (_readerAyahs.value.size <= 7) _readerAyahs.value = emptyList()
            val ayahs = remoteDataSource.fetchSurahAyahsStrict(surahId, meta.ayahCount)
            if (ayahs != null) {
                _readerAyahs.value = ayahs
            } else if (surahId in listOf(1, 112, 113, 114)) {
                _readerAyahs.value = IslamicConstants.getFallbackSurahAyahs(surahId)
            } else {
                _readerAyahs.value = emptyList()
                _readerError.value = "تعذر تحميل السورة. تحقق من الاتصال بالإنترنت."
            }
            _isReaderLoading.value = false
        }
    }

    fun openAyahTafseer(surah: SurahMetadata, ayah: AyahItem) {
        _activeTafseerModal.value = TafseerModalState(
            surah = surah,
            ayah = ayah,
            isLoading = true
        )
        viewModelScope.launch {
            val tafseer = remoteDataSource.fetchAyahTafseer(surah.number, ayah.numberInSurah)
            _activeTafseerModal.update { current ->
                current?.copy(isLoading = false, tafseerText = tafseer)
            }
        }
    }

    fun dismissTafseerModal() {
        _activeTafseerModal.value = null
    }

    fun toggleBookmark(surah: SurahMetadata, ayah: AyahItem) {
        viewModelScope.launch {
            val added = repository.toggleBookmark(
                surahId = surah.number,
                surahNameAr = surah.nameAr,
                ayahNumber = ayah.numberInSurah,
                ayahText = ayah.text
            )
            _statusBannerMessage.value = if (added) {
                "تم حفظ الآية (${ayah.numberInSurah}) من سورة ${surah.nameAr}"
            } else {
                "تمت إزالة الآية من المحفوظات"
            }
        }
    }

    fun removeBookmark(id: String) {
        viewModelScope.launch {
            repository.removeBookmark(id)
        }
    }

    fun toggleFavoriteSurah(surah: SurahMetadata) {
        viewModelScope.launch {
            repository.toggleFavoriteSurah(surah.number, surah.nameAr)
        }
    }

    fun toggleFavoriteHadith(hadithId: Int) {
        viewModelScope.launch {
            repository.toggleFavoriteHadith(hadithId)
        }
    }

    fun incrementDhikr(dhikrId: Int, targetCount: Int) {
        viewModelScope.launch {
            val current = adhkarProgressMap.value[dhikrId] ?: 0
            if (current < targetCount) {
                repository.updateDhikrProgress(dhikrId, current + 1)
            }
        }
    }

    fun resetDhikrItem(dhikrId: Int) {
        viewModelScope.launch {
            repository.updateDhikrProgress(dhikrId, 0)
        }
    }

    fun resetAllAdhkar() {
        viewModelScope.launch {
            repository.resetAdhkarProgress()
            _statusBannerMessage.value = "تم تصفير عدادات الأذكار اليومية"
        }
    }

    fun incrementTasbih() {
        val s = userSettings.value
        viewModelScope.launch {
            repository.updateTasbih(s.tasbihCount + 1, s.tasbihTarget)
        }
    }

    fun resetTasbih() {
        val s = userSettings.value
        viewModelScope.launch {
            repository.updateTasbih(0, s.tasbihTarget)
        }
    }

    fun setTasbihTarget(target: Int) {
        val s = userSettings.value
        viewModelScope.launch {
            repository.updateTasbih(s.tasbihCount, target)
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            repository.setDarkMode(!userSettings.value.isDarkMode)
        }
    }

    fun setQuranFontSize(sizeSp: Int) {
        viewModelScope.launch {
            repository.setQuranFontSize(sizeSp)
        }
    }

    fun setReadingStyle(style: String) {
        viewModelScope.launch {
            repository.setReadingStyle(style)
        }
    }

    fun setCalculationMethod(methodId: Int) {
        viewModelScope.launch {
            repository.setCalcMethod(methodId)
            refreshPrayerTimings(methodOverride = methodId)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
            setNotifPrefs(_notifPrefs.value.copy(master = enabled))
        }
    }

    @SuppressLint("MissingPermission")
    fun requestDeviceLocationAndSync() {
        try {
            val client = LocationServices.getFusedLocationProviderClient(getApplication<Application>())
            client.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    updateCoordinates(
                        lat = location.latitude,
                        lng = location.longitude,
                        label = String.format(Locale.US, "إحداثياتك (%.2f, %.2f)", location.latitude, location.longitude)
                    )
                } else {
                    refreshPrayerTimings()
                }
            }.addOnFailureListener {
                refreshPrayerTimings()
            }
        } catch (e: Exception) {
            refreshPrayerTimings()
        }
    }

    fun updateCoordinates(lat: Double, lng: Double, label: String, tzId: String = java.util.TimeZone.getDefault().id, manual: Boolean = true) {
        _userCoordinates.value = lat to lng
        _locationTzId.value = tzId
        _qiblaBearing.value = QiblaSensorController.calculateQiblaBearing(lat, lng)
        val note = if (tzId != java.util.TimeZone.getDefault().id) "بتوقيت $label" else ""
        _prayerSchedule.update { it.copy(locationLabel = label, timezoneNote = note) }
        if (manual) _statusBannerMessage.value = "تم اختيار $label"
        refreshPrayerTimings()
    }

    fun setHijriAdjustment(days: Int) {
        viewModelScope.launch {
            repository.setHijriAdjustment(days)
            refreshPrayerTimings()
        }
    }

    fun refreshPrayerTimings(methodOverride: Int? = null) {
        viewModelScope.launch {
            val (lat, lng) = _userCoordinates.value
            val method = methodOverride ?: userSettings.value.calcMethodId
            val result = remoteDataSource.fetchPrayerTimings(lat, lng, method, userSettings.value.hijriAdjustment)
            _prayerSchedule.update {
                it.copy(
                    timings = result.timings,
                    hijriDateFormatted = result.hijriDate
                )
            }
            recalculateNextPrayerCountdown()
            val sched = _prayerSchedule.value
            val nextEntry = sched.timings.firstOrNull { it.isNext }
            ReminderPrefs.saveTimings(getApplication(), result.timings.map { "${it.key}|${it.nameAr}|${it.time24}" })
            ReminderNotifications.rescheduleAll(getApplication())
            com.zaid.albayan.widget.AlBayanWidgetProvider.syncWidgetData(
                context = getApplication(),
                nextPrayerText = "الصلاة القادمة: ${sched.nextPrayerNameAr} ${nextEntry?.time24 ?: ""}",
                hijriDateText = sched.hijriDateFormatted
            )
        }
    }

    private fun startPrayerCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                recalculateNextPrayerCountdown()
                delay(1000L)
            }
        }
    }

    /**
     * Calculates remaining time until the next prayer and handles the transition
     * from today's Isha to tomorrow's Fajr seamlessly.
     */
    private fun recalculateNextPrayerCountdown() {
        val currentTimings = _prayerSchedule.value.timings
        if (currentTimings.isEmpty()) return

        val now = Calendar.getInstance()
        val nowMillis = now.timeInMillis

        var upcomingEntry: PrayerTimeEntry? = null
        var targetMillis = 0L
        var isTomorrow = false

        // Prayer times are wall-clock in the LOCATION's timezone, so compute candidates in that zone.
        val locationTz = try { java.util.TimeZone.getTimeZone(_locationTzId.value) } catch (_: Exception) { java.util.TimeZone.getDefault() }

        for (entry in currentTimings) {
            val parts = entry.time24.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

            val candidate = Calendar.getInstance(locationTz).apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            if (candidate.timeInMillis > nowMillis) {
                upcomingEntry = entry
                targetMillis = candidate.timeInMillis
                break
            }
        }

        if (upcomingEntry == null) {
            // Past Isha today -> Next prayer is Fajr tomorrow
            val fajr = currentTimings.first()
            val parts = fajr.time24.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: 4
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: 55

            val tomorrowFajr = Calendar.getInstance(locationTz).apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            upcomingEntry = fajr
            targetMillis = tomorrowFajr.timeInMillis
            isTomorrow = true
        }

        val diffMillis = (targetMillis - nowMillis).coerceAtLeast(0L)
        val totalSeconds = diffMillis / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L

        val formattedCountdown = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        val updatedTimings = currentTimings.map {
            it.copy(isNext = it.key == upcomingEntry.key)
        }

        _prayerSchedule.update {
            it.copy(
                timings = updatedTimings,
                nextPrayerNameAr = if (isTomorrow) "${upcomingEntry.nameAr} (غداً)" else upcomingEntry.nameAr,
                countdownFormatted = formattedCountdown,
                isTomorrowFajr = isTomorrow
            )
        }
    }

    suspend fun generateBackupJson(): String {
        return repository.exportBackupJson()
    }

    fun restoreFromBackupJson(json: String) {
        viewModelScope.launch {
            val ok = repository.restoreFromBackupJson(json)
            _statusBannerMessage.value = if (ok) {
                "تمت استعادة النسخة الاحتياطية بنجاح"
            } else {
                "فشل استعادة الملف: تأكد من صحة ملف JSON"
            }
        }
    }

    fun factoryReset() {
        viewModelScope.launch {
            repository.factoryResetAllData()
            _statusBannerMessage.value = "تمت إعادة ضبط المصنع ومسح البيانات المحفوظة"
        }
    }

    override fun onCleared() {
        super.onCleared()
        qiblaSensorController.stopListening()
    }
}
