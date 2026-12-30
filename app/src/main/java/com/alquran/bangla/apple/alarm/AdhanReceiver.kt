package com.alquran.bangla.apple.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.alquran.bangla.apple.R
import com.alquran.bangla.apple.ui.MainActivity

class AdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val key = intent.getStringExtra("prayer_key") ?: "fajr"
        val channelId = "adhan_channel_v1"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Adhan Alerts", NotificationManager.IMPORTANCE_HIGH)
            nm.createNotificationChannel(channel)
        }

        val prayerLabel = when (key) {
            "fajr" -> context.getString(R.string.prayer_fajr)
            "zuhr" -> context.getString(R.string.prayer_zuhr)
            "asr" -> context.getString(R.string.prayer_asr)
            "maghrib" -> context.getString(R.string.prayer_maghrib)
            else -> context.getString(R.string.prayer_isha)
        }

        val openIntent = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(context, 0, openIntent, PendingIntent.FLAG_IMMUTABLE)

        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle(prayerLabel)
            .setContentText(context.getString(R.string.app_name))
            .setSound(soundUri)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        nm.notify(key.hashCode(), notif)
        AdhanAlarmScheduler.scheduleAll(context)
    }
}
