package com.meshguard.android.network

import android.content.Context
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsClient
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import android.util.Log
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager

class NearbyConnectionsManager(private val context: Context) {

    private val connectionsClient: ConnectionsClient = Nearby.getConnectionsClient(context)
    private val serviceId = "com.meshguard.android.SERVICE_ID"
    private val strategy = Strategy.P2P_CLUSTER

    private val bluetoothAdapter: BluetoothAdapter? by lazy(LazyThreadSafetyMode.NONE) {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothManager.adapter
    }

    fun isBluetoothAvailable(): Boolean {
        return bluetoothAdapter != null && bluetoothAdapter?.isEnabled == true
    }

    private val _discoveredEndpoints = MutableStateFlow<Map<String, DiscoveredEndpointInfo>>(emptyMap())
    val discoveredEndpoints: StateFlow<Map<String, DiscoveredEndpointInfo>> = _discoveredEndpoints

    private val _connectedEndpoints = MutableStateFlow<Map<String, ConnectionInfo?>>(emptyMap())
    val connectedEndpoints: StateFlow<Map<String, ConnectionInfo?>> = _connectedEndpoints

    private val _currentConnectedEndpointId = MutableStateFlow<String?>(null)
    val currentConnectedEndpointId: StateFlow<String?> = _currentConnectedEndpointId

    private val _receivedPayloads = MutableStateFlow<Pair<String, Payload>?>(null)
    val receivedPayloads: StateFlow<Pair<String, Payload>?> = _receivedPayloads

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, connectionInfo: ConnectionInfo) {
            Log.d("NearbyConnectionsManager", "Connection initiated with ${connectionInfo.endpointName} ($endpointId). Auth Digits: ${connectionInfo.authenticationDigits}")
            connectionsClient.acceptConnection(endpointId, payloadCallback)
                .addOnSuccessListener { Log.d("NearbyConnectionsManager", "Accepted connection from $endpointId") }
                .addOnFailureListener { e -> Log.e("NearbyConnectionsManager", "Failed to accept connection from $endpointId", e) }
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.isSuccess) {
                Log.d("NearbyConnectionsManager", "Connected to $endpointId successfully. Status: ${result.status.statusCode}")
                val newMap = _connectedEndpoints.value.toMutableMap()
                newMap[endpointId] = null // We don't have the connection info here
                _connectedEndpoints.value = newMap
                _currentConnectedEndpointId.value = endpointId // Set the current connected endpoint
                Log.d("NearbyConnectionsManager", "Connected to $endpointId. Discovery and Advertising continue.")
            } else {
                Log.e("NearbyConnectionsManager", "Connection failed with $endpointId: ${result.status.statusCode}. Discovery and Advertising continue.")
                // Connection failed
                _currentConnectedEndpointId.value = null // Clear current connected endpoint on failure
            }
        }

        override fun onDisconnected(endpointId: String) {
            Log.d("NearbyConnectionsManager", "Disconnected from $endpointId")
            val newMap = _connectedEndpoints.value.toMutableMap()
            newMap.remove(endpointId)
            _connectedEndpoints.value = newMap
            _currentConnectedEndpointId.value = null
            Log.d("NearbyConnectionsManager", "Disconnected from $endpointId. Discovery and Advertising continue.")
        }
    }

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            val (nickname, deviceUniqueId) = parseEndpointName(info.getEndpointName())
            Log.d("NearbyConnectionsManager", "Endpoint found: $nickname ($endpointId), Device ID: $deviceUniqueId")
            val newMap = _discoveredEndpoints.value.toMutableMap()
            newMap[endpointId] = info
            _discoveredEndpoints.value = newMap
        }

        override fun onEndpointLost(endpointId: String) {
            Log.d("NearbyConnectionsManager", "Endpoint lost: $endpointId")
            val newMap = _discoveredEndpoints.value.toMutableMap()
            newMap.remove(endpointId)
            _discoveredEndpoints.value = newMap
        }
    }

    fun startAdvertising(nickname: String, deviceUniqueId: String) {
        if (!isBluetoothAvailable()) {
            Log.e("NearbyConnectionsManager", "Bluetooth is not available. Cannot start advertising.")
            return
        }
        val advertisingOptions = AdvertisingOptions.Builder().setStrategy(strategy).build()
        val advertisingName = "$nickname|$deviceUniqueId"
        Log.d("NearbyConnectionsManager", "Starting advertising with strategy: ${strategy.toString()}, name: $advertisingName")
        connectionsClient.startAdvertising(
            advertisingName,
            serviceId,
            connectionLifecycleCallback,
            advertisingOptions
        ).addOnSuccessListener {
            Log.d("NearbyConnectionsManager", "Advertising started successfully with name: $advertisingName, serviceId: $serviceId")
        }.addOnFailureListener {
            Log.e("NearbyConnectionsManager", "Failed to start advertising with serviceId: $serviceId", it)
        }
    }

    fun startDiscovery() {
        if (!isBluetoothAvailable()) {
            Log.e("NearbyConnectionsManager", "Bluetooth is not available. Cannot start discovery.")
            return
        }
        Log.d("NearbyConnectionsManager", "Attempting to start discovery with strategy: ${strategy.toString()}...")
        val discoveryOptions = DiscoveryOptions.Builder().setStrategy(strategy).build()
        connectionsClient.startDiscovery(
            serviceId,
            endpointDiscoveryCallback,
            discoveryOptions
        ).addOnSuccessListener {
            Log.d("NearbyConnectionsManager", "Discovery started successfully for serviceId: $serviceId")
        }.addOnFailureListener {
            Log.e("NearbyConnectionsManager", "Failed to start discovery for serviceId: $serviceId", it)
        }
    }

    fun requestConnection(endpointId: String, nickname: String) {
        connectionsClient.requestConnection(nickname, endpointId, connectionLifecycleCallback)
            .addOnSuccessListener {
                Log.d("NearbyConnectionsManager", "Connection request sent to $endpointId successfully")
            }.addOnFailureListener {
                Log.e("NearbyConnectionsManager", "Failed to send connection request to $endpointId", it)
            }
    }

    fun sendPayload(endpointId: String, payload: Payload) {
        connectionsClient.sendPayload(endpointId, payload)
    }

    fun stopAllEndpoints() {
        connectionsClient.stopAllEndpoints()
        _discoveredEndpoints.value = emptyMap()
        _connectedEndpoints.value = emptyMap()
        _currentConnectedEndpointId.value = null // Also clear current connected endpoint
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            Log.d("NearbyConnectionsManager", "Payload received from $endpointId: ${payload.type}")
            if (payload.type == Payload.Type.BYTES) {
                payload.asBytes()?.let { bytes ->
                    val message = String(bytes)
                    Log.d("NearbyConnectionsManager", "Received BYTES payload from $endpointId. Content: $message")
                }
            }
            _receivedPayloads.value = Pair(endpointId, payload)
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {
            Log.d("NearbyConnectionsManager", "Payload transfer update for $endpointId. PayloadId: ${update.payloadId}, Status: ${update.status}, BytesTransferred: ${update.bytesTransferred}")
            // No specific action needed for now, just logging
        }
    }
}

// Top-level private helper function for parsing endpoint names
fun parseEndpointName(endpointName: String): Pair<String, String?> {
    val parts = endpointName.split("|")
    return if (parts.size == 2) {
        Pair(parts[0], parts[1])
    } else {
        Pair(endpointName, null)
    }
}