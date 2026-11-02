package com.safepath.kolkata

import com.safepath.kolkata.domain.model.EmergencyContact
import com.safepath.kolkata.domain.model.LatLng
import com.safepath.kolkata.domain.model.LocationPoint
import com.safepath.kolkata.domain.model.Route
import com.safepath.kolkata.domain.model.RoutePreference
import org.junit.Assert.*
import org.junit.Test

class ValidationTest {

    @Test
    fun testValidIndianPhoneNumbers() {
        assertTrue(EmergencyContact.isValidIndianPhone("9830012345"))
        assertTrue(EmergencyContact.isValidIndianPhone("+91 9830012345"))
        assertTrue(EmergencyContact.isValidIndianPhone("8123456789"))
        assertTrue(EmergencyContact.isValidIndianPhone("7003123456"))
        assertTrue(EmergencyContact.isValidIndianPhone("6290123456"))
    }

    @Test
    fun testInvalidIndianPhoneNumbers() {
        assertFalse(EmergencyContact.isValidIndianPhone(""))
        assertFalse(EmergencyContact.isValidIndianPhone("12345")) // Too short
        assertFalse(EmergencyContact.isValidIndianPhone("5123456789")) // Starts with 5
        assertFalse(EmergencyContact.isValidIndianPhone("0123456789")) // Starts with 0
        assertFalse(EmergencyContact.isValidIndianPhone("98300ABCD5")) // Non-digits
        assertFalse(EmergencyContact.isValidIndianPhone("983001234567")) // Too long
    }

    @Test
    fun testLocationPointDisplayName() {
        val named = LocationPoint(22.5839, 88.3426, "Howrah Station", "Station Rd")
        assertEquals("Howrah Station", named.displayName)

        val unNamed = LocationPoint(22.5510, 88.3526, "", "Park Street, Kolkata")
        assertEquals("Park Street, Kolkata", unNamed.displayName)
    }

    @Test
    fun testRouteFormatting() {
        val route = Route(
            id = "test_route",
            name = "Test Corridor",
            source = LocationPoint.DEFAULT_KOLKATA,
            destination = LocationPoint.SALT_LAKE_SECTOR_V,
            polyline = listOf(LatLng(22.5510, 88.3526), LatLng(22.5804, 88.4378)),
            distanceMeters = 7500.0,
            durationSeconds = 1200L,
            preference = RoutePreference.FASTEST
        )

        assertEquals("7.5 km", route.distanceKmString)
        assertEquals("20 mins", route.durationMinutesString)
        assertFalse(route.hasSafetyPrediction) // Future ML field is null
    }
}
