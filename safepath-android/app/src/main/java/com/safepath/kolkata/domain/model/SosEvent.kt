package com.safepath.kolkata.domain.model

import kotlinx.serialization.Serializable

enum class SosStatus {
    COUNTDOWN_ACTIVE,
    TRIGGERED,
    DELIVERED_TO_BACKEND,
    OFFLINE_SAVED,
    FAILED,
    RESOLVED
}

@Serializable
data class SosEvent(
    val id: String,
    val userId: String,
    val latitude: Double,
    val longitude: Double,
    val address: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: SosStatus = SosStatus.TRIGGERED,
    val notifiedContactIds: List<String> = emptyList(),
    val backendConfirmed: Boolean = false,
    val errorMessage: String? = null
)
