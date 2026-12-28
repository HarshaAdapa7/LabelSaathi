package com.example.data.remote

import com.example.data.entity.AppointmentEntity
import com.example.data.entity.CheckupEntity
import com.example.data.entity.MedicationEntity

/**
 * Pure Kotlin helpers for Supabase session expiry checks and deterministic
 * bidirectional sync merging without duplicating local Room rows.
 */
object SupabaseSyncMergeHelper {

    fun isTokenExpiringSoon(
        expiresAtMs: Long,
        nowMs: Long = System.currentTimeMillis(),
        skewMs: Long = 60_000L
    ): Boolean {
        if (expiresAtMs <= 0L) return false
        return nowMs + skewMs >= expiresAtMs
    }

    /**
     * Extracts numeric Room ID from remote composite IDs like "+919848012345_med_42".
     */
    fun extractNumericSuffixId(remoteId: String): Long? {
        val lastPart = remoteId.substringAfterLast('_', missingDelimiterValue = "")
        return lastPart.toLongOrNull()?.takeIf { it > 0L }
    }

    fun medicationNaturalKey(med: MedicationEntity): String {
        return "${med.medicineName.trim().lowercase()}|${med.timeString.trim()}|${med.startDate.trim()}"
    }

    fun appointmentNaturalKey(appt: AppointmentEntity): String {
        return "${appt.doctorName.trim().lowercase()}|${appt.appointmentDate.trim()}|${appt.appointmentTime.trim()}"
    }

    fun checkupNaturalKey(checkup: CheckupEntity): String {
        return "${checkup.checkupType.trim().lowercase()}|${checkup.checkupDate.trim()}|${checkup.checkupTime.trim()}"
    }

    fun findMissingMedications(
        local: List<MedicationEntity>,
        remote: List<MedicationEntity>
    ): List<MedicationEntity> {
        val localKeys = local.map(::medicationNaturalKey).toHashSet()
        return remote.filter { medicationNaturalKey(it) !in localKeys }
            .distinctBy(::medicationNaturalKey)
    }

    fun findMissingAppointments(
        local: List<AppointmentEntity>,
        remote: List<AppointmentEntity>
    ): List<AppointmentEntity> {
        val localKeys = local.map(::appointmentNaturalKey).toHashSet()
        return remote.filter { appointmentNaturalKey(it) !in localKeys }
            .distinctBy(::appointmentNaturalKey)
    }

    fun findMissingCheckups(
        local: List<CheckupEntity>,
        remote: List<CheckupEntity>
    ): List<CheckupEntity> {
        val localKeys = local.map(::checkupNaturalKey).toHashSet()
        return remote.filter { checkupNaturalKey(it) !in localKeys }
            .distinctBy(::checkupNaturalKey)
    }
}
