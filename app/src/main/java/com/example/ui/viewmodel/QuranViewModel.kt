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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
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
    DhikrPhrase("أَسْتَغْفِرُ ٱللَّهَ", "Astaghfirullah", "I seek forgiveness from Allah", 100),
    DhikrPhrase("لَا إِلَٰهَ إِلَّا ٱللَّهُ", "La ilaha illallah", "There is no deity worthy of worship except Allah", 100)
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

    // Digital Tasbih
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
                phraseIndex = index
            )
        }
    }

    fun setTasbihTarget(target: Int) {
        val prefs = preferences.value
        viewModelScope.launch {
            prefsRepo.updateTasbihState(
                count = prefs.tasbihCount.coerceAtMost(target),
                target = target,
                phraseIndex = prefs.tasbihPhraseIndex
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
