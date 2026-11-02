package com.safepath.kolkata.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.os.Build
import com.google.android.gms.location.LocationServices
import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.core.security.EncryptedStorage
import com.safepath.kolkata.data.remote.api.SafePathApiService
import com.safepath.kolkata.domain.model.LocationPoint
import com.safepath.kolkata.domain.repository.LocationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val apiService: SafePathApiService,
    private val encryptedStorage: EncryptedStorage
) : LocationRepository {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    // Pre-indexed prominent Kolkata locations for search suggestions & demo resilience
    private val kolkataLocations = listOf(
        LocationPoint(22.5839, 88.3426, "Howrah Railway Station", "Station Rd, Howrah, Kolkata 700001"),
        LocationPoint(22.5670, 88.3712, "Sealdah Railway Station", "Beliaghata, Kolkata 700014"),
        LocationPoint(22.5510, 88.3526, "Park Street", "Park St, Mullick Bazar, Kolkata 700016"),
        LocationPoint(22.5448, 88.3426, "Victoria Memorial", "Queens Way, Maidan, Kolkata 700071"),
        LocationPoint(22.5804, 88.4378, "Sector V, Salt Lake", "Bidhannagar, Kolkata 700091"),
        LocationPoint(22.6547, 88.4467, "Netaji Subhash Chandra Bose Int. Airport", "Dum Dum, Kolkata 700052"),
        LocationPoint(22.5204, 88.3653, "Gariahat Crossing", "Ballygunge, Kolkata 700019"),
        LocationPoint(22.5320, 88.3450, "Kalighat Temple", "Anami Sangha, Kalighat, Kolkata 700026"),
        LocationPoint(22.4988, 88.3715, "Jadavpur University", "188 Raja S.C. Mallick Rd, Kolkata 700032"),
        LocationPoint(22.5744, 88.3639, "College Street (Boi Para)", "College Square, Kolkata 700073"),
        LocationPoint(22.5726, 88.3639, "Calcutta University", "87/1 College St, Kolkata 700073"),
        LocationPoint(22.5186, 88.3832, "Ruby Hospital Crossing", "EM Bypass, Kasba, Kolkata 700107"),
        LocationPoint(22.5401, 88.3970, "Science City", "JBS Haldane Ave, Mirania Gardens, Kolkata 700046"),
        LocationPoint(22.5898, 88.4072, "Ultadanga Crossing", "Bidhan Nagar, Kolkata 700067"),
        LocationPoint(22.5140, 88.3480, "South City Mall", "375 Prince Anwar Shah Rd, Kolkata 700068"),
        LocationPoint(22.5867, 88.4172, "City Centre 1", "DC Block, Sector 1, Bidhannagar, Kolkata 700064")
    )

    @SuppressLint("MissingPermission")
    override fun getCurrentLocation(): Flow<LocationPoint> = callbackFlow {
        try {
            fusedClient.lastLocation
                .addOnSuccessListener { location ->
                    if (location != null) {
                        trySend(
                            LocationPoint(
                                latitude = location.latitude,
                                longitude = location.longitude,
                                name = "Current GPS Location",
                                address = "Kolkata, West Bengal"
                            )
                        )
                    } else {
                        // Fallback to Kolkata center (Park Street)
                        trySend(LocationPoint.DEFAULT_KOLKATA.copy(name = "Kolkata City Center"))
                    }
                }
                .addOnFailureListener {
                    trySend(LocationPoint.DEFAULT_KOLKATA.copy(name = "Kolkata City Center"))
                }
        } catch (e: SecurityException) {
            trySend(LocationPoint.DEFAULT_KOLKATA.copy(name = "Kolkata City Center (Default)"))
        }

        awaitClose { }
    }

    override suspend fun searchLocations(query: String): Resource<List<LocationPoint>> {
        if (query.isBlank()) return Resource.Success(emptyList())

        return try {
            if (!encryptedStorage.isDemoMode) {
                val response = apiService.searchLocations(query)
                if (response.isSuccessful && response.body() != null) {
                    val points = response.body()!!.map { dto ->
                        LocationPoint(
                            latitude = dto.latitude,
                            longitude = dto.longitude,
                            name = dto.name,
                            address = dto.address
                        )
                    }
                    Resource.Success(points)
                } else {
                    fallbackSearch(query)
                }
            } else {
                fallbackSearch(query)
            }
        } catch (e: Exception) {
            fallbackSearch(query)
        }
    }

    private fun fallbackSearch(query: String): Resource<List<LocationPoint>> {
        val q = query.trim().lowercase()
        val matched = kolkataLocations.filter {
            it.name.lowercase().contains(q) || it.address.lowercase().contains(q)
        }
        return Resource.Success(matched)
    }

    override suspend fun reverseGeocode(latitude: Double, longitude: Double): Resource<LocationPoint> {
        return try {
            if (!encryptedStorage.isDemoMode) {
                val response = apiService.reverseGeocode(latitude, longitude)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    Resource.Success(
                        LocationPoint(
                            latitude = latitude,
                            longitude = longitude,
                            address = body.address,
                            name = body.address.split(",").firstOrNull() ?: "Location",
                            city = body.city
                        )
                    )
                } else {
                    localReverseGeocode(latitude, longitude)
                }
            } else {
                localReverseGeocode(latitude, longitude)
            }
        } catch (e: Exception) {
            localReverseGeocode(latitude, longitude)
        }
    }

    private fun localReverseGeocode(lat: Double, lng: Double): Resource<LocationPoint> {
        try {
            if (Geocoder.isPresent()) {
                val geocoder = Geocoder(context, Locale.getDefault())
                val addresses = geocoder.getFromLocation(lat, lng, 1)
                if (!addresses.isNullOrEmpty()) {
                    val address = addresses[0]
                    val line = address.getAddressLine(0) ?: "${address.featureName}, Kolkata"
                    return Resource.Success(
                        LocationPoint(
                            latitude = lat,
                            longitude = lng,
                            name = address.featureName ?: "Selected Location",
                            address = line,
                            city = address.locality ?: "Kolkata"
                        )
                    )
                }
            }
        } catch (ignored: Exception) { }

        // Find nearest known landmark in Kolkata
        val nearest = kolkataLocations.minByOrNull {
            val dLat = it.latitude - lat
            val dLng = it.longitude - lng
            dLat * dLat + dLng * dLng
        }
        return Resource.Success(
            nearest ?: LocationPoint(lat, lng, "Selected Location", "Kolkata, West Bengal")
        )
    }
}
