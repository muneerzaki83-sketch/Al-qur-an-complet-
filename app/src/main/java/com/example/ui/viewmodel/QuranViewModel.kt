package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlayerState
import com.example.audio.QuranAudioPlayer
import com.example.data.local.ArabicFontStyle
import com.example.data.local.BookmarkEntity
import com.example.data.local.QuranDatabase
import com.example.data.local.ReaderPreferences
import com.example.data.local.ReaderPreferencesRepository
import com.example.data.local.ReaderThemeMode
import com.example.data.local.SurahProgressEntity
import com.example.data.model.AyahItem
import com.example.data.model.OfflineDownloadState
import com.example.data.model.QuranCatalog
import com.example.data.model.SearchResultItem
import com.example.data.model.SurahMeta
import com.example.data.remote.AlQuranApiService
import com.example.data.remote.QuranRepository
import com.example.prayer.CalculationMethod
import com.example.prayer.CityPreset
import com.example.prayer.CompassReading
import com.example.prayer.DailyPrayerSchedule
import com.example.prayer.DeviceLocationHelper
import com.example.prayer.PrayerAlarmScheduler
import com.example.prayer.PrayerTimesCalculator
import com.example.prayer.PrayerType
import com.example.prayer.QiblaSensorHelper
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SurahContentState {
    data object Loading : SurahContentState
    data class Ready(val ayahs: List<AyahItem>) : SurahContentState
    data class Error(val message: String) : SurahContentState
}

