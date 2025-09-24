package com.meshguard.android.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>
    
    @Query("SELECT * FROM users WHERE permanentKey = :permanentKey")
    suspend fun getUserByKey(permanentKey: String): User?
    
    @Query("SELECT * FROM users WHERE isOnline = 1")
    fun getOnlineUsers(): Flow<List<User>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)
    
    @Update
    suspend fun updateUser(user: User)
    
    @Query("UPDATE users SET isOnline = :isOnline, lastSeenOnline = :lastSeen WHERE permanentKey = :permanentKey")
    suspend fun updatePresence(permanentKey: String, isOnline: Boolean, lastSeen: Date)
    
    @Query("UPDATE users SET displayName = :displayName WHERE permanentKey = :permanentKey")
    suspend fun updateDisplayName(permanentKey: String, displayName: String)
    
    @Delete
    suspend fun deleteUser(user: User)
}
