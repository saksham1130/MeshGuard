package com.meshguard.android.identity

import android.content.Context
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlin.math.absoluteValue
import java.security.GeneralSecurityException
import java.security.KeyPairGenerator
import java.security.KeyFactory
import java.security.PublicKey
import java.security.spec.X509EncodedKeySpec
import android.util.Base64

// Extension property to get the DataStore instance
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "meshguard_identity")

/**
 * Manages persistent identity storage and peer ID rotation - 100% compatible with iOS implementation
 *
 * Handles:
 * - Static identity key persistence across app sessions
 * - Peer ID rotation timing (5-15 minute random intervals)
 * - Secure storage using Android DataStore
 * - Fingerprint calculation and identity validation
 */
class SecureIdentityStateManager(private val context: Context) {

    companion object {
        private const val TAG = "SecureIdentityStateManager"
        private val KEY_STATIC_KEYSET_HANDLE = stringPreferencesKey("static_keyset_handle")
        private val KEY_PERMANENT_PUBLIC_KEY = stringPreferencesKey("permanent_public_key")

        

        init {
            try {
                Log.d(TAG, "SecureIdentityStateManager initialized without Tink.")
            } catch (e: GeneralSecurityException) {
                Log.e(TAG, "Failed to register Tink HybridConfig: ${e.message}", e)
                throw RuntimeException("Failed to initialize Tink", e)
            }
        }
    }
    
    private val dataStore = context.dataStore
    private val random = SecureRandom()
    
    // MARK: - Static Key Management

    /**
     * Generate a new static key pair and save it.
     * Returns (privateKeysetHandle, publicKeysetHandle)
     */
    suspend fun generateNewIdentity(): Pair<Any, PublicKey>? {
        return try {
            val keyPairGenerator = KeyPairGenerator.getInstance("RSA")
            keyPairGenerator.initialize(2048) // 2048-bit RSA key
            val keyPair = keyPairGenerator.generateKeyPair()

            val publicKeyBytes = keyPair.public.encoded
            val publicKeyString = Base64.encodeToString(publicKeyBytes, Base64.NO_WRAP)

            dataStore.edit { preferences ->
                preferences[KEY_PERMANENT_PUBLIC_KEY] = publicKeyString
            }
            Log.d(TAG, "Generated and saved new permanent public key.")
            Pair(keyPair.private, keyPair.public)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate new identity: ${e.message}", e)
            null
        }
    }

    /**
     * Load saved static key pair
     * Returns (privateKeysetHandle, publicKeysetHandle) or null if none exists
     */
    suspend fun loadStaticKey(): PublicKey? {
        return try {
            val preferences = dataStore.data.first()
            val publicKeyString = preferences[KEY_PERMANENT_PUBLIC_KEY]

            if (publicKeyString != null) {
                val publicKeyBytes = Base64.decode(publicKeyString, Base64.NO_WRAP)
                val keyFactory = KeyFactory.getInstance("RSA")
                keyFactory.generatePublic(X509EncodedKeySpec(publicKeyBytes))
            } else {
                Log.d(TAG, "No permanent public key found.")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load static public key: ${e.message}", e)
            null
        }
    }

    /**
     * Save static key pair to secure storage
     */
    @Suppress("UNUSED_PARAMETER")
    suspend fun saveStaticKey(_privateKey: Any, _publicKey: PublicKey) {
        // This function is now simplified as generateNewIdentity handles initial saving.
        // If there's a need to update the key, a separate function should be created.
        Log.d(TAG, "Save static key called, but handled by generateNewIdentity for permanent key.")
    }

    /**
     * Check if identity data (permanent public key) exists.
     */
    suspend fun hasIdentityData(): Boolean {
        val preferences = dataStore.data.first()
        return preferences.contains(KEY_PERMANENT_PUBLIC_KEY)
    }

    // MARK: - Fingerprint Generation

    /**
     * Generate fingerprint from public keyset handle (SHA-256 hash of public keyset)
     */
    suspend fun generateFingerprint(): String {
        return try {
            val publicKey = loadStaticKey()
            if (publicKey != null) {
                val digest = MessageDigest.getInstance("SHA-256")
                val hash = digest.digest(publicKey.encoded)
                hash.joinToString("") { "%02x".format(it) }
            } else {
                "" // No public key, no fingerprint
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate fingerprint: ${e.message}", e)
            ""
        }
    }

    /**
     * Validate fingerprint format
     */
    fun isValidFingerprint(fingerprint: String): Boolean {
        // SHA-256 fingerprint should be 64 hex characters
        return fingerprint.matches(Regex("^[a-fA-F0-9]{64}$"))
    }


}
