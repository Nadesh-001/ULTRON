package com.ultron.ai.ui.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnPrimary
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.OutlineDim
import com.ultron.ai.ui.theme.SurfaceContainer
import com.ultron.ai.ui.theme.SurfaceContainerHigh
import com.ultron.ai.ui.theme.ULTRONTypography
import com.ultron.ai.ui.theme.UltronRed

/**
 * Chat input bar (v3 layout, UltronRed palette).
 * Single clean row: add context, attach file, text field, mic / send.
 */
@Composable
fun ChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onMicClick: () -> Unit,
    isLoading: Boolean,
    isListening: Boolean,
    onToggleAddContext: () -> Unit = {},
    onAttachFileClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val canSend = text.isNotBlank() && !isLoading

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .background(SurfaceContainer, RoundedCornerShape(8.dp))
            .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggleAddContext, modifier = Modifier.size(36.dp)) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = "Add context",
                tint = OnSurfaceMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        IconButton(onClick = onAttachFileClick, modifier = Modifier.size(36.dp)) {
            Icon(
                imageVector = Icons.Outlined.AttachFile,
                contentDescription = "Attach file",
                tint = OnSurfaceMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            textStyle = ULTRONTypography.bodyMedium.copy(color = OnBackground),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Send
            ),
            keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() }),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            decorationBox = { inner ->
                if (text.isEmpty()) {
                    Text(
                        text = if (isListening) "Listening…" else "Message ULTRON…",
                        style = ULTRONTypography.bodyMedium,
                        color = if (isListening) UltronRed else OnSurfaceMuted
                    )
                }
                inner()
            }
        )

        IconButton(
            onClick = onMicClick,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Mic,
                contentDescription = "Voice input",
                tint = if (isListening) UltronRed else OnSurfaceMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        IconButton(
            onClick = { if (canSend) onSend() },
            enabled = canSend,
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (canSend) UltronRed else SurfaceContainerHigh)
        ) {
            Icon(
                imageVector = Icons.Outlined.ArrowUpward,
                contentDescription = "Send",
                tint = if (canSend) OnPrimary else OnSurfaceMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
