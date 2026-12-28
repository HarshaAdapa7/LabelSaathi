package com.example

import com.example.ai.ActionValidator
import com.example.ai.IntentType
import com.example.ai.OnDeviceHealthcareAgent
import com.example.ai.StructuredAIOutput
import com.example.data.entity.ReminderEntity
import com.example.data.entity.ReminderItemType
import com.example.data.entity.ReminderStatus
import com.example.data.model.AppLanguage
import com.example.data.remote.GeminiApiClient
import com.example.reminder.AdherenceCalculator
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class AdherenceAndAgentTest {

    private fun medReminder(
        id: Long,
        date: String,
        scheduledMs: Long,
        status: ReminderStatus,
        itemType: ReminderItemType = ReminderItemType.MEDICATION
    ) = ReminderEntity(
        id = id,
        itemType = itemType.name,
        targetItemId = id,
        title = "Med $id",
        description = "",
        scheduledTimestamp = scheduledMs,
        timeString = "08:00",
        dateString = date,
        frequency = "DAILY",
        status = status.name
    )

    @Test
    fun adherence_emptyList_returnsZeros() {
        val summary = AdherenceCalculator.calculate(emptyList(), nowMs = 10_000_000L)
        assertEquals(0, summary.completedCount)
        assertEquals(0, summary.missedCount)
        assertEquals(0, summary.pendingCount)
        assertEquals(0, summary.compliancePercent)
        assertEquals(0, summary.currentStreakDays)
    }

    @Test
    fun adherence_computesComplianceStreakAndExcludesCancelled() {
        val now = 100_000_000L
        val hour = 60L * 60L * 1000L
        val list = listOf(
            medReminder(1, "2026-12-27", now - 3 * hour, ReminderStatus.COMPLETED),
            medReminder(2, "2026-12-26", now - 27 * hour, ReminderStatus.COMPLETED),
            medReminder(3, "2026-12-25", now - 51 * hour, ReminderStatus.SCHEDULED), // missed
            medReminder(4, "2026-12-27", now + 5 * hour, ReminderStatus.SCHEDULED), // pending
            medReminder(5, "2026-12-24", now - 75 * hour, ReminderStatus.CANCELLED), // excluded
            medReminder(6, "2026-12-27", now - 4 * hour, ReminderStatus.SCHEDULED, ReminderItemType.APPOINTMENT) // filtered out
        )

        val summary = AdherenceCalculator.calculate(list, nowMs = now)
        assertEquals(2, summary.completedCount)
        assertEquals(1, summary.missedCount)
        assertEquals(1, summary.pendingCount)
        assertEquals(3, summary.actionableTotal)
        assertEquals(66, summary.compliancePercent)
        assertEquals(2, summary.currentStreakDays)

        val msg = AdherenceCalculator.buildCaregiverCheckInMessage("Harsh", summary)
        assertTrue(msg.contains("AarogyaSathi Caregiver Alert"))
        assertTrue(msg.contains("Harsh"))
        assertTrue(msg.contains("1 missed"))
    }

    @Test
    fun adherence_noMissed_generatesPositiveUpdateMessage() {
        val now = 100_000_000L
        val hour = 60L * 60L * 1000L
        val list = listOf(
            medReminder(1, "2026-12-27", now - 3 * hour, ReminderStatus.COMPLETED)
        )
        val summary = AdherenceCalculator.calculate(list, nowMs = now)
        assertEquals(100, summary.compliancePercent)
        assertEquals(1, summary.currentStreakDays)

        val msg = AdherenceCalculator.buildCaregiverCheckInMessage("Anita", summary)
        assertTrue(msg.contains("on track"))
        assertTrue(msg.contains("1-day streak"))
    }

    @Test
    fun geminiOffline_snakeBiteAndBurnWorkInAllLanguages() = runTest {
        val client = GeminiApiClient()

        val enSnake = client.generateHealthcareResponse("snake bite first aid", emptyList(), 0.0, 0.0, AppLanguage.ENGLISH)
        val hiSnake = client.generateHealthcareResponse("सांप काटने पर क्या करें", emptyList(), 0.0, 0.0, AppLanguage.HINDI)
        val teSnake = client.generateHealthcareResponse("పాము కాటు ప్రథమ చికిత్స", emptyList(), 0.0, 0.0, AppLanguage.TELUGU)

        assertTrue(enSnake.contains("Snake Bite", ignoreCase = true))
        assertTrue(hiSnake.contains("सांप"))
        assertTrue(teSnake.contains("పాము"))

        val enBurn = client.generateHealthcareResponse("minor burn", emptyList(), 0.0, 0.0, AppLanguage.ENGLISH)
        assertTrue(enBurn.contains("Cool Water", ignoreCase = true))
    }

    @Test
    fun onDeviceAgent_escapesQuotesInJsonOutput() = runTest {
        val agent = OnDeviceHealthcareAgent()
        val output = agent.processUserMessage(
            "Remind me to take Metformin 500mg at 8:00 PM \"with food\"",
            AppLanguage.ENGLISH
        )
        assertEquals(IntentType.CREATE_MEDICATION, output.intent)
        assertFalse(output.rawJson.contains("\n\"with"))
        assertTrue(output.rawJson.contains("\"medicineName\": \"Metformin\""))
    }

    @Test
    fun actionValidator_rejectsInvalidTimeAndDate() {
        val badTime = StructuredAIOutput(
            intent = IntentType.CREATE_MEDICATION,
            medicineName = "Aspirin",
            time = "25:99",
            startDate = "2026-12-27"
        )
        assertTrue(ActionValidator.validateMedicationProposal(badTime) is ActionValidator.ValidationResult.Invalid)

        val badDate = StructuredAIOutput(
            intent = IntentType.CREATE_APPOINTMENT,
            doctorName = "Dr. Rao",
            appointmentDate = "2026-02-31",
            appointmentTime = "10:00"
        )
        assertTrue(ActionValidator.validateAppointmentProposal(badDate) is ActionValidator.ValidationResult.Invalid)
    }
}
