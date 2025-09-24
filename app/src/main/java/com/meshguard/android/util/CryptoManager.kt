package com.meshguard.android.util

import android.util.Base64
import android.util.Log
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.PublicKey
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

class CryptoManager {

    private lateinit var keyPair: KeyPair

    init {
        generateKeyPair()
    }

    private fun generateKeyPair() {
        val keyPairGenerator = KeyPairGenerator.getInstance("RSA")
        keyPairGenerator.initialize(2048)
        keyPair = keyPairGenerator.genKeyPair()
    }

    fun getPublicKey(): PublicKey {
        return keyPair.public
    }

    fun getPrivateKey(): PrivateKey {
        return keyPair.private
    }

    fun encrypt(data: ByteArray, publicKey: PublicKey): ByteArray? {
        return try {
            val cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
            cipher.init(Cipher.ENCRYPT_MODE, publicKey)
            cipher.doFinal(data)
        } catch (e: Exception) {
            Log.e("CryptoManager", "Encryption failed", e)
            null
        }
    }

    fun decrypt(data: ByteArray, privateKey: PrivateKey): ByteArray? {
        return try {
            val cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
            cipher.init(Cipher.DECRYPT_MODE, privateKey)
            cipher.doFinal(data)
        } catch (e: Exception) {
            Log.e("CryptoManager", "Decryption failed", e)
            null
        }
    }

    // Symmetric encryption for message content (AES)
    fun generateAesKey(): SecretKey {
        val keyGen = KeyGenerator.getInstance("AES")
        keyGen.init(256)
        return keyGen.generateKey()
    }

    fun encryptAes(data: ByteArray, secretKey: SecretKey): ByteArray? {
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv
            val ciphertext = cipher.doFinal(data)
            iv + ciphertext
        } catch (e: Exception) {
            Log.e("CryptoManager", "AES Encryption failed", e)
            null
        }
    }

    fun decryptAes(data: ByteArray, secretKey: SecretKey): ByteArray? {
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val iv = data.sliceArray(0..11)
            val ciphertext = data.sliceArray(12 until data.size)
            val spec = javax.crypto.spec.GCMParameterSpec(128, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
            cipher.doFinal(ciphertext)
        } catch (e: Exception) {
            Log.e("CryptoManager", "AES Decryption failed", e)
            null
        }
    }

    fun publicKeyToString(publicKey: PublicKey): String {
        return Base64.encodeToString(publicKey.encoded, Base64.DEFAULT)
    }

    fun stringToPublicKey(publicKeyString: String): PublicKey? {
        return try {
            val publicBytes = Base64.decode(publicKeyString, Base64.DEFAULT)
            val keySpec = X509EncodedKeySpec(publicBytes)
            KeyFactory.getInstance("RSA").generatePublic(keySpec)
        } catch (e: Exception) {
            Log.e("CryptoManager", "Failed to convert string to public key", e)
            null
        }
    }

    fun secretKeyToString(secretKey: SecretKey): String {
        return Base64.encodeToString(secretKey.encoded, Base64.DEFAULT)
    }

    fun stringToSecretKey(secretKeyString: String): SecretKey? {
        return try {
            val decodedKey = Base64.decode(secretKeyString, Base64.DEFAULT)
            SecretKeySpec(decodedKey, 0, decodedKey.size, "AES")
        } catch (e: Exception) {
            Log.e("CryptoManager", "Failed to convert string to secret key", e)
            null
        }
    }
}
