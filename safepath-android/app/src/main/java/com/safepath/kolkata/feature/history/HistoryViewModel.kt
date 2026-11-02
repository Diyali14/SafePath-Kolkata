package com.safepath.kolkata.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safepath.kolkata.domain.model.Route
import com.safepath.kolkata.domain.repository.RouteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val routes: List<Route> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val routeRepository: RouteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeHistory()
    }

    private fun observeHistory() {
        viewModelScope.launch {
            routeRepository.getRouteHistory().collect { list ->
                _uiState.update { it.copy(routes = list) }
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            routeRepository.clearRouteHistory()
        }
    }
}
