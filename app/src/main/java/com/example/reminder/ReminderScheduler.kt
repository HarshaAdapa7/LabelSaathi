package com.example.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.entity.ReminderEntity
import java.text.SimpleDateFormat
import java.util.*

class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleReminder(reminder: ReminderEntity) {
        val triggerTimeMs = reminder.scheduledTimestamp

        // Do not schedule if time is in the past by more than 1 minute unless it's within current minute
        val now = System.currentTimeMillis()
        if (triggerTimeMs < now - 60_000) {
            Log.d(TAG, "Skipping past reminder #${reminder.id} at $triggerTimeMs (now: $now)")
            return
        }

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_ITEM_TYPE, reminder.itemType)
            putExtra(EXTRA_TARGET_ID, reminder.targetItemId)
            putExtra(EXTRA_TITLE, reminder.title)
            putExtra(EXTRA_DESCRIPTION, reminder.description)
            putExtra(EXTRA_FREQUENCY, reminder.frequency)
            putExtra(EXTRA_SCHEDULED_TIME, triggerTimeMs)
        }

        val requestCode = (reminder.id % 100000).toInt()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMs,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMs,
                    pendingIntent
                )
            }
            Log.d(TAG, "Scheduled alarm for reminder #${reminder.id} at ${Date(triggerTimeMs)}")
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException scheduling exact alarm: ${e.message}")
            try {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMs,
                    pendingIntent
                )
            } catch (ex: Exception) {
                Log.e(TAG, "Failed fallback alarm: ${ex.message}")
            }
        }
    }

    fun cancelReminder(reminderId: Long) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val requestCode = (reminderId % 100000).toInt()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Log.d(TAG, "Cancelled alarm for reminder #$reminderId")
        } catch (e: Exception) {
            Log.e(TAG, "Error cancelling alarm: ${e.message}")
        }
    }

    companion object {
        private const val TAG = "ReminderScheduler"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_ITEM_TYPE = "extra_item_type"
        const val EXTRA_TARGET_ID = "extra_target_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_DESCRIPTION = "extra_description"
        const val EXTRA_FREQUENCY = "extra_frequency"
        const val EXTRA_SCHEDULED_TIME = "extra_scheduled_time"

        fun calculateTimestamp(dateString: String, timeString: String): Long {
            val dateTimeStr = "$dateString $timeString"
            val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            return try {
                val date = format.parse(dateTimeStr)
                date?.time ?: System.currentTimeMillis()
            } catch (e: Exception) {
                System.currentTimeMillis()
            }
        }

        fun getTodayDateString(): String {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return format.format(Date())
        }

        fun getNextDayDateString(daysOffset: Int): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, daysOffset)
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return format.format(cal.time)
        }

        fun getStartOfDayMs(dateString: String): Long {
            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            return try {
                format.parse("$dateString 00:00:00")?.time ?: System.currentTimeMillis()
            } catch (e: Exception) {
                System.currentTimeMillis()
            }
        }

        fun getEndOfDayMs(dateString: String): Long {
            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            return try {
                format.parse("$dateString 23:59:59")?.time ?: System.currentTimeMillis()
            } catch (e: Exception) {
                System.currentTimeMillis()
            }
        }
    }
}
