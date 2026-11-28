package com.ultron.ai.ui.theme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HudButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .neoExtruded(
                cornerRadius = 12.dp,
                elevation = 5.dp,
                containerColor = if (enabled) UltronRed else NeoSurfacePressed,
                glowColor = if (enabled) UltronRedGlow else null
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun HudOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .neoExtruded(
                cornerRadius = 12.dp,
                elevation = 4.dp,
                containerColor = if (enabled) NeoSurfaceElevated else NeoSurfacePressed
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun HudToggle(
    checked: Boolean,
    title: String,
    subtitle: String? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, color = OnBackground, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            if (!subtitle.isNullOrBlank()) {
                Text(text = subtitle, color = OnSurfaceMuted, fontSize = 11.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnPrimary,
                checkedTrackColor = UltronRed,
                uncheckedThumbColor = OnSurfaceMuted,
                uncheckedTrackColor = NeoSurfacePressed
            )
        )
    }
}

@Composable
fun HudSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) = HudToggle(checked = checked, title = title, subtitle = subtitle, onCheckedChange = onCheckedChange)

@Composable
fun HudReadout(
    label: String,
    value: String,
    valueColor: Color = OnBackground
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = OnSurfaceMuted, fontSize = 12.sp)
        Text(text = value, color = valueColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun HudNote(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .neoRecessed(cornerRadius = 12.dp, containerColor = NeoSurfacePressed)
            .padding(12.dp)
    ) {
        Text(text = text, color = OnSurfaceMuted, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@Composable
fun HudRadioOption(
    selected: Boolean,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .neoExtruded(
                cornerRadius = 12.dp,
                elevation = if (selected) 5.dp else 3.dp,
                containerColor = if (selected) NeoSurfaceElevated else NeoSurface,
                glowColor = if (selected) UltronRedGlow else null
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(text = title, color = OnBackground, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, color = OnSurfaceMuted, fontSize = 11.sp)
        }
        androidx.compose.material3.RadioButton(
            selected = selected,
            onClick = onClick,
            colors = androidx.compose.material3.RadioButtonDefaults.colors(
                selectedColor = UltronRed,
                unselectedColor = OnSurfaceMuted
            )
        )
    }
}

@Composable
fun hudFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = NeoSurfacePressed,
    unfocusedContainerColor = NeoSurfacePressed,
    focusedBorderColor = UltronRed,
    unfocusedBorderColor = NeoLightShadow,
    focusedTextColor = OnBackground,
    unfocusedTextColor = OnBackground
)
