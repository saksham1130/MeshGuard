package com.meshguard.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.meshguard.android.ui.viewmodel.SharedViewModel

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NicknameInputScreen(
    sharedViewModel: SharedViewModel,
    onNicknameSet: () -> Unit
) {
    var nickname by remember { mutableStateOf("") }
    val isNicknameValid = nickname.isNotBlank()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Choose your nickname",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text("Nickname")},
                singleLine = true,
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (isNicknameValid) {
                        sharedViewModel.updateNickname(nickname)
                        sharedViewModel.setHasSetNickname(true)
                        onNicknameSet()
                    }
                },
                enabled = isNicknameValid,
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                Text("Continue")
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
}
