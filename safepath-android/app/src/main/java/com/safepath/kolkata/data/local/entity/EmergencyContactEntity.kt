package com.safepath.kolkata.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.safepath.kolkata.domain.model.EmergencyContact

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phoneNumber: String,
    val relationship: String,
    val isPrimary: Boolean
) {
    fun toDomain(): EmergencyContact = EmergencyContact(
        id = id,
        name = name,
        phoneNumber = phoneNumber,
        relationship = relationship,
        isPrimary = isPrimary
    )

    companion object {
        fun fromDomain(contact: EmergencyContact): EmergencyContactEntity = EmergencyContactEntity(
            id = contact.id,
            name = contact.name,
            phoneNumber = contact.phoneNumber,
            relationship = contact.relationship,
            isPrimary = contact.isPrimary
        )
    }
}
