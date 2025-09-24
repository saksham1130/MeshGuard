package com.meshguard.android.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val permanentKey: String,
    val displayName: String,
    val colorFingerprint: String,
    val emojiFingerprint: String,
    val lastSeenOnline: Long? = null,
    val isOnline: Boolean = false,
    val bleVersion: String? = null, // "4.x" or "5.x"
    val signalStrength: Int? = null // RSSI value
)

enum class PresenceStatus {
    ONLINE,    // 🟢
    OFFLINE    // ⚪
}
