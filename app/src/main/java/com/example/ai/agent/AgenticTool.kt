package com.example.ai.agent

import com.example.data.model.AppLanguage

enum class AgenticToolType(
    val toolName: String,
    val description: String,
    val category: String
) {
    SCHEDULE_DOCTOR_APPOINTMENT(
        "schedule_doctor_appointment",
        "Schedules an appointment with a doctor/hospital and sets exact alarm & departure notifications",
        "Appointments"
    ),
    GET_UPCOMING_APPOINTMENTS(
        "get_upcoming_appointments",
        "Fetches all scheduled upcoming doctor appointments and consultations",
        "Appointments"
    ),
    CANCEL_APPOINTMENT(
        "cancel_appointment",
        "Cancels or deletes a doctor appointment",
        "Appointments"
    ),
    ADD_MEDICATION_REMINDER(
        "add_medication_reminder",
        "Adds a new medicine with dosage, timings, frequency and sets automated alarms",
        "Medication"
    ),
    GET_ACTIVE_MEDICATIONS(
        "get_active_medications",
        "Fetches active medications, doses, timings, and schedules",
        "Medication"
    ),
    MARK_MEDICATION_TAKEN(
        "mark_medication_taken",
        "Marks a medicine dose as taken/completed in adherence history",
        "Medication"
    ),
    SNOOZE_MEDICATION_REMINDER(
        "snooze_medication_reminder",
        "Snoozes an active medication reminder alarm for specified minutes",
        "Medication"
    ),
    DELETE_MEDICATION(
        "delete_medication",
        "Deletes a medication entry and cancels its scheduled alarms",
        "Medication"
    ),
    SCHEDULE_HEALTH_CHECKUP(
        "schedule_health_checkup",
        "Schedules diagnostic health checkups, blood tests, scans with lead reminders",
        "Checkups"
    ),
    GET_SCHEDULED_CHECKUPS(
        "get_scheduled_checkups",
        "Fetches scheduled preventive checkups and lab investigations",
        "Checkups"
    ),
    DELETE_CHECKUP(
        "delete_checkup",
        "Deletes a health checkup schedule and cancels its reminders",
        "Checkups"
    ),
    FIND_NEAREST_HOSPITALS(
        "find_nearest_hospitals",
        "Finds nearby hospitals, clinics, government healthcare centers, emergency rooms with GPS distances",
        "Hospital Navigation"
    ),
    NAVIGATE_TO_HOSPITAL(
        "navigate_to_hospital",
        "Calculates route, estimated travel time and starts turn-by-turn map navigation to a hospital",
        "Hospital Navigation"
    ),
    CALL_HOSPITAL_OR_DOCTOR(
        "call_hospital_or_doctor",
        "Initiates a phone call or opens dialer for hospital helpline or doctor",
        "Communication"
    ),
    TRIGGER_EMERGENCY_SOS(
        "trigger_emergency_sos",
        "Triggers emergency 108 ambulance dispatch, GPS SMS broadcast to emergency contact and opens emergency protocol",
        "Emergency"
    ),
    CALL_108_AMBULANCE(
        "call_108_ambulance",
        "Directly dials national 108 emergency ambulance helpline",
        "Emergency"
    ),
    QUERY_MEDICAL_REPORTS(
        "query_medical_reports",
        "Queries on-device vault & cloud medical records, lab findings (Sugar, HbA1c, Cholesterol, ECG, Blood Group, Doctor Advice)",
        "Medical Records"
    ),
    GET_PATIENT_HEALTH_SUMMARY(
        "get_patient_health_summary",
        "Retrieves consolidated patient health record, active diagnoses, allergies, and SIM information",
        "Medical Records"
    ),
    SYNC_REPORTS_TO_CLOUD(
        "sync_reports_to_cloud",
        "Synchronizes local on-device encrypted medical records with MongoDB Atlas / Cloud vault",
        "Medical Records"
    ),
    SWITCH_ACTIVE_SIM(
        "switch_active_sim",
        "Switches active SIM card slot (SIM 1 or SIM 2) for emergency SMS and phone calls",
        "Device"
    ),
    UPDATE_PATIENT_PROFILE(
        "update_patient_profile",
        "Updates patient name, age, gender, blood group, or emergency contact",
        "Profile"
    ),
    CHANGE_APP_LANGUAGE(
        "change_app_language",
        "Switches application interface language to English, Telugu, or Hindi",
        "Settings"
    ),
    SET_SEARCH_RADIUS(
        "set_search_radius",
        "Sets hospital search radius in kilometers (e.g. 5km, 10km, 25km, 50km)",
        "Settings"
    ),
    OPEN_APP_SCREEN(
        "open_app_screen",
        "Navigates to specific app view (Home, Hospitals, Map, Medication, Reminders, Reports, Profile, Settings, Emergency)",
        "Navigation"
    ),
    AUTO_BOOK_APPOINTMENT(
        "auto_book_appointment",
        "Automatically identifies nearest doctor or specific doctor from MongoDB, retrieves profile data, and executes an automated appointment booking",
        "Automation"
    ),
    GENERAL_HEALTH_CONSULTATION(
        "general_health_consultation",
        "Provides non-diagnostic health guidance, symptom triage, first aid instructions, and hospital recommendations",
        "Consultation"
    );

    companion object {
        fun fromName(name: String): AgenticToolType {
            return entries.find { it.toolName.equals(name, ignoreCase = true) }
                ?: entries.find { it.name.equals(name, ignoreCase = true) }
                ?: GENERAL_HEALTH_CONSULTATION
        }
    }
}

data class AgenticToolCall(
    val toolType: AgenticToolType,
    val arguments: Map<String, String>,
    val confidence: Float = 0.95f,
    val rawQuery: String = "",
    val detectedLanguage: AppLanguage = AppLanguage.ENGLISH
)

data class ToolExecutionResult(
    val success: Boolean,
    val toolType: AgenticToolType,
    val title: String,
    val details: String,
    val executedParams: Map<String, String> = emptyMap(),
    val resultData: Any? = null,
    val spokenFeedback: String = "",
    val targetScreenHint: String? = null
)
