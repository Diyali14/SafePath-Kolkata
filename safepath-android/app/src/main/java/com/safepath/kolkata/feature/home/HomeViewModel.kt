package com.safepath.kolkata.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.*
import com.safepath.kolkata.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class HomeUiState(
    val userName: String = "Ananya",
    val greeting: String = "Welcome",
    val currentLocation: LocationPoint = LocationPoint.DEFAULT_KOLKATA,
    val savedPlaces: List<SavedPlace> = emptyList(),
    val recentRoutes: List<Route> = emptyList(),
    val emergencyContacts: List<EmergencyContact> = emptyList(),
    val nearbyReports: List<SafetyReport> = emptyList(),
    val nearbyServices: List<EmergencyService> = emptyList(),
    val isSafetyDataAvailable: Boolean = false, // Honest state
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val locationRepository: LocationRepository,
    private val savedPlaceRepository: SavedPlaceRepository,
    private val routeRepository: RouteRepository,
    private val emergencyRepository: EmergencyRepository,
    private val reportRepository: ReportRepository,
    private val safetyRepository: SafetyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadDashboardData()
        observeData()
    }

    private fun observeData() {
        // Observe Current Location
        viewModelScope.launch {
            locationRepository.getCurrentLocation().collect { loc ->
                _uiState.update { it.copy(currentLocation = loc) }
                loadNearbyResources(loc)
            }
        }

        // Observe Saved Places
        viewModelScope.launch {
            savedPlaceRepository.getSavedPlaces().collect { places ->
                _uiState.update { it.copy(savedPlaces = places) }
            }
        }

        // Observe Recent Trips
        viewModelScope.launch {
            routeRepository.getRouteHistory().collect { history ->
                _uiState.update { it.copy(recentRoutes = history) }
            }
        }

        // Observe Contacts
        viewModelScope.launch {
            emergencyRepository.getEmergencyContacts().collect { contacts ->
                _uiState.update { it.copy(emergencyContacts = contacts) }
            }
        }

        // Observe Reports
        viewModelScope.launch {
            reportRepository.getAllReports().collect { reports ->
                _uiState.update { it.copy(nearbyReports = reports.take(5)) }
            }
        }
    }

    private fun loadDashboardData() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greetingText = when (hour) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Safe travels tonight"
        }

        viewModelScope.launch {
            authRepository.getAuthSession().collect { session ->
                val name = session.user?.fullName?.split(" ")?.firstOrNull() ?: "Traveler"
                _uiState.update {
                    it.copy(
                        userName = name,
                        greeting = greetingText
                    )
                }
            }
        }
    }

    private fun loadNearbyResources(location: LocationPoint) {
        viewModelScope.launch {
            val servicesRes = emergencyRepository.getNearbyEmergencyServices(location)
            if (servicesRes is Resource.Success) {
                _uiState.update { it.copy(nearbyServices = servicesRes.data.take(4)) }
            }
        }
    }
}
