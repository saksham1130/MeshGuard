package com.meshguard.android.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.VideoView
import kotlinx.coroutines.delay

@Composable
fun VideoSplashScreen(
    onVideoEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    // Auto-dismiss after 3 seconds if video fails
    LaunchedEffect(Unit) {
        delay(3000)
        onVideoEnd()
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    val uri = Uri.parse("android.resource://${ctx.packageName}/${com.meshguard.android.R.raw.app_opening_animation}")
                    setVideoURI(uri)
                    setOnPreparedListener { mediaPlayer ->
                        mediaPlayer.isLooping = false
                        start()
                    }
                    setOnCompletionListener { 
                        onVideoEnd() 
                    }
                    setOnErrorListener { _, _, _ ->
                        onVideoEnd()
                        true
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
