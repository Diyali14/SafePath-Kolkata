package com.safepath.kolkata.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.LocationPoint
import com.safepath.kolkata.domain.model.SavedPlace
import com.safepath.kolkata.domain.repository.LocationRepository
import com.safepath.kolkata.domain.repository.SavedPlaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val sourceQuery: String = "Current Location",
    val destinationQuery: String = "",
    val selectedSource: LocationPoint = LocationPoint.DEFAULT_KOLKATA,
    val selectedDestination: LocationPoint? = null,
    val activeField: ActiveSearchField = ActiveSearchField.DESTINATION,
    val suggestions: List<LocationPoint> = emptyList(),
    val savedPlaces: List<SavedPlace> = emptyList(),
    val isLoading: Boolean = false,
    val canGenerateRoute: Boolean = false
)

enum class ActiveSearchField {
    SOURCE,
    DESTINATION
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val locationRepository: LocationRepository,
    private val savedPlaceRepository: SavedPlaceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()

    private var searchDebounceJob: Job? = null

    init {
        // Init with current GPS location
        viewModelScope.launch {
            locationRepository.getCurrentLocation().collect { loc ->
                _uiState.update {
                    if (it.selectedSource == LocationPoint.DEFAULT_KOLKATA) {
                        it.copy(
                            selectedSource = loc,
                            sourceQuery = loc.displayName
                        )
                    } else it
                }
            }
        }

        // Init saved places
        viewModelScope.launch {
            savedPlaceRepository.getSavedPlaces().collect { places ->
                _uiState.update { it.copy(savedPlaces = places) }
            }
        }
    }

    fun onSourceQueryChange(query: String) {
        _uiState.update { it.copy(sourceQuery = query, activeField = ActiveSearchField.SOURCE) }
        debounceSearch(query)
    }

    fun onDestinationQueryChange(query: String) {
        _uiState.update { it.copy(destinationQuery = query, activeField = ActiveSearchField.DESTINATION) }
        debounceSearch(query)
    }

    private fun debounceSearch(query: String) {
        searchDebounceJob?.cancel()
        if (query.length < 2) {
            _uiState.update { it.copy(suggestions = emptyList(), isLoading = false) }
            return
        }

        searchDebounceJob = viewModelScope.launch {
            delay(300) // 300ms debounce
            _uiState.update { it.copy(isLoading = true) }
            val res = locationRepository.searchLocations(query)
            if (res is Resource.Success) {
                _uiState.update { it.copy(suggestions = res.data, isLoading = false) }
            } else {
                _uiState.update { it.copy(suggestions = emptyList(), isLoading = false) }
            }
        }
    }

    fun onSelectLocation(point: LocationPoint) {
        if (_uiState.value.activeField == ActiveSearchField.SOURCE) {
            _uiState.update {
                it.copy(
                    selectedSource = point,
                    sourceQuery = point.displayName,
                    suggestions = emptyList(),
                    canGenerateRoute = it.selectedDestination != null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    selectedDestination = point,
                    destinationQuery = point.displayName,
                    suggestions = emptyList(),
                    canGenerateRoute = true
                )
            }
        }
    }

    fun swapSourceAndDestination() {
        _uiState.update {
            val dest = it.selectedDestination ?: return@update it
            it.copy(
                selectedSource = dest,
                sourceQuery = dest.displayName,
                selectedDestination = it.selectedSource,
                destinationQuery = it.selectedSource.displayName,
                canGenerateRoute = true
            )
        }
    }

    fun selectSavedPlace(place: SavedPlace) {
        val point = LocationPoint(
            latitude = place.latitude,
            longitude = place.longitude,
            name = place.name,
            address = place.address
        )
        onSelectLocation(point)
    }
}
