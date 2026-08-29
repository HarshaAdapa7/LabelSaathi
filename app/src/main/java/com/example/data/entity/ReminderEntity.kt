package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ReminderItemType {
    MEDICATION,
    APPOINTMENT,
    CHECKUP,
    GENERAL
}

enum class ReminderStatus {
    SCHEDULED,
    COMPLETED,
    MISSED,
    SNOOZED,
    CANCELLED
}

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val itemType: String, // MEDICATION, APPOINTMENT, CHECKUP, GENERAL
    val targetItemId: Long = 0, // ID of Medication / Appointment / Checkup
    val title: String,
    val description: String,
    val scheduledTimestamp: Long, // Epoch ms when alarm will trigger
    val timeString: String, // e.g. "08:00" or "20:00"
    val dateString: String, // YYYY-MM-DD
    val frequency: String = "DAILY", // ONCE, DAILY, WEEKLY, INTERVAL
    val status: String = ReminderStatus.SCHEDULED.name,
    val completedAt: Long? = null,
    val snoozeUntil: Long? = null,
    val travelReminderOffsetMinutes: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
