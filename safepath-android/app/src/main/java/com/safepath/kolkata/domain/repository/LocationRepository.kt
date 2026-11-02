package com.safepath.kolkata.domain.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.LocationPoint
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun getCurrentLocation(): Flow<LocationPoint>
    suspend fun searchLocations(query: String): Resource<List<LocationPoint>>
    suspend fun reverseGeocode(latitude: Double, longitude: Double): Resource<LocationPoint>
}
