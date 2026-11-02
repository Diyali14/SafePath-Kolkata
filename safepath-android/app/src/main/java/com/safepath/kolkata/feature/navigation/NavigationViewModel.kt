package com.safepath.kolkata.feature.navigation

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.core.location.NavigationForegroundService
import com.safepath.kolkata.domain.model.*
import com.safepath.kolkata.domain.repository.LocationRepository
import com.safepath.kolkata.domain.repository.RouteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NavigationUiState(
    val route: Route? = null,
    val currentStepIndex: Int = 0,
    val remainingDistanceMeters: Double = 0.0,
    val remainingDurationSeconds: Long = 0,
    val currentLocation: LatLng = LatLng(22.5726, 88.3639),
    val isDeviationDetected: Boolean = false,
    val isRecalculating: Boolean = false,
    val isNavigating: Boolean = true
)

@HiltViewModel
class NavigationViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val routeRepository: RouteRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NavigationUiState())
    val uiState = _uiState.asStateFlow()

    private var navigationSimulationJob: Job? = null

    fun startNavigation(routeId: String) {
        viewModelScope.launch {
            val res = routeRepository.getRouteById(routeId)
            if (res is Resource.Success) {
                val route = res.data
                _uiState.update {
                    it.copy(
                        route = route,
                        remainingDistanceMeters = route.distanceMeters,
                        remainingDurationSeconds = route.durationSeconds,
                        currentLocation = route.polyline.firstOrNull() ?: LatLng(22.5726, 88.3639)
                    )
                }
                startForegroundService()
                startNavigationProgressSimulation(route)
            }
        }
    }

    private fun startForegroundService() {
        try {
            val intent = Intent(context, NavigationForegroundService::class.java)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (ignored: Exception) { }
    }

    private fun stopForegroundService() {
        try {
            val intent = Intent(context, NavigationForegroundService::class.java)
            context.stopService(intent)
        } catch (ignored: Exception) { }
    }

    private fun startNavigationProgressSimulation(route: Route) {
        navigationSimulationJob?.cancel()
        navigationSimulationJob = viewModelScope.launch {
            val points = route.polyline
            if (points.isEmpty()) return@launch

            for (i in points.indices) {
                delay(3000) // Progress every 3 seconds
                val fraction = 1.0 - (i.toDouble() / points.size)
                val remainingDist = (route.distanceMeters * fraction).coerceAtLeast(0.0)
                val remainingSec = (route.durationSeconds * fraction).toLong().coerceAtLeast(0)
                val stepIdx = ((i.toDouble() / points.size) * (route.steps.size - 1)).toInt().coerceIn(0, (route.steps.size - 1).coerceAtLeast(0))

                _uiState.update {
                    it.copy(
                        currentLocation = points[i],
                        remainingDistanceMeters = remainingDist,
                        remainingDurationSeconds = remainingSec,
                        currentStepIndex = stepIdx
                    )
                }
            }
        }
    }

    fun recalculate() {
        val currRoute = _uiState.value.route ?: return
        val currLoc = _uiState.value.currentLocation
        viewModelScope.launch {
            _uiState.update { it.copy(isRecalculating = true) }
            delay(1200)
            val res = routeRepository.recalculateRoute(
                LocationPoint(currLoc.latitude, currLoc.longitude, "Current Location"),
                currRoute.destination
            )
            if (res is Resource.Success) {
                val newRoute = res.data
                _uiState.update {
                    it.copy(
                        route = newRoute,
                        isDeviationDetected = false,
                        isRecalculating = false,
                        remainingDistanceMeters = newRoute.distanceMeters,
                        remainingDurationSeconds = newRoute.durationSeconds
                    )
                }
                startNavigationProgressSimulation(newRoute)
            } else {
                _uiState.update { it.copy(isRecalculating = false) }
            }
        }
    }

    fun exitNavigation() {
        navigationSimulationJob?.cancel()
        stopForegroundService()
        _uiState.update { it.copy(isNavigating = false) }
    }

    override fun onCleared() {
        super.onCleared()
        stopForegroundService()
    }
}
