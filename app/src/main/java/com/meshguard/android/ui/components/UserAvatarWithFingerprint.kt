package com.meshguard.android.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meshguard.android.data.PresenceStatus

@Composable
fun UserAvatarWithFingerprint(
    displayName: String,
    permanentKey: String,
    presenceStatus: PresenceStatus,
    size: Int = 48,
    modifier: Modifier = Modifier
) {
    // Generate color from permanent key
    val hash = permanentKey.hashCode()
    val colors = listOf(
        Color(0xFFE57373), Color(0xFF81C784), Color(0xFF64B5F6),
        Color(0xFFFFB74D), Color(0xFFBA68C8), Color(0xFF4DB6AC),
        Color(0xFFF06292), Color(0xFF90A4AE)
    )
    val avatarColor = colors[Math.abs(hash) % colors.size]
    
    Box(modifier = modifier) {
        // Avatar circle with color ring
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = avatarColor,
                    shape = CircleShape
                )
                .background(
                    color = avatarColor.copy(alpha = 0.2f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Display first letter of name
            Text(
                text = displayName.take(1).uppercase(),
                fontSize = (size * 0.4).sp,
                fontWeight = FontWeight.Bold,
                color = avatarColor
            )
        }
        
        // Presence indicator
        Box(
            modifier = Modifier
                .size(12.dp)
                .align(Alignment.BottomEnd)
                .clip(CircleShape)
                .background(
                    when (presenceStatus) {
                        PresenceStatus.ONLINE -> Color(0xFF4CAF50)
                        PresenceStatus.OFFLINE -> Color.Gray
                    }
                )
                .border(2.dp, Color.White, CircleShape)
        )
    }
}
