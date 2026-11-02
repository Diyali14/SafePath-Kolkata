package com.safepath.kolkata.data.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.core.security.EncryptedStorage
import com.safepath.kolkata.data.remote.api.SafePathApiService
import com.safepath.kolkata.domain.model.LocationPoint
import com.safepath.kolkata.domain.model.RiskLevel
import com.safepath.kolkata.domain.model.SafetyZone
import com.safepath.kolkata.domain.repository.SafetyRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

@Singleton
class SafetyRepositoryImpl @Inject constructor(
    private val apiService: SafePathApiService,
    private val encryptedStorage: EncryptedStorage
) : SafetyRepository {

    // Monitored Safety Zones in Kolkata
    // Note: riskScore is null, riskLevel is UNKNOWN to preserve honest data availability
    private val monitoredKolkataZones = listOf(
        SafetyZone(
            id = "zone_saltlake_it",
            name = "Salt Lake Sector V Commercial Hub",
            latitude = 22.5804,
            longitude = 88.4378,
            radiusMeters = 1200.0,
            riskScore = null, // Honest unavailable state until validated ML model is deployed
            riskLevel = RiskLevel.UNKNOWN,
            description = "High-density IT sector with 24x7 security personnel, frequent public bus connectivity, and Kolkata Police kiosks.",
            policeStationNear = "Electronic Complex Police Station",
            hasLighting = true
        ),
        SafetyZone(
            id = "zone_parkstreet_central",
            name = "Park Street & Camac Street Corridor",
            latitude = 22.5510,
            longitude = 88.3526,
            radiusMeters = 1000.0,
            riskScore = null,
            riskLevel = RiskLevel.UNKNOWN,
            description = "Active commercial boulevard with continuous pedestrian movement, street lighting, and heavy police patrolling.",
            policeStationNear = "Park Street Police Station",
            hasLighting = true
        ),
        SafetyZone(
            id = "zone_maidan_greens",
            name = "Maidan & Victoria Green Belt",
            latitude = 22.5448,
            longitude = 88.3426,
            radiusMeters = 1500.0,
            riskScore = null,
            riskLevel = RiskLevel.UNKNOWN,
            description = "Expansive open green area. Well-trafficked in daylight; select inner walking paths lack dense illumination after 8 PM.",
            policeStationNear = "Maidan Police Station",
            hasLighting = false
        ),
        SafetyZone(
            id = "zone_sealdah_transit",
            name = "Sealdah Railway & Flyover Perimeter",
            latitude = 22.5670,
            longitude = 88.3712,
            radiusMeters = 800.0,
            riskScore = null,
            riskLevel = RiskLevel.UNKNOWN,
            description = "Major 24x7 transit terminal. Heavy commuter traffic; crowded pedestrian corridors and bottleneck zones require vigilance.",
            policeStationNear = "Sealdah GRP & Bowbazar Police",
            hasLighting = true
        )
    )

    override suspend fun getSafetyZones(): Resource<List<SafetyZone>> {
        return try {
            if (!encryptedStorage.isDemoMode) {
                val response = apiService.getSafetyZones()
                if (response.isSuccessful && response.body() != null) {
                    val zones = response.body()!!.map { dto ->
                        SafetyZone(
                            id = dto.id,
                            name = dto.name,
                            latitude = dto.latitude,
                            longitude = dto.longitude,
                            radiusMeters = dto.radiusMeters,
                            riskScore = dto.riskScore,
                            riskLevel = try { RiskLevel.valueOf(dto.riskLevel) } catch (e: Exception) { RiskLevel.UNKNOWN },
                            description = dto.description,
                            policeStationNear = dto.policeStationNear,
                            hasLighting = dto.hasLighting
                        )
                    }
                    Resource.Success(zones)
                } else {
                    Resource.Success(monitoredKolkataZones)
                }
            } else {
                Resource.Success(monitoredKolkataZones)
            }
        } catch (e: Exception) {
            Resource.Success(monitoredKolkataZones)
        }
    }

    override suspend fun getZoneAtLocation(location: LocationPoint): SafetyZone? {
        return monitoredKolkataZones.find { zone ->
            val dist = calculateDistanceMeters(
                location.latitude, location.longitude,
                zone.latitude, zone.longitude
            )
            dist <= zone.radiusMeters
        }
    }

    private fun calculateDistanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
