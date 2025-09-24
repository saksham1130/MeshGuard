package com.meshguard.android.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PeerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(peer: Peer)

    @Query("SELECT * FROM peers")
    fun getAllPeers(): Flow<List<Peer>>

    @Query("DELETE FROM peers")
    suspend fun deleteAll()
}
