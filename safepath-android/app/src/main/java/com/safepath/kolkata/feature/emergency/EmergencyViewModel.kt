package com.safepath.kolkata.feature.emergency

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.*
import com.safepath.kolkata.domain.repository.EmergencyRepository
import com.safepath.kolkata.domain.repository.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SosUiState(
    val countdownSeconds: Int = 5,
    val isCountdownActive: Boolean = false,
    val sosEvent: SosEvent? = null,
    val contacts: List<EmergencyContact> = emptyList(),
    val nearbyServices: List<EmergencyService> = emptyList(),
    val emergencyNumber: String = "112",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentLocation: LocationPoint = LocationPoint.DEFAULT_KOLKATA
)

data class ContactFormState(
    val id: String? = null,
    val name: String = "",
    val phone: String = "",
    val relationship: String = "Family",
    val isPrimary: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class EmergencyViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val emergencyRepository: EmergencyRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SosUiState())
    val uiState = _uiState.asStateFlow()

    private val _contactFormState = MutableStateFlow(ContactFormState())
    val contactFormState = _contactFormState.asStateFlow()

    private var countdownJob: Job? = null

    init {
        _uiState.update { it.copy(emergencyNumber = emergencyRepository.getEmergencyDialNumber()) }
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            emergencyRepository.getEmergencyContacts().collect { list ->
                _uiState.update { it.copy(contacts = list) }
            }
        }

        viewModelScope.launch {
            locationRepository.getCurrentLocation().collect { loc ->
                _uiState.update { it.copy(currentLocation = loc) }
                loadNearbyEmergencyServices(loc)
            }
        }
    }

    private fun loadNearbyEmergencyServices(loc: LocationPoint) {
        viewModelScope.launch {
            val res = emergencyRepository.getNearbyEmergencyServices(loc)
            if (res is Resource.Success) {
                _uiState.update { it.copy(nearbyServices = res.data) }
            }
        }
    }

    fun startCountdown() {
        countdownJob?.cancel()
        _uiState.update { it.copy(isCountdownActive = true, countdownSeconds = 5, errorMessage = null) }

        countdownJob = viewModelScope.launch {
            var count = 5
            while (count > 0) {
                delay(1000)
                count--
                _uiState.update { it.copy(countdownSeconds = count) }
            }
            _uiState.update { it.copy(isCountdownActive = false) }
            triggerSosAlert()
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        _uiState.update { it.copy(isCountdownActive = false, countdownSeconds = 5) }
    }

    private fun triggerSosAlert() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val loc = _uiState.value.currentLocation
            val res = emergencyRepository.triggerSos(loc)
            when (res) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, sosEvent = res.data) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
                Resource.Loading -> {}
            }
        }
    }

    fun dialEmergencyNumber(customNumber: String? = null) {
        val numberToDial = customNumber ?: _uiState.value.emergencyNumber
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$numberToDial")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (ignored: Exception) { }
    }

    // CONTACT FORM MANAGEMENT
    fun onContactNameChange(value: String) = _contactFormState.update { it.copy(name = value, errorMessage = null) }
    fun onContactPhoneChange(value: String) = _contactFormState.update { it.copy(phone = value, errorMessage = null) }
    fun onContactRelationshipChange(value: String) = _contactFormState.update { it.copy(relationship = value, errorMessage = null) }
    fun onContactPrimaryChange(value: Boolean) = _contactFormState.update { it.copy(isPrimary = value) }

    fun prepareEditContact(contact: EmergencyContact) {
        _contactFormState.value = ContactFormState(
            id = contact.id,
            name = contact.name,
            phone = contact.phoneNumber,
            relationship = contact.relationship,
            isPrimary = contact.isPrimary
        )
    }

    fun resetContactForm() {
        _contactFormState.value = ContactFormState()
    }

    fun saveContact() {
        val form = _contactFormState.value
        if (form.name.isBlank()) {
            _contactFormState.update { it.copy(errorMessage = "Please enter the contact's name.") }
            return
        }
        if (!EmergencyContact.isValidIndianPhone(form.phone.trim())) {
            _contactFormState.update { it.copy(errorMessage = "Please enter a valid 10-digit Indian phone number.") }
            return
        }

        viewModelScope.launch {
            _contactFormState.update { it.copy(isLoading = true, errorMessage = null) }
            if (form.id == null) {
                // Add new
                val res = emergencyRepository.addContact(
                    form.name.trim(),
                    form.phone.trim(),
                    form.relationship,
                    form.isPrimary
                )
                when (res) {
                    is Resource.Success -> _contactFormState.update { it.copy(isLoading = false, isSuccess = true) }
                    is Resource.Error -> _contactFormState.update { it.copy(isLoading = false, errorMessage = res.message) }
                    Resource.Loading -> {}
                }
            } else {
                // Update
                val contact = EmergencyContact(
                    id = form.id,
                    name = form.name.trim(),
                    phoneNumber = form.phone.trim(),
                    relationship = form.relationship,
                    isPrimary = form.isPrimary
                )
                val res = emergencyRepository.updateContact(contact)
                when (res) {
                    is Resource.Success -> _contactFormState.update { it.copy(isLoading = false, isSuccess = true) }
                    is Resource.Error -> _contactFormState.update { it.copy(isLoading = false, errorMessage = res.message) }
                    Resource.Loading -> {}
                }
            }
        }
    }

    fun deleteContact(contactId: String) {
        viewModelScope.launch {
            emergencyRepository.deleteContact(contactId)
        }
    }

    fun setPrimaryContact(contactId: String) {
        viewModelScope.launch {
            emergencyRepository.setPrimaryContact(contactId)
        }
    }
}
