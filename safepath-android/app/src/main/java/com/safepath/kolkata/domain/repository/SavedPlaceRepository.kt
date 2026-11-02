package com.safepath.kolkata.domain.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.PlaceType
import com.safepath.kolkata.domain.model.SavedPlace
import kotlinx.coroutines.flow.Flow

interface SavedPlaceRepository {
    fun getSavedPlaces(): Flow<List<SavedPlace>>
    suspend fun savePlace(name: String, address: String, latitude: Double, longitude: Double, type: PlaceType): Resource<SavedPlace>
    suspend fun deleteSavedPlace(placeId: String): Resource<Unit>
    suspend fun getPlaceByType(type: PlaceType): SavedPlace?
}
