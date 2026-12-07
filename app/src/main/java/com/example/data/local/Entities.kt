package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ayahs",
    primaryKeys = ["surahNumber", "numberInSurah", "editionId"],
    indices = [
        Index(value = ["editionId", "surahNumber"]),
        Index(value = ["editionId"])
    ]
)
data class CachedAyahEntity(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val editionId: String,
    val text: String,
    val juz: Int,
    val page: Int,
    val ruku: Int,
    val hizbQuarter: Int,
    val isSajda: Boolean
)

@Entity(
    tableName = "bookmarks",
    primaryKeys = ["surahNumber", "ayahNumber"]
)
data class BookmarkEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    val arabicText: String,
    val translationText: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "surah_progress")
data class SurahProgressEntity(
    @PrimaryKey val surahNumber: Int,
    val lastReadAyah: Int,
    val isCompleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
