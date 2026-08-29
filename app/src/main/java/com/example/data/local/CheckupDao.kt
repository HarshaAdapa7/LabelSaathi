package com.example.data.local

import androidx.room.*
import com.example.data.entity.CheckupEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CheckupDao {
    @Query("SELECT * FROM checkups WHERE isCompleted = 0 ORDER BY checkupDate ASC, checkupTime ASC")
    fun getUpcomingCheckups(): Flow<List<CheckupEntity>>

    @Query("SELECT * FROM checkups ORDER BY checkupDate DESC, checkupTime DESC")
    fun getAllCheckups(): Flow<List<CheckupEntity>>

    @Query("SELECT * FROM checkups ORDER BY checkupDate DESC, checkupTime DESC")
    suspend fun getAllCheckupsOnce(): List<CheckupEntity>

    @Query("SELECT * FROM checkups WHERE id = :id")
    suspend fun getCheckupById(id: Long): CheckupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckup(checkup: CheckupEntity): Long

    @Update
    suspend fun updateCheckup(checkup: CheckupEntity)

    @Delete
    suspend fun deleteCheckup(checkup: CheckupEntity)

    @Query("DELETE FROM checkups WHERE id = :id")
    suspend fun deleteCheckupById(id: Long)

    @Query("DELETE FROM checkups")
    suspend fun clearAll()
}
