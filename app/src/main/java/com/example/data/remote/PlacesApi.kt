package com.example.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface PlacesApiService {
    @GET("maps/api/place/nearbysearch/json")
    suspend fun getNearbyHospitals(
        @Query("location") location: String, // "lat,lng"
        @Query("radius") radiusMeters: Int,
        @Query("type") type: String = "hospital",
        @Query("keyword") keyword: String? = "hospital|clinic|health",
        @Query("key") apiKey: String
    ): PlacesSearchResponse

    @GET("maps/api/place/details/json")
    suspend fun getPlaceDetails(
        @Query("place_id") placeId: String,
        @Query("fields") fields: String = "name,formatted_address,geometry,rating,user_ratings_total,formatted_phone_number,website,opening_hours,types",
        @Query("key") apiKey: String
    ): PlaceDetailResponse
}
