package com.safepath.kolkata.domain.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.User

interface UserRepository {
    suspend fun getCurrentUser(): Resource<User>
    suspend fun updateProfile(fullName: String, phoneNumber: String, city: String): Resource<User>
    suspend fun deleteAccount(): Resource<Unit>
    fun getBaseUrl(): String
    fun setBaseUrl(url: String)
    fun isDemoMode(): Boolean
    fun setDemoMode(enabled: Boolean)
}
