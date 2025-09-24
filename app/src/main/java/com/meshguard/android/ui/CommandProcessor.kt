package com.meshguard.android.ui

import com.meshguard.android.ui.viewmodel.SharedViewModel

/**
 * Handles processing of IRC-style commands
 */
class CommandProcessor(private val sharedViewModel: SharedViewModel) {

    fun processCommand(command: String): Boolean {
        if (!command.startsWith("/")) return false

        val parts = command.split(" ")
        val cmd = parts.first()

        when (cmd) {
            "/msg" -> handleMessageCommand(parts)
            "/clear" -> handleClearCommand()
            else -> handleUnknownCommand(cmd)
        }

        return true
    }

    private fun handleMessageCommand(parts: List<String>) {
        if (parts.size > 2) {
            val targetName = parts[1].removePrefix("@")
            val messageContent = parts.drop(2).joinToString(" ")
            val peer = sharedViewModel.peers.value.find { it.name == targetName }
            if (peer != null) {
                sharedViewModel.sendPrivateMessage(peer.id, messageContent)
            } else {
                // Handle peer not found
            }
        } else {
            // Handle invalid command
        }
    }

    private fun handleClearCommand() {
        sharedViewModel.clearMessages()
    }

    private fun handleUnknownCommand(cmd: String) {
        // Handle unknown command
    }
}
