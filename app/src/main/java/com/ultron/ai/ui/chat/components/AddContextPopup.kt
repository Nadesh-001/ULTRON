package com.ultron.ai.ui.chat.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.ultron.ai.ui.theme.JarvisBlue
import com.ultron.ai.ui.theme.OnSurface
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.OutlineDim
import com.ultron.ai.ui.theme.SurfaceContainerHigh
import com.ultron.ai.ui.theme.SurfaceContainerHighest
import com.ultron.ai.ui.theme.SurfaceDim

/**
 * Dismissible Add Context popup anchored above the chat input bar.
 * Dismisses on outside tap, system back press, close button, or option selection.
 */
@Composable
fun AddContextPopup(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onOptionSelected: (ContextOption) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = isOpen) {
        onDismiss()
    }

    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceDim.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            AnimatedVisibility(
                visible = isOpen,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
                modifier = modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, bottom = 136.dp)
            ) {
                Card(
                    modifier = Modifier
                        .width(232.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
                    border = BorderStroke(1.dp, OutlineDim),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Add Context",
                                color = OnSurfaceMuted,
                                style = MaterialTheme.typography.labelMedium
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = OnSurfaceMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        HorizontalDivider(
                            color = SurfaceContainerHighest,
                            thickness = 1.dp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )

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
