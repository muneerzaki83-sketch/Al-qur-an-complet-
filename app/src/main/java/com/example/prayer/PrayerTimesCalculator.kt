package com.example.prayer

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class PrayerType(
    val displayName: String,
    val arabicName: String,
    val requestCode: Int
) {
    FAJR("Fajr", "الفجر", 101),
    DHUHR("Dhuhr", "الظهر", 102),
    ASR("Asr", "العصر", 103),
    MAGHRIB("Maghrib", "المغرب", 104),
    ISHA("Isha", "العشاء", 105)
}

enum class CalculationMethod(
    val title: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    MWL("Muslim World League", 18.0, 17.0),
    EGYPT("Egyptian General Authority", 19.5, 17.5),
    ISNA("ISNA (North America)", 15.0, 15.0),
    UMM_AL_QURA("Umm Al-Qura (Makkah)", 18.5, 0.0, ishaMinutesAfterMaghrib = 90),
    KARACHI("University of Islamic Sciences", 18.0, 18.0)
}

data class CityPreset(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)

data class PrayerTimeSlot(
    val type: PrayerType?,
    val name: String,
    val arabicName: String,
    val hour: Int,
    val minute: Int,
    val triggerTimeMillis: Long,
    val isNext: Boolean = false
) {
    fun formatted12h(): String {
        val amPm = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return "%d:%02d %s".format(displayHour, minute, amPm)
    }
}

data class DailyPrayerSchedule(
    val slots: List<PrayerTimeSlot>,
    val nextPrayerName: String,
    val nextPrayerMillis: Long,
    val qiblaBearingDegrees: Double,
    val distanceToKaabaKm: Int
)

object PrayerTimesCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    val presetCities = listOf(
        CityPreset("Kano", "Nigeria", 12.0022, 8.5920),
        CityPreset("Abuja", "Nigeria", 9.0765, 7.3986),
        CityPreset("Kaduna", "Nigeria", 10.5105, 7.4165),
        CityPreset("Lagos", "Nigeria", 6.5244, 3.3792),
        CityPreset("Sokoto", "Nigeria", 13.0059, 5.2476),
        CityPreset("Maiduguri", "Nigeria", 11.8311, 13.1510),
        CityPreset("Katsina", "Nigeria", 12.9855, 7.6171),
        CityPreset("Zaria", "Nigeria", 11.0855, 7.7199),
        CityPreset("Bauchi", "Nigeria", 10.3158, 9.8442),
        CityPreset("Ilorin", "Nigeria", 8.4799, 4.5418),
        CityPreset("Makkah", "Saudi Arabia", 21.4225, 39.8262),
        CityPreset("Madinah", "Saudi Arabia", 24.4672, 39.6111),
        CityPreset("Cairo", "Egypt", 30.0444, 31.2357),
        CityPreset("London", "UK", 51.5074, -0.1278)
    )

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val dLon = Math.toRadians(KAABA_LON - longitude)
        val y = sin(dLon)
        val x = cos(lat1) * tan(lat2) - sin(lat1) * cos(dLon)
        return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
    }

    fun calculateDistanceToKaabaKm(latitude: Double, longitude: Double): Int {
        val r = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLon = Math.toRadians(KAABA_LON - longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).toInt()
    }

    fun computeForDate(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        hanafiAsr: Boolean = false,
        calendar: Calendar = Calendar.getInstance(),
        nowMillis: Long = System.currentTimeMillis()
    ): DailyPrayerSchedule {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = calendar.timeZone.getOffset(calendar.timeInMillis) / 3_600_000.0

        val jDate = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        // Initial fractional day guesses
        val fajrHours = computeDepressionTime(jDate + 5.0 / 24.0, latitude, longitude, tzOffsetHours, method.fajrAngle, isMorning = true)
        val sunriseHours = computeDepressionTime(jDate + 6.0 / 24.0, latitude, longitude, tzOffsetHours, 0.8333, isMorning = true)
        val dhuhrHours = computeMidDay(jDate + 12.0 / 24.0, longitude, tzOffsetHours) + (1.0 / 60.0)
        val asrHours = computeAsrTime(jDate + 15.0 / 24.0, latitude, longitude, tzOffsetHours, if (hanafiAsr) 2.0 else 1.0)
        val maghribHours = computeDepressionTime(jDate + 18.0 / 24.0, latitude, longitude, tzOffsetHours, 0.8333, isMorning = false)
        val ishaHours = if (method.ishaMinutesAfterMaghrib != null) {
            maghribHours + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            computeDepressionTime(jDate + 19.5 / 24.0, latitude, longitude, tzOffsetHours, method.ishaAngle, isMorning = false)
        }

        val rawSlots = listOf(
            buildSlot(PrayerType.FAJR, "Fajr", "الفجر", fajrHours, calendar),
            buildSlot(null, "Sunrise", "الشروق", sunriseHours, calendar),
            buildSlot(PrayerType.DHUHR, "Dhuhr", "الظهر", dhuhrHours, calendar),
            buildSlot(PrayerType.ASR, "Asr", "العصر", asrHours, calendar),
            buildSlot(PrayerType.MAGHRIB, "Maghrib", "المغرب", maghribHours, calendar),
            buildSlot(PrayerType.ISHA, "Isha", "العشاء", ishaHours, calendar)
        )

        val nextIdx = rawSlots.indexOfFirst { it.type != null && it.triggerTimeMillis > nowMillis }
        val finalSlots = rawSlots.mapIndexed { idx, slot ->
            slot.copy(isNext = idx == nextIdx)
        }

        val nextSlot = if (nextIdx >= 0) {
            finalSlots[nextIdx]
        } else {
            // Next Fajr tomorrow
            val tomorrow = (calendar.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            val tomorrowJd = julianDate(
                tomorrow.get(Calendar.YEAR),
                tomorrow.get(Calendar.MONTH) + 1,
                tomorrow.get(Calendar.DAY_OF_MONTH)
            ) - longitude / (15.0 * 24.0)
            val tomorrowTz = tomorrow.timeZone.getOffset(tomorrow.timeInMillis) / 3_600_000.0
            val nextFajrHours = computeDepressionTime(
                tomorrowJd + 5.0 / 24.0,
                latitude,
                longitude,
                tomorrowTz,
                method.fajrAngle,
                isMorning = true
            )
            buildSlot(PrayerType.FAJR, "Fajr", "الفجر", nextFajrHours, tomorrow)
        }

        return DailyPrayerSchedule(
            slots = finalSlots,
            nextPrayerName = nextSlot.name,
            nextPrayerMillis = nextSlot.triggerTimeMillis,
            qiblaBearingDegrees = calculateQiblaBearing(latitude, longitude),
            distanceToKaabaKm = calculateDistanceToKaabaKm(latitude, longitude)
        )
    }

    private fun buildSlot(
        type: PrayerType?,
        name: String,
        arabicName: String,
        decimalHours: Double,
        baseCal: Calendar
    ): PrayerTimeSlot {
        val normalized = ((decimalHours % 24.0) + 24.0) % 24.0
        var totalMinutes = kotlin.math.round(normalized * 60.0).toInt()
        if (totalMinutes >= 24 * 60) totalMinutes -= 24 * 60
        val hour = totalMinutes / 60
        val minute = totalMinutes % 60
        val cal = (baseCal.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return PrayerTimeSlot(
            type = type,
            name = name,
            arabicName = arabicName,
            hour = hour,
            minute = minute,
            triggerTimeMillis = cal.timeInMillis
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private data class SunPosition(val declinationDeg: Double, val equationOfTimeHours: Double)

    private fun sunPosition(jd: Double): SunPosition {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqT = q / 15.0 - fixHour(ra)
        return SunPosition(decl, eqT)
    }

    private fun computeMidDay(jd: Double, longitude: Double, tzOffsetHours: Double): Double {
        val sp = sunPosition(jd)
        return fixHour(12.0 + tzOffsetHours - longitude / 15.0 - sp.equationOfTimeHours)
    }

    private fun computeDepressionTime(
        jd: Double,
        latitude: Double,
        longitude: Double,
        tzOffsetHours: Double,
        depressionAngleDeg: Double,
        isMorning: Boolean
    ): Double {
        val sp = sunPosition(jd)
        val noon = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - sp.equationOfTimeHours)
        val num = -sinDeg(depressionAngleDeg) - sinDeg(sp.declinationDeg) * sinDeg(latitude)
        val den = cosDeg(sp.declinationDeg) * cosDeg(latitude)
        val cosHa = (num / den).coerceIn(-1.0, 1.0)
        val haHours = acosDeg(cosHa) / 15.0
        return noon + if (isMorning) -haHours else haHours
    }

    private fun computeAsrTime(
        jd: Double,
        latitude: Double,
        longitude: Double,
        tzOffsetHours: Double,
        shadowFactor: Double
    ): Double {
        val sp = sunPosition(jd)
        val noon = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - sp.equationOfTimeHours)
        val altDeg = atanDeg(1.0 / (shadowFactor + tanDeg(abs(latitude - sp.declinationDeg))))
        val num = sinDeg(altDeg) - sinDeg(sp.declinationDeg) * sinDeg(latitude)
        val den = cosDeg(sp.declinationDeg) * cosDeg(latitude)
        val cosHa = (num / den).coerceIn(-1.0, 1.0)
        val haHours = acosDeg(cosHa) / 15.0
        return noon + haHours
    }

    private fun sinDeg(deg: Double): Double = sin(deg * PI / 180.0)
    private fun cosDeg(deg: Double): Double = cos(deg * PI / 180.0)
    private fun tanDeg(deg: Double): Double = tan(deg * PI / 180.0)
    private fun asinDeg(x: Double): Double = asin(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun acosDeg(x: Double): Double = acos(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun atanDeg(x: Double): Double = atan(x) * 180.0 / PI
    private fun atan2Deg(y: Double, x: Double): Double = atan2(y, x) * 180.0 / PI
    private fun fixAngle(a: Double): Double = ((a % 360.0) + 360.0) % 360.0
    private fun fixHour(h: Double): Double = ((h % 24.0) + 24.0) % 24.0
}
