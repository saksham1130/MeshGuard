package com.meshguard.android.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.meshguard.android.data.PresenceStatus

@Composable
fun PresenceIndicator(
    status: PresenceStatus,
    modifier: Modifier = Modifier
) {
    val color = when (status) {
        PresenceStatus.ONLINE -> Color.Green    // 🟢
        PresenceStatus.OFFLINE -> Color.Gray    // ⚪
    }
    
    Canvas(
        modifier = modifier.size(12.dp)
    ) {
        drawCircle(
            color = color,
            radius = size.minDimension / 2
        )
    }
}
