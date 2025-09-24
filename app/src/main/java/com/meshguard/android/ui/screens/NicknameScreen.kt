package com.meshguard.android.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.meshguard.android.ui.viewmodel.SharedViewModel
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

@Composable
fun NicknameScreen(navController: NavController, sharedViewModel: SharedViewModel) {
    var nicknameInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Enter Your Nickname", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = nicknameInput,
            onValueChange = { nicknameInput = it },
            label = { Text("Nickname") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (nicknameInput.isNotBlank()) {
                    sharedViewModel.updateNickname(nicknameInput)
                    sharedViewModel.setHasShownInstructions(true)
                    navController.navigate("public_chat_screen") {
                        popUpTo("nickname_screen") { inclusive = true }
                    }
                }
            },
            enabled = nicknameInput.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Next")
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Not permitted to copy or resell this app.\nDeveloped by ",
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
                            text = "Saksham",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            letterSpacing = 1.sp
        )
    }
}