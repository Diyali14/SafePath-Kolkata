package com.safepath.kolkata.feature.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.*
import com.safepath.kolkata.domain.repository.LocationRepository
import com.safepath.kolkata.domain.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReportsUiState(
    val reports: List<SafetyReport> = emptyList(),
    val filteredReports: List<SafetyReport> = emptyList(),
    val selectedCategory: ReportCategory? = null,
    val selectedReport: SafetyReport? = null,
    val currentLocation: LocationPoint = LocationPoint.DEFAULT_KOLKATA,
    val isMapView: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class CreateReportUiState(
    val category: ReportCategory = ReportCategory.POOR_LIGHTING,
    val description: String = "",
    val location: LocationPoint = LocationPoint.DEFAULT_KOLKATA,
    val imageUrl: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val reportRepository: ReportRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState = _uiState.asStateFlow()

    private val _createState = MutableStateFlow(CreateReportUiState())
    val createState = _createState.asStateFlow()

    init {
        observeReports()
        loadCurrentLocation()
    }

    private fun observeReports() {
        viewModelScope.launch {
            reportRepository.getAllReports().collect { list ->
                _uiState.update {
                    it.copy(
                        reports = list,
                        filteredReports = filterReports(list, it.selectedCategory)
                    )
                }
            }
        }
    }

    private fun loadCurrentLocation() {
        viewModelScope.launch {
            locationRepository.getCurrentLocation().collect { loc ->
                _uiState.update { it.copy(currentLocation = loc) }
                _createState.update { it.copy(location = loc) }
            }
        }
    }

    private fun filterReports(list: List<SafetyReport>, category: ReportCategory?): List<SafetyReport> {
        return if (category == null) list else list.filter { it.category == category }
    }

    fun selectCategoryFilter(category: ReportCategory?) {
        _uiState.update {
            it.copy(
                selectedCategory = category,
                filteredReports = filterReports(it.reports, category)
            )
        }
    }

    fun toggleMapView(isMap: Boolean) {
        _uiState.update { it.copy(isMapView = isMap) }
    }

    fun loadReportDetails(reportId: String) {
        viewModelScope.launch {
            val res = reportRepository.getReportById(reportId)
            if (res is Resource.Success) {
                _uiState.update { it.copy(selectedReport = res.data) }
            }
        }
    }

    fun verifyReport(reportId: String) {
        viewModelScope.launch {
            reportRepository.verifyReport(reportId)
            loadReportDetails(reportId)
        }
    }

    // CREATE REPORT
    fun onCategoryChange(cat: ReportCategory) = _createState.update { it.copy(category = cat) }
    fun onDescriptionChange(desc: String) = _createState.update { it.copy(description = desc, errorMessage = null) }
    fun onLocationChange(loc: LocationPoint) = _createState.update { it.copy(location = loc) }
    fun onImageAttached(url: String?) = _createState.update { it.copy(imageUrl = url) }

    fun submitReport() {
        val state = _createState.value
        if (state.description.isBlank() || state.description.length < 10) {
            _createState.update { it.copy(errorMessage = "Please enter a detailed description (min 10 characters).") }
            return
        }

        viewModelScope.launch {
            _createState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = reportRepository.submitReport(
                category = state.category,
                description = state.description.trim(),
                location = state.location,
                imageUrl = state.imageUrl
            )
            when (res) {
                is Resource.Success -> {
                    _createState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                is Resource.Error -> {
                    _createState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
                Resource.Loading -> {}
            }
        }
    }

    fun resetCreateState() {
        _createState.value = CreateReportUiState(location = _uiState.value.currentLocation)
    }
}
