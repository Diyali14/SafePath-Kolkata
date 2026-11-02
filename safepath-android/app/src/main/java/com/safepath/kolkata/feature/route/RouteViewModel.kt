package com.safepath.kolkata.feature.route

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.*
import com.safepath.kolkata.domain.repository.RouteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RouteUiState(
    val routes: Map<RoutePreference, Route> = emptyMap(),
    val selectedPreference: RoutePreference = RoutePreference.FASTEST,
    val selectedRoute: Route? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class RouteViewModel @Inject constructor(
    private val routeRepository: RouteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RouteUiState())
    val uiState = _uiState.asStateFlow()

    fun loadRoutes(sourceLat: Double, sourceLng: Double, destLat: Double, destLng: Double) {
        val source = LocationPoint(sourceLat, sourceLng, "Start Location", "Kolkata")
        val destination = LocationPoint(destLat, destLng, "Destination", "Kolkata")

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = routeRepository.getRoutes(source, destination)
            when (res) {
                is Resource.Success -> {
                    val map = res.data
                    val currentPref = _uiState.value.selectedPreference
                    val route = map[currentPref] ?: map.values.firstOrNull()
                    _uiState.update {
                        it.copy(
                            routes = map,
                            selectedRoute = route,
                            isLoading = false
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
                Resource.Loading -> {}
            }
        }
    }

    fun selectPreference(pref: RoutePreference) {
        val route = _uiState.value.routes[pref]
        _uiState.update {
            it.copy(
                selectedPreference = pref,
                selectedRoute = route ?: it.selectedRoute
            )
        }
    }

    fun saveSelectedRouteToHistory() {
        val route = _uiState.value.selectedRoute ?: return
        viewModelScope.launch {
            routeRepository.saveRouteToHistory(route)
        }
    }
}
