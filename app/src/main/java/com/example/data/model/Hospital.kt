package com.example.data.model

data class Hospital(
    val id: String,
    val name: String,
    val type: String, // Government, Private, Primary Health Centre, Clinic, Emergency
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double = 0.0,
    val userRatingsTotal: Int = 0,
    val phoneNumber: String? = null,
    val website: String? = null,
    val isOpen: Boolean? = null,
    val openingHours: String? = null,
    val isGovernment: Boolean = false,
    val isPrivate: Boolean = false,
    val hasEmergencyCare: Boolean = false,
    val distanceMeters: Float = 0f,
    val estimatedDriveMinutes: Int = 0,
    val services: List<String> = emptyList(),
    val doctors: List<Doctor> = emptyList(),
    val verified: Boolean = true,
    val photoUrl: String? = null,
    val isCached: Boolean = false
) {
    val formattedDistance: String
        get() {
            return if (distanceMeters < 1000) {
                "${distanceMeters.toInt()} m"
            } else {
                String.format(java.util.Locale.US, "%.1f km", distanceMeters / 1000f)
            }
        }
}
