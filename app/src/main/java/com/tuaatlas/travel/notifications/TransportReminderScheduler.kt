package com.tuaatlas.travel.notifications

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.tuaatlas.travel.model.TransportEntry
import java.util.Calendar

object TransportReminderScheduler {

    fun scheduleReminder(context: Context, entry: TransportEntry, year: Int, monthZeroBased: Int = Calendar.MAY): Boolean {
        if (!entry.reminderEnabled) return false

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        TransportReminderReceiver.ensureChannel(manager)

        val timeParts = entry.departureTime.split(":")
        val hour = timeParts.getOrNull(0)?.toIntOrNull() ?: 9
        val minute = timeParts.getOrNull(1)?.toIntOrNull() ?: 0

        val triggerCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, entry.dayOfMonth)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            add(Calendar.MINUTE, -entry.reminderLead.minutesBefore)
        }

        val triggerAtMillis = if (triggerCal.timeInMillis <= System.currentTimeMillis()) {
            System.currentTimeMillis() + 60_000L
        } else {
            triggerCal.timeInMillis
        }

        val requestCode = entry.id.hashCode()
        val intent = Intent(context, TransportReminderReceiver::class.java).apply {
            putExtra(TransportReminderReceiver.EXTRA_TITLE, "${entry.mode.label} · ${entry.routeTitle}")
            putExtra(
                TransportReminderReceiver.EXTRA_MESSAGE,
                "Kalkış ${entry.departureTime} (${entry.reminderLead.label}). ${entry.notes}".trim()
            )
            putExtra(TransportReminderReceiver.EXTRA_NOTIFICATION_ID, requestCode)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
            true
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            true
        }
    }

    fun cancelReminder(context: Context, entryId: String) {
        val intent = Intent(context, TransportReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            entryId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(pendingIntent)
        }
    }
}
