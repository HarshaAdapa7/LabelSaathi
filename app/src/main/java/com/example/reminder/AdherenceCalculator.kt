package com.example.reminder

import com.example.data.entity.ReminderEntity
import com.example.data.entity.ReminderItemType
import com.example.data.entity.ReminderStatus

data class AdherenceSummary(
    val completedCount: Int,
    val pendingCount: Int,
    val missedCount: Int,
    val actionableTotal: Int,
    val compliancePercent: Int,
    val currentStreakDays: Int
)

/**
 * Pure Kotlin adherence calculator grounded solely in real Room reminder records.
 * Cancelled reminders are excluded from compliance denominators.
 */
object AdherenceCalculator {

    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun calculate(
        reminders: List<ReminderEntity>,
        nowMs: Long = System.currentTimeMillis(),
        itemTypeFilter: ReminderItemType? = ReminderItemType.MEDICATION,
        missedGraceMinutes: Long = 60L
    ): AdherenceSummary {
        val scoped = reminders.filter { r ->
            (itemTypeFilter == null || r.itemType == itemTypeFilter.name) &&
                r.status != ReminderStatus.CANCELLED.name
        }

        if (scoped.isEmpty()) {
            return AdherenceSummary(
                completedCount = 0,
                pendingCount = 0,
                missedCount = 0,
                actionableTotal = 0,
                compliancePercent = 0,
                currentStreakDays = 0
            )
        }

        val graceMs = missedGraceMinutes * 60L * 1000L
        var completed = 0
        var pending = 0
        var missed = 0

        for (r in scoped) {
            when {
                r.status == ReminderStatus.COMPLETED.name -> completed++
                r.scheduledTimestamp + graceMs < nowMs -> missed++
                else -> pending++
            }
        }

        val actionable = completed + missed
        val compliance = if (actionable > 0) {
            ((completed.toDouble() / actionable.toDouble()) * 100.0).toInt().coerceIn(0, 100)
        } else {
            100
        }

        val streakDays = calculateDailyStreak(scoped, nowMs, graceMs)

        return AdherenceSummary(
            completedCount = completed,
            pendingCount = pending,
            missedCount = missed,
            actionableTotal = actionable,
            compliancePercent = compliance,
            currentStreakDays = streakDays
        )
    }

    private fun calculateDailyStreak(
        reminders: List<ReminderEntity>,
        nowMs: Long,
        graceMs: Long
    ): Int {
        val byDate = reminders
            .filter { it.dateString.isNotBlank() }
            .groupBy { it.dateString }
            .toSortedMap(compareByDescending { it })

        var streak = 0
        for ((_, dayItems) in byDate) {
            val dueItems = dayItems.filter {
                it.status == ReminderStatus.COMPLETED.name || it.scheduledTimestamp + graceMs < nowMs
            }
            if (dueItems.isEmpty()) continue
            val allCompleted = dueItems.all { it.status == ReminderStatus.COMPLETED.name }
            if (allCompleted) {
                streak++
            } else {
                break
            }
        }
        return streak
    }

    fun buildCaregiverCheckInMessage(
        patientName: String,
        summary: AdherenceSummary
    ): String {
        val safeName = patientName.ifBlank { "Patient" }
        return if (summary.missedCount > 0) {
            "AarogyaSathi Caregiver Alert: $safeName has ${summary.missedCount} missed medication reminder(s) " +
                "(${summary.compliancePercent}% adherence, ${summary.completedCount}/${summary.actionableTotal} due taken). " +
                "Please check in."
        } else {
            "AarogyaSathi Update: $safeName is on track with medications " +
                "(${summary.compliancePercent}% adherence, ${summary.currentStreakDays}-day streak)."
        }
    }

    fun isWithinLastDays(timestampMs: Long, days: Int, nowMs: Long = System.currentTimeMillis()): Boolean {
        val windowStart = nowMs - (days * DAY_MS)
        return timestampMs in windowStart..nowMs
    }
}
