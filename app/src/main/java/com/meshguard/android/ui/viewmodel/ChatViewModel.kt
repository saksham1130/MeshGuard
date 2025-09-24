package com.meshguard.android.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.meshguard.android.mesh.BluetoothMeshService
import com.meshguard.android.ui.ChannelManager
import com.meshguard.android.ui.DataManager
import com.meshguard.android.ui.MessageManager
import com.meshguard.android.ui.NotificationManager
import com.meshguard.android.model.MeshGuardMessage
import com.meshguard.android.ui.PrivateChatManager
import com.meshguard.android.ui.ChatState
import com.meshguard.android.ui.MeshDelegateHandler
import com.meshguard.android.crypto.NoiseEncryptionService
import com.meshguard.android.data.PeerManager
import com.meshguard.android.util.DeviceIDManager
import com.meshguard.android.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Date
import android.app.PendingIntent

class ChatViewModel(application: Application, private val sharedViewModel: SharedViewModel, private val getMainActivityPendingIntent: (String?, String?) -> PendingIntent) : AndroidViewModel(application) {

    private val deviceIDManager = DeviceIDManager(application)
    private val peerManager = PeerManager()
    private val encryptionService = NoiseEncryptionService(application)
    private val appDatabase = AppDatabase.getDatabase(application)
    private val ioCoroutineScope = CoroutineScope(Dispatchers.IO)

    private val dataManager = DataManager(application)
    private val notificationManager = NotificationManager(application, getMainActivityPendingIntent)
    val meshService = BluetoothMeshService(application, notificationManager, peerManager, deviceIDManager, encryptionService, appDatabase, ioCoroutineScope)

    init {
        // Load initial data
        dataManager.loadFavorites()
        dataManager.loadBlockedUsers()
        val (joined, protected) = dataManager.loadChannelData()

        // Set up mesh service delegate
        meshService.setDelegate(MeshDelegateHandler(sharedViewModel, CoroutineScope(Dispatchers.IO)))

        // Start mesh service
        meshService.start()
    }

    // MARK: - Nickname Management
    fun setNickname(newNickname: String) {
        dataManager.saveNickname(newNickname)
        sharedViewModel.updateNickname(newNickname)
    }

    // MARK: - Message Sending
    fun sendMessage(content: String) {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll just send a public message via SharedViewModel
        sharedViewModel.sendPublicMessage(content)
    }

    // MARK: - Channel Management
    fun joinChannel(channel: String, password: String? = null) {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll do nothing
    }

    fun leaveChannel(channel: String) {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll do nothing
    }

    fun switchToChannel(channel: String?) {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll do nothing
    }

    fun setChannelPassword(channel: String, password: String) {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll do nothing
    }

    fun hidePasswordPrompt() {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll do nothing
    }

    // MARK: - Private Chat Management
    fun startPrivateChat(peerId: String) {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll do nothing
    }

    fun endPrivateChat() {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll do nothing
    }

    fun toggleFavorite(peerId: String) {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll do nothing
    }

    fun blockPeer(peerId: String) {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll do nothing
    }

    fun unblockPeer(peerId: String) {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll do nothing
    }

    fun blockPeerByNickname(nickname: String) {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll do nothing
    }

    fun unblockPeerByNickname(nickname: String) {
        // This logic should ideally be moved to SharedViewModel
        // For now, we'll do nothing
    }

    fun listBlockedUsers(): String {
        // This logic should ideally be moved to SharedViewModel
        return "" // For now, return empty string
    }

    // MARK: - Emergency Clear
    fun clearAllData() {
        dataManager.clearAllData()
        sharedViewModel.clearMessages()
        // Re-initialize nickname after clearing data
        sharedViewModel.updateNickname(dataManager.loadNickname())
    }

    override fun onCleared() {
        super.onCleared()
        meshService.stop()
    }
}