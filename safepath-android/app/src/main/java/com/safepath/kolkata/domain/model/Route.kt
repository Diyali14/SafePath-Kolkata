package com.safepath.kolkata.domain.model

import kotlinx.serialization.Serializable

enum class RoutePreference {
    FASTEST,
    SAFEST,
    BALANCED
}

enum class RiskLevel {
    LOW,
    MODERATE,
    HIGH,
    UNKNOWN
}

@Serializable
data class LatLng(
    val latitude: Double,
    val longitude: Double
)

@Serializable
data class RouteStep(
    val instruction: String,
    val distanceMeters: Double,
    val durationSeconds: Long,
    val streetName: String,
    val maneuver: String = "straight"
)

@Serializable
data class Route(
    val id: String,
    val name: String,
    val source: LocationPoint,
    val destination: LocationPoint,
    val polyline: List<LatLng>,
    val distanceMeters: Double,
    val durationSeconds: Long,
    val preference: RoutePreference,
    val steps: List<RouteStep> = emptyList(),
    // Future ML Safety Prediction Architecture Fields (Nullable/Optional)
    val riskScore: Float? = null,
    val riskLevel: RiskLevel? = null,
    val confidence: Float? = null,
    val riskFactors: List<String>? = null,
    val modelVersion: String? = null,
    val evaluatedAt: String? = null
) {
    val distanceKmString: String
        get() = String.format("%.1f km", distanceMeters / 1000.0)

    val durationMinutesString: String
        get() {
            val mins = (durationSeconds / 60).toInt()
            return if (mins >= 60) {
                val hours = mins / 60
                val remMins = mins % 60
                "${hours}h ${remMins}m"
            } else {
                "${mins} mins"
            }
        }

    val hasSafetyPrediction: Boolean
        get() = riskScore != null && riskLevel != null && riskLevel != RiskLevel.UNKNOWN
}
