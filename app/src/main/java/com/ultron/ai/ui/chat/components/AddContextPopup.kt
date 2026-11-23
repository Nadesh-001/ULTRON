package com.ultron.ai.ui.chat.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.ultron.ai.ui.theme.*

/**
 * Modern Add Context Popup matching the ULTRON AI HUD Specification (Exact Visual Match).
 * Presents a sleek vertical list of context sources: Files, Folder, Mentions, Actions, Browser, Drive.
 */
@Composable
fun AddContextPopup(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onOptionSelected: (ContextOption) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom)
    ) {
        Card(
            modifier = modifier
                .width(220.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineDim),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Add Context",
                        color = OnSurfaceMuted,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                HorizontalDivider(color = SurfaceContainerHighest, thickness = 1.dp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))

                // Vertical List of Context Items (Exact Match)
                ContextMenuItem(
                    title = "Files",
                    icon = Icons.Default.AttachFile,
                    onClick = { onOptionSelected(ContextOption.FILES) }
                )
                ContextMenuItem(
                    title = "Folder",
                    icon = Icons.Default.FolderOpen,
                    onClick = { onOptionSelected(ContextOption.FOLDER) }
                )
                ContextMenuItem(
                    title = "Mentions",
                    icon = Icons.Default.AlternateEmail,
                    onClick = { onOptionSelected(ContextOption.MENTIONS) }
                )
                ContextMenuItem(
                    title = "Actions",
                    icon = Icons.Default.EditNote,
                    onClick = { onOptionSelected(ContextOption.ACTIONS) }
                )
                ContextMenuItem(
                    title = "Browser",
                    icon = Icons.Default.Language,
                    onClick = { onOptionSelected(ContextOption.BROWSER) }
                )
                ContextMenuItem(
                    title = "Drive",
                    icon = Icons.Default.CloudSync,
                    trailingText = "Set up",
                    trailingTextColor = JarvisBlue,
                    onClick = { onOptionSelected(ContextOption.DRIVE) }
                )
            }
        }
    }
}

@Composable
private fun ContextMenuItem(
    title: String,
    icon: ImageVector,
    trailingText: String? = null,
    trailingTextColor: Color = Color.Unspecified,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = OnSurfaceMuted,
                modifier = Modifier.size(18.dp)
            )
            Text(
                title,
                color = OnSurface,
                style = MaterialTheme.typography.bodySmall
            )
        }
        if (trailingText != null) {
            Text(
                trailingText,
                color = trailingTextColor,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

enum class ContextOption {
    FILES, FOLDER, MENTIONS, ACTIONS, BROWSER, DRIVE
}
