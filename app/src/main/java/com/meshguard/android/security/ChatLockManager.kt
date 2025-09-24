package com.meshguard.android.security

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class ChatLockManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("chat_lock", Context.MODE_PRIVATE)
    
    var isLockSet by mutableStateOf(prefs.getString("lock_pattern", null) != null)
        private set
    
    private val lockedChats = mutableSetOf<String>()
    
    init {
        // Load locked chats
        val locked = prefs.getStringSet("locked_chats", emptySet()) ?: emptySet()
        lockedChats.addAll(locked)
    }
    
    fun setLockPattern(pattern: String) {
        prefs.edit()
            .putString("lock_pattern", pattern)
            .apply()
        isLockSet = true
    }
    
    fun verifyPattern(pattern: String): Boolean {
        val savedPattern = prefs.getString("lock_pattern", null)
        return savedPattern == pattern
    }
    
    fun lockChat(chatId: String) {
        lockedChats.add(chatId)
        saveLocked()
    }
    
    fun unlockChat(chatId: String) {
        lockedChats.remove(chatId)
        saveLocked()
    }
    
    fun isChatLocked(chatId: String): Boolean {
        return lockedChats.contains(chatId)
    }
    
    fun changeLockPattern(oldPattern: String, newPattern: String): Boolean {
        if (verifyPattern(oldPattern)) {
            setLockPattern(newPattern)
            return true
        }
        return false
    }
    
    private fun saveLocked() {
        prefs.edit()
            .putStringSet("locked_chats", lockedChats)
            .apply()
    }
}
