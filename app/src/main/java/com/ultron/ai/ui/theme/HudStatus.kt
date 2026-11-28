package com.ultron.ai.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** What the bar says under the title, and in which light. */
data class HudStatus(val text: String, val color: Color = ArcCyan, val live: Boolean = false)

@Composable
fun StatusDot(
    color: Color,
    live: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(if (live) color else color.copy(alpha = 0.7f))
    )
}
