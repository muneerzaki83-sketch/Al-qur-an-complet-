package com.example.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.ReaderPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "prayer_alarm_channel"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_ARABIC = "extra_prayer_arabic"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val ACTION_PRAYER_ALARM = "com.example.ACTION_PRAYER_ALARM"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val prefs = ReaderPreferencesRepository(context).preferencesFlow.first()
                    PrayerAlarmScheduler.syncAllAlarms(context, prefs)
                } finally {
                    pendingResult.finish()
                }
            }
            return
        }

        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "Prayer Time"
        val prayerArabic = intent.getStringExtra(EXTRA_PRAYER_ARABIC) ?: ""
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME) ?: ""
        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 200)

        showPrayerNotification(context, prayerName, prayerArabic, prayerTime, notifId)

        // Reschedule daily alarms for tomorrow
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = ReaderPreferencesRepository(context).preferencesFlow.first()
                PrayerAlarmScheduler.syncAllAlarms(context, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showPrayerNotification(
        context: Context,
        prayerName: String,
        prayerArabic: String,
        prayerTime: String,
        notifId: Int
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Prayer Time Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alarms and reminders for daily prayer times"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 300, 500)
                setSound(
                    alarmSound,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
            }
            manager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (prayerArabic.isNotBlank()) {
            "$prayerName ($prayerArabic) • $prayerTime"
        } else {
            "$prayerName • $prayerTime"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText("Hayya 'alas-Salah — Time for $prayerName prayer")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setSound(alarmSound)
            .setVibrate(longArrayOf(0, 500, 300, 500))
            .setContentIntent(contentPendingIntent)
            .build()

        manager.notify(notifId, notification)
    }
}
