package com.safepath.kolkata.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safepath.kolkata.core.navigation.Screen
import com.safepath.kolkata.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _targetDestination = MutableStateFlow<String?>(null)
    val targetDestination = _targetDestination.asStateFlow()

    init {
        determineNextScreen()
    }

    private fun determineNextScreen() {
        viewModelScope.launch {
            delay(1200) // Smooth brand presentation delay
            val onboardingCompleted = authRepository.isOnboardingCompleted()
            if (!onboardingCompleted) {
                _targetDestination.value = Screen.Onboarding.route
                return@launch
            }

            val hasPin = authRepository.hasPin()
            if (hasPin) {
                _targetDestination.value = Screen.PinUnlock.route
            } else {
                _targetDestination.value = Screen.Welcome.route
            }
        }
    }
}
