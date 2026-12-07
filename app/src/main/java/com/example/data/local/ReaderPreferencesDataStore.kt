package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readerDataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_reader_prefs")

enum class ArabicFontStyle {
    AMIRI,
    SCHEHERAZADE
}

enum class ReaderThemeMode {
    SYSTEM,
    PARCHMENT,
    SEPIA,
    NIGHT
}

data class ReaderPreferences(
    val arabicFontSize: Float = 28f,
    val translationFontSize: Float = 15f,
    val arabicFontStyle: ArabicFontStyle = ArabicFontStyle.AMIRI,
    val readerThemeMode: ReaderThemeMode = ReaderThemeMode.SYSTEM,
    val showTranslation: Boolean = true,
    val showTransliteration: Boolean = false,
    val mushafMode: Boolean = false,
    val translationEdition: String = "en.sahih",
    val reciterId: String = "ar.alafasy",
    val playbackSpeed: Float = 1.0f,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihPhraseIndex: Int = 0,
    val totalTasbihLifetime: Int = 0
)

class ReaderPreferencesRepository(private val context: Context) {

    private object Keys {
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val TRANSLATION_FONT_SIZE = floatPreferencesKey("translation_font_size")
        val ARABIC_FONT_STYLE = stringPreferencesKey("arabic_font_style")
        val READER_THEME_MODE = stringPreferencesKey("reader_theme_mode")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val SHOW_TRANSLITERATION = booleanPreferencesKey("show_transliteration")
        val MUSHAF_MODE = booleanPreferencesKey("mushaf_mode")
        val TRANSLATION_EDITION = stringPreferencesKey("translation_edition")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_PHRASE_INDEX = intPreferencesKey("tasbih_phrase_index")
        val TOTAL_TASBIH_LIFETIME = intPreferencesKey("total_tasbih_lifetime")
    }

    val preferencesFlow: Flow<ReaderPreferences> = context.readerDataStore.data.map { prefs ->
        val fontStyleName = prefs[Keys.ARABIC_FONT_STYLE] ?: ArabicFontStyle.AMIRI.name
        val themeName = prefs[Keys.READER_THEME_MODE] ?: ReaderThemeMode.SYSTEM.name
        ReaderPreferences(
            arabicFontSize = prefs[Keys.ARABIC_FONT_SIZE] ?: 28f,
            translationFontSize = prefs[Keys.TRANSLATION_FONT_SIZE] ?: 15f,
            arabicFontStyle = runCatching { ArabicFontStyle.valueOf(fontStyleName) }
                .getOrDefault(ArabicFontStyle.AMIRI),
            readerThemeMode = runCatching { ReaderThemeMode.valueOf(themeName) }
                .getOrDefault(ReaderThemeMode.SYSTEM),
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: true,
            showTransliteration = prefs[Keys.SHOW_TRANSLITERATION] ?: false,
            mushafMode = prefs[Keys.MUSHAF_MODE] ?: false,
            translationEdition = prefs[Keys.TRANSLATION_EDITION] ?: "en.sahih",
            reciterId = prefs[Keys.RECITER_ID] ?: "ar.alafasy",
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: 1.0f,
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: 1,
            tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
            tasbihTarget = prefs[Keys.TASBIH_TARGET] ?: 33,
            tasbihPhraseIndex = prefs[Keys.TASBIH_PHRASE_INDEX] ?: 0,
            totalTasbihLifetime = prefs[Keys.TOTAL_TASBIH_LIFETIME] ?: 0
        )
    }

    suspend fun setArabicFontSize(size: Float) {
        context.readerDataStore.edit { it[Keys.ARABIC_FONT_SIZE] = size.coerceIn(18f, 44f) }
    }

    suspend fun setTranslationFontSize(size: Float) {
        context.readerDataStore.edit { it[Keys.TRANSLATION_FONT_SIZE] = size.coerceIn(12f, 24f) }
    }

    suspend fun setArabicFontStyle(style: ArabicFontStyle) {
        context.readerDataStore.edit { it[Keys.ARABIC_FONT_STYLE] = style.name }
    }

    suspend fun setReaderThemeMode(mode: ReaderThemeMode) {
        context.readerDataStore.edit { it[Keys.READER_THEME_MODE] = mode.name }
    }

    suspend fun setShowTranslation(show: Boolean) {
        context.readerDataStore.edit { it[Keys.SHOW_TRANSLATION] = show }
    }

    suspend fun setShowTransliteration(show: Boolean) {
        context.readerDataStore.edit { it[Keys.SHOW_TRANSLITERATION] = show }
    }

    suspend fun setMushafMode(enabled: Boolean) {
        context.readerDataStore.edit { it[Keys.MUSHAF_MODE] = enabled }
    }

    suspend fun setTranslationEdition(editionId: String) {
        context.readerDataStore.edit { it[Keys.TRANSLATION_EDITION] = editionId }
    }

    suspend fun setReciterId(reciterId: String) {
        context.readerDataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.readerDataStore.edit { it[Keys.PLAYBACK_SPEED] = speed }
    }

    suspend fun setLastRead(surahNumber: Int, ayahNumber: Int) {
        context.readerDataStore.edit {
            it[Keys.LAST_READ_SURAH] = surahNumber
            it[Keys.LAST_READ_AYAH] = ayahNumber
        }
    }

    suspend fun updateTasbihState(count: Int, target: Int, phraseIndex: Int, lifetimeDelta: Int = 0) {
        context.readerDataStore.edit {
            it[Keys.TASBIH_COUNT] = count
            it[Keys.TASBIH_TARGET] = target
            it[Keys.TASBIH_PHRASE_INDEX] = phraseIndex
            if (lifetimeDelta > 0) {
                it[Keys.TOTAL_TASBIH_LIFETIME] = (it[Keys.TOTAL_TASBIH_LIFETIME] ?: 0) + lifetimeDelta
            }
        }
    }
}
