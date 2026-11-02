package com.safepath.kolkata

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.AuthSession
import com.safepath.kolkata.domain.model.User
import com.safepath.kolkata.domain.repository.AuthRepository
import com.safepath.kolkata.feature.auth.AuthViewModel
import com.safepath.kolkata.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository: AuthRepository = mockk(relaxed = true)
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setup() {
        every { authRepository.isLockedOut() } returns false
        every { authRepository.getFailedAttempts() } returns 0
        every { authRepository.hasPin() } returns true
        every { authRepository.getAuthSession() } returns flowOf(
            AuthSession(
                user = User("u1", "Ananya Sen", "ananya@test.com", "9830012345"),
                accessToken = "token",
                refreshToken = "refresh",
                isAuthenticated = true,
                isPinLocked = false
            )
        )
        viewModel = AuthViewModel(authRepository)
    }

    @Test
    fun testRegistrationValidationEmptyName() {
        viewModel.onRegisterNameChange("")
        viewModel.onRegisterEmailChange("test@example.com")
        viewModel.onRegisterPhoneChange("9830012345")
        viewModel.onRegisterPasswordChange("password123")
        viewModel.onRegisterConfirmPasswordChange("password123")
        viewModel.onTermsAcceptedChange(true)

        viewModel.register()

        val state = viewModel.registerState.value
        assertEquals("Please enter your full name.", state.errorMessage)
        assertFalse(state.isSuccess)
    }

    @Test
    fun testRegistrationValidationPasswordMismatch() {
        viewModel.onRegisterNameChange("Ananya Sen")
        viewModel.onRegisterEmailChange("test@example.com")
        viewModel.onRegisterPhoneChange("9830012345")
        viewModel.onRegisterPasswordChange("password123")
        viewModel.onRegisterConfirmPasswordChange("password999")
        viewModel.onTermsAcceptedChange(true)

        viewModel.register()

        val state = viewModel.registerState.value
        assertEquals("Passwords do not match.", state.errorMessage)
        assertFalse(state.isSuccess)
    }

    @Test
    fun testRegistrationValidationTermsNotAccepted() {
        viewModel.onRegisterNameChange("Ananya Sen")
        viewModel.onRegisterEmailChange("test@example.com")
        viewModel.onRegisterPhoneChange("9830012345")
        viewModel.onRegisterPasswordChange("password123")
        viewModel.onRegisterConfirmPasswordChange("password123")
        viewModel.onTermsAcceptedChange(false)

        viewModel.register()

        val state = viewModel.registerState.value
        assertEquals("Please accept the Terms & Privacy Protocol.", state.errorMessage)
        assertFalse(state.isSuccess)
    }

    @Test
    fun testPinMismatchFailsSave() {
        val success = viewModel.saveCreatedPin("1234", "9999")
        assertFalse(success)
        assertEquals("PINs do not match. Please re-enter.", viewModel.pinState.value.errorMessage)
    }

    @Test
    fun testPinMatchSucceeds() {
        val success = viewModel.saveCreatedPin("1234", "1234")
        assertTrue(success)
        assertTrue(viewModel.pinState.value.isSuccess)
    }
}
