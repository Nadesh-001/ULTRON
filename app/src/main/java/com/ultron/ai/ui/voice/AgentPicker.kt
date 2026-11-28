package com.ultron.ai.ui.voice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.agentAccentColor
import com.ultron.ai.ui.theme.agentAccentGhost
import com.ultron.ai.ui.theme.agentAccentState

private val PERSONAS = listOf(
    "ULTRON" to "U",
    "JARVIS" to "J",
    "FRIDAY" to "F",
    "EDITH" to "E"
)

/**
 * Compact 4-persona selector (`U`, `J`, `F`, `E`) styled with the
 * 4-tier `agentAccent` scale from `Color.kt`.
 */
@Composable
fun AgentPicker(
    selectedAgent: String,
    onSelectAgent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PERSONAS.forEach { (name, badge) ->
            val selected = selectedAgent.equals(name, ignoreCase = true)
            val accent = agentAccentColor(name)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (selected) agentAccentState(accent) else agentAccentGhost(accent))
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) accent else agentAccentState(accent),
                        shape = CircleShape
                    )
                    .clickable { onSelectAgent(name) }
                    .semantics { contentDescription = "Select $name" },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badge,
                    color = if (selected) OnBackground else OnSurfaceMuted,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}
