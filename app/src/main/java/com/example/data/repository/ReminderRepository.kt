package com.example.data.repository

import com.example.data.entity.ReminderEntity
import com.example.data.entity.ReminderHistoryEntity
import com.example.data.local.ReminderDao
import com.example.data.local.ReminderHistoryDao
import com.example.reminder.ReminderScheduler
import kotlinx.coroutines.flow.Flow

class ReminderRepository(
    private val reminderDao: ReminderDao,
    private val historyDao: ReminderHistoryDao,
    private val scheduler: ReminderScheduler
) {

    fun getTodayReminders(startMs: Long, endMs: Long): Flow<List<ReminderEntity>> =
        reminderDao.getTodayReminders(startMs, endMs)

    fun getUpcomingReminders(nowMs: Long): Flow<List<ReminderEntity>> =
        reminderDao.getUpcomingReminders(nowMs)

    val allReminders: Flow<List<ReminderEntity>> = reminderDao.getAllReminders()

    val reminderHistory: Flow<List<ReminderHistoryEntity>> = historyDao.getAllHistory()

    suspend fun getReminderById(id: Long): ReminderEntity? = reminderDao.getReminderById(id)

    suspend fun insertReminder(reminder: ReminderEntity): Long {
        val id = reminderDao.insertReminder(reminder)
        scheduler.scheduleReminder(reminder.copy(id = id))
        return id
    }

    suspend fun updateReminder(reminder: ReminderEntity) {
        reminderDao.updateReminder(reminder)
        scheduler.scheduleReminder(reminder)
    }

    suspend fun deleteReminder(reminder: ReminderEntity) {
        scheduler.cancelReminder(reminder.id)
        reminderDao.deleteReminder(reminder)
    }

    suspend fun deleteReminderById(id: Long) {
        scheduler.cancelReminder(id)
        reminderDao.deleteReminderById(id)
    }

    suspend fun markCompleted(id: Long) {
        val now = System.currentTimeMillis()
        reminderDao.updateStatus(id, "COMPLETED", now)
    }

    suspend fun snooze(id: Long, minutes: Int) {
        val snoozeUntilMs = System.currentTimeMillis() + minutes * 60 * 1000L
        reminderDao.snoozeReminder(id, snoozeUntilMs)
        val rem = reminderDao.getReminderById(id)
        if (rem != null) {
            scheduler.scheduleReminder(rem.copy(scheduledTimestamp = snoozeUntilMs))
        }
    }

    suspend fun cancel(id: Long) {
        scheduler.cancelReminder(id)
        reminderDao.updateStatus(id, "CANCELLED")
    }
}
