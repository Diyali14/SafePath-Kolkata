package com.safepath.kolkata.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.safepath.kolkata.domain.model.LatLng
import com.safepath.kolkata.domain.model.LocationPoint
import com.safepath.kolkata.domain.model.RiskLevel
import com.safepath.kolkata.domain.model.Route
import com.safepath.kolkata.domain.model.RoutePreference

@Entity(tableName = "route_history")
data class RouteHistoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sourceName: String,
    val sourceAddress: String,
    val sourceLat: Double,
    val sourceLng: Double,
    val destName: String,
    val destAddress: String,
    val destLat: Double,
    val destLng: Double,
    val distanceMeters: Double,
    val durationSeconds: Long,
    val preference: String,
    val polylineCoords: String, // Comma & semicolon separated lat,lng
    val timestamp: Long
) {
    fun toDomain(): Route {
        val poly = polylineCoords.split(";").mapNotNull { pair ->
            val parts = pair.split(",")
            if (parts.size == 2) {
                val lat = parts[0].toDoubleOrNull()
                val lng = parts[1].toDoubleOrNull()
                if (lat != null && lng != null) LatLng(lat, lng) else null
            } else null
        }
        return Route(
            id = id,
            name = name,
            source = LocationPoint(sourceLat, sourceLng, sourceName, sourceAddress),
            destination = LocationPoint(destLat, destLng, destName, destAddress),
            polyline = poly,
            distanceMeters = distanceMeters,
            durationSeconds = durationSeconds,
            preference = try { RoutePreference.valueOf(preference) } catch (e: Exception) { RoutePreference.FASTEST }
        )
    }

    companion object {
        fun fromDomain(route: Route): RouteHistoryEntity {
            val coordsString = route.polyline.joinToString(";") { "${it.latitude},${it.longitude}" }
            return RouteHistoryEntity(
                id = route.id,
                name = route.name,
                sourceName = route.source.name,
                sourceAddress = route.source.address,
                sourceLat = route.source.latitude,
                sourceLng = route.source.longitude,
                destName = route.destination.name,
                destAddress = route.destination.address,
                destLat = route.destination.latitude,
                destLng = route.destination.longitude,
                distanceMeters = route.distanceMeters,
                durationSeconds = route.durationSeconds,
                preference = route.preference.name,
                polylineCoords = coordsString,
                timestamp = System.currentTimeMillis()
            )
        }
    }
}
