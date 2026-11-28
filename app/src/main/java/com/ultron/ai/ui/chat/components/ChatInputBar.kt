package com.ultron.ai.ui.chat.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.ultron.ai.ui.theme.NeoSurface
import com.ultron.ai.ui.theme.NeoSurfacePressed
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnPrimary
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.ULTRONTypography
import com.ultron.ai.ui.theme.UltronRed
import com.ultron.ai.ui.theme.UltronRedGlow
import com.ultron.ai.ui.theme.neoExtruded
import com.ultron.ai.ui.theme.neoRecessed

/**
 * NeoClay ChatInputBar: recessed neomorphic text well inside an extruded clay pill.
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
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .neoExtruded(
                cornerRadius = 16.dp,
                elevation = 6.dp,
                containerColor = NeoSurface
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(onClick = onToggleAddContext, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = "Add context",
                tint = OnSurfaceMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        IconButton(onClick = onAttachFileClick, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = Icons.Outlined.AttachFile,
                contentDescription = "Attach file",
                tint = OnSurfaceMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .neoRecessed(cornerRadius = 12.dp, containerColor = NeoSurfacePressed)
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                textStyle = ULTRONTypography.bodyMedium.copy(color = OnBackground),
                cursorBrush = SolidColor(UltronRed),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() }),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (text.isEmpty()) {
                        Text(
                            text = if (isListening) "Listening…" else "Send a directive…",
                            style = ULTRONTypography.bodyMedium,
                            color = if (isListening) UltronRed else OnSurfaceMuted
                        )
                    }
                    inner()
                }
            )
        }

        IconButton(onClick = onMicClick, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = Icons.Outlined.Mic,
                contentDescription = "Voice input",
                tint = if (isListening) UltronRed else OnSurfaceMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .neoExtruded(
                    cornerRadius = 12.dp,
                    elevation = if (canSend) 5.dp else 2.dp,
                    containerColor = if (canSend) UltronRed else NeoSurfacePressed,
                    glowColor = if (canSend) UltronRedGlow else null
                )
                .clickable(enabled = canSend, onClick = onSend),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.ArrowUpward,
                contentDescription = "Send",
                tint = if (canSend) OnPrimary else OnSurfaceMuted,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}
