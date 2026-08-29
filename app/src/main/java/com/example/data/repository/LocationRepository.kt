package com.example.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Looper
import com.example.data.model.LocationData
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class LocationRepository(
    private val context: Context,
    private val coroutineScope: CoroutineScope
) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    // Initial default: Visakhapatnam, Andhra Pradesh
    private val defaultLat = 17.7214
    private val defaultLng = 83.3150

    private val _currentLocation = MutableStateFlow(
        LocationData(
            latitude = defaultLat,
            longitude = defaultLng,
            accuracy = 10f,
            addressName = "Visakhapatnam, Andhra Pradesh"
        )
    )
    val currentLocation: StateFlow<LocationData> = _currentLocation.asStateFlow()

    private val _isLiveLocationActive = MutableStateFlow(false)
    val isLiveLocationActive: StateFlow<Boolean> = _isLiveLocationActive.asStateFlow()

    private val _isUpdating = MutableStateFlow(false)
    val isUpdating: StateFlow<Boolean> = _isUpdating.asStateFlow()

    private var lastSearchLocation: Location? = null
    private val movementThresholdMeters = 500f

    // Callback when user moves > 500m
    var onSignificantMovementListener: ((LocationData) -> Unit)? = null

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { location ->
                handleNewLocation(location)
            }
        }
    }

    private fun handleNewLocation(location: Location) {
        _isLiveLocationActive.value = true

        coroutineScope.launch(Dispatchers.IO) {
            val addressName = try {
                val geocoder = Geocoder(context, Locale.getDefault())
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                val addr = addresses?.firstOrNull()
                if (addr != null) {
                    val locality = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                    val subLocality = addr.subLocality ?: addr.thoroughfare
                    if (!subLocality.isNullOrBlank() && !locality.isNullOrBlank()) {
                        "$subLocality, $locality"
                    } else {
                        locality ?: "Near Current Location"
                    }
                } else {
                    String.format(Locale.US, "%.4f, %.4f", location.latitude, location.longitude)
                }
            } catch (_: Exception) {
                String.format(Locale.US, "%.4f, %.4f", location.latitude, location.longitude)
            }

            val newLocData = LocationData(
                latitude = location.latitude,
                longitude = location.longitude,
                accuracy = location.accuracy,
                addressName = addressName,
                timestamp = System.currentTimeMillis()
            )

            _currentLocation.value = newLocData

            // Check if user has moved significantly (> 500 meters) from last hospital search
            val lastLoc = lastSearchLocation
            if (lastLoc == null) {
                lastSearchLocation = location
                onSignificantMovementListener?.invoke(newLocData)
            } else {
                val distance = lastLoc.distanceTo(location)
                if (distance >= movementThresholdMeters) {
                    lastSearchLocation = location
                    _isUpdating.value = true
                    onSignificantMovementListener?.invoke(newLocData)
                    coroutineScope.launch {
                        kotlinx.coroutines.delay(1500)
                        _isUpdating.value = false
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun startLocationUpdates() {
        try {
            val locationRequest = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                10000L // 10 seconds
            ).apply {
                setMinUpdateIntervalMillis(5000L) // 5 seconds
                setMinUpdateDistanceMeters(20f) // 20 meters
            }.build()

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )

            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                loc?.let { handleNewLocation(it) }
            }
        } catch (_: SecurityException) {
            _isLiveLocationActive.value = false
        }
    }

    fun stopLocationUpdates() {
        try {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        } catch (_: Exception) {}
    }

    fun markManualSearchLocation(lat: Double, lng: Double) {
        val loc = Location("manual").apply {
            latitude = lat
            longitude = lng
        }
        lastSearchLocation = loc
    }
}
