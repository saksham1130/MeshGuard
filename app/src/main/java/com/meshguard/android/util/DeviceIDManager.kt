@file:Suppress("DEPRECATION")
package com.meshguard.android.util

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest
import java.util.UUID

class DeviceIDManager(private val context: Context) {

    private val TAG = "DeviceIDManager"
    private val PREFS_FILE_NAME = "device_id_prefs"
    private val DEVICE_UUID_KEY = "device_uuid"
    private val FINAL_DEVICE_ID_KEY = "final_device_id"

    private val encryptedSharedPreferences: EncryptedSharedPreferences

    init {
        val masterKeyAlias = MasterKey.Builder(context)
            .setKeyGenParameterSpec(getKeyGenParameterSpec())
            .build()

        encryptedSharedPreferences = EncryptedSharedPreferences.create(
            context,
            PREFS_FILE_NAME,
            masterKeyAlias,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        ) as EncryptedSharedPreferences
    }

    private fun getKeyGenParameterSpec(): KeyGenParameterSpec {
        return KeyGenParameterSpec.Builder(
            MasterKey.DEFAULT_MASTER_KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
    }

    fun getDeviceID(): String {
        var finalID = encryptedSharedPreferences.getString(FINAL_DEVICE_ID_KEY, null)

        if (finalID == null) {
            // Generate UUID
            val deviceUUID = UUID.randomUUID().toString()
            encryptedSharedPreferences.edit().putString(DEVICE_UUID_KEY, deviceUUID).apply()
            Log.d(TAG, "Generated new device UUID: $deviceUUID")

            // Hash the UUID to create the final ID
            finalID = sha256(deviceUUID)
            encryptedSharedPreferences.edit().putString(FINAL_DEVICE_ID_KEY, finalID).apply()
            Log.d(TAG, "Generated new final device ID: $finalID")
        } else {
            Log.d(TAG, "Retrieved existing final device ID: $finalID")
        }
        return finalID
    }

    private fun sha256(input: String): String {
        val bytes = input.toByteArray(Charsets.UTF_8)
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun clearDeviceID() {
        encryptedSharedPreferences.edit()
            .remove(DEVICE_UUID_KEY)
            .remove(FINAL_DEVICE_ID_KEY)
            .apply()
        Log.d(TAG, "Device ID cleared.")
    }
}
