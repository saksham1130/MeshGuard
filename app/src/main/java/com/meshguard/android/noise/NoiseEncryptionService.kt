package com.meshguard.android.noise

import android.util.Log

class NoiseEncryptionService {

    companion object {
        private const val TAG = "NoiseEncryptionService"
    }

    init {
        Log.d(TAG, "NoiseEncryptionService initialized (placeholder).")
    }

    fun encrypt(data: ByteArray, peerId: String): ByteArray {
        Log.d(TAG, "Encrypting data for $peerId (placeholder).")
        // Placeholder: return original data
        return data
    }

    fun decrypt(data: ByteArray, peerId: String): ByteArray {
        Log.d(TAG, "Decrypting data from $peerId (placeholder).")
        // Placeholder: return original data
        return data
    }
}
