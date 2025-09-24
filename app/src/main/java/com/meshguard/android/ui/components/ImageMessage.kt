package com.meshguard.android.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun ImageMessage(
    imageData: ByteArray,
    modifier: Modifier = Modifier
) {
    var showFullImage by remember { mutableStateOf(false) }
    
    val bitmap = remember(imageData) {
        try {
            BitmapFactory.decodeByteArray(imageData, 0, imageData.size)
        } catch (e: Exception) {
            null
        }
    }
    
    if (bitmap != null) {
        // Thumbnail view
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Shared Image",
            modifier = modifier
                .size(120.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { showFullImage = true },
            contentScale = ContentScale.Crop
        )
        
        // Full image dialog
        if (showFullImage) {
            Dialog(onDismissRequest = { showFullImage = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Full Image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 400.dp),
                            contentScale = ContentScale.Fit
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = { showFullImage = false }
                        ) {
                            Text("Close")
                        }
                    }
                }
            }
        }
    } else {
        // Fallback for invalid image
        Box(
            modifier = modifier
                .size(120.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text("📷", style = MaterialTheme.typography.headlineMedium)
        }
    }
}
