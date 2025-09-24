package com.meshguard.android.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "peers")
data class Peer(
    @PrimaryKey val id: String,
    val name: String,
    val uniqueDeviceId: String? = null
)
