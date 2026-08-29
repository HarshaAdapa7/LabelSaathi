package com.example.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import com.example.data.entity.ReminderHistoryEntity
import com.example.data.entity.ReminderStatus
import com.example.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return

        val action = intent.action ?: return
        val reminderId = intent.getLongExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, -1L)
        val notificationId = intent.getIntExtra(ReminderNotificationHelper.EXTRA_NOTIFICATION_ID, 0)
        val title = intent.getStringExtra(ReminderNotificationHelper.EXTRA_REMINDER_TITLE) ?: "Healthcare Reminder"
        val itemType = intent.getStringExtra(ReminderNotificationHelper.EXTRA_REMINDER_TYPE) ?: "MEDICATION"

        Log.d(TAG, "Notification action received: $action for reminder #$reminderId")

        // Dismiss the active notification
        if (notificationId != 0) {
            ReminderNotificationHelper.dismissNotification(context, notificationId)
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(context)
                val reminderDao = db.reminderDao()
                val historyDao = db.reminderHistoryDao()

                when (action) {
                    ReminderNotificationHelper.ACTION_DONE -> {
                        val now = System.currentTimeMillis()
                        if (reminderId != -1L) {
                            reminderDao.updateStatus(reminderId, ReminderStatus.COMPLETED.name, now)
                        }
                        historyDao.insertHistory(
                            ReminderHistoryEntity(
                                reminderId = reminderId,
                                title = title,
                                itemType = itemType,
                                scheduledTime = now,
                                actionTaken = "COMPLETED",
                                actionTimestamp = now,
                                notes = "Acknowledged directly from notification"
                            )
                        )
                        CoroutineScope(Dispatchers.Main).launch {
                            Toast.makeText(context, "✅ Marked as Done: $title", Toast.LENGTH_SHORT).show()
                        }
                    }

                    ReminderNotificationHelper.ACTION_SNOOZE_10,
                    ReminderNotificationHelper.ACTION_SNOOZE_30,
                    ReminderNotificationHelper.ACTION_SNOOZE_60 -> {
                        val snoozeMinutes = when (action) {
                            ReminderNotificationHelper.ACTION_SNOOZE_10 -> 10
                            ReminderNotificationHelper.ACTION_SNOOZE_30 -> 30
                            else -> 60
                        }
                        val snoozeUntilMs = System.currentTimeMillis() + snoozeMinutes * 60 * 1000L

                        if (reminderId != -1L) {
                            reminderDao.snoozeReminder(reminderId, snoozeUntilMs)
                            val reminder = reminderDao.getReminderById(reminderId)
                            if (reminder != null) {
                                val scheduler = ReminderScheduler(context)
                                scheduler.scheduleReminder(reminder.copy(scheduledTimestamp = snoozeUntilMs))
                            }
                        }

                        historyDao.insertHistory(
                            ReminderHistoryEntity(
                                reminderId = reminderId,
                                title = title,
                                itemType = itemType,
                                scheduledTime = System.currentTimeMillis(),
                                actionTaken = "SNOOZED_${snoozeMinutes}M",
                                actionTimestamp = System.currentTimeMillis(),
                                notes = "Snoozed for $snoozeMinutes minutes"
                            )
                        )

                        CoroutineScope(Dispatchers.Main).launch {
                            Toast.makeText(context, "⏰ Snoozed for $snoozeMinutes minutes", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error handling notification action: ${e.message}", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "NotificationActionReceiver"
    }
}
