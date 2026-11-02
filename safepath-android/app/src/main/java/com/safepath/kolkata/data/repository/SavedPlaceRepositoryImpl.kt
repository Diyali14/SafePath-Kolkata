package com.safepath.kolkata.data.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.core.security.EncryptedStorage
import com.safepath.kolkata.data.local.dao.SavedPlaceDao
import com.safepath.kolkata.data.local.entity.SavedPlaceEntity
import com.safepath.kolkata.data.remote.api.SafePathApiService
import com.safepath.kolkata.data.remote.dto.CreateSavedPlaceDto
import com.safepath.kolkata.domain.model.PlaceType
import com.safepath.kolkata.domain.model.SavedPlace
import com.safepath.kolkata.domain.repository.SavedPlaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavedPlaceRepositoryImpl @Inject constructor(
    private val apiService: SafePathApiService,
    private val savedPlaceDao: SavedPlaceDao,
    private val encryptedStorage: EncryptedStorage
) : SavedPlaceRepository {

    private val seedPlaces = listOf(
        SavedPlace(
            id = "pl_home",
            name = "Home",
            address = "Salt Lake, Kolkata 700091",
            latitude = 22.5804,
            longitude = 88.4378,
            type = PlaceType.HOME
        ),
        SavedPlace(
            id = "pl_work",
            name = "Work / University",
            address = "Park Street, Kolkata 700016",
            latitude = 22.5510,
            longitude = 88.3526,
            type = PlaceType.WORK
        )
    )

    override fun getSavedPlaces(): Flow<List<SavedPlace>> {
        return savedPlaceDao.getAllSavedPlacesFlow().map { list ->
            if (list.isEmpty()) {
                seedPlaces.forEach { savedPlaceDao.insertPlace(SavedPlaceEntity.fromDomain(it)) }
                seedPlaces
            } else {
                list.map { it.toDomain() }
            }
        }
    }

    override suspend fun savePlace(
        name: String,
        address: String,
        latitude: Double,
        longitude: Double,
        type: PlaceType
    ): Resource<SavedPlace> {
        val id = UUID.randomUUID().toString()
        val place = SavedPlace(id, name, address, latitude, longitude, type)
        savedPlaceDao.insertPlace(SavedPlaceEntity.fromDomain(place))

        try {
            if (!encryptedStorage.isDemoMode) {
                apiService.savePlace(
                    CreateSavedPlaceDto(name, address, latitude, longitude, type.name)
                )
            }
        } catch (ignored: Exception) { }

        return Resource.Success(place)
    }

    override suspend fun deleteSavedPlace(placeId: String): Resource<Unit> {
        savedPlaceDao.deletePlaceById(placeId)
        try {
            if (!encryptedStorage.isDemoMode) {
                apiService.deleteSavedPlace(placeId)
            }
        } catch (ignored: Exception) { }
        return Resource.Success(Unit)
    }

    override suspend fun getPlaceByType(type: PlaceType): SavedPlace? {
        return savedPlaceDao.getPlaceByType(type.name)?.toDomain()
    }
}
