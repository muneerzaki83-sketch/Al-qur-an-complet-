package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import com.example.data.model.QuranCatalog
import com.example.data.remote.AlQuranApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AudioPlayerState(
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val surahNumber: Int = 1,
    val currentAyahInSurah: Int = 1,
    val totalAyahsInSurah: Int = 7,
    val reciterId: String = "ar.alafasy",
    val repeatCurrentAyah: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val errorMessage: String? = null
)

class QuranAudioPlayer(
    private val api: AlQuranApiService,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var playJob: Job? = null
    private val audioUrlCache = mutableMapOf<Pair<Int, String>, Map<Int, String>>()

    fun playAyah(
        surahNumber: Int,
        ayahInSurah: Int,
        reciterId: String,
        speed: Float = _state.value.playbackSpeed
    ) {
        val surah = QuranCatalog.getSurah(surahNumber)
        _state.update {
            it.copy(
                isActive = true,
                isPlaying = false,
                isLoading = true,
                surahNumber = surahNumber,
                currentAyahInSurah = ayahInSurah,
                totalAyahsInSurah = surah.ayahCount,
                reciterId = reciterId,
                playbackSpeed = speed,
                errorMessage = null
            )
        }

        playJob?.cancel()
        playJob = scope.launch(Dispatchers.IO) {
            val url = resolveAudioUrl(surahNumber, ayahInSurah, reciterId)
            launch(Dispatchers.Main) {
                startMediaPlayer(url, speed)
            }
        }
    }

    private suspend fun resolveAudioUrl(
        surahNumber: Int,
        ayahInSurah: Int,
        reciterId: String
    ): String {
        val key = surahNumber to reciterId
        val cached = audioUrlCache[key]
        if (cached != null && cached.containsKey(ayahInSurah)) {
            return cached.getValue(ayahInSurah)
        }

        try {
            val response = api.getSurahSingleEdition(surahNumber, reciterId)
            val map = response.data.ayahs.mapNotNull { ayah ->
                val audioUrl = ayah.audio
                if (!audioUrl.isNullOrBlank()) ayah.numberInSurah to audioUrl else null
            }.toMap()
            if (map.isNotEmpty()) {
                audioUrlCache[key] = map
                map[ayahInSurah]?.let { return it }
            }
        } catch (_: Exception) {
            // Fall through to Islamic Network CDN URL pattern
        }

        val surah = QuranCatalog.getSurah(surahNumber)
        val globalAyah = surah.startingGlobalAyah + (ayahInSurah - 1)
        val bitrate = if (reciterId == "ar.abdulbasitmurattal") "192" else "128"
        return "https://cdn.islamic.network/quran/audio/$bitrate/$reciterId/$globalAyah.mp3"
    }

    private fun startMediaPlayer(url: String, speed: Float) {
        releasePlayerOnly()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { mp ->
                    applySpeed(mp, speed)
                    mp.start()
                    _state.update {
                        it.copy(isLoading = false, isPlaying = true, errorMessage = null)
                    }
                }
                setOnCompletionListener {
                    onAyahCompleted()
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isPlaying = false,
                            errorMessage = "Audio unavailable for this verse. Check connection."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isLoading = false,
                    isPlaying = false,
                    errorMessage = e.localizedMessage ?: "Failed to start audio."
                )
            }
        }
    }

    private fun onAyahCompleted() {
        val current = _state.value
        if (current.repeatCurrentAyah) {
            playAyah(
                surahNumber = current.surahNumber,
                ayahInSurah = current.currentAyahInSurah,
                reciterId = current.reciterId,
                speed = current.playbackSpeed
            )
            return
        }

        if (current.currentAyahInSurah < current.totalAyahsInSurah) {
            playAyah(
                surahNumber = current.surahNumber,
                ayahInSurah = current.currentAyahInSurah + 1,
                reciterId = current.reciterId,
                speed = current.playbackSpeed
            )
        } else {
            _state.update { it.copy(isPlaying = false, isLoading = false) }
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        val mp = mediaPlayer
        if (mp != null) {
            if (current.isPlaying) {
                if (mp.isPlaying) mp.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                applySpeed(mp, current.playbackSpeed)
                mp.start()
                _state.update { it.copy(isPlaying = true) }
            }
        } else {
            playAyah(current.surahNumber, current.currentAyahInSurah, current.reciterId, current.playbackSpeed)
        }
    }

    fun nextAyah() {
        val current = _state.value
        if (current.currentAyahInSurah < current.totalAyahsInSurah) {
            playAyah(current.surahNumber, current.currentAyahInSurah + 1, current.reciterId, current.playbackSpeed)
        }
    }

    fun previousAyah() {
        val current = _state.value
        if (current.currentAyahInSurah > 1) {
            playAyah(current.surahNumber, current.currentAyahInSurah - 1, current.reciterId, current.playbackSpeed)
        }
    }

    fun toggleRepeatAyah() {
        _state.update { it.copy(repeatCurrentAyah = !it.repeatCurrentAyah) }
    }

    fun setPlaybackSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        mediaPlayer?.let { mp ->
            if (_state.value.isPlaying) {
                applySpeed(mp, speed)
            }
        }
    }

    fun stopAndClose() {
        playJob?.cancel()
        releasePlayerOnly()
        _state.update { AudioPlayerState(playbackSpeed = it.playbackSpeed, reciterId = it.reciterId) }
    }

    private fun applySpeed(mp: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                mp.playbackParams = mp.playbackParams.setSpeed(speed)
            }
        }
    }

    private fun releasePlayerOnly() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun release() {
        playJob?.cancel()
        releasePlayerOnly()
    }
}
