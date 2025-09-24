package com.meshguard.android.security

import android.util.Base64
import android.util.Log
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class MessageEncryption {
    
    companion object {
        private const val TAG = "MessageEncryption"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_LENGTH = 256
        private const val IV_LENGTH = 12
        private const val TAG_LENGTH = 16
    }
    
    data class EncryptedMessage(
        val encryptedData: String,
        val iv: String,
        val isEncrypted: Boolean = true
    )
    
    private val secureRandom = SecureRandom()
    
    fun generateKey(): SecretKey {
        val keyGenerator = KeyGenerator.getInstance("AES")
        keyGenerator.init(KEY_LENGTH)
        return keyGenerator.generateKey()
    }
    
    fun encryptMessage(message: String, secretKey: SecretKey): EncryptedMessage? {
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            
            // Generate random IV
            val iv = ByteArray(IV_LENGTH)
            secureRandom.nextBytes(iv)
            val gcmSpec = GCMParameterSpec(TAG_LENGTH * 8, iv)
            
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmSpec)
            val encryptedBytes = cipher.doFinal(message.toByteArray(Charsets.UTF_8))
            
            EncryptedMessage(
                encryptedData = Base64.encodeToString(encryptedBytes, Base64.DEFAULT),
                iv = Base64.encodeToString(iv, Base64.DEFAULT)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Encryption failed", e)
            null
        }
    }
    
    fun decryptMessage(encryptedMessage: EncryptedMessage, secretKey: SecretKey): String? {
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val iv = Base64.decode(encryptedMessage.iv, Base64.DEFAULT)
            val gcmSpec = GCMParameterSpec(TAG_LENGTH * 8, iv)
            
            cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec)
            val encryptedBytes = Base64.decode(encryptedMessage.encryptedData, Base64.DEFAULT)
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            Log.e(TAG, "Decryption failed", e)
            null
        }
    }
    
    fun keyToString(key: SecretKey): String {
        return Base64.encodeToString(key.encoded, Base64.DEFAULT)
    }
    
    fun stringToKey(keyString: String): SecretKey {
        val keyBytes = Base64.decode(keyString, Base64.DEFAULT)
        return SecretKeySpec(keyBytes, "AES")
    }
    
    // Simple key exchange simulation (in real app, use proper key exchange protocol)
    fun generateSharedKey(peerPublicKey: String, myPrivateKey: String): SecretKey {
        // Simplified key derivation - in production use ECDH or similar
        val combined = (peerPublicKey + myPrivateKey).toByteArray()
        val keyBytes = ByteArray(32) // 256 bits
        
        // Simple hash-based key derivation
        for (i in keyBytes.indices) {
            keyBytes[i] = combined[i % combined.size]
        }
        
        return SecretKeySpec(keyBytes, "AES")
    }
}
