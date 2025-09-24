package com.meshguard.android

import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.meshguard.android.MainViewModel
import com.meshguard.android.onboarding.OnboardingCoordinator
import com.meshguard.android.onboarding.OnboardingState
import com.meshguard.android.onboarding.PermissionCategory
import com.meshguard.android.ui.SettingsScreen
import com.meshguard.android.ui.screens.ChatScreen
import com.meshguard.android.ui.screens.DeviceListScreen
import com.meshguard.android.ui.screens.MeshDevicesScreen
import com.meshguard.android.ui.screens.NicknameInputScreen
import com.meshguard.android.ui.screens.OnboardingScreen
import com.meshguard.android.ui.screens.PeerListScreen
import com.meshguard.android.ui.screens.PrivateChatScreen
import com.meshguard.android.ui.screens.PublicChatScreen
import com.meshguard.android.ui.screens.SplashScreen
import com.meshguard.android.ui.viewmodel.SharedViewModel
import kotlinx.coroutines.delay

@Composable
fun MeshGuardApp(mainViewModel: MainViewModel, sharedViewModel: SharedViewModel, permissionLauncher: ActivityResultLauncher<Array<String>>, onboardingCoordinator: OnboardingCoordinator, permissionCategories: List<com.meshguard.android.onboarding.PermissionCategory>) {
    val navController = rememberNavController()
    val onboardingState by mainViewModel.onboardingState.collectAsState()
    val nickname by sharedViewModel.nickname.collectAsState()
    val hasSetNickname by sharedViewModel.hasSetNickname.collectAsState()
    var showSplash by remember { mutableStateOf(true) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isDarkTheme by sharedViewModel.isDarkTheme.collectAsState()

    LaunchedEffect(showSplash) {
        if (showSplash) {
            delay(3000)
            showSplash = false
        }
    }

    LaunchedEffect(onboardingState, showSplash) {
        if (!showSplash) {
            if (!hasSetNickname) {
                navController.navigate("nickname_input_screen") {
                    popUpTo("splash_screen") { inclusive = true }
                }
            } else {
                Log.d("MeshGuardApp", "Onboarding state changed: $onboardingState")
                when (onboardingState) {
                    OnboardingState.COMPLETE -> {
                        navController.navigate("public_chat_screen") {
                            popUpTo("splash_screen") { inclusive = true }
                        }
                    }
                    OnboardingState.INITIALIZING,
                    OnboardingState.PERMISSION_EXPLANATION,
                    OnboardingState.REQUESTING_PERMISSIONS,
                    OnboardingState.CHECKING_STATUS,
                    OnboardingState.FAILED -> {
                        navController.navigate("onboarding_screen") {
                            popUpTo("splash_screen") { inclusive = true }
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (currentRoute == "public_chat_screen" || currentRoute == "peer_list_screen" || currentRoute == "private_chat_screen") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Public Chat Button
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(60.dp)
                                .padding(horizontal = 4.dp),
                            onClick = { navController.navigate("public_chat_screen") },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (currentRoute == "public_chat_screen") 
                                    MaterialTheme.colorScheme.primaryContainer 
                                else 
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Filled.Forum, 
                                    contentDescription = "Public",
                                    modifier = Modifier.size(24.dp),
                                    tint = if (currentRoute == "public_chat_screen") 
                                        MaterialTheme.colorScheme.primary 
                                    else 
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Public", 
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (currentRoute == "public_chat_screen") 
                                        MaterialTheme.colorScheme.primary 
                                    else 
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        
                        // Private Chat Button
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(60.dp)
                                .padding(horizontal = 4.dp),
                            onClick = { navController.navigate("private_chat_screen") },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (currentRoute == "private_chat_screen") 
                                    MaterialTheme.colorScheme.secondaryContainer 
                                else 
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Filled.Lock, 
                                    contentDescription = "Private",
                                    modifier = Modifier.size(24.dp),
                                    tint = if (currentRoute == "private_chat_screen") 
                                        MaterialTheme.colorScheme.secondary 
                                    else 
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Private", 
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (currentRoute == "private_chat_screen") 
                                        MaterialTheme.colorScheme.secondary 
                                    else 
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        
                        // Contacts Button
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(60.dp)
                                .padding(horizontal = 4.dp),
                            onClick = { navController.navigate("peer_list_screen") },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (currentRoute == "peer_list_screen") 
                                    MaterialTheme.colorScheme.tertiaryContainer 
                                else 
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Filled.Contacts, 
                                    contentDescription = "Contacts",
                                    modifier = Modifier.size(24.dp),
                                    tint = if (currentRoute == "peer_list_screen") 
                                        MaterialTheme.colorScheme.tertiary 
                                    else 
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Contacts", 
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (currentRoute == "peer_list_screen") 
                                        MaterialTheme.colorScheme.tertiary 
                                    else 
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    ) {
        paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            NavHost(navController = navController, startDestination = "splash_screen") {
                composable("splash_screen") {
                    SplashScreen()
                }
                composable("nickname_input_screen") {
                    NicknameInputScreen(sharedViewModel = sharedViewModel) {
                        if (onboardingState == OnboardingState.COMPLETE) {
                            navController.navigate("public_chat_screen") {
                                popUpTo("nickname_input_screen") { inclusive = true }
                            }
                        } else {
                            navController.navigate("onboarding_screen") {
                                popUpTo("nickname_input_screen") { inclusive = true }
                            }
                        }
                    }
                }
                composable(
                    "onboarding_screen",
                    enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(500)) },
                    exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(500)) }
                ) {
                    OnboardingScreen(
                        onboardingCoordinator = onboardingCoordinator,
                        mainViewModel = mainViewModel,
                        onPermissionsGranted = { /* Handled by LaunchedEffect */ },
                        permissionCategories = permissionCategories,
                        permissionLauncher = permissionLauncher
                    )
                }
                composable(
                    "public_chat_screen",
                    enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(500)) },
                    exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(500)) }
                ) {
                    PublicChatScreen(navController = navController, sharedViewModel = sharedViewModel)
                }
                composable(
                    "private_chat_screen",
                    enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(500)) },
                    exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(500)) }
                ) {
                    PrivateChatScreen(sharedViewModel = sharedViewModel)
                }
                composable(
                    "mesh_devices_screen",
                    enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(500)) },
                    exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(500)) }
                ) {
                    MeshDevicesScreen(navController = navController, sharedViewModel = sharedViewModel)
                }
                composable(
                    "peer_list_screen",
                    enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(500)) },
                    exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(500)) }
                ) {
                    PeerListScreen(navController = navController, sharedViewModel = sharedViewModel)
                }
                composable(
                    "chat/{peerId}",
                    enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(500)) },
                    exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(500)) }
                ) {
                    val peerId = it.arguments?.getString("peerId")
                    if (peerId != null) {
                        ChatScreen(navController = navController, sharedViewModel = sharedViewModel, peerNickname = peerId)
                    }
                }
                composable(
                    "device_list_screen",
                    enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(500)) },
                    exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(500)) }
                ) {
                    DeviceListScreen(navController = navController, sharedViewModel = sharedViewModel)
                }
                composable(
                    "settings_screen",
                    enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(500)) },
                    exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(500)) }
                ) {
                    SettingsScreen(sharedViewModel = sharedViewModel)
                }
            }
        }
    }
}