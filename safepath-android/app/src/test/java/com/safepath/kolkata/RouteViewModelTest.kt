package com.safepath.kolkata

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.*
import com.safepath.kolkata.domain.repository.RouteRepository
import com.safepath.kolkata.feature.route.RouteViewModel
import com.safepath.kolkata.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RouteViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val routeRepository: RouteRepository = mockk(relaxed = true)
    private lateinit var viewModel: RouteViewModel

    @Before
    fun setup() {
        val dummyRoutes = mapOf(
            RoutePreference.FASTEST to Route(
                id = "fastest_1",
                name = "Fastest Highway",
                source = LocationPoint.DEFAULT_KOLKATA,
                destination = LocationPoint.SALT_LAKE_SECTOR_V,
                polyline = listOf(LatLng(22.5510, 88.3526), LatLng(22.5804, 88.4378)),
                distanceMeters = 8000.0,
                durationSeconds = 1200L,
                preference = RoutePreference.FASTEST
            ),
            RoutePreference.SAFEST to Route(
                id = "safest_1",
                name = "Safest Monitored Corridor",
                source = LocationPoint.DEFAULT_KOLKATA,
                destination = LocationPoint.SALT_LAKE_SECTOR_V,
                polyline = listOf(LatLng(22.5510, 88.3526), LatLng(22.5804, 88.4378)),
                distanceMeters = 9200.0,
                durationSeconds = 1450L,
                preference = RoutePreference.SAFEST
            )
        )
        coEvery { routeRepository.getRoutes(any(), any()) } returns Resource.Success(dummyRoutes)
        viewModel = RouteViewModel(routeRepository)
    }

    @Test
    fun testLoadingRoutesSetsFastestAsDefault() {
        viewModel.loadRoutes(22.5510, 88.3526, 22.5804, 88.4378)

        val state = viewModel.uiState.value
        assertNotNull(state.selectedRoute)
        assertEquals(RoutePreference.FASTEST, state.selectedRoute?.preference)
        assertEquals("Fastest Highway", state.selectedRoute?.name)
    }

    @Test
    fun testSwitchingToSafestRoute() {
        viewModel.loadRoutes(22.5510, 88.3526, 22.5804, 88.4378)
        viewModel.selectPreference(RoutePreference.SAFEST)

        val state = viewModel.uiState.value
        assertEquals(RoutePreference.SAFEST, state.selectedPreference)
        assertEquals("Safest Monitored Corridor", state.selectedRoute?.name)
    }
}
