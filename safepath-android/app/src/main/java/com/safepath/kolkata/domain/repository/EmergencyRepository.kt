package com.safepath.kolkata.domain.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.domain.model.EmergencyContact
import com.safepath.kolkata.domain.model.EmergencyService
import com.safepath.kolkata.domain.model.LocationPoint
import com.safepath.kolkata.domain.model.SosEvent
import kotlinx.coroutines.flow.Flow

interface EmergencyRepository {
    fun getEmergencyContacts(): Flow<List<EmergencyContact>>
    suspend fun addContact(name: String, phoneNumber: String, relationship: String, isPrimary: Boolean): Resource<EmergencyContact>
    suspend fun updateContact(contact: EmergencyContact): Resource<EmergencyContact>
    suspend fun deleteContact(contactId: String): Resource<Unit>
    suspend fun setPrimaryContact(contactId: String): Resource<Unit>
    suspend fun triggerSos(location: LocationPoint): Resource<SosEvent>
    suspend fun getSosStatus(sosId: String): Resource<SosEvent>
    suspend fun getNearbyEmergencyServices(location: LocationPoint): Resource<List<EmergencyService>>
    fun getEmergencyDialNumber(): String
}
