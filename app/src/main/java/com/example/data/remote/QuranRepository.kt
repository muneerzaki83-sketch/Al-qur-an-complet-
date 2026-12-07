package com.example.data.remote

import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedAyahEntity
import com.example.data.local.QuranDao
import com.example.data.local.SurahProgressEntity
import com.example.data.model.AyahItem
import com.example.data.model.OfflineDownloadState
import com.example.data.model.QuranCatalog
import com.example.data.model.SearchResultItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class QuranRepository(
    private val dao: QuranDao,
    private val api: AlQuranApiService
) {

    companion object {
        const val ARABIC_EDITION = "quran-uthmani"
        const val TRANSLITERATION_EDITION = "en.transliteration"
        private const val BISMILLAH_UTHMANI = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
    }

    val cachedSurahNumbers: Flow<List<Int>> = dao.observeCachedSurahNumbers()
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeAllBookmarks()
    val surahProgress: Flow<List<SurahProgressEntity>> = dao.observeAllSurahProgress()

    fun observeSurahAyahs(
        surahNumber: Int,
        translationEdition: String,
        includeTransliteration: Boolean
    ): Flow<List<AyahItem>> {
        return combine(
            dao.observeSurahEdition(surahNumber, ARABIC_EDITION),
            dao.observeSurahEdition(surahNumber, translationEdition),
            dao.observeSurahEdition(surahNumber, TRANSLITERATION_EDITION),
            dao.observeBookmarksForSurah(surahNumber)
        ) { arabicList, translationList, translitList, bookmarkList ->
            val bookmarkedSet = bookmarkList.map { it.ayahNumber }.toSet()
            if (arabicList.isNotEmpty()) {
                val transMap = translationList.associateBy { it.numberInSurah }
                val translitMap = translitList.associateBy { it.numberInSurah }
                arabicList.map { ar ->
                    AyahItem(
                        surahNumber = ar.surahNumber,
                        numberInSurah = ar.numberInSurah,
                        globalNumber = ar.globalNumber,
                        arabicText = cleanBismillahPrefix(ar.surahNumber, ar.numberInSurah, ar.text),
                        translationText = transMap[ar.numberInSurah]?.text ?: "",
                        transliterationText = if (includeTransliteration) {
                            translitMap[ar.numberInSurah]?.text ?: ""
                        } else "",
                        juz = ar.juz,
                        page = ar.page,
                        ruku = ar.ruku,
                        hizbQuarter = ar.hizbQuarter,
                        isSajda = ar.isSajda,
                        isBookmarked = ar.numberInSurah in bookmarkedSet
                    )
                }
            } else {
                val fallback = QuranCatalog.getBundledSurahFallback(surahNumber)
                fallback?.map { item ->
                    item.copy(isBookmarked = item.numberInSurah in bookmarkedSet)
                } ?: emptyList()
            }
        }
    }

    suspend fun ensureSurahLoaded(
        surahNumber: Int,
        translationEdition: String,
        includeTransliteration: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val hasArabic = dao.getSurahEditionOnce(surahNumber, ARABIC_EDITION).isNotEmpty()
        val hasTranslation = dao.getSurahEditionOnce(surahNumber, translationEdition).isNotEmpty()
        val hasTranslit = !includeTransliteration ||
            dao.getSurahEditionOnce(surahNumber, TRANSLITERATION_EDITION).isNotEmpty()

        if (hasArabic && hasTranslation && hasTranslit) {
            return@withContext Result.success(Unit)
        }

        val editionsToFetch = buildList {
            if (!hasArabic) add(ARABIC_EDITION)
            if (!hasTranslation) add(translationEdition)
            if (includeTransliteration && !hasTranslit) add(TRANSLITERATION_EDITION)
        }

        try {
            val response = api.getSurahEditions(surahNumber, editionsToFetch.joinToString(","))
            val entities = mutableListOf<CachedAyahEntity>()
            for (editionData in response.data) {
                val edId = editionData.edition.identifier
                for (ayah in editionData.ayahs) {
                    entities.add(
                        CachedAyahEntity(
                            surahNumber = surahNumber,
                            numberInSurah = ayah.numberInSurah,
                            globalNumber = ayah.number,
                            editionId = edId,
                            text = ayah.text,
                            juz = ayah.juz,
                            page = ayah.page,
                            ruku = ayah.ruku,
                            hizbQuarter = ayah.hizbQuarter,
                            isSajda = ayah.sajda.isSajda
                        )
                    )
                }
            }
            if (entities.isNotEmpty()) {
                dao.insertAyahs(entities)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            val bundled = QuranCatalog.getBundledSurahFallback(surahNumber)
            if (bundled != null && translationEdition == "en.sahih") {
                Result.success(Unit)
            } else if (hasArabic) {
                Result.success(Unit)
            } else {
                Result.failure(e)
            }
        }
    }

    fun downloadFullQuranOffline(translationEdition: String): Flow<OfflineDownloadState> = flow {
        emit(
            OfflineDownloadState(
                isDownloading = true,
                completedSurahs = 0,
                totalSurahs = 114,
                currentSurahName = "Downloading Arabic Mushaf (Uthmani)…"
            )
        )
        try {
            val arabicCachedCount = dao.getCachedSurahNumbersForEdition(ARABIC_EDITION).size
            if (arabicCachedCount < 114) {
                val arabicQuran = api.getFullQuranEdition(ARABIC_EDITION)
                val allArabicEntities = mutableListOf<CachedAyahEntity>()
                arabicQuran.data.surahs.forEachIndexed { idx, surah ->
                    surah.ayahs.forEach { ayah ->
                        allArabicEntities.add(
                            CachedAyahEntity(
                                surahNumber = surah.number,
                                numberInSurah = ayah.numberInSurah,
                                globalNumber = ayah.number,
                                editionId = ARABIC_EDITION,
                                text = ayah.text,
                                juz = ayah.juz,
                                page = ayah.page,
                                ruku = ayah.ruku,
                                hizbQuarter = ayah.hizbQuarter,
                                isSajda = ayah.sajda.isSajda
                            )
                        )
                    }
                    if (allArabicEntities.size >= 800 || idx == arabicQuran.data.surahs.lastIndex) {
                        dao.insertAyahs(allArabicEntities.toList())
                        allArabicEntities.clear()
                        emit(
                            OfflineDownloadState(
                                isDownloading = true,
                                completedSurahs = (surah.number / 2).coerceAtLeast(1),
                                totalSurahs = 114,
                                currentSurahName = "Saving Arabic • ${QuranCatalog.getSurah(surah.number).englishName}"
                            )
                        )
                    }
                }
            }

            emit(
                OfflineDownloadState(
                    isDownloading = true,
                    completedSurahs = 57,
                    totalSurahs = 114,
                    currentSurahName = "Downloading translation ($translationEdition)…"
                )
            )

            val transCachedCount = dao.getCachedSurahNumbersForEdition(translationEdition).size
            if (transCachedCount < 114) {
                val transQuran = api.getFullQuranEdition(translationEdition)
                val allTransEntities = mutableListOf<CachedAyahEntity>()
                transQuran.data.surahs.forEachIndexed { idx, surah ->
                    surah.ayahs.forEach { ayah ->
                        allTransEntities.add(
                            CachedAyahEntity(
                                surahNumber = surah.number,
                                numberInSurah = ayah.numberInSurah,
                                globalNumber = ayah.number,
                                editionId = translationEdition,
                                text = ayah.text,
                                juz = ayah.juz,
                                page = ayah.page,
                                ruku = ayah.ruku,
                                hizbQuarter = ayah.hizbQuarter,
                                isSajda = ayah.sajda.isSajda
                            )
                        )
                    }
                    if (allTransEntities.size >= 800 || idx == transQuran.data.surahs.lastIndex) {
                        dao.insertAyahs(allTransEntities.toList())
                        allTransEntities.clear()
                        emit(
                            OfflineDownloadState(
                                isDownloading = true,
                                completedSurahs = 57 + (surah.number / 2),
                                totalSurahs = 114,
                                currentSurahName = "Saving Translation • ${QuranCatalog.getSurah(surah.number).englishName}"
                            )
                        )
                    }
                }
            }

            emit(
                OfflineDownloadState(
                    isDownloading = false,
                    completedSurahs = 114,
                    totalSurahs = 114,
                    currentSurahName = "All 114 Surahs saved offline"
                )
            )
        } catch (e: Exception) {
            emit(
                OfflineDownloadState(
                    isDownloading = false,
                    completedSurahs = dao.getCachedSurahNumbersForEdition(ARABIC_EDITION).size,
                    totalSurahs = 114,
                    errorMessage = e.localizedMessage ?: "Download failed. Check internet connection."
                )
            )
        }
    }.flowOn(Dispatchers.IO)

    suspend fun searchVerses(query: String, translationEdition: String): List<SearchResultItem> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.length < 2) return@withContext emptyList()

            val localTransMatches = dao.searchAyahsByText(translationEdition, trimmed)
            val localArabicMatches = dao.searchAyahsByText(ARABIC_EDITION, trimmed)
            val combinedLocal = (localTransMatches + localArabicMatches)
                .distinctBy { it.surahNumber to it.numberInSurah }

            if (combinedLocal.isNotEmpty()) {
                return@withContext combinedLocal.map { entity ->
                    val surah = QuranCatalog.getSurah(entity.surahNumber)
                    val arabicText = if (entity.editionId == ARABIC_EDITION) {
                        entity.text
                    } else {
                        dao.getSingleAyah(entity.surahNumber, entity.numberInSurah, ARABIC_EDITION)?.text ?: ""
                    }
                    val matched = if (entity.editionId == ARABIC_EDITION) {
                        dao.getSingleAyah(entity.surahNumber, entity.numberInSurah, translationEdition)?.text ?: entity.text
                    } else {
                        entity.text
                    }
                    SearchResultItem(
                        surahNumber = entity.surahNumber,
                        ayahNumber = entity.numberInSurah,
                        surahName = surah.englishName,
                        arabicText = cleanBismillahPrefix(entity.surahNumber, entity.numberInSurah, arabicText),
                        matchedText = matched
                    )
                }
            }

            // Fallback to live AlQuran Cloud API search across all 6,236 ayahs
            try {
                val response = api.searchQuran(trimmed, translationEdition)
                val matches = response.data?.matches ?: emptyList()
                matches.take(40).map { match ->
                    SearchResultItem(
                        surahNumber = match.surah.number,
                        ayahNumber = match.numberInSurah,
                        surahName = QuranCatalog.getSurah(match.surah.number).englishName,
                        arabicText = "",
                        matchedText = match.text
                    )
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

    suspend fun toggleBookmark(ayah: AyahItem) = withContext(Dispatchers.IO) {
        if (ayah.isBookmarked) {
            dao.deleteBookmark(ayah.surahNumber, ayah.numberInSurah)
        } else {
            val surah = QuranCatalog.getSurah(ayah.surahNumber)
            dao.upsertBookmark(
                BookmarkEntity(
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.numberInSurah,
                    surahName = surah.englishName,
                    arabicText = ayah.arabicText,
                    translationText = ayah.translationText
                )
            )
        }
    }

    suspend fun removeBookmark(surahNumber: Int, ayahNumber: Int) = withContext(Dispatchers.IO) {
        dao.deleteBookmark(surahNumber, ayahNumber)
    }

    suspend fun markSurahProgress(surahNumber: Int, lastAyah: Int, totalAyahs: Int) =
        withContext(Dispatchers.IO) {
            val isCompleted = lastAyah >= totalAyahs
            dao.upsertSurahProgress(
                SurahProgressEntity(
                    surahNumber = surahNumber,
                    lastReadAyah = lastAyah,
                    isCompleted = isCompleted
                )
            )
        }

    private fun cleanBismillahPrefix(surahNumber: Int, numberInSurah: Int, text: String): String {
        if (surahNumber == 1 || surahNumber == 9 || numberInSurah != 1) return text
        val stripped = text.removePrefix("$BISMILLAH_UTHMANI ")
        return if (stripped != text && stripped.isNotBlank()) stripped else text
    }
}
