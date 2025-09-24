@file:Suppress("DEPRECATION")
package com.meshguard.android.util

import android.content.Context
import android.os.Build
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.GeneralSecurityException
import java.security.MessageDigest
import java.util.UUID
import android.util.Log

class DeviceIdentifierManager(private val context: Context) {

    private val PREFS_FILE_NAME = "device_prefs"
    private val DEVICE_UUID_KEY = "device_uuid"
    private val MASTER_KEY_ALIAS = "_androidx_security_master_key_"

    private val encryptedSharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyGenParameterSpec(android.security.keystore.KeyGenParameterSpec.Builder(
                    MASTER_KEY_ALIAS,
                    android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or android.security.keystore.KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build())
                .build()

            EncryptedSharedPreferences.create(
                context,
                PREFS_FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: GeneralSecurityException) {
            Log.e("DeviceIdentifierManager", "Failed to create EncryptedSharedPreferences", e)
            // Fallback to regular SharedPreferences if encryption fails
            context.getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE)
        }
    }

    fun getDeviceUniqueId(): String {
        var deviceId = encryptedSharedPreferences.getString(DEVICE_UUID_KEY, null)

        if (deviceId == null) {
            // Generate a new UUID
            val deviceUUID = UUID.randomUUID().toString()

            // Combine with safe hardware info and hash for extra uniqueness/anti-duplication
            val hardwareInfo = getSafeHardwareInfo()
            val combined = deviceUUID + hardwareInfo
            val finalID = MessageDigest.getInstance("SHA-256")
                .digest(combined.toByteArray())
                .joinToString("") { "%02x".format(it) }

            deviceId = finalID
            encryptedSharedPreferences.edit().putString(DEVICE_UUID_KEY, deviceId).apply()
            Log.d("DeviceIdentifierManager", "Generated and stored new device ID: $deviceId")
        } else {
            Log.d("DeviceIdentifierManager", "Retrieved existing device ID: $deviceId")
        }
        return deviceId
    }

    private fun getSafeHardwareInfo(): String {
        val serial = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ""
        } else {
            @Suppress("DEPRECATION")
            Build.SERIAL ?: ""
        }
        val model = Build.MODEL ?: ""
        val manufacturer = Build.MANUFACTURER ?: ""

        return "${manufacturer}_${model}_${serial}"
    }
}
