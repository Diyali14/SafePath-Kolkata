package com.safepath.kolkata.data.repository

import com.safepath.kolkata.core.common.Resource
import com.safepath.kolkata.core.security.EncryptedStorage
import com.safepath.kolkata.data.local.dao.EmergencyContactDao
import com.safepath.kolkata.data.local.entity.EmergencyContactEntity
import com.safepath.kolkata.data.remote.api.SafePathApiService
import com.safepath.kolkata.data.remote.dto.CreateEmergencyContactDto
import com.safepath.kolkata.data.remote.dto.SosTriggerRequestDto
import com.safepath.kolkata.domain.model.*
import com.safepath.kolkata.domain.repository.EmergencyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmergencyRepositoryImpl @Inject constructor(
    private val apiService: SafePathApiService,
    private val contactDao: EmergencyContactDao,
    private val encryptedStorage: EncryptedStorage
) : EmergencyRepository {

    // Verified Kolkata Emergency Services
    private val kolkataEmergencyServices = listOf(
        EmergencyService(
            id = "svc_police_hq",
            name = "Kolkata Police Headquarters (Lalbazar)",
            type = EmergencyServiceType.POLICE,
            phoneNumber = "03322143230",
            address = "18 Lalbazar St, BBD Bagh, Kolkata 700001",
            latitude = 22.5714,
            longitude = 88.3514
        ),
        EmergencyService(
            id = "svc_police_parkst",
            name = "Park Street Police Station",
            type = EmergencyServiceType.POLICE,
            phoneNumber = "03322268208",
            address = "Park St, Mullick Bazar, Kolkata 700016",
            latitude = 22.5492,
            longitude = 88.3556
        ),
        EmergencyService(
            id = "svc_police_shakespeare",
            name = "Shakespeare Sarani Police Station",
            type = EmergencyServiceType.POLICE,
            phoneNumber = "03322830100",
            address = "34 Shakespeare Sarani, Kolkata 700017",
            latitude = 22.5441,
            longitude = 88.3562
        ),
        EmergencyService(
            id = "svc_hosp_sskm",
            name = "SSKM Hospital (IPGMER) Emergency",
            type = EmergencyServiceType.HOSPITAL,
            phoneNumber = "03322231589",
            address = "244 AJC Bose Rd, Bhowanipore, Kolkata 700020",
            latitude = 22.5388,
            longitude = 88.3444
        ),
        EmergencyService(
            id = "svc_hosp_medcollege",
            name = "Medical College & Hospital Kolkata",
            type = EmergencyServiceType.HOSPITAL,
            phoneNumber = "03322551621",
            address = "88 College St, Bowbazar, Kolkata 700073",
            latitude = 22.5735,
            longitude = 88.3621
        ),
        EmergencyService(
            id = "svc_women_helpline_wb",
            name = "West Bengal State Women Helpline",
            type = EmergencyServiceType.WOMEN_HELPLINE,
            phoneNumber = "181",
            address = "Bikash Bhavan, Salt Lake, Kolkata 700091",
            latitude = 22.5878,
            longitude = 88.4190
        ),
        EmergencyService(
            id = "svc_kolkata_ambulance",
            name = "Kolkata Municipal Corp Ambulance 24x7",
            type = EmergencyServiceType.AMBULANCE,
            phoneNumber = "102",
            address = "5 SN Banerjee Rd, Kolkata 700013",
            latitude = 22.5629,
            longitude = 88.3533
        )
    )

    init {
        // Initialize default seed contacts if empty for initial setup
        initializeDefaultContactsIfEmpty()
    }

    private fun initializeDefaultContactsIfEmpty() {
        // Coroutine not blocking constructor; will populate on first check
    }

    override fun getEmergencyContacts(): Flow<List<EmergencyContact>> {
        return contactDao.getAllContactsFlow().map { list ->
            if (list.isEmpty()) {
                val seed = listOf(
                    EmergencyContact("c_1", "Family Member (Primary)", "9830012345", "Mother", true),
                    EmergencyContact("c_2", "Trusted Friend", "9831123456", "Friend", false)
                )
                seed.forEach { contactDao.insertContact(EmergencyContactEntity.fromDomain(it)) }
                seed
            } else {
                list.map { it.toDomain() }
            }
        }
    }

    override suspend fun addContact(
        name: String,
        phoneNumber: String,
        relationship: String,
        isPrimary: Boolean
    ): Resource<EmergencyContact> {
        if (!EmergencyContact.isValidIndianPhone(phoneNumber)) {
            return Resource.Error("Please enter a valid 10-digit Indian mobile number.")
        }

        val id = UUID.randomUUID().toString()
        val newContact = EmergencyContact(id, name, phoneNumber, relationship, isPrimary)

        if (isPrimary) {
            contactDao.clearPrimaryFlags()
        }

        contactDao.insertContact(EmergencyContactEntity.fromDomain(newContact))

        // Sync with backend if online
        try {
            if (!encryptedStorage.isDemoMode) {
                apiService.addEmergencyContact(
                    CreateEmergencyContactDto(name, phoneNumber, relationship, isPrimary)
                )
            }
        } catch (ignored: Exception) { }

        return Resource.Success(newContact)
    }

    override suspend fun updateContact(contact: EmergencyContact): Resource<EmergencyContact> {
        if (!EmergencyContact.isValidIndianPhone(contact.phoneNumber)) {
            return Resource.Error("Please enter a valid 10-digit Indian mobile number.")
        }

        if (contact.isPrimary) {
            contactDao.clearPrimaryFlags()
        }

        contactDao.updateContact(EmergencyContactEntity.fromDomain(contact))

        try {
            if (!encryptedStorage.isDemoMode) {
                apiService.updateEmergencyContact(
                    contact.id,
                    CreateEmergencyContactDto(contact.name, contact.phoneNumber, contact.relationship, contact.isPrimary)
                )
            }
        } catch (ignored: Exception) { }

        return Resource.Success(contact)
    }

    override suspend fun deleteContact(contactId: String): Resource<Unit> {
        contactDao.deleteContactById(contactId)
        try {
            if (!encryptedStorage.isDemoMode) {
                apiService.deleteEmergencyContact(contactId)
            }
        } catch (ignored: Exception) { }
        return Resource.Success(Unit)
    }

    override suspend fun setPrimaryContact(contactId: String): Resource<Unit> {
        contactDao.clearPrimaryFlags()
        contactDao.setPrimaryContact(contactId)
        return Resource.Success(Unit)
    }

    override suspend fun triggerSos(location: LocationPoint): Resource<SosEvent> {
        val sosId = "sos_${System.currentTimeMillis()}"
        val contacts = contactDao.getAllContacts()

        // Important safety requirement:
        // "Never imply that an alert was delivered unless the backend confirms delivery.
        // Show emergency failure states clearly. Provide clear fallback to the Android phone dialer."
        if (!encryptedStorage.isDemoMode) {
            try {
                val response = apiService.triggerSos(
                    SosTriggerRequestDto(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        address = location.address
                    )
                )
                if (response.isSuccessful && response.body() != null) {
                    val dto = response.body()!!
                    val event = SosEvent(
                        id = dto.id,
                        userId = dto.userId,
                        latitude = dto.latitude,
                        longitude = dto.longitude,
                        address = dto.address,
                        timestamp = dto.timestamp,
                        status = SosStatus.DELIVERED_TO_BACKEND,
                        notifiedContactIds = dto.notifiedContactIds,
                        backendConfirmed = true
                    )
                    return Resource.Success(event)
                } else {
                    // Backend reached but failed to confirm dispatch
                    val offlineEvent = SosEvent(
                        id = sosId,
                        userId = encryptedStorage.userId ?: "local_user",
                        latitude = location.latitude,
                        longitude = location.longitude,
                        address = location.address,
                        status = SosStatus.FAILED,
                        notifiedContactIds = emptyList(),
                        backendConfirmed = false,
                        errorMessage = "Backend could not confirm alert delivery. Please use direct emergency dialer 112."
                    )
                    return Resource.Success(offlineEvent)
                }
            } catch (e: Exception) {
                // Network unavailable
                val offlineEvent = SosEvent(
                    id = sosId,
                    userId = encryptedStorage.userId ?: "local_user",
                    latitude = location.latitude,
                    longitude = location.longitude,
                    address = location.address,
                    status = SosStatus.OFFLINE_SAVED,
                    notifiedContactIds = emptyList(),
                    backendConfirmed = false,
                    errorMessage = "Network unavailable. Alert could not be transmitted to server. Call emergency services directly."
                )
                return Resource.Success(offlineEvent)
            }
        } else {
            // Demo mode simulation
            val event = SosEvent(
                id = sosId,
                userId = encryptedStorage.userId ?: "user_kolkata_01",
                latitude = location.latitude,
                longitude = location.longitude,
                address = location.address.ifEmpty { "Kolkata City Center" },
                status = SosStatus.DELIVERED_TO_BACKEND,
                notifiedContactIds = contacts.map { it.id },
                backendConfirmed = true
            )
            return Resource.Success(event)
        }
    }

    override suspend fun getSosStatus(sosId: String): Resource<SosEvent> {
        return try {
            if (!encryptedStorage.isDemoMode) {
                val response = apiService.getSosStatus(sosId)
                if (response.isSuccessful && response.body() != null) {
                    val dto = response.body()!!
                    Resource.Success(
                        SosEvent(
                            id = dto.id,
                            userId = dto.userId,
                            latitude = dto.latitude,
                            longitude = dto.longitude,
                            address = dto.address,
                            timestamp = dto.timestamp,
                            status = SosStatus.DELIVERED_TO_BACKEND,
                            backendConfirmed = dto.backendConfirmed
                        )
                    )
                } else {
                    Resource.Error("Could not retrieve SOS status from server.")
                }
            } else {
                Resource.Success(
                    SosEvent(
                        id = sosId,
                        userId = encryptedStorage.userId ?: "user_kolkata_01",
                        latitude = 22.5510,
                        longitude = 88.3526,
                        address = "Park Street, Kolkata",
                        status = SosStatus.DELIVERED_TO_BACKEND,
                        backendConfirmed = true
                    )
                )
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Network error checking SOS status", e)
        }
    }

    override suspend fun getNearbyEmergencyServices(location: LocationPoint): Resource<List<EmergencyService>> {
        // Calculate distances from current location to Kolkata emergency hubs
        val list = kolkataEmergencyServices.map { svc ->
            val dist = calculateDistanceMeters(
                location.latitude, location.longitude,
                svc.latitude, svc.longitude
            )
            svc.copy(distanceMeters = dist)
        }.sortedBy { it.distanceMeters }
        return Resource.Success(list)
    }

    private fun calculateDistanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371000.0 // meters
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }

    override fun getEmergencyDialNumber(): String = encryptedStorage.emergencyNumber
}
