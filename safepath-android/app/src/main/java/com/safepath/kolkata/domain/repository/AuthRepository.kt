package com.safepath.kolkata.domain.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.AuthSession
import com.safepath.kolkata.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getAuthSession(): Flow<AuthSession>
    suspend fun register(fullName: String, email: String, phone: String, password: String): Resource<User>
    suspend fun login(email: String, password: String): Resource<User>
    suspend fun logout(): Resource<Unit>
    suspend fun verifyPin(pin: String): Boolean
    fun setPin(pin: String)
    fun hasPin(): Boolean
    fun isLockedOut(): Boolean
    fun getRemainingLockoutSeconds(): Long
    fun getFailedAttempts(): Int
    suspend fun recoverPin(email: String, resetCode: String, newPin: String): Resource<Unit>
    fun setBiometricEnabled(enabled: Boolean)
    fun isBiometricEnabled(): Boolean
    fun setOnboardingCompleted(completed: Boolean)
    fun isOnboardingCompleted(): Boolean
}