data class ReaderUiState(
    val surahMeta: SurahMeta = QuranCatalog.getSurah(1),
    val ayahs: List<AyahItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class DhikrPhrase(
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val defaultTarget: Int
)

val dhikrPresets = listOf(
    DhikrPhrase("سُبْحَانَ ٱللَّهِ", "SubhanAllah", "Glory be to Allah", 33),
    DhikrPhrase("ٱلْحَمْدُ لِلَّهِ", "Alhamdulillah", "All praise is due to Allah", 33),
    DhikrPhrase("ٱللَّهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest", 34),
    DhikrPhrase("أَسْتَغْفِرُ ٱللَّهَ", "Astaghfirullah", "I seek forgiveness from Allah", 1000),
    DhikrPhrase("لَا إِلَٰهَ إِلَّا ٱللَّهُ", "La ilaha illallah", "There is no deity worthy of worship except Allah", 1000),
    DhikrPhrase("ٱللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ", "Salawat", "Peace & blessings upon Prophet Muhammad (SAW)", 1000),
    DhikrPhrase("سُبْحَانَ ٱللَّهِ وَبِحَمْدِهِ", "SubhanAllahi wa bihamdihi", "Glory and praise be to Allah", 100),
    DhikrPhrase("حَسْبُنَا ٱللَّهُ وَنِعْمَ ٱلْوَكِيلُ", "HasbunAllahu wa ni'mal Wakil", "Sufficient for us is Allah", 1000)
)

@OptIn(ExperimentalCoroutinesApi::class)
class QuranViewModel(application: Application) : AndroidViewModel(application) {

    private val database = QuranDatabase.getInstance(application)
    private val apiService = AlQuranApiService.create()
    private val repository = QuranRepository(database.quranDao(), apiService)
    private val prefsRepo = ReaderPreferencesRepository(application)
    private val audioPlayer = QuranAudioPlayer(apiService, viewModelScope)

    val preferences: StateFlow<ReaderPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReaderPreferences()
    )

    private val minuteTicker = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(15_000L)
        }
    }

    val prayerSchedule: StateFlow<DailyPrayerSchedule> = combine(preferences, minuteTicker) { prefs, now ->
        val method = runCatching { CalculationMethod.valueOf(prefs.calculationMethod) }
            .getOrDefault(CalculationMethod.MWL)
        PrayerTimesCalculator.computeForDate(
            latitude = prefs.prayerLatitude,
            longitude = prefs.prayerLongitude,
            method = method,
            hanafiAsr = prefs.hanafiAsr,
            nowMillis = now
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PrayerTimesCalculator.computeForDate(12.0022, 8.5920, CalculationMethod.MWL)
    )

    val compassReading: StateFlow<CompassReading> = preferences
        .map { it.prayerLatitude to it.prayerLongitude }
        .distinctUntilChanged()
        .flatMapLatest { (lat, lon) ->
            QiblaSensorHelper.observeCompassAzimuth(getApplication(), lat, lon)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CompassReading()
        )

    private val _isFetchingLocation = MutableStateFlow(false)
    val isFetchingLocation: StateFlow<Boolean> = _isFetchingLocation.asStateFlow()

    private val _locationStatusMessage = MutableStateFlow<String?>(null)
    val locationStatusMessage: StateFlow<String?> = _locationStatusMessage.asStateFlow()

    val cachedSurahNumbers: StateFlow<List<Int>> = repository.cachedSurahNumbers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val surahProgress: StateFlow<List<SurahProgressEntity>> = repository.surahProgress.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val audioState: StateFlow<AudioPlayerState> = audioPlayer.state

    private val _offlineDownloadState = MutableStateFlow(OfflineDownloadState())
    val offlineDownloadState: StateFlow<OfflineDownloadState> = _offlineDownloadState.asStateFlow()

    private data class ReaderKey(
        val surahNumber: Int,
        val translationEdition: String,
        val includeTransliteration: Boolean
    )

    private val activeReaderKey = MutableStateFlow(
        ReaderKey(1, "en.sahih", false)
    )

    private val _readerLoadingError = MutableStateFlow<Pair<Boolean, String?>>(true to null)

    val activeSurahAyahs: StateFlow<List<AyahItem>> = activeReaderKey
        .flatMapLatest { key ->
            repository.observeSurahAyahs(
                surahNumber = key.surahNumber,
                translationEdition = key.translationEdition,
                includeTransliteration = key.includeTransliteration
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val readerLoadingState: StateFlow<Pair<Boolean, String?>> = _readerLoadingError.asStateFlow()

    // Search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _verseSearchResults = MutableStateFlow<List<SearchResultItem>>(emptyList())
    val verseSearchResults: StateFlow<List<SearchResultItem>> = _verseSearchResults.asStateFlow()

    private val _isSearchingVerses = MutableStateFlow(false)
    val isSearchingVerses: StateFlow<Boolean> = _isSearchingVerses.asStateFlow()

    private var downloadJob: Job? = null
    private var searchJob: Job? = null
    private var loadSurahJob: Job? = null

    fun openSurah(surahNumber: Int) {
        val prefs = preferences.value
        val key = ReaderKey(
            surahNumber = surahNumber,
            translationEdition = prefs.translationEdition,
            includeTransliteration = prefs.showTransliteration
        )
        activeReaderKey.value = key
        loadCurrentSurah(key)
    }

    fun refreshActiveSurah() {
        val prefs = preferences.value
        val currentSurah = activeReaderKey.value.surahNumber
        val key = ReaderKey(
            surahNumber = currentSurah,
            translationEdition = prefs.translationEdition,
            includeTransliteration = prefs.showTransliteration
        )
        activeReaderKey.value = key
        loadCurrentSurah(key)
    }

    private fun loadCurrentSurah(key: ReaderKey) {
        loadSurahJob?.cancel()
        loadSurahJob = viewModelScope.launch {
            _readerLoadingError.value = true to null
            val result = repository.ensureSurahLoaded(
                surahNumber = key.surahNumber,
                translationEdition = key.translationEdition,
                includeTransliteration = key.includeTransliteration
            )
            result.fold(
                onSuccess = {
                    _readerLoadingError.value = false to null
                },
                onFailure = { err ->
                    _readerLoadingError.value = false to (
                        err.localizedMessage ?: "Unable to fetch Surah. Please check your internet connection."
                    )
                }
            )
        }
    }

    fun recordReadingPosition(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            prefsRepo.setLastRead(surahNumber, ayahNumber)
            val meta = QuranCatalog.getSurah(surahNumber)
            repository.markSurahProgress(surahNumber, ayahNumber, meta.ayahCount)
        }
    }

    fun toggleBookmark(ayah: AyahItem) {
        viewModelScope.launch {
            repository.toggleBookmark(ayah)
        }
    }

    fun removeBookmark(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            repository.removeBookmark(surahNumber, ayahNumber)
        }
    }

    // Audio controls
    fun playAyah(surahNumber: Int, ayahNumber: Int) {
        val prefs = preferences.value
        audioPlayer.playAyah(
            surahNumber = surahNumber,
            ayahInSurah = ayahNumber,
            reciterId = prefs.reciterId,
            speed = prefs.playbackSpeed
        )
    }

    fun toggleAudioPlayPause() = audioPlayer.togglePlayPause()
    fun nextAudioAyah() = audioPlayer.nextAyah()
    fun previousAudioAyah() = audioPlayer.previousAyah()
    fun toggleRepeatAyah() = audioPlayer.toggleRepeatAyah()
    fun stopAudio() = audioPlayer.stopAndClose()

    fun setPlaybackSpeed(speed: Float) {
        audioPlayer.setPlaybackSpeed(speed)
        viewModelScope.launch {
            prefsRepo.setPlaybackSpeed(speed)
        }
    }

    fun setReciter(reciterId: String) {
        viewModelScope.launch {
            prefsRepo.setReciterId(reciterId)
            val currentAudio = audioState.value
            if (currentAudio.isActive) {
                audioPlayer.playAyah(
                    surahNumber = currentAudio.surahNumber,
                    ayahInSurah = currentAudio.currentAyahInSurah,
                    reciterId = reciterId,
                    speed = preferences.value.playbackSpeed
                )
            }
        }
    }

    // Preferences
    fun setArabicFontSize(size: Float) {
        viewModelScope.launch { prefsRepo.setArabicFontSize(size) }
    }

    fun setTranslationFontSize(size: Float) {
        viewModelScope.launch { prefsRepo.setTranslationFontSize(size) }
    }

    fun setArabicFontStyle(style: ArabicFontStyle) {
        viewModelScope.launch { prefsRepo.setArabicFontStyle(style) }
    }

    fun setReaderThemeMode(mode: ReaderThemeMode) {
        viewModelScope.launch { prefsRepo.setReaderThemeMode(mode) }
    }

    fun setShowTranslation(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTranslation(show) }
    }

    fun setShowTransliteration(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowTransliteration(show)
            val key = activeReaderKey.value.copy(includeTransliteration = show)
            activeReaderKey.value = key
            if (show) loadCurrentSurah(key)
        }
    }

    fun setMushafMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setMushafMode(enabled) }
    }

    fun setTranslationEdition(editionId: String) {
        viewModelScope.launch {
            prefsRepo.setTranslationEdition(editionId)
            val key = activeReaderKey.value.copy(translationEdition = editionId)
            activeReaderKey.value = key
            loadCurrentSurah(key)
        }
    }

    fun setAppLanguage(language: AppLanguage, updateTranslationEdition: Boolean = true) {
        viewModelScope.launch {
            prefsRepo.setAppLanguage(language.code)
            if (updateTranslationEdition) {
                prefsRepo.setTranslationEdition(language.defaultTranslationEdition)
                val key = activeReaderKey.value.copy(
                    translationEdition = language.defaultTranslationEdition
                )
                activeReaderKey.value = key
                loadCurrentSurah(key)
            }
        }
    }

    // Offline Download
    fun downloadFullQuranOffline() {
        if (_offlineDownloadState.value.isDownloading) return
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            val edition = preferences.value.translationEdition
            repository.downloadFullQuranOffline(edition).collect { state ->
                _offlineDownloadState.value = state
            }
        }
    }

    // Search
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _verseSearchResults.value = emptyList()
            _isSearchingVerses.value = false
            return
        }
        searchJob = viewModelScope.launch {
            _isSearchingVerses.value = true
            val results = repository.searchVerses(query, preferences.value.translationEdition)
            _verseSearchResults.value = results
            _isSearchingVerses.value = false
        }
    }

    // Digital Wuridi / Tasbih (supports 10,000+ targets)
    fun incrementTasbih() {
        val prefs = preferences.value
        val nextCount = if (prefs.tasbihCount >= prefs.tasbihTarget) 1 else prefs.tasbihCount + 1
        viewModelScope.launch {
            prefsRepo.updateTasbihState(
                count = nextCount,
                target = prefs.tasbihTarget,
                phraseIndex = prefs.tasbihPhraseIndex,
                lifetimeDelta = 1
            )
        }
    }

    fun decrementTasbih() {
        val prefs = preferences.value
        if (prefs.tasbihCount <= 0) return
        viewModelScope.launch {
            prefsRepo.updateTasbihState(
                count = prefs.tasbihCount - 1,
                target = prefs.tasbihTarget,
                phraseIndex = prefs.tasbihPhraseIndex,
                lifetimeDelta = -1
            )
        }
    }

    fun resetTasbih() {
        val prefs = preferences.value
        viewModelScope.launch {
            prefsRepo.updateTasbihState(
                count = 0,
                target = prefs.tasbihTarget,
                phraseIndex = prefs.tasbihPhraseIndex
            )
        }
    }

    fun selectTasbihPhrase(index: Int) {
        val phrase = dhikrPresets.getOrElse(index) { dhikrPresets.first() }
        viewModelScope.launch {
            prefsRepo.updateTasbihState(
                count = 0,
                target = phrase.defaultTarget,
                phraseIndex = index,
                customPhrase = ""
            )
        }
    }

    fun setCustomTasbihPhrase(customText: String) {
        val prefs = preferences.value
        viewModelScope.launch {
            prefsRepo.updateTasbihState(
                count = prefs.tasbihCount,
                target = prefs.tasbihTarget,
                phraseIndex = -1,
                customPhrase = customText.trim()
            )
        }
    }

    fun setTasbihTarget(target: Int) {
        val clamped = target.coerceIn(1, 100_000)
        val prefs = preferences.value
        viewModelScope.launch {
            prefsRepo.updateTasbihState(
                count = prefs.tasbihCount.coerceAtMost(clamped),
                target = clamped,
                phraseIndex = prefs.tasbihPhraseIndex
            )
        }
    }

    // Prayer Times, Location & Alarms
    fun selectCity(city: CityPreset) {
        viewModelScope.launch {
            val label = "${city.name}, ${city.country}"
            prefsRepo.setPrayerLocation(label, city.latitude, city.longitude)
            _locationStatusMessage.value = "Updated location to $label"
            syncAlarmsFromLatestPrefs()
        }
    }

    fun detectDeviceLocation() {
        if (_isFetchingLocation.value) return
        viewModelScope.launch {
            _isFetchingLocation.value = true
            _locationStatusMessage.value = null
            val result = DeviceLocationHelper.fetchCurrentLocation(getApplication())
            result.fold(
                onSuccess = { detected ->
                    prefsRepo.setPrayerLocation(detected.cityName, detected.latitude, detected.longitude)
                    _locationStatusMessage.value = "GPS updated: ${detected.cityName}"
                    syncAlarmsFromLatestPrefs()
                },
                onFailure = { err ->
                    _locationStatusMessage.value = err.localizedMessage ?: "Location unavailable"
                }
            )
            _isFetchingLocation.value = false
        }
    }

    fun clearLocationStatusMessage() {
        _locationStatusMessage.value = null
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            prefsRepo.setCalculationMethod(method.name)
            syncAlarmsFromLatestPrefs()
        }
    }

    fun setHanafiAsr(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setHanafiAsr(enabled)
            syncAlarmsFromLatestPrefs()
        }
    }

    fun togglePrayerAlarm(type: PrayerType, enabled: Boolean) {
        viewModelScope.launch {
            when (type) {
                PrayerType.FAJR -> prefsRepo.setPrayerAlarm(fajr = enabled)
                PrayerType.DHUHR -> prefsRepo.setPrayerAlarm(dhuhr = enabled)
                PrayerType.ASR -> prefsRepo.setPrayerAlarm(asr = enabled)
                PrayerType.MAGHRIB -> prefsRepo.setPrayerAlarm(maghrib = enabled)
                PrayerType.ISHA -> prefsRepo.setPrayerAlarm(isha = enabled)
            }
            syncAlarmsFromLatestPrefs()
        }
    }

    fun setAlarmOffsetMinutes(minutes: Int) {
        viewModelScope.launch {
            prefsRepo.setPrayerAlarm(offsetMinutes = minutes)
            syncAlarmsFromLatestPrefs()
        }
    }

    fun triggerTestAlarm() {
        PrayerAlarmScheduler.triggerTestAlarm(getApplication(), delaySeconds = 2)
    }

    private suspend fun syncAlarmsFromLatestPrefs() {
        val latest = prefsRepo.preferencesFlow.first()
        PrayerAlarmScheduler.syncAllAlarms(getApplication(), latest)
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
