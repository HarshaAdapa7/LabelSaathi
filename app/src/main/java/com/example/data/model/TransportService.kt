package com.example.data.model

data class TransportService(
    val id: String,
    val name: String,
    val type: String, // Ambulance, Medical Taxi, Patient Transit, Emergency Cab
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val phoneNumber: String,
    val distanceMeters: Float = 0f,
    val estimatedDriveMinutes: Int = 0,
    val fareEstimate: String = "₹150 base + ₹20/km",
    val available24x7: Boolean = true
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
