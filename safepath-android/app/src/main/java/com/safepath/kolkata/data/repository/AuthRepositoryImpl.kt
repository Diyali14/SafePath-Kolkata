package com.safepath.kolkata.data.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.core.security.EncryptedStorage
import com.safepath.kolkata.data.remote.api.SafePathApiService
import com.safepath.kolkata.data.remote.dto.LoginRequestDto
import com.safepath.kolkata.data.remote.dto.PinRecoveryRequestDto
import com.safepath.kolkata.data.remote.dto.RegisterRequestDto
import com.safepath.kolkata.domain.model.AuthSession
import com.safepath.kolkata.domain.model.User
import com.safepath.kolkata.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val apiService: SafePathApiService,
    private val encryptedStorage: EncryptedStorage
) : AuthRepository {

    private val _authSession = MutableStateFlow(buildSession())

    private fun buildSession(): AuthSession {
        val token = encryptedStorage.accessToken
        val hasPin = encryptedStorage.hasPin()
        val userId = encryptedStorage.userId
        val user = if (userId != null) {
            User(
                id = userId,
                fullName = encryptedStorage.userName ?: "SafePath User",
                email = encryptedStorage.userEmail ?: "",
                phoneNumber = encryptedStorage.userPhone ?: "",
                isBiometricEnabled = encryptedStorage.isBiometricEnabled,
                hasPinSet = hasPin
            )
        } else null

        return AuthSession(
            user = user,
            accessToken = token,
            refreshToken = encryptedStorage.refreshToken,
            isAuthenticated = token != null || (encryptedStorage.isDemoMode && userId != null),
            isPinLocked = hasPin
        )
    }

    private fun refreshSession() {
        _authSession.value = buildSession()
    }

    override fun getAuthSession(): Flow<AuthSession> = _authSession.asStateFlow()

    override suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Resource<User> {
        return try {
            if (!encryptedStorage.isDemoMode) {
                val response = apiService.register(
                    RegisterRequestDto(fullName, email, phone, password)
                )
                if (response.isSuccessful && response.body() != null) {
                    val authBody = response.body()!!
                    encryptedStorage.accessToken = authBody.accessToken
                    encryptedStorage.refreshToken = authBody.refreshToken
                    encryptedStorage.userId = authBody.user.id
                    encryptedStorage.userName = authBody.user.fullName
                    encryptedStorage.userEmail = authBody.user.email
                    encryptedStorage.userPhone = authBody.user.phoneNumber
                    refreshSession()
                    Resource.Success(
                        User(
                            id = authBody.user.id,
                            fullName = authBody.user.fullName,
                            email = authBody.user.email,
                            phoneNumber = authBody.user.phoneNumber
                        )
                    )
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Registration failed: ${response.code()}")
                }
            } else {
                // Demo / Offline Mode
                val newId = UUID.randomUUID().toString()
                encryptedStorage.accessToken = "mock_jwt_access_token_${System.currentTimeMillis()}"
                encryptedStorage.refreshToken = "mock_jwt_refresh_token"
                encryptedStorage.userId = newId
                encryptedStorage.userName = fullName
                encryptedStorage.userEmail = email
                encryptedStorage.userPhone = phone
                refreshSession()
                Resource.Success(User(newId, fullName, email, phone, hasPinSet = false))
            }
        } catch (e: Exception) {
            if (encryptedStorage.isDemoMode) {
                val newId = UUID.randomUUID().toString()
                encryptedStorage.accessToken = "mock_jwt_access_token_${System.currentTimeMillis()}"
                encryptedStorage.userId = newId
                encryptedStorage.userName = fullName
                encryptedStorage.userEmail = email
                encryptedStorage.userPhone = phone
                refreshSession()
                Resource.Success(User(newId, fullName, email, phone, hasPinSet = false))
            } else {
                Resource.Error(e.localizedMessage ?: "Network connection error. Check backend server.", e)
            }
        }
    }

    override suspend fun login(email: String, password: String): Resource<User> {
        return try {
            if (!encryptedStorage.isDemoMode) {
                val response = apiService.login(LoginRequestDto(email, password))
                if (response.isSuccessful && response.body() != null) {
                    val authBody = response.body()!!
                    encryptedStorage.accessToken = authBody.accessToken
                    encryptedStorage.refreshToken = authBody.refreshToken
                    encryptedStorage.userId = authBody.user.id
                    encryptedStorage.userName = authBody.user.fullName
                    encryptedStorage.userEmail = authBody.user.email
                    encryptedStorage.userPhone = authBody.user.phoneNumber
                    refreshSession()
                    Resource.Success(
                        User(
                            id = authBody.user.id,
                            fullName = authBody.user.fullName,
                            email = authBody.user.email,
                            phoneNumber = authBody.user.phoneNumber,
                            hasPinSet = encryptedStorage.hasPin()
                        )
                    )
                } else {
                    Resource.Error("Invalid email or password.")
                }
            } else {
                // Demo Mode login
                val userId = encryptedStorage.userId ?: "user_kolkata_01"
                val userName = encryptedStorage.userName ?: "Ananya Sen"
                val userPhone = encryptedStorage.userPhone ?: "9830012345"
                encryptedStorage.accessToken = "mock_jwt_access_token_${System.currentTimeMillis()}"
                encryptedStorage.userId = userId
                encryptedStorage.userEmail = email
                encryptedStorage.userName = userName
                encryptedStorage.userPhone = userPhone
                refreshSession()
                Resource.Success(User(userId, userName, email, userPhone, hasPinSet = encryptedStorage.hasPin()))
            }
        } catch (e: Exception) {
            if (encryptedStorage.isDemoMode) {
                val userId = encryptedStorage.userId ?: "user_kolkata_01"
                val userName = encryptedStorage.userName ?: "Ananya Sen"
                val userPhone = encryptedStorage.userPhone ?: "9830012345"
                encryptedStorage.accessToken = "mock_jwt_access_token"
                encryptedStorage.userId = userId
                encryptedStorage.userEmail = email
                encryptedStorage.userName = userName
                encryptedStorage.userPhone = userPhone
                refreshSession()
                Resource.Success(User(userId, userName, email, userPhone, hasPinSet = encryptedStorage.hasPin()))
            } else {
                Resource.Error(e.localizedMessage ?: "Unable to connect to authentication server.", e)
            }
        }
    }

    override suspend fun logout(): Resource<Unit> {
        try {
            if (!encryptedStorage.isDemoMode) {
                apiService.logout()
            }
        } catch (ignored: Exception) {
            // Local logout should succeed even if network logout fails
        }
        encryptedStorage.accessToken = null
        encryptedStorage.refreshToken = null
        refreshSession()
        return Resource.Success(Unit)
    }

    override suspend fun verifyPin(pin: String): Boolean {
        val result = encryptedStorage.verifyPin(pin)
        if (result) {
            _authSession.value = _authSession.value.copy(isPinLocked = false)
        }
        return result
    }

    override fun setPin(pin: String) {
        encryptedStorage.setPin(pin)
        refreshSession()
    }

    override fun hasPin(): Boolean = encryptedStorage.hasPin()

    override fun isLockedOut(): Boolean = encryptedStorage.isLockedOut()

    override fun getRemainingLockoutSeconds(): Long = encryptedStorage.getRemainingLockoutSeconds()

    override fun getFailedAttempts(): Int = encryptedStorage.getFailedAttempts()

    override suspend fun recoverPin(email: String, resetCode: String, newPin: String): Resource<Unit> {
        return try {
            if (!encryptedStorage.isDemoMode) {
                val response = apiService.recoverPin(PinRecoveryRequestDto(email, resetCode, newPin))
                if (response.isSuccessful) {
                    encryptedStorage.setPin(newPin)
                    refreshSession()
                    Resource.Success(Unit)
                } else {
                    Resource.Error("Invalid recovery code or email.")
                }
            } else {
                // In demo mode, recovery code 123456 or any 6-digit code succeeds
                if (resetCode.length == 6) {
                    encryptedStorage.setPin(newPin)
                    refreshSession()
                    Resource.Success(Unit)
                } else {
                    Resource.Error("Invalid recovery code. Please enter the 6-digit code.")
                }
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "PIN recovery failed.", e)
        }
    }

    override fun setBiometricEnabled(enabled: Boolean) {
        encryptedStorage.isBiometricEnabled = enabled
        refreshSession()
    }

    override fun isBiometricEnabled(): Boolean = encryptedStorage.isBiometricEnabled

    override fun setOnboardingCompleted(completed: Boolean) {
        encryptedStorage.isOnboardingCompleted = completed
    }

    override fun isOnboardingCompleted(): Boolean = encryptedStorage.isOnboardingCompleted
}
