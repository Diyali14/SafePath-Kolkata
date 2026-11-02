package com.safepath.kolkata.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class EmergencyContact(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val relationship: String,
    val isPrimary: Boolean = false
) {
    val formattedPhone: String
        get() = if (phoneNumber.startsWith("+91")) phoneNumber else "+91 $phoneNumber"

    companion object {
        fun isValidIndianPhone(phone: String): Boolean {
            val clean = phone.replace("\\s|-".toRegex(), "").removePrefix("+91")
            return clean.length == 10 && clean.all { it.isDigit() } && clean.first() in '6'..'9'
        }
    }
}
