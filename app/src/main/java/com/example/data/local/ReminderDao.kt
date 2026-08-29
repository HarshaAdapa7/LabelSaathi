package com.example.data.local

import androidx.room.*
import com.example.data.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE scheduledTimestamp BETWEEN :startMs AND :endMs ORDER BY scheduledTimestamp ASC")
    fun getTodayReminders(startMs: Long, endMs: Long): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE status = 'SCHEDULED' AND scheduledTimestamp >= :nowMs ORDER BY scheduledTimestamp ASC")
    fun getUpcomingReminders(nowMs: Long): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY scheduledTimestamp DESC")
    fun getAllReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE status = 'SCHEDULED'")
    suspend fun getAllActiveScheduledReminders(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminderById(id: Long): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE itemType = :itemType AND targetItemId = :targetId")
    suspend fun getRemindersByTarget(itemType: String, targetId: Long): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<ReminderEntity>): List<Long>

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)

    @Query("DELETE FROM reminders WHERE itemType = :itemType AND targetItemId = :targetId")
    suspend fun deleteRemindersByTarget(itemType: String, targetId: Long)

    @Query("UPDATE reminders SET status = :status, completedAt = :completedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, completedAt: Long? = null)

    @Query("UPDATE reminders SET status = 'SNOOZED', snoozeUntil = :snoozeUntil, scheduledTimestamp = :snoozeUntil WHERE id = :id")
    suspend fun snoozeReminder(id: Long, snoozeUntil: Long)

    @Query("DELETE FROM reminders")
    suspend fun clearAll()
}
