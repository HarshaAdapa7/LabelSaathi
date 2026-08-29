package com.example.data.model

data class Doctor(
    val id: String,
    val name: String,
    val specialization: String,
    val hospitalName: String,
    val contactPhone: String,
    val availableHours: String,
    val isVerified: Boolean = true,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val locationName: String = "",
    val distanceKm: Double? = null
)
