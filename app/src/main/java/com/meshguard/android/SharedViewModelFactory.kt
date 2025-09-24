package com.meshguard.android

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

import com.meshguard.android.ui.viewmodel.SharedViewModel

import com.meshguard.android.mesh.PacketSender

class SharedViewModelFactory(
    private val application: Application,
    private val packetSender: PacketSender
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SharedViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SharedViewModel(application, packetSender) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}