package com.example.ai

import com.example.data.entity.ReminderItemType

enum class IntentType {
    CREATE_MEDICATION,
    CREATE_APPOINTMENT,
    CREATE_CHECKUP,
    LIST_REMINDERS,
    SNOOZE_REMINDER,
    CANCEL_REMINDER,
    ASK_MISSING_INFO,
    SAFETY_ALERT,
    FIRST_AID_INFO,
    GENERAL_HELP
}

data class StructuredAIOutput(
    val intent: IntentType,
    val reminderType: ReminderItemType? = null,
    val medicineName: String? = null,
    val dosage: String? = null,
    val time: String? = null, // HH:mm format, e.g. "20:00"
    val frequency: String? = "DAILY", // DAILY, TWICE_DAILY, WEEKLY, ONCE
    val startDate: String? = null, // YYYY-MM-DD
    val endDate: String? = null, // YYYY-MM-DD
    val durationDays: Int? = null,
    val doctorName: String? = null,
    val hospitalName: String? = null,
    val appointmentDate: String? = null, // YYYY-MM-DD
    val appointmentTime: String? = null, // HH:mm
    val checkupType: String? = null,
    val checkupDate: String? = null, // YYYY-MM-DD
    val checkupTime: String? = null, // HH:mm
    val intervalsConfig: String? = "30d,7d,1d,1h",
    val missingFields: List<String> = emptyList(),
    val needsConfirmation: Boolean = false,
    val conversationalResponse: String = "",
    val rawJson: String = ""
)
