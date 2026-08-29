package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PlacesSearchResponse(
    @Json(name = "results") val results: List<PlaceResult>? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "error_message") val errorMessage: String? = null
)

@JsonClass(generateAdapter = true)
data class PlaceResult(
    @Json(name = "place_id") val placeId: String,
    @Json(name = "name") val name: String,
    @Json(name = "vicinity") val vicinity: String? = null,
    @Json(name = "formatted_address") val formattedAddress: String? = null,
    @Json(name = "geometry") val geometry: PlaceGeometry? = null,
    @Json(name = "rating") val rating: Double? = null,
    @Json(name = "user_ratings_total") val userRatingsTotal: Int? = null,
    @Json(name = "opening_hours") val openingHours: PlaceOpeningHours? = null,
    @Json(name = "types") val types: List<String>? = null,
    @Json(name = "formatted_phone_number") val formattedPhoneNumber: String? = null,
    @Json(name = "website") val website: String? = null
)

@JsonClass(generateAdapter = true)
data class PlaceGeometry(
    @Json(name = "location") val location: PlaceLocation? = null
)

@JsonClass(generateAdapter = true)
data class PlaceLocation(
    @Json(name = "lat") val lat: Double,
    @Json(name = "lng") val lng: Double
)

@JsonClass(generateAdapter = true)
data class PlaceOpeningHours(
    @Json(name = "open_now") val openNow: Boolean? = null,
    @Json(name = "weekday_text") val weekdayText: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class PlaceDetailResponse(
    @Json(name = "result") val result: PlaceResult? = null,
    @Json(name = "status") val status: String? = null
)
