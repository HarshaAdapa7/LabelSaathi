package com.example.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface RoutesApiService {
    @GET("maps/api/directions/json")
    suspend fun getDirections(
        @Query("origin") origin: String, // "lat,lng"
        @Query("destination") destination: String, // "lat,lng"
        @Query("mode") mode: String, // "driving", "bicycling", "walking"
        @Query("departure_time") departureTime: String = "now",
        @Query("key") apiKey: String
    ): DirectionsResponse
}
