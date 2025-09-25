package com.meshguard.android

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import com.meshguard.android.crypto.NoiseEncryptionService
import com.meshguard.android.data.AppDatabase
import com.meshguard.android.data.PeerManager
import com.meshguard.android.identity.SecureIdentityStateManager
import com.meshguard.android.mesh.BluetoothPacketBroadcaster
import com.meshguard.android.mesh.FragmentManager
import com.meshguard.android.mesh.MessageHandler
import com.meshguard.android.mesh.PacketProcessor
import com.meshguard.android.mesh.PacketRelayManager
import com.meshguard.android.mesh.PeerFingerprintManager
import com.meshguard.android.noise.NoiseSessionManager
import com.meshguard.android.MainViewModel
import com.meshguard.android.ui.viewmodel.MeshViewModel
import com.meshguard.android.ui.viewmodel.SharedViewModel
import com.meshguard.android.SharedViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.meshguard.android.protocol.AbstractMeshGuardPacket
import com.meshguard.android.identity.PermanentKeyManager
import com.meshguard.android.messaging.OfflineMessageManager
import com.meshguard.android.data.OfflineMessageDao

class MeshGuardApplication : Application() {

    // Coroutine scope for mesh services
    private val meshCoroutineScope by lazy { CoroutineScope(Dispatchers.IO) }

    // Database and DAOs, lazily initialized
    private val database by lazy { AppDatabase.getDatabase(this) }
    private val messageDao by lazy { database.messageDao() }
    private val peerDao by lazy { database.peerDao() }

    // Core services, lazily initialized
    val secureIdentityStateManager by lazy { SecureIdentityStateManager(applicationContext) }
    val bluetoothPacketBroadcaster by lazy { BluetoothPacketBroadcaster(applicationContext) }
    val noiseEncryptionService by lazy { NoiseEncryptionService(applicationContext) }
    val noiseSessionManager by lazy { NoiseSessionManager() }
    val fragmentManager by lazy { FragmentManager() }
    val peerFingerprintManager by lazy { PeerFingerprintManager.getInstance() }
    private val peerManager by lazy { PeerManager() }
    val permanentKeyManager by lazy { PermanentKeyManager(applicationContext) }
    private val offlineMessageDao: OfflineMessageDao by lazy { database.offlineMessageDao() }
    val offlineMessageManager by lazy { OfflineMessageManager(applicationContext, offlineMessageDao) }

    lateinit var myPeerID: String
    private var packetProcessor: PacketProcessor? = null
    lateinit var packetRelayManager: PacketRelayManager
    private lateinit var messageHandler: MessageHandler

    private val _meshStackInitialized = MutableStateFlow(false)
    val meshStackInitialized: StateFlow<Boolean> = _meshStackInitialized.asStateFlow()

    // ViewModels, lazily initialized
    val mainViewModel: MainViewModel by lazy {
        ViewModelProvider.AndroidViewModelFactory.getInstance(this).create(MainViewModel::class.java)
    }

    val sharedViewModel: SharedViewModel by lazy {
        SharedViewModelFactory(this, DummyPacketSender()).create(SharedViewModel::class.java)
    }

    override fun onCreate() {
        try {
            super.onCreate()
            _instance = this
            createNotificationChannel()
            
            // Set initialized to false initially
            _meshStackInitialized.value = false
            
            // Defer heavy initialization to avoid ANR during boot
            meshCoroutineScope.launch {
                try {
                    // Shorter delay to improve app startup time
                    kotlinx.coroutines.delay(1000)
                    initializeMeshStack()
                } catch (e: Exception) {
                    Log.e("MeshGuardApplication", "Error in delayed initialization: ${e.message}", e)
                    // Try to recover
                    _meshStackInitialized.value = true
                }
            }
        } catch (e: Exception) {
            Log.e("MeshGuardApplication", "Fatal error in Application onCreate: ${e.message}", e)
            // Set initialized to true to prevent blocking app startup
            _meshStackInitialized.value = true
        }
    }
    
    private fun initializeMeshStack() {
        meshCoroutineScope.launch {
            try {
                myPeerID = if (secureIdentityStateManager.hasIdentityData()) {
                    secureIdentityStateManager.generateFingerprint()
                } else {
                    Log.d("MeshGuardApplication", "No identity found, generating new one...")
                    secureIdentityStateManager.generateNewIdentity()
                    secureIdentityStateManager.generateFingerprint()
                }
                Log.d("MeshGuardApplication", "My Peer ID: $myPeerID")

                // Increase delays to reduce CPU load
                kotlinx.coroutines.delay(200)

                messageHandler = MessageHandler(
                    context = applicationContext,
                    encryptionService = noiseEncryptionService,
                    messageDao = messageDao,
                    peerDao = peerDao,
                    coroutineScope = meshCoroutineScope,
                    myPeerID = myPeerID
                )

                kotlinx.coroutines.delay(200)

                packetRelayManager = PacketRelayManager(
                    context = applicationContext,
                    broadcaster = bluetoothPacketBroadcaster,
                    peerManager = peerManager,
                    messageHandler = messageHandler,
                    myPeerID = myPeerID
                )

                kotlinx.coroutines.delay(200)

                packetProcessor = PacketProcessor(
                    context = applicationContext,
                    messageDao = messageDao,
                    peerDao = peerDao,
                    noiseSessionManager = noiseSessionManager,
                    secureIdentityStateManager = secureIdentityStateManager,
                    fragmentManager = fragmentManager,
                    messageHandler = messageHandler,
                    peerFingerprintManager = peerFingerprintManager,
                    packetRelayer = packetRelayManager
                )

                packetProcessor?.let { processor ->
                    packetRelayManager.setPacketProcessor(processor)
                }
                messageHandler.packetSender = packetRelayManager

                kotlinx.coroutines.delay(300)

                // Update the sharedViewModel with the real packetRelayManager
                (sharedViewModel as? SharedViewModel)?.updatePacketSender(packetRelayManager)

                _meshStackInitialized.value = true
                
                // Start scanning after everything is initialized and UI is ready
                kotlinx.coroutines.delay(500)
                packetRelayManager.start()
                
            } catch (e: Exception) {
                Log.e("MeshGuardApplication", "Error initializing mesh stack", e)
                _meshStackInitialized.value = true // Still allow UI to show
            }
        }
    }

    private fun createNotificationChannel() {
        val name = "MeshGuard Messages"
        val descriptionText = "Notifications for new messages"
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel("MESHGUARD_MESSAGES", name, importance).apply {
            description = descriptionText
        }
        val notificationManager: NotificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    override fun onTerminate() {
        super.onTerminate()
        _instance = null
    }

    companion object {
        private var _instance: MeshGuardApplication? = null
        fun getInstance(): MeshGuardApplication {
            return _instance!!
        }
    }
}
