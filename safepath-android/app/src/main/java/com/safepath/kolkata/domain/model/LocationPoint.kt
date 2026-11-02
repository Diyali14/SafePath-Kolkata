package com.safepath.kolkata.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class LocationPoint(
    val latitude: Double,
    val longitude: Double,
    val name: String = "",
    val address: String = "",
    val city: String = "Kolkata"
) {
    val displayName: String
        get() = name.ifEmpty { address.ifEmpty { "${String.format("%.4f", latitude)}, ${String.format("%.4f", longitude)}" } }

    companion object {
        // Standard Kolkata landmark coordinates
        val HOWRAH_STATION = LocationPoint(22.5839, 88.3426, "Howrah Railway Station", "Station Rd, Howrah", "Kolkata")
        val PARK_STREET = LocationPoint(22.5510, 88.3526, "Park Street", "Park St, Kolkata", "Kolkata")
        val VICTORIA_MEMORIAL = LocationPoint(22.5448, 88.3426, "Victoria Memorial", "Queens Way, Kolkata", "Kolkata")
        val SEALDAH_STATION = LocationPoint(22.5670, 88.3712, "Sealdah Railway Station", "Beliaghata, Kolkata", "Kolkata")
        val SALT_LAKE_SECTOR_V = LocationPoint(22.5804, 88.4378, "Sector V, Salt Lake", "Electronic Complex, Kolkata", "Kolkata")
        val KOLKATA_AIRPORT = LocationPoint(22.6547, 88.4467, "Netaji Subhash Chandra Bose Int. Airport", "Dum Dum, Kolkata", "Kolkata")
        val DEFAULT_KOLKATA = PARK_STREET
    }
}
