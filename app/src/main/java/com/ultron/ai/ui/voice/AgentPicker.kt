package com.ultron.ai.ui.voice

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultron.ai.ui.theme.NeoSurface
import com.ultron.ai.ui.theme.NeoSurfaceElevated
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.agentAccentColor
import com.ultron.ai.ui.theme.neoExtruded

private val PERSONAS = listOf(
    "ULTRON" to "U",
    "JARVIS" to "J",
    "FRIDAY" to "F",
    "EDITH" to "E"
)

/**
 * NeoClay 4-persona subagent selector (`U`, `J`, `F`, `E`).
 */
@Composable
fun AgentPicker(
    selectedAgent: String,
    onSelectAgent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PERSONAS.forEach { (name, badge) ->
            val selected = selectedAgent.equals(name, ignoreCase = true)
            val accent = agentAccentColor(name)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .neoExtruded(
                        cornerRadius = 999.dp,
                        elevation = if (selected) 5.dp else 3.dp,
                        containerColor = if (selected) NeoSurfaceElevated else NeoSurface,
                        glowColor = if (selected) accent.copy(alpha = 0.45f) else null
                    )
                    .clickable { onSelectAgent(name) }
                    .semantics { contentDescription = "Select $name" },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badge,
                    color = if (selected) accent else OnSurfaceMuted,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Black else FontWeight.Medium
                )
            }
        }
    }
}
