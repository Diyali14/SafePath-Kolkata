package com.safepath.kolkata.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.User
import com.safepath.kolkata.domain.repository.AuthRepository
import com.safepath.kolkata.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val baseUrl: String = "",
    val isDemoMode: Boolean = true,
    val isBiometricEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoggedOut: Boolean = false
)

data class EditProfileFormState(
    val fullName: String = "",
    val phone: String = "",
    val city: String = "Kolkata",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    private val _editFormState = MutableStateFlow(EditProfileFormState())
    val editFormState = _editFormState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    baseUrl = userRepository.getBaseUrl(),
                    isDemoMode = userRepository.isDemoMode(),
                    isBiometricEnabled = authRepository.isBiometricEnabled()
                )
            }
            val res = userRepository.getCurrentUser()
            if (res is Resource.Success) {
                _uiState.update { it.copy(user = res.data) }
                _editFormState.update {
                    it.copy(
                        fullName = res.data.fullName,
                        phone = res.data.phoneNumber,
                        city = res.data.city
                    )
                }
            }
        }
    }

    fun onEditNameChange(value: String) = _editFormState.update { it.copy(fullName = value, errorMessage = null) }
    fun onEditPhoneChange(value: String) = _editFormState.update { it.copy(phone = value, errorMessage = null) }

    fun saveProfile() {
        val form = _editFormState.value
        if (form.fullName.isBlank()) {
            _editFormState.update { it.copy(errorMessage = "Full name cannot be empty.") }
            return
        }

        viewModelScope.launch {
            _editFormState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = userRepository.updateProfile(form.fullName, form.phone, form.city)
            when (res) {
                is Resource.Success -> {
                    _editFormState.update { it.copy(isLoading = false, isSuccess = true) }
                    _uiState.update { it.copy(user = res.data) }
                }
                is Resource.Error -> {
                    _editFormState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
                Resource.Loading -> {}
            }
        }
    }

    fun toggleBiometrics(enabled: Boolean) {
        authRepository.setBiometricEnabled(enabled)
        _uiState.update { it.copy(isBiometricEnabled = enabled) }
    }

    fun updateBaseUrl(url: String) {
        userRepository.setBaseUrl(url)
        _uiState.update { it.copy(baseUrl = url) }
    }

    fun toggleDemoMode(enabled: Boolean) {
        userRepository.setDemoMode(enabled)
        _uiState.update { it.copy(isDemoMode = enabled) }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(isLoggedOut = true) }
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            userRepository.deleteAccount()
            authRepository.logout()
            _uiState.update { it.copy(isLoggedOut = true) }
        }
    }
}
