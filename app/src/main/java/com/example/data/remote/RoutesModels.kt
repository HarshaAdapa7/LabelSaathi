package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DirectionsResponse(
    @Json(name = "routes") val routes: List<DirectionsRoute>? = null,
    @Json(name = "status") val status: String? = null
)

@JsonClass(generateAdapter = true)
data class DirectionsRoute(
    @Json(name = "legs") val legs: List<DirectionsLeg>? = null,
    @Json(name = "overview_polyline") val overviewPolyline: DirectionsPolyline? = null,
    @Json(name = "summary") val summary: String? = null
)

@JsonClass(generateAdapter = true)
data class DirectionsLeg(
    @Json(name = "distance") val distance: DirectionsTextValue? = null,
    @Json(name = "duration") val duration: DirectionsTextValue? = null,
    @Json(name = "duration_in_traffic") val durationInTraffic: DirectionsTextValue? = null,
    @Json(name = "start_address") val startAddress: String? = null,
    @Json(name = "end_address") val endAddress: String? = null
)

@JsonClass(generateAdapter = true)
data class DirectionsTextValue(
    @Json(name = "text") val text: String,
    @Json(name = "value") val value: Int // In meters or seconds
)

@JsonClass(generateAdapter = true)
data class DirectionsPolyline(
    @Json(name = "points") val points: String
)
