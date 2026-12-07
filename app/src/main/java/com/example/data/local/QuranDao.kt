package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {

    @Query(
        "SELECT * FROM ayahs WHERE surahNumber = :surahNumber AND editionId = :editionId ORDER BY numberInSurah ASC"
    )
    fun observeSurahEdition(surahNumber: Int, editionId: String): Flow<List<CachedAyahEntity>>

    @Query(
        "SELECT * FROM ayahs WHERE surahNumber = :surahNumber AND editionId = :editionId ORDER BY numberInSurah ASC"
    )
    suspend fun getSurahEditionOnce(surahNumber: Int, editionId: String): List<CachedAyahEntity>

    @Query(
        "SELECT DISTINCT surahNumber FROM ayahs WHERE editionId = 'quran-uthmani' ORDER BY surahNumber ASC"
    )
    fun observeCachedSurahNumbers(): Flow<List<Int>>

    @Query(
        "SELECT DISTINCT surahNumber FROM ayahs WHERE editionId = :editionId"
    )
    suspend fun getCachedSurahNumbersForEdition(editionId: String): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)

    @Query(
        """
        SELECT * FROM ayahs 
        WHERE editionId = :editionId AND text LIKE '%' || :query || '%' 
        ORDER BY surahNumber ASC, numberInSurah ASC 
        LIMIT 80
        """
    )
    suspend fun searchAyahsByText(editionId: String, query: String): List<CachedAyahEntity>

    @Query(
        "SELECT * FROM ayahs WHERE surahNumber = :surahNumber AND numberInSurah = :ayahNumber AND editionId = :editionId LIMIT 1"
    )
    suspend fun getSingleAyah(surahNumber: Int, ayahNumber: Int, editionId: String): CachedAyahEntity?

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE surahNumber = :surahNumber")
    fun observeBookmarksForSurah(surahNumber: Int): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun deleteBookmark(surahNumber: Int, ayahNumber: Int)

    // Reading Progress
    @Query("SELECT * FROM surah_progress ORDER BY surahNumber ASC")
    fun observeAllSurahProgress(): Flow<List<SurahProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSurahProgress(progress: SurahProgressEntity)

    @Query("DELETE FROM ayahs WHERE editionId != 'quran-uthmani'")
    suspend fun clearCachedTranslations()
}
