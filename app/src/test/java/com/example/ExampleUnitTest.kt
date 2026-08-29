package com.example

import com.example.ai.ActionValidator
import com.example.ai.IntentType
import com.example.ai.OnDeviceHealthcareAgent
import com.example.ai.StructuredAIOutput
import com.example.data.model.AppLanguage
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ExampleUnitTest {

  private lateinit var agent: OnDeviceHealthcareAgent

  @Before
  fun setUp() {
    agent = OnDeviceHealthcareAgent()
  }

  @Test
  fun testMedicationIntentParsing_Complete() = runTest {
    val prompt = "Remind me to take Metformin 500mg daily at 8:00 PM for 30 days"
    val output = agent.processUserMessage(prompt, AppLanguage.ENGLISH)

    assertEquals(IntentType.CREATE_MEDICATION, output.intent)
    assertEquals("Metformin", output.medicineName)
    assertEquals("500mg", output.dosage)
    assertEquals("20:00", output.time)
    assertEquals("DAILY", output.frequency)
    assertEquals(30, output.durationDays)
    assertTrue(output.needsConfirmation)
  }

  @Test
  fun testMedicationIntentParsing_MultiTurnMissingTime() = runTest {
    // 1st turn: missing time
    val firstTurn = agent.processUserMessage("Remind me to take Amoxicillin 250mg", AppLanguage.ENGLISH)
    assertEquals(IntentType.ASK_MISSING_INFO, firstTurn.intent)
    assertFalse(firstTurn.needsConfirmation)
    assertTrue(firstTurn.conversationalResponse.contains("time", ignoreCase = true))

    // 2nd turn: user provides time
    val secondTurn = agent.processUserMessage("at 9:00 PM", AppLanguage.ENGLISH)
    assertEquals(IntentType.CREATE_MEDICATION, secondTurn.intent)
    assertEquals("Amoxicillin", secondTurn.medicineName)
    assertEquals("21:00", secondTurn.time)
    assertTrue(secondTurn.needsConfirmation)
  }

  @Test
  fun testAppointmentIntentParsing() = runTest {
    val prompt = "I have a doctor appointment with Dr. Sharma tomorrow at 10:30 AM"
    val output = agent.processUserMessage(prompt, AppLanguage.ENGLISH)

    assertEquals(IntentType.CREATE_APPOINTMENT, output.intent)
    assertEquals("Dr. Sharma", output.doctorName)
    assertEquals("10:30", output.appointmentTime)
    assertTrue(output.needsConfirmation)
  }

  @Test
  fun testCheckupIntentParsing() = runTest {
    val prompt = "Remind me for my blood pressure checkup on October 15 at 11:00 AM"
    val output = agent.processUserMessage(prompt, AppLanguage.ENGLISH)

    assertEquals(IntentType.CREATE_CHECKUP, output.intent)
    assertEquals("Blood Pressure Checkup", output.checkupType)
    assertEquals("11:00", output.checkupTime)
    assertEquals("2026-10-15", output.checkupDate)
    assertTrue(output.needsConfirmation)
  }

  @Test
  fun testActionValidator_SecurityChecks() {
    // Valid medication proposal
    val validMed = StructuredAIOutput(
      intent = IntentType.CREATE_MEDICATION,
      medicineName = "Aspirin 75mg",
      time = "08:00",
      frequency = "DAILY",
      startDate = "2026-08-28",
      endDate = "2026-09-28"
    )
    val validResult = ActionValidator.validateMedicationProposal(validMed)
    assertTrue(validResult is ActionValidator.ValidationResult.Valid)

    // Invalid medication proposal (missing medicine name)
    val invalidMed = StructuredAIOutput(
      intent = IntentType.CREATE_MEDICATION,
      medicineName = null,
      time = "08:00"
    )
    val invalidResult = ActionValidator.validateMedicationProposal(invalidMed)
    assertTrue(invalidResult is ActionValidator.ValidationResult.Invalid)
  }

  @Test
  fun testTeluguAndHindiGreetings() = runTest {
    val teluguGreeting = agent.processUserMessage("నమస్కారం", AppLanguage.TELUGU)
    assertTrue(teluguGreeting.conversationalResponse.isNotEmpty())

    val hindiGreeting = agent.processUserMessage("नमस्ते", AppLanguage.HINDI)
    assertTrue(hindiGreeting.conversationalResponse.isNotEmpty())
  }
}


