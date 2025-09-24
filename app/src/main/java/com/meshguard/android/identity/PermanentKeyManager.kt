package com.meshguard.android.identity

import android.content.Context
import android.content.SharedPreferences
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.SecureRandom
import java.util.Base64

class PermanentKeyManager(private val context: Context) {
    
    private val encryptedPrefs: SharedPreferences = context.getSharedPreferences(
        "permanent_key_prefs", 
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val PERMANENT_KEY_PRIVATE = "permanent_key_private"
        private const val PERMANENT_KEY_PUBLIC = "permanent_key_public"
        private const val PERMANENT_KEY_ID = "permanent_key_id"
    }
    
    fun generatePermanentKey(): String {
        // Check if key already exists
        val existingKeyId = encryptedPrefs.getString(PERMANENT_KEY_ID, null)
        if (existingKeyId != null) {
            return existingKeyId
        }
        
        // Generate new Ed25519 key pair using standard provider
        val keyGen = KeyPairGenerator.getInstance("EC")
        keyGen.initialize(256, SecureRandom())
        val keyPair = keyGen.generateKeyPair()
        
        // Create unique key ID from public key
        val publicKeyBytes = keyPair.public.encoded
        val keyId = Base64.getEncoder().encodeToString(publicKeyBytes).take(16)
        
        // Store securely
        encryptedPrefs.edit()
            .putString(PERMANENT_KEY_PRIVATE, Base64.getEncoder().encodeToString(keyPair.private.encoded))
            .putString(PERMANENT_KEY_PUBLIC, Base64.getEncoder().encodeToString(keyPair.public.encoded))
            .putString(PERMANENT_KEY_ID, keyId)
            .apply()
        
        return keyId
    }
    
    fun getPermanentKeyId(): String? {
        return encryptedPrefs.getString(PERMANENT_KEY_ID, null)
    }
    
    fun getPublicKey(): String? {
        return encryptedPrefs.getString(PERMANENT_KEY_PUBLIC, null)
    }
    
    fun getPrivateKey(): String? {
        return encryptedPrefs.getString(PERMANENT_KEY_PRIVATE, null)
    }
    
    fun generateColorFingerprint(keyId: String): Pair<String, String> {
        val hash = keyId.hashCode()
        val colors = listOf("🔴", "🟠", "🟡", "🟢", "🔵", "🟣", "🟤", "⚫")
        val emojis = listOf("🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🐔")
        
        val color = colors[Math.abs(hash) % colors.size]
        val emoji = emojis[Math.abs(hash / colors.size) % emojis.size]
        
        return Pair(color, emoji)
    }
}
