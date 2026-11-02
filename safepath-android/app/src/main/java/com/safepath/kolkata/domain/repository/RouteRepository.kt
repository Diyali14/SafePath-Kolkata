package com.safepath.kolkata.domain.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.LocationPoint
import com.safepath.kolkata.domain.model.Route
import com.safepath.kolkata.domain.model.RoutePreference
import kotlinx.coroutines.flow.Flow

interface RouteRepository {
    suspend fun getRoutes(
        source: LocationPoint,
        destination: LocationPoint
    ): Resource<Map<RoutePreference, Route>>

    suspend fun getRouteById(id: String): Resource<Route>

    suspend fun recalculateRoute(
        currentLocation: LocationPoint,
        destination: LocationPoint
    ): Resource<Route>

    fun getRouteHistory(): Flow<List<Route>>

    suspend fun saveRouteToHistory(route: Route)

    suspend fun clearRouteHistory()
}
