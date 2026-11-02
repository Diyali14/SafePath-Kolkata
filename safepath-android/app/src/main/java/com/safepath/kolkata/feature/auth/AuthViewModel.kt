package com.safepath.kolkata.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.EmergencyContact
import com.safepath.kolkata.domain.model.User
import com.safepath.kolkata.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val termsAccepted: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

data class PinUiState(
    val enteredPin: String = "",
    val confirmPin: String = "",
    val isLockedOut: Boolean = false,
    val remainingLockoutSeconds: Long = 0,
    val failedAttempts: Int = 0,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

data class RecoveryUiState(
    val email: String = "",
    val resetCode: String = "",
    val newPin: String = "",
    val confirmNewPin: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState = _registerState.asStateFlow()

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState = _loginState.asStateFlow()

    private val _pinState = MutableStateFlow(PinUiState())
    val pinState = _pinState.asStateFlow()

    private val _recoveryState = MutableStateFlow(RecoveryUiState())
    val recoveryState = _recoveryState.asStateFlow()

    private var lockoutTimerJob: Job? = null

    init {
        checkLockoutStatus()
    }

    // REGISTRATION
    fun onRegisterNameChange(value: String) = _registerState.update { it.copy(fullName = value, errorMessage = null) }
    fun onRegisterEmailChange(value: String) = _registerState.update { it.copy(email = value, errorMessage = null) }
    fun onRegisterPhoneChange(value: String) = _registerState.update { it.copy(phone = value, errorMessage = null) }
    fun onRegisterPasswordChange(value: String) = _registerState.update { it.copy(password = value, errorMessage = null) }
    fun onRegisterConfirmPasswordChange(value: String) = _registerState.update { it.copy(confirmPassword = value, errorMessage = null) }
    fun onTermsAcceptedChange(value: Boolean) = _registerState.update { it.copy(termsAccepted = value, errorMessage = null) }

    fun register() {
        val state = _registerState.value
        if (state.fullName.isBlank()) {
            _registerState.update { it.copy(errorMessage = "Please enter your full name.") }
            return
        }
        val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        if (!emailRegex.matches(state.email.trim())) {
            _registerState.update { it.copy(errorMessage = "Please enter a valid email address.") }
            return
        }
        if (!EmergencyContact.isValidIndianPhone(state.phone.trim())) {
            _registerState.update { it.copy(errorMessage = "Please enter a valid 10-digit Indian mobile number.") }
            return
        }
        if (state.password.length < 6) {
            _registerState.update { it.copy(errorMessage = "Password must be at least 6 characters.") }
            return
        }
        if (state.password != state.confirmPassword) {
            _registerState.update { it.copy(errorMessage = "Passwords do not match.") }
            return
        }
        if (!state.termsAccepted) {
            _registerState.update { it.copy(errorMessage = "Please accept the Terms & Privacy Protocol.") }
            return
        }

        viewModelScope.launch {
            _registerState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = authRepository.register(
                state.fullName.trim(),
                state.email.trim(),
                state.phone.trim(),
                state.password
            )
            when (res) {
                is Resource.Success -> {
                    _registerState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                is Resource.Error -> {
                    _registerState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
                Resource.Loading -> {}
            }
        }
    }

    // LOGIN
    fun onLoginEmailChange(value: String) = _loginState.update { it.copy(email = value, errorMessage = null) }
    fun onLoginPasswordChange(value: String) = _loginState.update { it.copy(password = value, errorMessage = null) }

    fun login() {
        val state = _loginState.value
        if (state.email.isBlank()) {
            _loginState.update { it.copy(errorMessage = "Please enter your email.") }
            return
        }
        if (state.password.isBlank()) {
            _loginState.update { it.copy(errorMessage = "Please enter your password.") }
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = authRepository.login(state.email.trim(), state.password)
            when (res) {
                is Resource.Success -> {
                    _loginState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                is Resource.Error -> {
                    _loginState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
                Resource.Loading -> {}
            }
        }
    }

    // PIN CREATION & CONFIRMATION
    fun onPinDigitEntered(digit: String) {
        if (_pinState.value.enteredPin.length < 4) {
            _pinState.update { it.copy(enteredPin = it.enteredPin + digit, errorMessage = null) }
        }
    }

    fun onPinDelete() {
        if (_pinState.value.enteredPin.isNotEmpty()) {
            _pinState.update { it.copy(enteredPin = it.enteredPin.dropLast(1), errorMessage = null) }
        }
    }

    fun clearPinInput() {
        _pinState.update { it.copy(enteredPin = "", errorMessage = null) }
    }

    fun saveCreatedPin(firstPin: String, confirmedPin: String): Boolean {
        if (firstPin != confirmedPin) {
            _pinState.update { it.copy(errorMessage = "PINs do not match. Please re-enter.") }
            return false
        }
        authRepository.setPin(confirmedPin)
        _pinState.update { it.copy(isSuccess = true) }
        return true
    }

    // PIN UNLOCK & LOCKOUT
    private fun checkLockoutStatus() {
        if (authRepository.isLockedOut()) {
            startLockoutCountdown(authRepository.getRemainingLockoutSeconds())
        } else {
            _pinState.update {
                it.copy(
                    isLockedOut = false,
                    failedAttempts = authRepository.getFailedAttempts()
                )
            }
        }
    }

    private fun startLockoutCountdown(seconds: Long) {
        lockoutTimerJob?.cancel()
        lockoutTimerJob = viewModelScope.launch {
            var rem = seconds
            while (rem > 0) {
                _pinState.update {
                    it.copy(
                        isLockedOut = true,
                        remainingLockoutSeconds = rem,
                        errorMessage = "Too many failed attempts. Locked for ${rem}s."
                    )
                }
                delay(1000)
                rem--
            }
            _pinState.update {
                it.copy(
                    isLockedOut = false,
                    remainingLockoutSeconds = 0,
                    errorMessage = null
                )
            }
        }
    }

    fun unlockWithPin() {
        if (authRepository.isLockedOut()) {
            checkLockoutStatus()
            return
        }
        val pin = _pinState.value.enteredPin
        if (pin.length != 4) return

        viewModelScope.launch {
            val verified = authRepository.verifyPin(pin)
            if (verified) {
                _pinState.update { it.copy(isSuccess = true, errorMessage = null) }
            } else {
                val attempts = authRepository.getFailedAttempts()
                if (authRepository.isLockedOut()) {
                    checkLockoutStatus()
                } else {
                    _pinState.update {
                        it.copy(
                            enteredPin = "",
                            failedAttempts = attempts,
                            errorMessage = "Incorrect PIN. $attempts of 5 attempts used."
                        )
                    }
                }
            }
        }
    }

    fun unlockWithBiometrics() {
        _pinState.update { it.copy(isSuccess = true, errorMessage = null) }
    }

    // PIN RECOVERY
    fun onRecoveryEmailChange(value: String) = _recoveryState.update { it.copy(email = value, errorMessage = null) }
    fun onRecoveryCodeChange(value: String) = _recoveryState.update { it.copy(resetCode = value, errorMessage = null) }
    fun onRecoveryNewPinChange(value: String) = _recoveryState.update { it.copy(newPin = value, errorMessage = null) }
    fun onRecoveryConfirmNewPinChange(value: String) = _recoveryState.update { it.copy(confirmNewPin = value, errorMessage = null) }

    fun submitPinRecovery() {
        val state = _recoveryState.value
        if (state.email.isBlank()) {
            _recoveryState.update { it.copy(errorMessage = "Please enter your registered account email.") }
            return
        }
        if (state.resetCode.length != 6) {
            _recoveryState.update { it.copy(errorMessage = "Please enter the 6-digit recovery code.") }
            return
        }
        if (state.newPin.length != 4) {
            _recoveryState.update { it.copy(errorMessage = "New PIN must be 4 digits.") }
            return
        }
        if (state.newPin != state.confirmNewPin) {
            _recoveryState.update { it.copy(errorMessage = "PIN confirmation does not match.") }
            return
        }

        viewModelScope.launch {
            _recoveryState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = authRepository.recoverPin(state.email.trim(), state.resetCode.trim(), state.newPin)
            when (res) {
                is Resource.Success -> {
                    _recoveryState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                is Resource.Error -> {
                    _recoveryState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
                Resource.Loading -> {}
            }
        }
    }

    fun completeOnboarding() {
        authRepository.setOnboardingCompleted(true)
    }
}
