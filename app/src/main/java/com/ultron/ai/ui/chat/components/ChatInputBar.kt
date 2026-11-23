package com.ultron.ai.ui.chat.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ultron.ai.ui.theme.ArcCyan
import com.ultron.ai.ui.theme.ErrorColor
import com.ultron.ai.ui.theme.OnPrimary
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.SurfaceDark

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.IconButton
import com.ultron.ai.ui.theme.OutlineDim
import com.ultron.ai.ui.theme.SurfaceVariant
import com.ultron.ai.ui.theme.UltronRed

/** A glass command line with the (+) Add Context trigger and reactor microphone beside it. */
@Composable
fun ChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onMicClick: () -> Unit,
    isLoading: Boolean,
    isListening: Boolean = false,
    onToggleAddContext: () -> Unit = {},
    onAttachFileClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // (+) Add Context Trigger Button
        IconButton(
            onClick = onToggleAddContext,
            modifier = Modifier
                .size(40.dp)
                .background(SurfaceVariant, CircleShape)
                .border(1.dp, OutlineDim, CircleShape)
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = "Add context & tools",
                tint = UltronRed
            )
        }

        // File Upload Button (Paperclip)
        IconButton(
            onClick = onAttachFileClick,
            modifier = Modifier
                .size(40.dp)
                .background(SurfaceVariant, CircleShape)
                .border(1.dp, OutlineDim, CircleShape)
        ) {
            Icon(
                Icons.Default.AttachFile,
                contentDescription = "Upload or attach file",
                tint = UltronRed
            )
        }

        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
                // A physical keyboard (DeX, a Bluetooth one): Enter sends, Shift+Enter starts a new line.
                .onPreviewKeyEvent { e ->
                    val send = e.type == KeyEventType.KeyDown && e.key == Key.Enter && !e.isShiftPressed
                    if (send && text.isNotBlank() && !isLoading) onSend()
                    send
                },
            placeholder = {
                Text(
                    if (isListening) "Listening..." else "Command or question...",
                    color = OnSurfaceMuted
                )
            },
            shape = RoundedCornerShape(999.dp),
            textStyle = MaterialTheme.typography.bodyLarge,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isListening) ErrorColor else UltronRed,
                unfocusedBorderColor = OutlineDim,
                focusedContainerColor = SurfaceDark.copy(alpha = 0.85f),
                unfocusedContainerColor = SurfaceDark.copy(alpha = 0.7f),
                cursorColor = UltronRed
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
            maxLines = 4,
            enabled = !isLoading
        )

        AnimatedVisibility(
            visible = text.isNotBlank() && !isListening,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            FilledIconButton(
                onClick = onSend,
                enabled = !isLoading,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = UltronRed, contentColor = OnPrimary)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
            }
        }

        ReactorMicButton(listening = isListening, onClick = onMicClick)
    }
}
