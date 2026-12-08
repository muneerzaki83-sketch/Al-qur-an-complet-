package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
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
    val appLanguage: String = "en",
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
    val customTasbihPhrase: String = "",
    val totalTasbihLifetime: Int = 0,
    val prayerCityName: String = "Kano, Nigeria",
    val prayerLatitude: Double = 12.0022,
    val prayerLongitude: Double = 8.5920,
    val calculationMethod: String = "MWL",
    val hanafiAsr: Boolean = false,
    val alarmFajr: Boolean = false,
    val alarmDhuhr: Boolean = false,
    val alarmAsr: Boolean = false,
    val alarmMaghrib: Boolean = false,
    val alarmIsha: Boolean = false,
    val alarmOffsetMinutes: Int = 0
)

class ReaderPreferencesRepository(private val context: Context) {

    private object Keys {
        val APP_LANGUAGE = stringPreferencesKey("app_language")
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
        val CUSTOM_TASBIH_PHRASE = stringPreferencesKey("custom_tasbih_phrase")
        val TOTAL_TASBIH_LIFETIME = intPreferencesKey("total_tasbih_lifetime")
        val PRAYER_CITY_NAME = stringPreferencesKey("prayer_city_name")
        val PRAYER_LATITUDE = doublePreferencesKey("prayer_latitude")
        val PRAYER_LONGITUDE = doublePreferencesKey("prayer_longitude")
        val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
        val HANAFI_ASR = booleanPreferencesKey("hanafi_asr")
        val ALARM_FAJR = booleanPreferencesKey("alarm_fajr")
        val ALARM_DHUHR = booleanPreferencesKey("alarm_dhuhr")
        val ALARM_ASR = booleanPreferencesKey("alarm_asr")
        val ALARM_MAGHRIB = booleanPreferencesKey("alarm_maghrib")
        val ALARM_ISHA = booleanPreferencesKey("alarm_isha")
        val ALARM_OFFSET_MINUTES = intPreferencesKey("alarm_offset_minutes")
    }

    val preferencesFlow: Flow<ReaderPreferences> = context.readerDataStore.data.map { prefs ->
        val fontStyleName = prefs[Keys.ARABIC_FONT_STYLE] ?: ArabicFontStyle.AMIRI.name
        val themeName = prefs[Keys.READER_THEME_MODE] ?: ReaderThemeMode.SYSTEM.name
        ReaderPreferences(
            appLanguage = prefs[Keys.APP_LANGUAGE] ?: "en",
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
            customTasbihPhrase = prefs[Keys.CUSTOM_TASBIH_PHRASE] ?: "",
            totalTasbihLifetime = prefs[Keys.TOTAL_TASBIH_LIFETIME] ?: 0,
            prayerCityName = prefs[Keys.PRAYER_CITY_NAME] ?: "Kano, Nigeria",
            prayerLatitude = prefs[Keys.PRAYER_LATITUDE] ?: 12.0022,
            prayerLongitude = prefs[Keys.PRAYER_LONGITUDE] ?: 8.5920,
            calculationMethod = prefs[Keys.CALCULATION_METHOD] ?: "MWL",
            hanafiAsr = prefs[Keys.HANAFI_ASR] ?: false,
            alarmFajr = prefs[Keys.ALARM_FAJR] ?: false,
            alarmDhuhr = prefs[Keys.ALARM_DHUHR] ?: false,
            alarmAsr = prefs[Keys.ALARM_ASR] ?: false,
            alarmMaghrib = prefs[Keys.ALARM_MAGHRIB] ?: false,
            alarmIsha = prefs[Keys.ALARM_ISHA] ?: false,
            alarmOffsetMinutes = prefs[Keys.ALARM_OFFSET_MINUTES] ?: 0
        )
    }

    suspend fun setAppLanguage(languageCode: String) {
        context.readerDataStore.edit { it[Keys.APP_LANGUAGE] = languageCode }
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

    suspend fun updateTasbihState(
        count: Int,
        target: Int,
        phraseIndex: Int,
        lifetimeDelta: Int = 0,
        customPhrase: String? = null
    ) {
        context.readerDataStore.edit {
            it[Keys.TASBIH_COUNT] = count
            it[Keys.TASBIH_TARGET] = target
            it[Keys.TASBIH_PHRASE_INDEX] = phraseIndex
            if (customPhrase != null) {
                it[Keys.CUSTOM_TASBIH_PHRASE] = customPhrase
            }
            if (lifetimeDelta != 0) {
                val updated = ((it[Keys.TOTAL_TASBIH_LIFETIME] ?: 0) + lifetimeDelta).coerceAtLeast(0)
                it[Keys.TOTAL_TASBIH_LIFETIME] = updated
            }
        }
    }

    suspend fun setPrayerLocation(cityName: String, latitude: Double, longitude: Double) {
        context.readerDataStore.edit {
            it[Keys.PRAYER_CITY_NAME] = cityName
            it[Keys.PRAYER_LATITUDE] = latitude
            it[Keys.PRAYER_LONGITUDE] = longitude
        }
    }

    suspend fun setCalculationMethod(methodName: String) {
        context.readerDataStore.edit { it[Keys.CALCULATION_METHOD] = methodName }
    }

    suspend fun setHanafiAsr(enabled: Boolean) {
        context.readerDataStore.edit { it[Keys.HANAFI_ASR] = enabled }
    }

    suspend fun setPrayerAlarm(
        fajr: Boolean? = null,
        dhuhr: Boolean? = null,
        asr: Boolean? = null,
        maghrib: Boolean? = null,
        isha: Boolean? = null,
        offsetMinutes: Int? = null
    ) {
        context.readerDataStore.edit {
            if (fajr != null) it[Keys.ALARM_FAJR] = fajr
            if (dhuhr != null) it[Keys.ALARM_DHUHR] = dhuhr
            if (asr != null) it[Keys.ALARM_ASR] = asr
            if (maghrib != null) it[Keys.ALARM_MAGHRIB] = maghrib
            if (isha != null) it[Keys.ALARM_ISHA] = isha
            if (offsetMinutes != null) it[Keys.ALARM_OFFSET_MINUTES] = offsetMinutes
        }
    }
}
