package com.ultron.ai.ui.voice

import com.ultron.ai.agent.ToolKit
import com.ultron.ai.core.voice.VoicePhase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * UI state bridging [ToolKit.Kit] / [ToolKit.Group] subagent routing with
 * the active UI persona (`"ULTRON"`, `"JARVIS"`, `"FRIDAY"`, `"EDITH"`).
 */
data class SubagentUiState(
    val activeAgent: String = "ULTRON",
    val activeKit: ToolKit.Kit = ToolKit.Kit.LIGHT,
    val activeGroup: ToolKit.Group? = null,
    val statusText: String = "STANDBY // CORE READY",
    val reticleSpeedMultiplier: Float = 1.0f
)

class SubagentStateHolder {

    private val _state = MutableStateFlow(SubagentUiState())
    val state: StateFlow<SubagentUiState> = _state.asStateFlow()

    fun selectAgent(agentName: String) {
        _state.update { it.copy(activeAgent = agentName.uppercase()) }
    }

    fun updateFromKit(kit: ToolKit.Kit, phase: VoicePhase = VoicePhase.PROCESSING) {
        val group = (kit as? ToolKit.Kit.Focused)?.groups?.firstOrNull()
        val status = statusFor(kit, group, phase)
        val speed = when (kit) {
            is ToolKit.Kit.FULL -> 2.0f
            is ToolKit.Kit.Focused -> 1.6f
            ToolKit.Kit.LIGHT -> if (phase == VoicePhase.PROCESSING) 1.3f else 1.0f
        }
        _state.update {
            it.copy(
                activeKit = kit,
                activeGroup = group,
                statusText = status,
                reticleSpeedMultiplier = speed
            )
        }
    }

    companion object {
        fun statusFor(
            kit: ToolKit.Kit,
            group: ToolKit.Group? = (kit as? ToolKit.Kit.Focused)?.groups?.firstOrNull(),
            phase: VoicePhase = VoicePhase.LISTENING
        ): String = when {
            group == ToolKit.Group.PEOPLE -> "Intercepting communications..."
            group == ToolKit.Group.TIME -> "ACCESSING TEMPORAL SYSTEMS"
            group == ToolKit.Group.MEDIA -> "ROUTING MEDIA STREAMS"
            group == ToolKit.Group.PHONE -> "OVERRIDING PHONE HARDWARE"
            group == ToolKit.Group.PLANS -> "UPDATING SCHEDULE MATRIX"
            group == ToolKit.Group.INFO -> "SCANNING INTELLIGENCE FEEDS"
            group == ToolKit.Group.MODES -> "EXECUTING SYSTEM PROTOCOL"
            kit is ToolKit.Kit.FULL -> "FULL SYSTEM OVERRIDE"
            phase == VoicePhase.PROCESSING -> "CALCULATING"
            phase == VoicePhase.SPEAKING -> "TRANSMITTING DIRECTIVE"
            phase == VoicePhase.ERROR -> "SYSTEM FAULT DETECTED"
            else -> "LISTENING"
        }

        fun statusForGroup(group: ToolKit.Group?, phase: VoicePhase): String =
            statusFor(
                kit = if (group != null) ToolKit.Kit.Focused(setOf(group)) else ToolKit.Kit.LIGHT,
                group = group,
                phase = phase
            )
    }
}
