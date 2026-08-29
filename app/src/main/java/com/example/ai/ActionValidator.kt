package com.example.ai

import java.text.SimpleDateFormat
import java.util.Locale

object ActionValidator {

    sealed class ValidationResult {
        object Valid : ValidationResult()
        data class Invalid(val reason: String) : ValidationResult()
    }

    fun validateMedicationProposal(proposal: StructuredAIOutput): ValidationResult {
        if (proposal.medicineName.isNullOrBlank()) {
            return ValidationResult.Invalid("Medicine name is required.")
        }
        if (proposal.time.isNullOrBlank() || !isValidTime(proposal.time)) {
            return ValidationResult.Invalid("Valid time format (HH:mm) is required.")
        }
        if (!proposal.startDate.isNullOrBlank() && !isValidDate(proposal.startDate)) {
            return ValidationResult.Invalid("Invalid start date format (YYYY-MM-DD).")
        }
        if (!proposal.endDate.isNullOrBlank() && !isValidDate(proposal.endDate)) {
            return ValidationResult.Invalid("Invalid end date format (YYYY-MM-DD).")
        }
        return ValidationResult.Valid
    }

    fun validateAppointmentProposal(proposal: StructuredAIOutput): ValidationResult {
        if (proposal.doctorName.isNullOrBlank() && proposal.hospitalName.isNullOrBlank()) {
            return ValidationResult.Invalid("Doctor or Hospital name is required.")
        }
        val date = proposal.appointmentDate ?: proposal.startDate
        if (date.isNullOrBlank() || !isValidDate(date)) {
            return ValidationResult.Invalid("Valid appointment date (YYYY-MM-DD) is required.")
        }
        val time = proposal.appointmentTime ?: proposal.time
        if (time.isNullOrBlank() || !isValidTime(time)) {
            return ValidationResult.Invalid("Valid appointment time (HH:mm) is required.")
        }
        return ValidationResult.Valid
    }

    fun validateCheckupProposal(proposal: StructuredAIOutput): ValidationResult {
        if (proposal.checkupType.isNullOrBlank()) {
            return ValidationResult.Invalid("Checkup type is required.")
        }
        val date = proposal.checkupDate ?: proposal.startDate
        if (date.isNullOrBlank() || !isValidDate(date)) {
            return ValidationResult.Invalid("Valid checkup date (YYYY-MM-DD) is required.")
        }
        val time = proposal.checkupTime ?: proposal.time
        if (time.isNullOrBlank() || !isValidTime(time)) {
            return ValidationResult.Invalid("Valid checkup time (HH:mm) is required.")
        }
        return ValidationResult.Valid
    }

    fun isValidTime(time: String): Boolean {
        val parts = time.split(":")
        if (parts.size != 2) return false
        val h = parts[0].toIntOrNull() ?: return false
        val m = parts[1].toIntOrNull() ?: return false
        return h in 0..23 && m in 0..59
    }

    fun isValidDate(dateStr: String): Boolean {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        format.isLenient = false
        return try {
            format.parse(dateStr)
            true
        } catch (e: Exception) {
            false
        }
    }
}
