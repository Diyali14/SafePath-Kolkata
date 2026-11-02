package com.safepath.kolkata.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.safepath.kolkata.domain.model.PlaceType
import com.safepath.kolkata.domain.model.SavedPlace

@Entity(tableName = "saved_places")
data class SavedPlaceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val type: String,
    val createdAt: Long
) {
    fun toDomain(): SavedPlace = SavedPlace(
        id = id,
        name = name,
        address = address,
        latitude = latitude,
        longitude = longitude,
        type = try { PlaceType.valueOf(type) } catch (e: Exception) { PlaceType.OTHER },
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(place: SavedPlace): SavedPlaceEntity = SavedPlaceEntity(
            id = place.id,
            name = place.name,
            address = place.address,
            latitude = place.latitude,
            longitude = place.longitude,
            type = place.type.name,
            createdAt = place.createdAt
        )
    }
}
