package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Hospital

@Entity(tableName = "hospitals")
data class HospitalEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val type: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double,
    val userRatingsTotal: Int,
    val phoneNumber: String?,
    val website: String?,
    val isOpen: Boolean?,
    val openingHours: String?,
    val isGovernment: Boolean,
    val isPrivate: Boolean,
    val hasEmergencyCare: Boolean,
    val servicesCsv: String,
    val verified: Boolean,
    val photoUrl: String?,
    val cachedTimestamp: Long = System.currentTimeMillis()
) {
    fun toDomainModel(distanceMeters: Float = 0f): Hospital {
        return Hospital(
            id = id,
            name = name,
            type = type,
            address = address,
            latitude = latitude,
            longitude = longitude,
            rating = rating,
            userRatingsTotal = userRatingsTotal,
            phoneNumber = phoneNumber,
            website = website,
            isOpen = isOpen,
            openingHours = openingHours,
            isGovernment = isGovernment,
            isPrivate = isPrivate,
            hasEmergencyCare = hasEmergencyCare,
            distanceMeters = distanceMeters,
            estimatedDriveMinutes = (distanceMeters / 500f).toInt().coerceAtLeast(2),
            services = if (servicesCsv.isNotBlank()) servicesCsv.split("|") else emptyList(),
            doctors = emptyList(),
            verified = verified,
            photoUrl = photoUrl,
            isCached = true
        )
    }

    companion object {
        fun fromDomainModel(h: Hospital): HospitalEntity {
            return HospitalEntity(
                id = h.id,
                name = h.name,
                type = h.type,
                address = h.address,
                latitude = h.latitude,
                longitude = h.longitude,
                rating = h.rating,
                userRatingsTotal = h.userRatingsTotal,
                phoneNumber = h.phoneNumber,
                website = h.website,
                isOpen = h.isOpen,
                openingHours = h.openingHours,
                isGovernment = h.isGovernment,
                isPrivate = h.isPrivate,
                hasEmergencyCare = h.hasEmergencyCare,
                servicesCsv = h.services.joinToString("|"),
                verified = h.verified,
                photoUrl = h.photoUrl
            )
        }
    }
}
