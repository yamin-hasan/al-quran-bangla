package com.alquran.bangla.apple.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.alquran.bangla.apple.data.PrefsManager
import com.alquran.bangla.apple.utils.PrayerTimeHelper
import java.util.*

object AdhanAlarmScheduler {

    fun scheduleAll(context: Context) {
        val prefs = PrefsManager(context)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prayers = PrayerTimeHelper.calculate(prefs.latitude, prefs.longitude, prefs.madhab)
        val now = System.currentTimeMillis()

        val items = listOf(
            Triple("fajr", 101, prayers.fajr.time),
            Triple("zuhr", 102, prayers.zuhr.time),
            Triple("asr", 103, prayers.asr.time),
            Triple("maghrib", 104, prayers.maghrib.time),
            Triple("isha", 105, prayers.isha.time)
        )

        for ((key, code, timeMs) in items) {
            val intent = Intent(context, AdhanReceiver::class.java).apply {
                putExtra("prayer_key", key)
            }
            val pi = PendingIntent.getBroadcast(
                context, code, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.cancel(pi)

            if (!prefs.isPrayerAdhanEnabled(key)) continue
            val triggerAt = if (timeMs > now) timeMs else timeMs + 24 * 60 * 60 * 1000L

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                } else {
                    am.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pi)
                }
            } catch (_: SecurityException) {
                am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        }
    }
}
