package com.safepath.kolkata.domain.model

import kotlinx.serialization.Serializable

enum class PlaceType {
    HOME,
    WORK,
    COLLEGE,
    FAVORITE,
    RECENT,
    OTHER
}

@Serializable
data class SavedPlace(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val type: PlaceType = PlaceType.OTHER,
    val createdAt: Long = System.currentTimeMillis()
)
