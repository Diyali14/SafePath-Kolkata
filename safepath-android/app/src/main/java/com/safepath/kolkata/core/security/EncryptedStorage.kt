package com.safepath.kolkata.core.security

import android.content.Context
import android.content.SharedPreferences
import com.safepath.kolkata.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EncryptedStorage @Inject constructor(
    @ApplicationContext private val context: Context,
    private val keystoreManager: KeystoreManager
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)

    var accessToken: String?
        get() {
            val encrypted = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
            return keystoreManager.decrypt(encrypted).ifEmpty { null }
        }
        set(value) {
            if (value != null) {
                val encrypted = keystoreManager.encrypt(value)
                prefs.edit().putString(KEY_ACCESS_TOKEN, encrypted).apply()
            } else {
                prefs.edit().remove(KEY_ACCESS_TOKEN).apply()
            }
        }

    var refreshToken: String?
        get() {
            val encrypted = prefs.getString(KEY_REFRESH_TOKEN, null) ?: return null
            return keystoreManager.decrypt(encrypted).ifEmpty { null }
        }
        set(value) {
            if (value != null) {
                val encrypted = keystoreManager.encrypt(value)
                prefs.edit().putString(KEY_REFRESH_TOKEN, encrypted).apply()
            } else {
                prefs.edit().remove(KEY_REFRESH_TOKEN).apply()
            }
        }

    var userId: String?
        get() = prefs.getString(KEY_USER_ID, null)
        set(value) {
            prefs.edit().putString(KEY_USER_ID, value).apply()
        }

    var userEmail: String?
        get() = prefs.getString(KEY_USER_EMAIL, null)
        set(value) {
            prefs.edit().putString(KEY_USER_EMAIL, value).apply()
        }

    var userName: String?
        get() = prefs.getString(KEY_USER_NAME, null)
        set(value) {
            prefs.edit().putString(KEY_USER_NAME, value).apply()
        }

    var userPhone: String?
        get() = prefs.getString(KEY_USER_PHONE, null)
        set(value) {
            prefs.edit().putString(KEY_USER_PHONE, value).apply()
        }

    var isBiometricEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, value).apply()

    var isOnboardingCompleted: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, value).apply()

    var baseUrl: String
        get() = prefs.getString(KEY_BASE_URL, BuildConfig.DEFAULT_BASE_URL) ?: BuildConfig.DEFAULT_BASE_URL
        set(value) = prefs.edit().putString(KEY_BASE_URL, value).apply()

    var isDemoMode: Boolean
        get() = prefs.getBoolean(KEY_DEMO_MODE, true) // Enabled by default for reliable CSE project demonstration
        set(value) = prefs.edit().putBoolean(KEY_DEMO_MODE, value).apply()

    var emergencyNumber: String
        get() = prefs.getString(KEY_EMERGENCY_NUM, BuildConfig.DEFAULT_EMERGENCY_NUMBER) ?: BuildConfig.DEFAULT_EMERGENCY_NUMBER
        set(value) = prefs.edit().putString(KEY_EMERGENCY_NUM, value).apply()

    // PIN Management with Salt & Lockout
    fun setPin(pin: String) {
        val salt = System.currentTimeMillis().toString()
        val hashed = KeystoreManager.hashPinWithSalt(pin, salt)
        prefs.edit()
            .putString(KEY_PIN_SALT, salt)
            .putString(KEY_PIN_HASH, hashed)
            .putBoolean(KEY_HAS_PIN, true)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_TIME, 0L)
            .apply()
    }

    fun hasPin(): Boolean = prefs.getBoolean(KEY_HAS_PIN, false)

    fun isLockedOut(): Boolean {
        val lockoutUntil = prefs.getLong(KEY_LOCKOUT_TIME, 0L)
        return System.currentTimeMillis() < lockoutUntil
    }

    fun getRemainingLockoutSeconds(): Long {
        val lockoutUntil = prefs.getLong(KEY_LOCKOUT_TIME, 0L)
        val diff = lockoutUntil - System.currentTimeMillis()
        return if (diff > 0) diff / 1000 else 0
    }

    fun verifyPin(pin: String): Boolean {
        if (isLockedOut()) return false
        val salt = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val expectedHash = prefs.getString(KEY_PIN_HASH, null) ?: return false
        val currentHash = KeystoreManager.hashPinWithSalt(pin, salt)

        if (currentHash == expectedHash) {
            // Reset failed attempts on success
            prefs.edit().putInt(KEY_FAILED_ATTEMPTS, 0).apply()
            return true
        } else {
            val failed = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
            val editor = prefs.edit().putInt(KEY_FAILED_ATTEMPTS, failed)
            if (failed >= MAX_FAILED_ATTEMPTS) {
                // Lockout for 5 minutes
                editor.putLong(KEY_LOCKOUT_TIME, System.currentTimeMillis() + LOCKOUT_DURATION_MS)
                editor.putInt(KEY_FAILED_ATTEMPTS, 0)
            }
            editor.apply()
            return false
        }
    }

    fun getFailedAttempts(): Int = prefs.getInt(KEY_FAILED_ATTEMPTS, 0)

    fun clearPin() {
        prefs.edit()
            .remove(KEY_PIN_HASH)
            .remove(KEY_PIN_SALT)
            .remove(KEY_HAS_PIN)
            .remove(KEY_FAILED_ATTEMPTS)
            .remove(KEY_LOCKOUT_TIME)
            .apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREF_FILE = "safepath_secure_preferences"
        private const val KEY_ACCESS_TOKEN = "enc_access_token"
        private const val KEY_REFRESH_TOKEN = "enc_refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_BASE_URL = "base_url"
        private const val KEY_DEMO_MODE = "demo_mode"
        private const val KEY_EMERGENCY_NUM = "emergency_number"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_HAS_PIN = "has_pin"
        private const val KEY_FAILED_ATTEMPTS = "pin_failed_attempts"
        private const val KEY_LOCKOUT_TIME = "pin_lockout_until"

        const val MAX_FAILED_ATTEMPTS = 5
        const val LOCKOUT_DURATION_MS = 5 * 60 * 1000L // 5 minutes
    }
}
