package com.ultron.ai.ui.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.ultron.ai.domain.model.Message
import com.ultron.ai.domain.model.MessageRole
import com.ultron.ai.ui.theme.AssistantBubble
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OutlineVariant
import com.ultron.ai.ui.theme.SpaceMono
import com.ultron.ai.ui.theme.ULTRONTypography
import com.ultron.ai.ui.theme.UltronRed
import com.ultron.ai.ui.theme.UserBubble
import com.ultron.ai.ui.theme.agentAccentColor

/**
 * Chat message bubble (v3 layout, UltronRed palette).
 * User bubble: right-aligned [UserBubble], no border.
 * Assistant bubble: left-aligned [AssistantBubble] with [OutlineVariant] hairline border and agent dot.
 */
@Composable
fun MessageBubble(
    message: Message,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == MessageRole.USER
    val agentName = if (isUser) null else "ULTRON"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            AgentDot(agentName = agentName ?: "ULTRON")
        }

        Column(
            modifier = Modifier.widthIn(max = 300.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (!isUser && agentName != null) {
                Text(
                    text = agentName,
                    style = ULTRONTypography.labelSmall.copy(fontFamily = SpaceMono),
                    color = agentAccentColor(agentName)
                )
            }

            val shape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
                bottomEnd = if (isUser) 2.dp else 14.dp,
                bottomStart = if (isUser) 14.dp else 2.dp
            )

            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(if (isUser) UserBubble else AssistantBubble)
                    .then(
                        if (!isUser) Modifier.border(1.dp, OutlineVariant, shape)
                        else Modifier
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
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

@Composable
private fun AgentDot(agentName: String) {
    Box(
        modifier = Modifier
            .padding(end = 8.dp, bottom = 2.dp)
            .size(8.dp)
            .clip(CircleShape)
            .background(agentAccentColor(agentName).takeIf { it != UltronRed } ?: UltronRed)
    )
}
