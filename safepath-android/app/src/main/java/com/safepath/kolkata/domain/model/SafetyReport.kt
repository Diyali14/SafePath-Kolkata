package com.safepath.kolkata.domain.model

import kotlinx.serialization.Serializable

enum class ReportCategory(val displayName: String) {
    UNSAFE_LOCATION("Unsafe Location"),
    INCIDENT("Incident"),
    HARASSMENT("Harassment"),
    POOR_LIGHTING("Poor Lighting"),
    SUSPICIOUS_ACTIVITY("Suspicious Activity"),
    ISOLATED_AREA("Isolated Area"),
    OTHER("Other Safety Concern")
}

enum class ReportStatus {
    PENDING,
    VERIFIED,
    RESOLVED
}

@Serializable
data class SafetyReport(
    val id: String,
    val category: ReportCategory,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrl: String? = null,
    val verificationCount: Int = 0,
    val status: ReportStatus = ReportStatus.PENDING,
    val isUserVerified: Boolean = false,
    // Anonymous reporter attribution to protect user identity
    val reporterAlias: String = "Community Member"
)
