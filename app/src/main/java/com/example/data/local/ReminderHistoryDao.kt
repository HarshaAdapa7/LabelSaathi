package com.example.data.local

import androidx.room.*
import com.example.data.entity.ReminderHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderHistoryDao {
    @Query("SELECT * FROM reminder_history ORDER BY actionTimestamp DESC")
    fun getAllHistory(): Flow<List<ReminderHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: ReminderHistoryEntity): Long

    @Query("DELETE FROM reminder_history")
    suspend fun clearHistory()
}
