package com.ultron.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.OutlineVariant
import com.ultron.ai.ui.theme.SurfaceLow
import com.ultron.ai.ui.theme.ULTRONTypography
import com.ultron.ai.ui.theme.UltronRed

enum class UltronNavTab {
    CORE,
    VOICE,
    CHAT,
    SETTINGS
}

/**
 * Persistent bottom navigation dock (v3 layout, UltronRed palette).
 * Active tab renders UltronRed icon + label + 2 dp top indicator line.
 */
@Composable
fun UltronBottomNavDock(
    currentTab: UltronNavTab,
    onNavigateToHome: () -> Unit,
    onNavigateToVoice: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceLow)
            .drawBehind {
                drawLine(
                    color = OutlineVariant,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem(
            label = "Core",
            icon = Icons.Outlined.GridView,
            selected = currentTab == UltronNavTab.CORE,
            onClick = onNavigateToHome
        )
        NavItem(
            label = "Chat",
            icon = Icons.Outlined.ChatBubbleOutline,
            selected = currentTab == UltronNavTab.CHAT,
            onClick = onNavigateToChat
        )
        NavItem(
            label = "Voice",
            icon = Icons.Outlined.Mic,
            selected = currentTab == UltronNavTab.VOICE,
            onClick = onNavigateToVoice
        )
        NavItem(
            label = "Settings",
            icon = Icons.Outlined.Settings,
            selected = currentTab == UltronNavTab.SETTINGS,
            onClick = onNavigateToSettings
        )
    }
}

@Composable
private fun NavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tint = if (selected) UltronRed else OnSurfaceMuted

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .drawBehind {
                if (selected) {
                    drawLine(
                        color = UltronRed,
                        start = Offset(size.width * 0.2f, 0f),
                        end = Offset(size.width * 0.8f, 0f),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = ULTRONTypography.labelSmall,
            color = tint
        )
    }
}
