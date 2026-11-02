package com.safepath.kolkata.data.remote

import com.safepath.kolkata.core.security.EncryptedStorage
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val encryptedStorage: EncryptedStorage
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Skip adding auth header for login, register, refresh
        val urlPath = originalRequest.url.encodedPath
        if (urlPath.contains("auth/login") ||
            urlPath.contains("auth/register") ||
            urlPath.contains("auth/refresh") ||
            urlPath.contains("auth/pin/recovery")
        ) {
            return chain.proceed(originalRequest)
        }

        val token = encryptedStorage.accessToken
        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")

        if (!token.isNullOrEmpty()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())

        // If 401 Unauthorized is returned, clear the access token so session expiry is triggered
        if (response.code == 401) {
            encryptedStorage.accessToken = null
        }

        return response
    }
}
