package com.example.data.model

enum class TravelMode(val titleKey: String, val iconName: String) {
    CAR("Car / Taxi", "directions_car"),
    MOTORCYCLE("Two-Wheeler", "two_wheeler"),
    WALK("Walking", "directions_walk")
}

data class RouteOption(
    val mode: TravelMode,
    val distanceMeters: Int,
    val durationMinutes: Int,
    val isRecommended: Boolean = false,
    val reason: String = ""
)

data class RouteInfo(
    val originLat: Double,
    val originLng: Double,
    val destinationLat: Double,
    val destinationLng: Double,
    val hospitalName: String,
    val options: List<RouteOption>,
    val polylinePoints: List<Pair<Double, Double>> = emptyList(),
    val primaryMode: TravelMode = TravelMode.CAR
) {
    val recommendedOption: RouteOption?
        get() = options.find { it.isRecommended } ?: options.firstOrNull()
}
