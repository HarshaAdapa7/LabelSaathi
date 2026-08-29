package com.example.data.model

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float = 0f,
    val addressName: String = "Locating...",
    val timestamp: Long = System.currentTimeMillis()
)
