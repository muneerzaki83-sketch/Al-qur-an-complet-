package com.example

import com.example.data.model.QuranCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun quran_catalog_integrity_is_exact() {
        assertEquals(114, QuranCatalog.surahs.size)
        assertEquals(30, QuranCatalog.juzList.size)
        assertEquals(15, QuranCatalog.sajdahVerses.size)
        val totalAyahs = QuranCatalog.surahs.sumOf { it.ayahCount }
        assertEquals(6236, totalAyahs)
        val lastSurah = QuranCatalog.getSurah(114)
        assertEquals(6231, lastSurah.startingGlobalAyah)
        assertTrue(QuranCatalog.getBundledSurahFallback(1)?.size == 7)
        assertEquals("١٢٣", QuranCatalog.toArabicDigits(123))
    }
}
