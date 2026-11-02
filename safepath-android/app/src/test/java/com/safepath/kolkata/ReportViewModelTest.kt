package com.safepath.kolkata

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.LocationPoint
import com.safepath.kolkata.domain.model.ReportCategory
import com.safepath.kolkata.domain.model.ReportStatus
import com.safepath.kolkata.domain.model.SafetyReport
import com.safepath.kolkata.domain.repository.LocationRepository
import com.safepath.kolkata.domain.repository.ReportRepository
import com.safepath.kolkata.feature.reports.ReportsViewModel
import com.safepath.kolkata.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ReportViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val reportRepository: ReportRepository = mockk(relaxed = true)
    private val locationRepository: LocationRepository = mockk(relaxed = true)
    private lateinit var viewModel: ReportsViewModel

    @Before
    fun setup() {
        val dummyReports = listOf(
            SafetyReport(
                id = "r1",
                category = ReportCategory.POOR_LIGHTING,
                description = "Streetlights completely broken near Sealdah approach",
                latitude = 22.5670,
                longitude = 88.3712,
                address = "Sealdah, Kolkata",
                verificationCount = 5,
                status = ReportStatus.VERIFIED
            ),
            SafetyReport(
                id = "r2",
                category = ReportCategory.HARASSMENT,
                description = "Unsafe comments reported near unlit corner",
                latitude = 22.5804,
                longitude = 88.4378,
                address = "Salt Lake, Kolkata",
                verificationCount = 2,
                status = ReportStatus.PENDING
            )
        )
        every { reportRepository.getAllReports() } returns flowOf(dummyReports)
        every { locationRepository.getCurrentLocation() } returns flowOf(LocationPoint.DEFAULT_KOLKATA)
        viewModel = ReportsViewModel(reportRepository, locationRepository)
    }

    @Test
    fun testFilteringReportsByCategory() {
        assertEquals(2, viewModel.uiState.value.reports.size)

        viewModel.selectCategoryFilter(ReportCategory.POOR_LIGHTING)
        val filtered = viewModel.uiState.value.filteredReports

        assertEquals(1, filtered.size)
        assertEquals(ReportCategory.POOR_LIGHTING, filtered[0].category)
    }

    @Test
    fun testReportSubmissionValidationShortDescription() {
        viewModel.onDescriptionChange("Too short")
        viewModel.submitReport()

        val state = viewModel.createState.value
        assertEquals("Please enter a detailed description (min 10 characters).", state.errorMessage)
        assertFalse(state.isSuccess)
    }

    @Test
    fun testReportSubmissionSuccess() {
        coEvery {
            reportRepository.submitReport(any(), any(), any(), any())
        } returns Resource.Success(
            SafetyReport(
                id = "new_r",
                category = ReportCategory.POOR_LIGHTING,
                description = "Dimly lit stretch along crossing",
                latitude = 22.5510,
                longitude = 88.3526,
                address = "Park Street"
            )
        )

        viewModel.onDescriptionChange("Dimly lit stretch along crossing after 8 PM")
        viewModel.submitReport()

        assertTrue(viewModel.createState.value.isSuccess)
    }
}
