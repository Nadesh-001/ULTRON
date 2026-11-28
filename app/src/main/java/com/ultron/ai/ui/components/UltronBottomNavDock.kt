package com.ultron.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.outlined.Adjust
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultron.ai.ui.theme.NeoSurfacePressed
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.UltronRed
import com.ultron.ai.ui.theme.neoExtruded

enum class UltronNavTab {
    CORE,
    VOICE,
    CHAT,
    SETTINGS
}

/**
 * Floating NeoClay bottom navigation dock matching UltronCore.html.
 * Active tab highlights in UltronRed with a glowing bottom indicator bar.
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neoExtruded(
                    cornerRadius = 16.dp,
                    elevation = 10.dp,
                    containerColor = NeoSurfacePressed
                )
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeoNavItem(
                label = "Core",
                icon = if (currentTab == UltronNavTab.CORE) Icons.Filled.Adjust else Icons.Outlined.Adjust,
                selected = currentTab == UltronNavTab.CORE,
                onClick = onNavigateToHome
            )
            NeoNavItem(
                label = "Voice",
                icon = Icons.Outlined.Mic,
                selected = currentTab == UltronNavTab.VOICE,
                onClick = onNavigateToVoice
            )
            NeoNavItem(
                label = "Chat",
                icon = Icons.Outlined.ChatBubbleOutline,
                selected = currentTab == UltronNavTab.CHAT,
                onClick = onNavigateToChat
            )
            NeoNavItem(
                label = "Settings",
                icon = Icons.Outlined.Settings,
                selected = currentTab == UltronNavTab.SETTINGS,
                onClick = onNavigateToSettings
            )
        }
    }
}

@Composable
private fun NeoNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) UltronRed else OnSurfaceMuted,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) OnBackground else OnSurfaceMuted
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(UltronRed)
            )
        }
    }
}
