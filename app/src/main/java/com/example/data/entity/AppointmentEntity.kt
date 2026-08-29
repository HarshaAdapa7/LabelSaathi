package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val doctorName: String,
    val specialty: String = "",
    val hospitalClinicName: String = "",
    val appointmentDate: String = "2026-09-01", // YYYY-MM-DD
    val appointmentTime: String = "10:00", // HH:mm
    val locationAddress: String = "",
    val doctorPhone: String = "",
    val notes: String = "",
    val patientName: String = "",
    val patientPhone: String = "",
    val patientLocation: String = "",
    val diseaseDescription: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED
    val travelTimeMinutes: Int = 30,
    val suggestedDepartureMinutesBefore: Int = 45, // Departure alert offset
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
