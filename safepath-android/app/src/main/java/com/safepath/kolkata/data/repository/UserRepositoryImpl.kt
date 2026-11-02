package com.safepath.kolkata.data.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.core.security.EncryptedStorage
import com.safepath.kolkata.data.remote.api.SafePathApiService
import com.safepath.kolkata.data.remote.dto.UpdateUserRequestDto
import com.safepath.kolkata.domain.model.User
import com.safepath.kolkata.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val apiService: SafePathApiService,
    private val encryptedStorage: EncryptedStorage
) : UserRepository {

    override suspend fun getCurrentUser(): Resource<User> {
        return try {
            if (!encryptedStorage.isDemoMode) {
                val response = apiService.getCurrentUser()
                if (response.isSuccessful && response.body() != null) {
                    val dto = response.body()!!
                    encryptedStorage.userName = dto.fullName
                    encryptedStorage.userEmail = dto.email
                    encryptedStorage.userPhone = dto.phoneNumber
                    Resource.Success(
                        User(
                            id = dto.id,
                            fullName = dto.fullName,
                            email = dto.email,
                            phoneNumber = dto.phoneNumber,
                            city = dto.city,
                            isBiometricEnabled = encryptedStorage.isBiometricEnabled,
                            hasPinSet = encryptedStorage.hasPin()
                        )
                    )
                } else {
                    fallbackUser()
                }
            } else {
                fallbackUser()
            }
        } catch (e: Exception) {
            fallbackUser()
        }
    }

    private fun fallbackUser(): Resource<User> {
        val user = User(
            id = encryptedStorage.userId ?: "user_kolkata_01",
            fullName = encryptedStorage.userName ?: "Ananya Sen",
            email = encryptedStorage.userEmail ?: "ananya.sen@example.com",
            phoneNumber = encryptedStorage.userPhone ?: "9830012345",
            city = "Kolkata",
            isBiometricEnabled = encryptedStorage.isBiometricEnabled,
            hasPinSet = encryptedStorage.hasPin()
        )
        return Resource.Success(user)
    }

    override suspend fun updateProfile(
        fullName: String,
        phoneNumber: String,
        city: String
    ): Resource<User> {
        encryptedStorage.userName = fullName
        encryptedStorage.userPhone = phoneNumber

        return try {
            if (!encryptedStorage.isDemoMode) {
                val response = apiService.updateCurrentUser(
                    UpdateUserRequestDto(fullName, phoneNumber, city)
                )
                if (response.isSuccessful && response.body() != null) {
                    val dto = response.body()!!
                    Resource.Success(
                        User(
                            id = dto.id,
                            fullName = dto.fullName,
                            email = dto.email,
                            phoneNumber = dto.phoneNumber,
                            city = dto.city
                        )
                    )
                } else {
                    fallbackUser()
                }
            } else {
                fallbackUser()
            }
        } catch (e: Exception) {
            fallbackUser()
        }
    }

    override suspend fun deleteAccount(): Resource<Unit> {
        try {
            if (!encryptedStorage.isDemoMode) {
                apiService.deleteCurrentUser()
            }
        } catch (ignored: Exception) { }
        encryptedStorage.clearAll()
        return Resource.Success(Unit)
    }

    override fun getBaseUrl(): String = encryptedStorage.baseUrl

    override fun setBaseUrl(url: String) {
        encryptedStorage.baseUrl = url
    }

    override fun isDemoMode(): Boolean = encryptedStorage.isDemoMode

    override fun setDemoMode(enabled: Boolean) {
        encryptedStorage.isDemoMode = enabled
    }
}
