package com.safepath.kolkata.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequestDto(
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val password: String
)

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String
)

@Serializable
data class RefreshTokenRequestDto(
    val refreshToken: String
)

@Serializable
data class TokenResponseDto(
    val accessToken: String,
    val refreshToken: String? = null,
    val expiresIn: Long = 86400
)

@Serializable
data class AuthResponseDto(
    val user: UserDto,
    val accessToken: String,
    val refreshToken: String,
    val message: String? = null
)

@Serializable
data class PinRecoveryRequestDto(
    val email: String,
    val resetCode: String,
    val newPin: String
)

@Serializable
data class UserDto(
    val id: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val city: String = "Kolkata",
    val emergencyContactCount: Int = 0,
    val isBiometricEnabled: Boolean = false,
    val hasPinSet: Boolean = false
)

@Serializable
data class UpdateUserRequestDto(
    val fullName: String,
    val phoneNumber: String,
    val city: String = "Kolkata"
)

@Serializable
data class LocationSearchResultDto(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val placeType: String = "point"
)

@Serializable
data class ReverseGeocodeDto(
    val address: String,
    val city: String = "Kolkata",
    val latitude: Double,
    val longitude: Double
)

@Serializable
data class LatLngDto(
    val latitude: Double,
    val longitude: Double
)

@Serializable
data class RouteStepDto(
    val instruction: String,
    val distanceMeters: Double,
    val durationSeconds: Long,
    val streetName: String,
    val maneuver: String = "straight"
)

@Serializable
data class RouteRequestDto(
    val sourceLat: Double,
    val sourceLng: Double,
    val destLat: Double,
    val destLng: Double,
    val preference: String = "FASTEST"
)

@Serializable
data class RecalculateRouteRequestDto(
    val currentLat: Double,
    val currentLng: Double,
    val destinationLat: Double,
    val destinationLng: Double
)

@Serializable
data class RouteResponseDto(
    val id: String,
    val name: String,
    val sourceName: String,
    val sourceAddress: String,
    val sourceLat: Double,
    val sourceLng: Double,
    val destName: String,
    val destAddress: String,
    val destLat: Double,
    val destLng: Double,
    val polyline: List<LatLngDto>,
    val distanceMeters: Double,
    val durationSeconds: Long,
    val preference: String,
    val steps: List<RouteStepDto> = emptyList(),
    // Future ML prediction preparation (Nullable)
    val riskScore: Float? = null,
    val riskLevel: String? = null,
    val confidence: Float? = null,
    val riskFactors: List<String>? = null,
    val modelVersion: String? = null,
    val evaluatedAt: String? = null
)

@Serializable
data class EmergencyContactDto(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val relationship: String,
    val isPrimary: Boolean = false
)

@Serializable
data class CreateEmergencyContactDto(
    val name: String,
    val phoneNumber: String,
    val relationship: String,
    val isPrimary: Boolean = false
)

@Serializable
data class SosTriggerRequestDto(
    val latitude: Double,
    val longitude: Double,
    val address: String = "",
    val triggerSource: String = "MANUAL_BUTTON"
)

@Serializable
data class SosResponseDto(
    val id: String,
    val userId: String,
    val latitude: Double,
    val longitude: Double,
    val address: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "TRIGGERED",
    val notifiedContactIds: List<String> = emptyList(),
    val backendConfirmed: Boolean = true,
    val message: String? = null
)

@Serializable
data class CreateSafetyReportDto(
    val category: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val imageUrl: String? = null
)

@Serializable
data class SafetyReportDto(
    val id: String,
    val category: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val timestamp: Long,
    val imageUrl: String? = null,
    val verificationCount: Int = 0,
    val status: String = "PENDING",
    val isUserVerified: Boolean = false,
    val reporterAlias: String = "Community Member"
)

@Serializable
data class SavedPlaceDto(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val type: String = "OTHER",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class CreateSavedPlaceDto(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val type: String = "OTHER"
)

@Serializable
data class SafetyZoneDto(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Double,
    val riskScore: Float? = null,
    val riskLevel: String = "UNKNOWN",
    val description: String = "",
    val policeStationNear: String = "",
    val hasLighting: Boolean = true
)

@Serializable
data class EmergencyServiceDto(
    val id: String,
    val name: String,
    val type: String,
    val phoneNumber: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Double = 0.0
)

@Serializable
data class SafetyDashboardDto(
    val totalActiveReports: Int = 0,
    val nearbyAlertCount: Int = 0,
    val safetyStatusSummary: String = "Safety data available for monitored zones",
    val zones: List<SafetyZoneDto> = emptyList(),
    val emergencyServices: List<EmergencyServiceDto> = emptyList()
)

@Serializable
data class MessageResponse(
    val message: String,
    val success: Boolean = true
)
