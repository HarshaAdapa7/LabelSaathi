package com.example.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.entity.ReminderEntity
import com.example.data.entity.ReminderHistoryEntity
import com.example.data.entity.ReminderStatus
import com.example.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return

        val reminderId = intent.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1L)
        val itemType = intent.getStringExtra(ReminderScheduler.EXTRA_ITEM_TYPE) ?: "GENERAL"
        val targetId = intent.getLongExtra(ReminderScheduler.EXTRA_TARGET_ID, 0L)
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Healthcare Reminder"
        val description = intent.getStringExtra(ReminderScheduler.EXTRA_DESCRIPTION) ?: "Time for your scheduled healthcare task."
        val frequency = intent.getStringExtra(ReminderScheduler.EXTRA_FREQUENCY) ?: "ONCE"
        val scheduledTime = intent.getLongExtra(ReminderScheduler.EXTRA_SCHEDULED_TIME, System.currentTimeMillis())

        Log.d(TAG, "Alarm received for reminder #$reminderId: $title")

        val dummyReminder = ReminderEntity(
            id = reminderId,
            itemType = itemType,
            targetItemId = targetId,
            title = title,
            description = description,
            scheduledTimestamp = scheduledTime,
            timeString = "",
            dateString = "",
            frequency = frequency
        )

        // Show rich notification with action buttons
        ReminderNotificationHelper.showReminderNotification(context, dummyReminder)

        // Async Room update & Recurring logic
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(context)
                val reminderDao = db.reminderDao()
                val historyDao = db.reminderHistoryDao()

                val reminder = reminderDao.getReminderById(reminderId)
                if (reminder != null) {
                    // Record trigger in history as delivered/active
                    historyDao.insertHistory(
                        ReminderHistoryEntity(
                            reminderId = reminder.id,
                            title = reminder.title,
                            itemType = reminder.itemType,
                            scheduledTime = reminder.scheduledTimestamp,
                            actionTaken = "TRIGGERED"
                        )
                    )

                    // If daily medication, schedule next occurrence 24 hours later if still within end date
                    if (reminder.frequency == "DAILY" && reminder.itemType == "MEDICATION") {
                        val nextScheduledMs = reminder.scheduledTimestamp + 24 * 60 * 60 * 1000L
                        val nextDateStr = ReminderScheduler.getNextDayDateString(1)
                        
                        // Check if medication has an end date
                        val medDao = db.medicationDao()
                        val med = medDao.getMedicationById(reminder.targetItemId)
                        val isWithinEndDate = med?.endDate?.isBlank() != false || nextDateStr <= (med.endDate)

                        if (isWithinEndDate) {
                            val nextReminder = reminder.copy(
                                id = 0, // Auto-generate next ID
                                scheduledTimestamp = nextScheduledMs,
                                dateString = nextDateStr,
                                status = ReminderStatus.SCHEDULED.name,
                                completedAt = null,
                                snoozeUntil = null
                            )
                            val nextId = reminderDao.insertReminder(nextReminder)
                            val scheduler = ReminderScheduler(context)
                            scheduler.scheduleReminder(nextReminder.copy(id = nextId))
                            Log.d(TAG, "Scheduled next daily occurrence #$nextId for ${med?.medicineName}")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error processing alarm receiver async: ${e.message}", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "AlarmReceiver"
    }
}
