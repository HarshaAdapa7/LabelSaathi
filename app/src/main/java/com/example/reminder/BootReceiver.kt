package com.example.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        Log.d(TAG, "BootReceiver received action: $action")

        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getInstance(context)
                    val reminderDao = db.reminderDao()
                    val activeReminders = reminderDao.getAllActiveScheduledReminders()
                    val scheduler = ReminderScheduler(context)

                    val now = System.currentTimeMillis()
                    var scheduledCount = 0

                    for (reminder in activeReminders) {
                        // If reminder is in the future or within current 10 minutes
                        if (reminder.scheduledTimestamp >= now - 10 * 60 * 1000L) {
                            scheduler.scheduleReminder(reminder)
                            scheduledCount++
                        }
                    }

                    Log.d(TAG, "Successfully re-registered $scheduledCount active reminders after boot/time change.")
                } catch (e: Exception) {
                    Log.e(TAG, "Error restoring alarms on boot: ${e.message}", e)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        private const val TAG = "BootReceiver"
    }
}
