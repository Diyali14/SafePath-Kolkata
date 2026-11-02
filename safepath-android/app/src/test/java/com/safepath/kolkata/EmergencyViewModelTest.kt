package com.safepath.kolkata

import android.content.Context
import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.EmergencyContact
import com.safepath.kolkata.domain.model.LocationPoint
import com.safepath.kolkata.domain.repository.EmergencyRepository
import com.safepath.kolkata.domain.repository.LocationRepository
import com.safepath.kolkata.feature.emergency.EmergencyViewModel
import com.safepath.kolkata.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EmergencyViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val context: Context = mockk(relaxed = true)
    private val emergencyRepository: EmergencyRepository = mockk(relaxed = true)
    private val locationRepository: LocationRepository = mockk(relaxed = true)
    private lateinit var viewModel: EmergencyViewModel

    @Before
    fun setup() {
        every { emergencyRepository.getEmergencyDialNumber() } returns "112"
        every { emergencyRepository.getEmergencyContacts() } returns flowOf(
            listOf(
                EmergencyContact("1", "Mother", "9830012345", "Mother", true)
            )
        )
        every { locationRepository.getCurrentLocation() } returns flowOf(LocationPoint.DEFAULT_KOLKATA)
        coEvery { emergencyRepository.getNearbyEmergencyServices(any()) } returns Resource.Success(emptyList())

        viewModel = EmergencyViewModel(context, emergencyRepository, locationRepository)
    }

    @Test
    fun testEmergencyDialNumberDefaultIs112() {
        assertEquals("112", viewModel.uiState.value.emergencyNumber)
    }

    @Test
    fun testContactFormValidationEmptyName() {
        viewModel.onContactNameChange("")
        viewModel.onContactPhoneChange("9830012345")
        viewModel.saveContact()

        assertEquals("Please enter the contact's name.", viewModel.contactFormState.value.errorMessage)
    }

    @Test
    fun testContactFormValidationInvalidPhone() {
        viewModel.onContactNameChange("Dr. Roy")
        viewModel.onContactPhoneChange("12345") // Invalid Indian phone
        viewModel.saveContact()

        assertEquals("Please enter a valid 10-digit Indian phone number.", viewModel.contactFormState.value.errorMessage)
    }

    @Test
    fun testCountdownCancellation() {
        viewModel.startCountdown()
        assertTrue(viewModel.uiState.value.isCountdownActive)

        viewModel.cancelCountdown()
        assertFalse(viewModel.uiState.value.isCountdownActive)
        assertEquals(5, viewModel.uiState.value.countdownSeconds)
    }
}
