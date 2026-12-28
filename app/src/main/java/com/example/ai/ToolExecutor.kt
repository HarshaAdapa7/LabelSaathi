package com.example.ai

import android.content.Context
import android.util.Log
import com.example.data.entity.*
import com.example.data.local.AppDatabase
import com.example.reminder.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class ToolExecutor(
    private val context: Context,
    private val db: AppDatabase,
    private val scheduler: ReminderScheduler
) {

    private val medDao = db.medicationDao()
    private val apptDao = db.appointmentDao()
    private val checkupDao = db.checkupDao()
    private val reminderDao = db.reminderDao()
    private val historyDao = db.reminderHistoryDao()

    suspend fun createMedicationFromProposal(proposal: StructuredAIOutput): Long = withContext(Dispatchers.IO) {
        val medName = proposal.medicineName ?: "Medicine"
        val dosage = proposal.dosage ?: "1 dose"
        val time = proposal.time ?: "08:00"
        val freq = proposal.frequency ?: "DAILY"
        val start = proposal.startDate ?: ReminderScheduler.getTodayDateString()
        val end = proposal.endDate ?: ReminderScheduler.getNextDayDateString(proposal.durationDays ?: 30)

        val medication = MedicationEntity(
            medicineName = medName,
            dosage = dosage,
            frequency = freq,
            timeString = time,
            startDate = start,
            endDate = end,
            notes = "Scheduled via Healthcare AI Agent"
        )
        val medId = medDao.insertMedication(medication)

        // Schedule first reminder
        val scheduledMs = ReminderScheduler.calculateTimestamp(start, time)
        val reminder = ReminderEntity(
            itemType = ReminderItemType.MEDICATION.name,
            targetItemId = medId,
            title = "$medName ($dosage)",
            description = "Time to take your scheduled dose: $dosage of $medName.",
            scheduledTimestamp = scheduledMs,
            timeString = time,
            dateString = start,
            frequency = freq
        )
        val reminderId = reminderDao.insertReminder(reminder)
        scheduler.scheduleReminder(reminder.copy(id = reminderId))

        historyDao.insertHistory(
            ReminderHistoryEntity(
                reminderId = reminderId,
                title = "$medName ($dosage)",
                itemType = ReminderItemType.MEDICATION.name,
                scheduledTime = scheduledMs,
                actionTaken = "CREATED",
                notes = "Scheduled for $time ($freq)"
            )
        )

        Log.d(TAG, "Created medication #$medId and reminder #$reminderId")
        medId
    }

    suspend fun createAppointmentFromProposal(proposal: StructuredAIOutput): Long = withContext(Dispatchers.IO) {
        val docName = proposal.doctorName ?: "Doctor"
        val hospName = proposal.hospitalName ?: ""
        val date = proposal.appointmentDate ?: proposal.startDate ?: ReminderScheduler.getNextDayDateString(1)
        val time = proposal.appointmentTime ?: proposal.time ?: "10:00"

        val appointment = AppointmentEntity(
            doctorName = docName,
            hospitalClinicName = hospName,
            appointmentDate = date,
            appointmentTime = time,
            notes = "Created via Healthcare AI Agent",
            patientName = "Patient",
            patientPhone = "9876543210",
            patientLocation = "Current Location",
            diseaseDescription = proposal.conversationalResponse ?: "General Consultation",
            status = "PENDING",
            suggestedDepartureMinutesBefore = 45
        )
        val apptId = apptDao.insertAppointment(appointment)
        db.notificationDao().insertNotification(
            NotificationEntity(
                title = "AI Appointment Request",
                message = "Requested appointment with Dr. $docName at $hospName for $date ($time)."
            )
        )

        val apptTimestamp = ReminderScheduler.calculateTimestamp(date, time)

        // 1. Exact Appointment Reminder
        val mainReminder = ReminderEntity(
            itemType = ReminderItemType.APPOINTMENT.name,
            targetItemId = apptId,
            title = "Doctor Appointment: $docName",
            description = "You have an appointment with $docName${if (hospName.isNotBlank()) " at $hospName" else ""} at $time.",
            scheduledTimestamp = apptTimestamp,
            timeString = time,
            dateString = date,
            frequency = "ONCE"
        )
        val mainRemId = reminderDao.insertReminder(mainReminder)
        scheduler.scheduleReminder(mainReminder.copy(id = mainRemId))

        // 2. 1-Hour Prior / Departure Reminder
        val departureOffsetMs = 45 * 60 * 1000L
        val departureTimeMs = apptTimestamp - departureOffsetMs
        if (departureTimeMs > System.currentTimeMillis()) {
            val depReminder = ReminderEntity(
                itemType = ReminderItemType.APPOINTMENT.name,
                targetItemId = apptId,
                title = "🚗 Suggested Departure for $docName",
                description = "Plan to leave in 10 minutes to reach $hospName for your $time appointment.",
                scheduledTimestamp = departureTimeMs,
                timeString = time,
                dateString = date,
                frequency = "ONCE",
                travelReminderOffsetMinutes = 45
            )
            val depRemId = reminderDao.insertReminder(depReminder)
            scheduler.scheduleReminder(depReminder.copy(id = depRemId))
        }

        historyDao.insertHistory(
            ReminderHistoryEntity(
                reminderId = mainRemId,
                title = "Doctor Appointment: $docName",
                itemType = ReminderItemType.APPOINTMENT.name,
                scheduledTime = apptTimestamp,
                actionTaken = "CREATED",
                notes = "Scheduled on $date at $time"
            )
        )

        Log.d(TAG, "Created appointment #$apptId and reminder #$mainRemId")
        apptId
    }

    suspend fun createCheckupFromProposal(proposal: StructuredAIOutput): Long = withContext(Dispatchers.IO) {
        val checkupType = proposal.checkupType ?: "Health Checkup"
        val date = proposal.checkupDate ?: proposal.startDate ?: ReminderScheduler.getNextDayDateString(14)
        val time = proposal.checkupTime ?: proposal.time ?: "11:00"
        val intervals = proposal.intervalsConfig ?: "30d,7d,1d,1h"

        val checkup = CheckupEntity(
            checkupType = checkupType,
            checkupDate = date,
            checkupTime = time,
            intervalsConfig = intervals,
            notes = "Created via Healthcare AI Agent"
        )
        val checkupId = checkupDao.insertCheckup(checkup)

        val checkupTimestamp = ReminderScheduler.calculateTimestamp(date, time)

        // Main Checkup Day Reminder
        val mainReminder = ReminderEntity(
            itemType = ReminderItemType.CHECKUP.name,
            targetItemId = checkupId,
            title = "🩺 $checkupType Reminder",
            description = "Your scheduled $checkupType is today at $time.",
            scheduledTimestamp = checkupTimestamp,
            timeString = time,
            dateString = date,
            frequency = "ONCE"
        )
        val mainId = reminderDao.insertReminder(mainReminder)
        scheduler.scheduleReminder(mainReminder.copy(id = mainId))

        // 1-Day Before Alert
        val oneDayBeforeMs = checkupTimestamp - (24 * 60 * 60 * 1000L)
        if (oneDayBeforeMs > System.currentTimeMillis()) {
            val leadReminder = ReminderEntity(
                itemType = ReminderItemType.CHECKUP.name,
                targetItemId = checkupId,
                title = "🔔 Upcoming Checkup Tomorrow: $checkupType",
                description = "Friendly reminder: You have a scheduled $checkupType tomorrow at $time.",
                scheduledTimestamp = oneDayBeforeMs,
                timeString = time,
                dateString = date,
                frequency = "INTERVAL"
            )
            val leadId = reminderDao.insertReminder(leadReminder)
            scheduler.scheduleReminder(leadReminder.copy(id = leadId))
        }

        historyDao.insertHistory(
            ReminderHistoryEntity(
                reminderId = mainId,
                title = checkupType,
                itemType = ReminderItemType.CHECKUP.name,
                scheduledTime = checkupTimestamp,
                actionTaken = "CREATED",
                notes = "Scheduled for $date at $time"
            )
        )

        Log.d(TAG, "Created checkup #$checkupId and reminder #$mainId")
        checkupId
    }

    suspend fun markReminderCompleted(reminderId: Long): Unit = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        reminderDao.updateStatus(reminderId, ReminderStatus.COMPLETED.name, now)
        val rem = reminderDao.getReminderById(reminderId)
        if (rem != null) {
            historyDao.insertHistory(
                ReminderHistoryEntity(
                    reminderId = reminderId,
                    title = rem.title,
                    itemType = rem.itemType,
                    scheduledTime = rem.scheduledTimestamp,
                    actionTaken = "COMPLETED",
                    actionTimestamp = now,
                    notes = "Marked as Done in App"
                )
            )
        }
    }

    suspend fun snoozeReminder(reminderId: Long, minutes: Int): Unit = withContext(Dispatchers.IO) {
        val snoozeUntilMs = System.currentTimeMillis() + minutes * 60 * 1000L
        reminderDao.snoozeReminder(reminderId, snoozeUntilMs)
        val rem = reminderDao.getReminderById(reminderId)
        if (rem != null) {
            scheduler.scheduleReminder(rem.copy(scheduledTimestamp = snoozeUntilMs))
            historyDao.insertHistory(
                ReminderHistoryEntity(
                    reminderId = reminderId,
                    title = rem.title,
                    itemType = rem.itemType,
                    scheduledTime = rem.scheduledTimestamp,
                    actionTaken = "SNOOZED_${minutes}M",
                    actionTimestamp = System.currentTimeMillis(),
                    notes = "Snoozed for $minutes minutes"
                )
            )
        }
    }

    suspend fun cancelReminder(reminderId: Long): Unit = withContext(Dispatchers.IO) {
        scheduler.cancelReminder(reminderId)
        reminderDao.updateStatus(reminderId, ReminderStatus.CANCELLED.name)
    }

    suspend fun deleteMedication(medicationId: Long): Unit = withContext(Dispatchers.IO) {
        val reminders = reminderDao.getRemindersByTarget(ReminderItemType.MEDICATION.name, medicationId)
        for (r in reminders) {
            scheduler.cancelReminder(r.id)
        }
        reminderDao.deleteRemindersByTarget(ReminderItemType.MEDICATION.name, medicationId)
        medDao.deleteMedicationById(medicationId)
    }

    suspend fun deleteAppointment(appointmentId: Long): Unit = withContext(Dispatchers.IO) {
        val reminders = reminderDao.getRemindersByTarget(ReminderItemType.APPOINTMENT.name, appointmentId)
        for (r in reminders) {
            scheduler.cancelReminder(r.id)
        }
        reminderDao.deleteRemindersByTarget(ReminderItemType.APPOINTMENT.name, appointmentId)
        apptDao.deleteAppointmentById(appointmentId)
    }

    suspend fun deleteCheckup(checkupId: Long): Unit = withContext(Dispatchers.IO) {
        val reminders = reminderDao.getRemindersByTarget(ReminderItemType.CHECKUP.name, checkupId)
        for (r in reminders) {
            scheduler.cancelReminder(r.id)
        }
        reminderDao.deleteRemindersByTarget(ReminderItemType.CHECKUP.name, checkupId)
        checkupDao.deleteCheckupById(checkupId)
    }

    suspend fun exportHealthcareData(): String = withContext(Dispatchers.IO) {
        val sb = StringBuilder()
        sb.append("=== AarogyaSathi Exported Healthcare Data ===\n")
        sb.append("Export Date: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}\n\n")

        val meds = medDao.getAllMedicationsOnce()
        sb.append("--- MEDICATIONS (${meds.size}) ---\n")
        if (meds.isEmpty()) {
            sb.append("No medications recorded.\n")
        } else {
            meds.forEach { med ->
                sb.append("• ${med.medicineName} (${med.dosage}) - ${med.frequency} at ${med.timeString} [${if (med.isActive) "Active" else "Inactive"}]\n")
            }
        }
        sb.append("\n")

        val appts = apptDao.getAllAppointmentsOnce()
        sb.append("--- APPOINTMENTS (${appts.size}) ---\n")
        if (appts.isEmpty()) {
            sb.append("No appointments recorded.\n")
        } else {
            appts.forEach { appt ->
                sb.append("• ${appt.doctorName} @ ${appt.hospitalClinicName} on ${appt.appointmentDate} ${appt.appointmentTime} [${appt.status}]\n")
            }
        }
        sb.append("\n")

        val checkups = checkupDao.getAllCheckupsOnce()
        sb.append("--- CHECKUPS (${checkups.size}) ---\n")
        if (checkups.isEmpty()) {
            sb.append("No checkups recorded.\n")
        } else {
            checkups.forEach { c ->
                sb.append("• ${c.checkupType} on ${c.checkupDate} ${c.checkupTime} [${if (c.isCompleted) "Completed" else "Upcoming"}]\n")
            }
        }
        sb.append("\n")

        sb.append("--- PRIVACY NOTICE ---\n")
        sb.append("Stored locally in Room SQLite and optionally synced to your configured Supabase project.\n")
        sb.toString()
    }

    suspend fun clearAllHealthcareData(): Unit = withContext(Dispatchers.IO) {
        val active = reminderDao.getAllActiveScheduledReminders()
        for (r in active) {
            scheduler.cancelReminder(r.id)
        }
        reminderDao.clearAll()
        medDao.clearAll()
        apptDao.clearAll()
        checkupDao.clearAll()
        historyDao.clearHistory()
    }

    companion object {
        private const val TAG = "ToolExecutor"
    }
}
