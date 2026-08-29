package com.example.data.repository

import android.content.Context
import com.example.data.model.TransportService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TransportRepository(
    private val context: Context,
    private val coroutineScope: CoroutineScope
) {
    private val masterTransportList = listOf(
        TransportService(
            id = "trans_01",
            name = "ABR TRAVELS 🧳 🚗",
            type = "Travel agency (5.0★ · 31 reviews)",
            address = "Tekkali, Andhra Pradesh (3+ years in business)",
            latitude = 17.7120,
            longitude = 83.3100,
            phoneNumber = "099485 26901",
            fareEstimate = "\"It is safe and affordable price\" · Open 24 hours",
            available24x7 = true
        ),
        TransportService(
            id = "trans_02",
            name = "S.S tours and travels",
            type = "Tour agency (4.9★ · 108 reviews)",
            address = "Paralakhemundi, Odisha",
            latitude = 17.7300,
            longitude = 83.3500,
            phoneNumber = "098617 31447",
            fareEstimate = "On-site services · Online appointments",
            available24x7 = true
        ),
        TransportService(
            id = "trans_03",
            name = "Tour & Travel's",
            type = "Travel agency (5.0★ · 124 reviews)",
            address = "Paralakhemundi, Odisha (7+ years in business)",
            latitude = 17.7250,
            longitude = 83.3450,
            phoneNumber = "090782 70297",
            fareEstimate = "On-site services · Open 24 hours",
            available24x7 = true
        ),
        TransportService(
            id = "trans_04",
            name = "Naveen toures and travels",
            type = "Bus tour agency (3.7★ · 3 reviews)",
            address = "Tolusurupalli, Andhra Pradesh (3+ years)",
            latitude = 17.7400,
            longitude = 83.3400,
            phoneNumber = "+91 8942 200004",
            fareEstimate = "Open daily",
            available24x7 = true
        ),
        TransportService(
            id = "trans_05",
            name = "Sri K.V.R Travels",
            type = "Travel agency (4.7★ · 33 reviews)",
            address = "Hiramandalam, Andhra Pradesh (5+ years)",
            latitude = 17.7500,
            longitude = 83.3600,
            phoneNumber = "085001 01346",
            fareEstimate = "Website available · Closes 9 pm",
            available24x7 = false
        ),
        TransportService(
            id = "trans_06",
            name = "Vamsadhara Tours & Travels",
            type = "Travel agency (5.0★ · 41 reviews)",
            address = "Andhra Pradesh",
            latitude = 17.7100,
            longitude = 83.2950,
            phoneNumber = "093908 21277",
            fareEstimate = "\"Excellent service And Reasonable price Easy booking\"",
            available24x7 = true
        ),
        TransportService(
            id = "trans_07",
            name = "Maa Tours and Travels",
            type = "Travel agency (5.0★ · 73 reviews)",
            address = "Paralakhemundi, Odisha",
            latitude = 17.7350,
            longitude = 83.3550,
            phoneNumber = "082495 66365",
            fareEstimate = "\"Car to Berhampur within an hour\" · Open 24h",
            available24x7 = true
        ),
        TransportService(
            id = "trans_08",
            name = "Dilse Travels Online Services",
            type = "Transportation service (4.9★ · 41 reviews)",
            address = "Umilada, Andhra Pradesh (7+ years)",
            latitude = 17.6950,
            longitude = 83.2800,
            phoneNumber = "+91 8942 200008",
            fareEstimate = "\"Good service, reasonable rates, comfortable\"",
            available24x7 = true
        ),
        TransportService(
            id = "trans_09",
            name = "AK TOURS AND TRAVELS",
            type = "Travel agency (4.9★ · 9 reviews)",
            address = "Paralakhemundi, Odisha (7+ years)",
            latitude = 17.7280,
            longitude = 83.3480,
            phoneNumber = "093386 06941",
            fareEstimate = "\"Thank for your pick up and dropping super travels\"",
            available24x7 = true
        ),
        TransportService(
            id = "trans_10",
            name = "Sun Travels Tekkali",
            type = "Car leasing service (5.0★ · 34 reviews)",
            address = "Tekkali, Andhra Pradesh",
            latitude = 17.7140,
            longitude = 83.3120,
            phoneNumber = "094924 22481",
            fareEstimate = "\"Punctual and reach destination in time\"",
            available24x7 = true
        ),
        TransportService(
            id = "trans_11",
            name = "SRINIVASA Tours & Travels",
            type = "Travel agency (5.0★ · 34 reviews)",
            address = "Razam, Andhra Pradesh",
            latitude = 17.6800,
            longitude = 83.2600,
            phoneNumber = "+91 8942 200011",
            fareEstimate = "\"Good service, friendly driver and affordable\"",
            available24x7 = true
        ),
        TransportService(
            id = "trans_12",
            name = "K.V.R. Travels",
            type = "Travel agency (3.3★ · 288 reviews)",
            address = "Srikakulam, Andhra Pradesh (7+ years)",
            latitude = 18.2950,
            longitude = 83.8936,
            phoneNumber = "098851 57679",
            fareEstimate = "\"Staff are very polite\" · Closes 9 pm",
            available24x7 = false
        ),
        TransportService(
            id = "trans_13",
            name = "SK Tours and Travels",
            type = "Tour agency (5.0★ · 5 reviews)",
            address = "Paralakhemundi, Odisha",
            latitude = 17.7320,
            longitude = 83.3520,
            phoneNumber = "+91 8942 200013",
            fareEstimate = "\"Good sarvice, value for money\" · Open 24h",
            available24x7 = true
        ),
        TransportService(
            id = "trans_14",
            name = "VARTHALI TRAVELS (వార్తాళి ట్రావెల్స్)",
            type = "Travel agency (4.1★ · 14 reviews)",
            address = "Andhra Pradesh",
            latitude = 17.7050,
            longitude = 83.3000,
            phoneNumber = "098853 37282",
            fareEstimate = "On-site services · Online appointments",
            available24x7 = false
        ),
        TransportService(
            id = "trans_15",
            name = "Patra travels",
            type = "Travel agency (4.3★ · 7 reviews)",
            address = "Paralakhemundi, Odisha (10+ years)",
            latitude = 17.7380,
            longitude = 83.3580,
            phoneNumber = "094378 34617",
            fareEstimate = "Provides: B2b & B2c Services · Open 24h",
            available24x7 = true
        ),
        TransportService(
            id = "trans_16",
            name = "KVR Travels Naveen Pathapatnam",
            type = "Travel agency (3.4★ · 50 reviews)",
            address = "Antharaba, Andhra Pradesh (7+ years)",
            latitude = 18.4500,
            longitude = 84.0800,
            phoneNumber = "+91 8942 200016",
            fareEstimate = "\"Caring and safeguarding\" · Open 24h",
            available24x7 = true
        ),
        TransportService(
            id = "trans_17",
            name = "Pathapatnam Car Travels and Services",
            type = "Travel agency (4.3★ · 7 reviews)",
            address = "Antharaba, Andhra Pradesh (3+ years)",
            latitude = 18.4520,
            longitude = 84.0820,
            phoneNumber = "+91 8942 200017",
            fareEstimate = "On-site services · Online appointments",
            available24x7 = true
        ),
        TransportService(
            id = "trans_18",
            name = "JAI GANESH TOUR & TRAVELS",
            type = "Travel agency (4.9★ · 7 reviews)",
            address = "Paralakhemundi, Odisha",
            latitude = 17.7220,
            longitude = 83.3420,
            phoneNumber = "+91 8942 200018",
            fareEstimate = "\"Low cost, nice service\" · Open 24h",
            available24x7 = true
        ),
        TransportService(
            id = "trans_19",
            name = "Vihari Travels",
            type = "Travel agency (5.0★ · 87 reviews)",
            address = "Andhra Pradesh (7+ years)",
            latitude = 18.7650,
            longitude = 84.4150,
            phoneNumber = "090147 23980",
            fareEstimate = "\"Best travels in PALASA Low price, High maintenance\"",
            available24x7 = true
        ),
        TransportService(
            id = "trans_20",
            name = "SRI ARUNACHALA TOURS AND TRAVELS",
            type = "Travel agency (5.0★ · 18 reviews)",
            address = "Palakonda, Andhra Pradesh (3+ years)",
            latitude = 18.5980,
            longitude = 83.7550,
            phoneNumber = "083742 12970",
            fareEstimate = "On-site services · Open 24 hours",
            available24x7 = true
        )
    )

    private val _transportServices = MutableStateFlow<List<TransportService>>(masterTransportList)
    val transportServices: StateFlow<List<TransportService>> = _transportServices.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _transportRadiusKm = MutableStateFlow(15)
    val transportRadiusKm: StateFlow<Int> = _transportRadiusKm.asStateFlow()

    fun setTransportRadius(radiusKm: Int, userLat: Double, userLng: Double) {
        _transportRadiusKm.value = radiusKm
        refreshTransportServices(userLat, userLng, radiusKm)
    }

    fun refreshTransportServices(userLat: Double, userLng: Double, radiusKm: Int = _transportRadiusKm.value) {
        coroutineScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            // Constant constant list as requested without filtering out
            val listWithDist = masterTransportList.map { service ->
                val dist = VerifiedHealthcareData.calculateDistanceMeters(userLat, userLng, service.latitude, service.longitude)
                val driveMin = (dist / 450f).toInt().coerceAtLeast(2)
                service.copy(
                    distanceMeters = dist,
                    estimatedDriveMinutes = driveMin
                )
            }
            _transportServices.value = listWithDist
            _isLoading.value = false
        }
    }
}

