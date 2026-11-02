package com.safepath.kolkata.domain.model

import kotlinx.serialization.Serializable

enum class EmergencyServiceType(val displayName: String) {
    POLICE("Police Station"),
    HOSPITAL("Hospital / Medical"),
    WOMEN_HELPLINE("Women's Helpline"),
    AMBULANCE("Ambulance Service")
}

@Serializable
data class EmergencyService(
    val id: String,
    val name: String,
    val type: EmergencyServiceType,
    val phoneNumber: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Double = 0.0
) {
    val distanceFormatted: String
        get() = if (distanceMeters >= 1000) {
            String.format("%.1f km", distanceMeters / 1000.0)
        } else {
            "${distanceMeters.toInt()} m"
        }
}

@Serializable
data class SafetyZone(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Double,
    val riskScore: Float? = null, // Nullable for ML preparation
    val riskLevel: RiskLevel = RiskLevel.UNKNOWN,
    val description: String = "",
    val policeStationNear: String = "",
    val hasLighting: Boolean = true
)
