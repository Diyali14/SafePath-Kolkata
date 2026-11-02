package com.safepath.kolkata.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val city: String = "Kolkata",
    val emergencyContactCount: Int = 0,
    val isBiometricEnabled: Boolean = false,
    val hasPinSet: Boolean = false
)

data class AuthSession(
    val user: User?,
    val accessToken: String?,
    val refreshToken: String?,
    val isAuthenticated: Boolean,
    val isPinLocked: Boolean
)
