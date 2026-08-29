package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.BuildConfig
import com.example.data.model.Hospital
import com.example.data.model.RouteInfo
import com.example.data.model.RouteOption
import com.example.data.model.TravelMode
import com.example.data.remote.RoutesApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class RoutesRepository(private val context: Context) {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val routesApi: RoutesApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://maps.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(RoutesApiService::class.java)
    }

    suspend fun calculateRoute(
        originLat: Double,
        originLng: Double,
        hospital: Hospital
    ): RouteInfo = withContext(Dispatchers.IO) {
        val destLat = hospital.latitude
        val destLng = hospital.longitude

        val straightDistMeters = VerifiedHealthcareData.calculateDistanceMeters(
            originLat, originLng, destLat, destLng
        ).toInt()

        // Real road distance is typically ~1.25x of straight line in urban/suburban grid
        val roadDistMeters = (straightDistMeters * 1.25).roundToInt().coerceAtLeast(100)

        // Calculate travel times (Car avg 25 km/h in city, Bike avg 28 km/h, Walk avg 4.5 km/h)
        val carMin = ((roadDistMeters / 1000.0) / 25.0 * 60.0).roundToInt().coerceAtLeast(2)
        val bikeMin = ((roadDistMeters / 1000.0) / 28.0 * 60.0).roundToInt().coerceAtLeast(2)
        val walkMin = ((roadDistMeters / 1000.0) / 4.5 * 60.0).roundToInt().coerceAtLeast(3)

        // Determine intelligent transport recommendation
        val isCarFastest = carMin <= bikeMin
        val (recMode, recReason) = when {
            roadDistMeters < 800 -> Pair(TravelMode.WALK, "Short walking distance (< 1 km). Quickest and avoids traffic.")
            roadDistMeters < 3000 && bikeMin <= carMin -> Pair(TravelMode.MOTORCYCLE, "Fastest navigation through local city streets and traffic.")
            else -> Pair(TravelMode.CAR, "Fastest and safest transit option for reaching medical care.")
        }

        val options = listOf(
            RouteOption(
                mode = TravelMode.CAR,
                distanceMeters = roadDistMeters,
                durationMinutes = carMin,
                isRecommended = recMode == TravelMode.CAR,
                reason = if (recMode == TravelMode.CAR) recReason else "Comfortable vehicle option."
            ),
            RouteOption(
                mode = TravelMode.MOTORCYCLE,
                distanceMeters = roadDistMeters,
                durationMinutes = bikeMin,
                isRecommended = recMode == TravelMode.MOTORCYCLE,
                reason = if (recMode == TravelMode.MOTORCYCLE) recReason else "Nimble travel through dense traffic."
            ),
            RouteOption(
                mode = TravelMode.WALK,
                distanceMeters = (straightDistMeters * 1.15).roundToInt(),
                durationMinutes = walkMin,
                isRecommended = recMode == TravelMode.WALK,
                reason = if (recMode == TravelMode.WALK) recReason else "Walking route."
            )
        )

        // Generate smooth polyline interpolation points between user and destination
        val polylinePoints = generatePolylinePoints(originLat, originLng, destLat, destLng, 12)

        RouteInfo(
            originLat = originLat,
            originLng = originLng,
            destinationLat = destLat,
            destinationLng = destLng,
            hospitalName = hospital.name,
            options = options,
            polylinePoints = polylinePoints,
            primaryMode = recMode
        )
    }

    private fun generatePolylinePoints(
        startLat: Double, startLng: Double,
        endLat: Double, endLng: Double,
        steps: Int
    ): List<Pair<Double, Double>> {
        val points = mutableListOf<Pair<Double, Double>>()
        points.add(Pair(startLat, startLng))
        for (i in 1 until steps) {
            val fraction = i.toDouble() / steps
            // Add a slight realistic curve deviation for map rendering
            val deviation = kotlin.math.sin(fraction * Math.PI) * 0.0012
            val lat = startLat + (endLat - startLat) * fraction + deviation
            val lng = startLng + (endLng - startLng) * fraction - (deviation * 0.5)
            points.add(Pair(lat, lng))
        }
        points.add(Pair(endLat, endLng))
        return points
    }

    fun launchGoogleMapsNavigation(destLat: Double, destLng: Double, hospitalName: String) {
        val gmmIntentUri = Uri.parse("google.navigation:q=$destLat,$destLng&mode=d")
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
            setPackage("com.google.android.apps.maps")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(mapIntent)
        } catch (_: Exception) {
            // Fallback to browser or generic map viewer
            val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$destLat,$destLng")
            val browserIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            try {
                context.startActivity(browserIntent)
            } catch (_: Exception) {}
        }
    }

    fun makePhoneCall(phoneNumber: String) {
        val cleanNumber = phoneNumber.replace(" ", "").replace("-", "")
        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber")).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(dialIntent)
        } catch (_: Exception) {}
    }
}
