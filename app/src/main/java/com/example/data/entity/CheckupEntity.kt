package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "checkups")
data class CheckupEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val checkupType: String, // e.g. "General Checkup", "Blood Pressure", "Diabetes / Blood Sugar", "Dental", "Cardiology"
    val doctorName: String = "",
    val hospitalClinicName: String = "",
    val checkupDate: String, // YYYY-MM-DD
    val checkupTime: String, // HH:mm
    val intervalsConfig: String = "30d,7d,1d,1h", // Configured reminder lead times
    val notes: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
