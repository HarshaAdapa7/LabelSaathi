package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicineName: String,
    val dosage: String,
    val frequency: String, // DAILY, TWICE_DAILY, THRICE_DAILY, WEEKLY, AS_NEEDED, CUSTOM
    val timeString: String, // e.g. "08:00" or "08:00,20:00"
    val startDate: String, // YYYY-MM-DD
    val endDate: String, // YYYY-MM-DD or empty
    val notes: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
