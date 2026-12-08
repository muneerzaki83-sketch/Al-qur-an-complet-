package com.example

import com.example.data.model.QuranCatalog
import com.example.prayer.CalculationMethod
import com.example.prayer.PrayerTimesCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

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

    @Test
    fun qibla_bearing_and_prayer_times_for_kano_are_accurate() {
        val bearing = PrayerTimesCalculator.calculateQiblaBearing(12.0022, 8.5920)
        assertTrue("Expected Kano Qibla bearing ~67 deg, was $bearing", bearing in 65.0..70.0)

        val distanceKm = PrayerTimesCalculator.calculateDistanceToKaabaKm(12.0022, 8.5920)
        assertTrue("Expected distance ~3400-3700 km, was $distanceKm", distanceKm in 3400..3700)

        val cal = Calendar.getInstance(TimeZone.getTimeZone("Africa/Lagos")).apply {
            set(2026, Calendar.DECEMBER, 8, 10, 0, 0)
        }
        val schedule = PrayerTimesCalculator.computeForDate(
            latitude = 12.0022,
            longitude = 8.5920,
            method = CalculationMethod.MWL,
            calendar = cal,
            nowMillis = cal.timeInMillis
        )
        assertEquals(6, schedule.slots.size)
        for (i in 0 until schedule.slots.lastIndex) {
            assertTrue(schedule.slots[i].triggerTimeMillis < schedule.slots[i + 1].triggerTimeMillis)
        }
    }

    @Test
    fun multi_language_and_hausa_edition_support_is_valid() {
        val hausaLang = com.example.ui.i18n.AppLanguage.fromCode("ha")
        assertEquals(com.example.ui.i18n.AppLanguage.HAUSA, hausaLang)
        assertEquals("ha.gumi", hausaLang.defaultTranslationEdition)
        assertTrue(QuranCatalog.translationEditions.any { it.id == "ha.gumi" && it.language == "Hausa" })

        com.example.ui.i18n.AppLanguage.entries.forEach { lang ->
            val strings = com.example.ui.i18n.AppStringsCatalog.forLanguage(lang)
            assertTrue(strings.navQuran.isNotBlank())
            assertTrue(strings.tabWuridi.isNotBlank())
            assertTrue(strings.chooseLanguageTitle.isNotBlank())
            assertTrue(QuranCatalog.translationEditions.any { it.id == lang.defaultTranslationEdition })
        }
    }
}
