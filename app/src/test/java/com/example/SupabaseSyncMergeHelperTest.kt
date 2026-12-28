package com.example

import com.example.data.entity.AppointmentEntity
import com.example.data.entity.CheckupEntity
import com.example.data.entity.MedicationEntity
import com.example.data.remote.SupabaseSyncMergeHelper
import org.junit.Assert.*
import org.junit.Test

class SupabaseSyncMergeHelperTest {

    @Test
    fun tokenExpiry_handlesFreshExpiringAndUnset() {
        val now = 1_000_000L
        assertFalse(SupabaseSyncMergeHelper.isTokenExpiringSoon(0L, nowMs = now))
        assertFalse(SupabaseSyncMergeHelper.isTokenExpiringSoon(now + 120_000L, nowMs = now))
        assertTrue(SupabaseSyncMergeHelper.isTokenExpiringSoon(now + 30_000L, nowMs = now))
        assertTrue(SupabaseSyncMergeHelper.isTokenExpiringSoon(now - 5_000L, nowMs = now))
    }

    @Test
    fun extractNumericSuffixId_parsesValidIdsOnly() {
        assertEquals(42L, SupabaseSyncMergeHelper.extractNumericSuffixId("+919848012345_med_42"))
        assertEquals(null, SupabaseSyncMergeHelper.extractNumericSuffixId("doc_sample_001_abc"))
        assertEquals(null, SupabaseSyncMergeHelper.extractNumericSuffixId("no_suffix_0"))
    }

    @Test
    fun findMissingMedications_deduplicatesCaseInsensitively() {
        val local = listOf(
            MedicationEntity(1, "Metformin", "500mg", "DAILY", "08:00", "2026-12-01", "")
        )
        val remote = listOf(
            MedicationEntity(0, " metformin ", "500mg", "DAILY", "08:00", "2026-12-01", ""),
            MedicationEntity(0, "Aspirin", "75mg", "DAILY", "20:00", "2026-12-02", ""),
            MedicationEntity(0, "aspirin", "75mg", "DAILY", "20:00", "2026-12-02", "")
        )

        val missing = SupabaseSyncMergeHelper.findMissingMedications(local, remote)
        assertEquals(1, missing.size)
        assertEquals("Aspirin", missing.first().medicineName)
    }

    @Test
    fun findMissingAppointmentsAndCheckups_returnsOnlyNewRecords() {
        val localAppts = listOf(
            AppointmentEntity(1, "Dr. Kumar", appointmentDate = "2026-12-28", appointmentTime = "10:00")
        )
        val remoteAppts = listOf(
            AppointmentEntity(0, "dr. kumar", appointmentDate = "2026-12-28", appointmentTime = "10:00"),
            AppointmentEntity(0, "Dr. Rao", appointmentDate = "2026-12-29", appointmentTime = "11:30")
        )
        val missingAppts = SupabaseSyncMergeHelper.findMissingAppointments(localAppts, remoteAppts)
        assertEquals(1, missingAppts.size)
        assertEquals("Dr. Rao", missingAppts.first().doctorName)

        val localCheckups = listOf(
            CheckupEntity(1, "CBC Blood Test", checkupDate = "2027-01-10", checkupTime = "09:00")
        )
        val remoteCheckups = listOf(
            CheckupEntity(0, "cbc blood test", checkupDate = "2027-01-10", checkupTime = "09:00"),
            CheckupEntity(0, "Lipid Profile", checkupDate = "2027-02-01", checkupTime = "08:30")
        )
        val missingCheckups = SupabaseSyncMergeHelper.findMissingCheckups(localCheckups, remoteCheckups)
        assertEquals(1, missingCheckups.size)
        assertEquals("Lipid Profile", missingCheckups.first().checkupType)
    }
}
