package com.example.data.model

data class SurahMeta(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishMeaning: String,
    val revelationType: String,
    val ayahCount: Int,
    val startingJuz: Int,
    val startingGlobalAyah: Int
)

data class JuzMeta(
    val number: Int,
    val arabicTitle: String,
    val englishTitle: String,
    val startSurah: Int,
    val startAyah: Int,
    val endSurah: Int,
    val endAyah: Int
)

data class SajdahVerseMeta(
    val id: Int,
    val surahNumber: Int,
    val ayahNumber: Int,
    val juz: Int,
    val type: String
)

data class TranslationEdition(
    val id: String,
    val name: String,
    val language: String
)

data class Reciter(
    val id: String,
    val name: String,
    val style: String
)

data class AyahItem(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabicText: String,
    val translationText: String,
    val transliterationText: String = "",
    val juz: Int,
    val page: Int,
    val ruku: Int,
    val hizbQuarter: Int,
    val isSajda: Boolean,
    val isBookmarked: Boolean = false
)

data class DailyVerse(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    val arabicText: String,
    val translationText: String
)

data class SearchResultItem(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    val arabicText: String,
    val matchedText: String
)

data class OfflineDownloadState(
    val isDownloading: Boolean = false,
    val completedSurahs: Int = 0,
    val totalSurahs: Int = 114,
    val currentSurahName: String = "",
    val errorMessage: String? = null
)
