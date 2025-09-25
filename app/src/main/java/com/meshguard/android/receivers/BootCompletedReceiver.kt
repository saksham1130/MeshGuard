package com.meshguard.android.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Receiver for handling BOOT_COMPLETED events efficiently to prevent ANR.
 * This receiver defers any heavy initialization to avoid system resource contention.
 */
class BootCompletedReceiver : BroadcastReceiver() {
    
    private val TAG = "BootCompletedReceiver"
    private val scope = CoroutineScope(Dispatchers.IO)
    
    override fun onReceive(context: Context, intent: Intent) {
        // Immediately return from onReceive to prevent ANR
        // This is critical as broadcast receivers have a limited time to execute
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d(TAG, "Boot completed received, deferring initialization")
            
            // Use a coroutine to handle any initialization work off the main thread
            // and well after the broadcast receiver has returned
            scope.launch {
                // Delay initialization to avoid competing with system resources during boot
                delay(5000) // 5 second delay
                
                // Any initialization code should go here
                // For example, you might want to start a service
                Log.d(TAG, "Performing deferred initialization after boot")
                
                // No heavy work is done here - the MeshGuardApplication class
                // already handles initialization with appropriate delays
            }
        }
    }
}