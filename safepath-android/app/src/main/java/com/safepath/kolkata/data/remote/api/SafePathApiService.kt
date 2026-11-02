package com.safepath.kolkata.data.remote.api

import com.safepath.kolkata.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface SafePathApiService {

    // Authentication Endpoints
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<AuthResponseDto>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<AuthResponseDto>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequestDto): Response<TokenResponseDto>

    @POST("auth/logout")
    suspend fun logout(): Response<MessageResponse>

    @POST("auth/pin/recovery")
    suspend fun recoverPin(@Body request: PinRecoveryRequestDto): Response<MessageResponse>

    // Users Endpoints
    @GET("users/me")
    suspend fun getCurrentUser(): Response<UserDto>

    @PUT("users/me")
    suspend fun updateCurrentUser(@Body request: UpdateUserRequestDto): Response<UserDto>

    @DELETE("users/me")
    suspend fun deleteCurrentUser(): Response<MessageResponse>

    // Locations Endpoints
    @GET("locations/search")
    suspend fun searchLocations(@Query("q") query: String): Response<List<LocationSearchResultDto>>

    @GET("locations/reverse-geocode")
    suspend fun reverseGeocode(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double
    ): Response<ReverseGeocodeDto>

    // Routes Endpoints
    @POST("routes")
    suspend fun generateRoute(@Body request: RouteRequestDto): Response<RouteResponseDto>

    @GET("routes/{routeId}")
    suspend fun getRouteById(@Path("routeId") routeId: String): Response<RouteResponseDto>

    @POST("routes/{routeId}/recalculate")
    suspend fun recalculateRoute(
        @Path("routeId") routeId: String,
        @Body request: RecalculateRouteRequestDto
    ): Response<RouteResponseDto>

    @GET("routes/history")
    suspend fun getRouteHistory(): Response<List<RouteResponseDto>>

    // Emergency Endpoints
    @GET("emergency/contacts")
    suspend fun getEmergencyContacts(): Response<List<EmergencyContactDto>>

    @POST("emergency/contacts")
    suspend fun addEmergencyContact(@Body contact: CreateEmergencyContactDto): Response<EmergencyContactDto>

    @PUT("emergency/contacts/{id}")
    suspend fun updateEmergencyContact(
        @Path("id") id: String,
        @Body contact: CreateEmergencyContactDto
    ): Response<EmergencyContactDto>

    @DELETE("emergency/contacts/{id}")
    suspend fun deleteEmergencyContact(@Path("id") id: String): Response<MessageResponse>

    @POST("emergency/sos")
    suspend fun triggerSos(@Body request: SosTriggerRequestDto): Response<SosResponseDto>

    @GET("emergency/sos/{id}")
    suspend fun getSosStatus(@Path("id") id: String): Response<SosResponseDto>

    // Reports Endpoints
    @POST("reports")
    suspend fun createReport(@Body report: CreateSafetyReportDto): Response<SafetyReportDto>

    @GET("reports")
    suspend fun getAllReports(): Response<List<SafetyReportDto>>

    @GET("reports/nearby")
    suspend fun getNearbyReports(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("radius") radiusMeters: Double = 5000.0
    ): Response<List<SafetyReportDto>>

    @GET("reports/{id}")
    suspend fun getReportById(@Path("id") id: String): Response<SafetyReportDto>

    @POST("reports/{id}/verify")
    suspend fun verifyReport(@Path("id") id: String): Response<MessageResponse>

    // Saved Places Endpoints
    @GET("places/saved")
    suspend fun getSavedPlaces(): Response<List<SavedPlaceDto>>

    @POST("places/saved")
    suspend fun savePlace(@Body place: CreateSavedPlaceDto): Response<SavedPlaceDto>

    @DELETE("places/saved/{id}")
    suspend fun deleteSavedPlace(@Path("id") id: String): Response<MessageResponse>

    // Safety Dashboard & Zones Endpoints
    @GET("safety/nearby")
    suspend fun getNearbySafetyDashboard(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double
    ): Response<SafetyDashboardDto>

    @GET("safety/zones")
    suspend fun getSafetyZones(): Response<List<SafetyZoneDto>>
}
