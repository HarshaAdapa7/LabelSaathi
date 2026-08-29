package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminder_history")
data class ReminderHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val reminderId: Long,
    val title: String,
    val itemType: String,
    val scheduledTime: Long,
    val actionTaken: String, // COMPLETED, SNOOZED, MISSED, DISMISSED
    val actionTimestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)
