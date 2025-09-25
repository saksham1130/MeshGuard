package com.meshguard.android.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.meshguard.android.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.MaterialTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen() {
    val context = LocalContext.current
    var useVideoPlayer by remember { mutableStateOf(true) }
    var videoFailed by remember { mutableStateOf(false) }
    
    // Fallback animation properties
    val initialScale = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }

    // If video fails, start the fallback animation
    if (videoFailed) {
        LaunchedEffect(key1 = true) {
            initialScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1000)
            )
            rotation.animateTo(
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 2000),
                    repeatMode = RepeatMode.Restart
                )
            )
        }
        LaunchedEffect(key1 = true) {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1500)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        if (useVideoPlayer && !videoFailed) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        tag = "splash_video" // Add tag for tracking
                        try {
                            val uri = Uri.parse("android.resource://${ctx.packageName}/${R.raw.app_opening_animation}")
                            setVideoURI(uri)
                            setOnPreparedListener { mediaPlayer ->
                                try {
                                    mediaPlayer.isLooping = false
                                    mediaPlayer.setVolume(1.0f, 1.0f) // Ensure volume is set
                                    start()
                                } catch (e: Exception) {
                                    android.util.Log.e("SplashScreen", "Error starting video: ${e.message}")
                                    videoFailed = true
                                }
                            }
                            setOnCompletionListener {
                                // Video completed successfully
                            }
                            setOnErrorListener { _, what, extra ->
                                // Video failed to play, switch to fallback
                                videoFailed = true
                                // Log error for debugging
                                android.util.Log.e("SplashScreen", "Video error: $what, $extra")
                                true
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("SplashScreen", "Error setting video URI: ${e.message}")
                            videoFailed = true
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Fallback to static logo with animation
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(alpha.value)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "App Logo",
                    modifier = Modifier
                        .scale(initialScale.value)
                        .rotate(rotation.value)
                )
                Text(
                    text = "Not permitted to copy or resell this app.\nDeveloped by ",
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 16.dp),
                    color = Color.White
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
}

