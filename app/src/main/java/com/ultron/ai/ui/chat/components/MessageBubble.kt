package com.ultron.ai.ui.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultron.ai.domain.model.Message
import com.ultron.ai.domain.model.MessageRole
import com.ultron.ai.ui.theme.AssistantBubble
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.ULTRONTypography
import com.ultron.ai.ui.theme.UltronRed
import com.ultron.ai.ui.theme.UltronRedGlow
import com.ultron.ai.ui.theme.UserBubble
import com.ultron.ai.ui.theme.neoExtruded

/**
 * NeoClay chat message bubble: extruded 3D clay bubbles with dual soft shadows.
 */
@Composable
fun MessageBubble(
    message: Message,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == MessageRole.USER

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(UltronRed)
            )
            Spacer(Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 300.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!isUser) {
                Text(
                    text = "ULTRON",
                    color = UltronRed,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
            }

            Box(
                modifier = Modifier
                    .neoExtruded(
                        cornerRadius = 16.dp,
                        elevation = 5.dp,
                        containerColor = if (isUser) UserBubble else AssistantBubble,
                        glowColor = if (isUser) UltronRedGlow.copy(alpha = 0.25f) else null
                    )
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                Text(
                    text = message.content,
                    style = ULTRONTypography.bodyMedium,
                    color = OnBackground
                )
            }
        }
    }
}
