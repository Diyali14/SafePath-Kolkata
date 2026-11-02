package com.safepath.kolkata

import com.safepath.kolkata.core.security.KeystoreManager
import org.junit.Assert.*
import org.junit.Test

class SecurityAndPinTest {

    @Test
    fun testPinHashingGeneratesDeterministicSaltedHash() {
        val pin = "1234"
        val salt = "test_salt_12345"

        val hash1 = KeystoreManager.hashPinWithSalt(pin, salt)
        val hash2 = KeystoreManager.hashPinWithSalt(pin, salt)

        assertNotNull(hash1)
        assertTrue(hash1.isNotEmpty())
        assertEquals(hash1, hash2)
    }

    @Test
    fun testDifferentPinsGenerateDifferentHashes() {
        val salt = "test_salt_12345"
        val hash1 = KeystoreManager.hashPinWithSalt("1234", salt)
        val hash2 = KeystoreManager.hashPinWithSalt("5678", salt)

        assertNotEquals(hash1, hash2)
    }

    @Test
    fun testDifferentSaltsGenerateDifferentHashes() {
        val pin = "4321"
        val hash1 = KeystoreManager.hashPinWithSalt(pin, "salt_A")
        val hash2 = KeystoreManager.hashPinWithSalt(pin, "salt_B")

        assertNotEquals(hash1, hash2)
    }
}
