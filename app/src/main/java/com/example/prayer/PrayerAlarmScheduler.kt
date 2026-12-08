package com.example.prayer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.ReaderPreferences
import java.util.Calendar

object PrayerAlarmScheduler {

    fun syncAllAlarms(context: Context, prefs: ReaderPreferences) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val method = runCatching {
            CalculationMethod.valueOf(prefs.calculationMethod)
        }.getOrDefault(CalculationMethod.MWL)

        val now = System.currentTimeMillis()
        val today = Calendar.getInstance()
        val tomorrow = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }

        val todaySchedule = PrayerTimesCalculator.computeForDate(
            latitude = prefs.prayerLatitude,
            longitude = prefs.prayerLongitude,
            method = method,
            hanafiAsr = prefs.hanafiAsr,
            calendar = today,
            nowMillis = now
        )
        val tomorrowSchedule = PrayerTimesCalculator.computeForDate(
            latitude = prefs.prayerLatitude,
            longitude = prefs.prayerLongitude,
            method = method,
            hanafiAsr = prefs.hanafiAsr,
            calendar = tomorrow,
            nowMillis = now
        )

        val enabledMap = mapOf(
            PrayerType.FAJR to prefs.alarmFajr,
            PrayerType.DHUHR to prefs.alarmDhuhr,
            PrayerType.ASR to prefs.alarmAsr,
            PrayerType.MAGHRIB to prefs.alarmMaghrib,
            PrayerType.ISHA to prefs.alarmIsha
        )

        val offsetMillis = prefs.alarmOffsetMinutes * 60_000L

        for (prayerType in PrayerType.entries) {
            val isEnabled = enabledMap[prayerType] == true
            val pendingIntent = buildPendingIntent(
                context = context,
                prayerType = prayerType,
                formattedTime = ""
            )

            if (!isEnabled) {
                alarmManager.cancel(pendingIntent)
                continue
            }

            val todaySlot = todaySchedule.slots.firstOrNull { it.type == prayerType }
            val tomorrowSlot = tomorrowSchedule.slots.firstOrNull { it.type == prayerType }

            val targetSlot = when {
                todaySlot != null && (todaySlot.triggerTimeMillis - offsetMillis) > now -> todaySlot
                tomorrowSlot != null -> tomorrowSlot
                else -> continue
            }

            val triggerAt = targetSlot.triggerTimeMillis - offsetMillis
            val activeIntent = buildPendingIntent(
                context = context,
                prayerType = prayerType,
                formattedTime = targetSlot.formatted12h()
            )

            scheduleExactOrInexact(alarmManager, triggerAt, activeIntent)
        }
    }

    fun triggerTestAlarm(context: Context, delaySeconds: Int = 3) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_PRAYER_ALARM
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_NAME, "Prayer Alarm Test")
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_ARABIC, "أذان")
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_TIME, "Active")
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, 999)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            999,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrInexact(alarmManager, System.currentTimeMillis() + delaySeconds * 1000L, pi)
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    private fun scheduleExactOrInexact(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun buildPendingIntent(
        context: Context,
        prayerType: PrayerType,
        formattedTime: String
    ): PendingIntent {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = PrayerAlarmReceiver.ACTION_PRAYER_ALARM
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_NAME, prayerType.displayName)
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_ARABIC, prayerType.arabicName)
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_TIME, formattedTime)
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, prayerType.requestCode)
        }
        return PendingIntent.getBroadcast(
            context,
            prayerType.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
