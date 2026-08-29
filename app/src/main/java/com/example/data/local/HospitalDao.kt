package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HospitalDao {
    @Query("SELECT * FROM hospitals ORDER BY cachedTimestamp DESC")
    fun getAllCachedHospitals(): Flow<List<HospitalEntity>>

    @Query("SELECT * FROM hospitals WHERE id = :id LIMIT 1")
    suspend fun getHospitalById(id: String): HospitalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHospitals(hospitals: List<HospitalEntity>)

    @Query("DELETE FROM hospitals")
    suspend fun clearAll()
}
