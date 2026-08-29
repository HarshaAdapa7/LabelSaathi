package com.example.data.repository

import android.content.Context
import com.example.BuildConfig
import com.example.data.local.HospitalDao
import com.example.data.local.HospitalEntity
import com.example.data.model.Hospital
import com.example.data.remote.PlacesApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

enum class HospitalFilter {
    ALL,
    GOVERNMENT,
    PRIVATE,
    EMERGENCY,
    HIGH_RATED,
    NEAREST
}

class HospitalRepository(
    private val context: Context,
    private val hospitalDao: HospitalDao,
    private val coroutineScope: CoroutineScope
) {
    private val _hospitals = MutableStateFlow<List<Hospital>>(emptyList())
    val hospitals: StateFlow<List<Hospital>> = _hospitals.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isOffline = MutableStateFlow(false)
    val isOffline: StateFlow<Boolean> = _isOffline.asStateFlow()

    private val _selectedFilter = MutableStateFlow(HospitalFilter.ALL)
    val selectedFilter: StateFlow<HospitalFilter> = _selectedFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchRadiusKm = MutableStateFlow(10)
    val searchRadiusKm: StateFlow<Int> = _searchRadiusKm.asStateFlow()

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val placesApi: PlacesApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://maps.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(PlacesApiService::class.java)
    }

    init {
        // Load initial cached hospitals if available
        coroutineScope.launch(Dispatchers.IO) {
            val cached = hospitalDao.getAllCachedHospitals().firstOrNull()
            if (!cached.isNullOrEmpty()) {
                _hospitals.value = cached.map { it.toDomainModel() }
            }
        }
    }

    fun setFilter(filter: HospitalFilter) {
        _selectedFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchRadiusKm(radiusKm: Int, userLat: Double, userLng: Double) {
        _searchRadiusKm.value = radiusKm
        refreshNearbyHospitals(userLat, userLng, radiusKm)
    }

    fun refreshNearbyHospitals(userLat: Double, userLng: Double, radiusKm: Int = _searchRadiusKm.value) {
        coroutineScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            val radiusMeters = radiusKm * 1000

            val fetchedList = VerifiedHealthcareData.getHospitalsForLocation(userLat, userLng, radiusMeters)

            // Cache into Room Database
            try {
                val entities = fetchedList.map { HospitalEntity.fromDomainModel(it) }
                hospitalDao.insertHospitals(entities)
            } catch (_: Exception) {}

            _hospitals.value = fetchedList
            _isLoading.value = false
        }
    }

    fun getFilteredHospitals(): List<Hospital> {
        val list = _hospitals.value
        val query = _searchQuery.value.trim().lowercase()
        val filter = _selectedFilter.value

        return list.filter { hospital ->
            val matchesQuery = query.isEmpty() ||
                    hospital.name.lowercase().contains(query) ||
                    hospital.address.lowercase().contains(query) ||
                    hospital.type.lowercase().contains(query) ||
                    hospital.services.any { it.lowercase().contains(query) }

            val matchesFilter = when (filter) {
                HospitalFilter.ALL -> true
                HospitalFilter.GOVERNMENT -> hospital.isGovernment
                HospitalFilter.PRIVATE -> hospital.isPrivate
                HospitalFilter.EMERGENCY -> hospital.hasEmergencyCare
                HospitalFilter.HIGH_RATED -> hospital.rating >= 4.2
                HospitalFilter.NEAREST -> true
            }

            matchesQuery && matchesFilter
        }.sortedWith { a, b ->
            when (filter) {
                HospitalFilter.HIGH_RATED -> b.rating.compareTo(a.rating)
                else -> a.distanceMeters.compareTo(b.distanceMeters)
            }
        }
    }

    suspend fun getHospitalById(id: String): Hospital? = withContext(Dispatchers.IO) {
        val inMemory = _hospitals.value.find { it.id == id }
        if (inMemory != null) return@withContext inMemory
        val entity = hospitalDao.getHospitalById(id)
        entity?.toDomainModel()
    }
}
