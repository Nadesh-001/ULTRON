package com.ultron.ai.ui.voice

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultron.ai.agent.ToolKit
import com.ultron.ai.command.CommandExecutor
import com.ultron.ai.core.VoiceInputManager
import com.ultron.ai.core.voice.VoicePhase
import com.ultron.ai.domain.model.AssistantMode
import com.ultron.ai.domain.usecase.SendMessageUseCase
import com.ultron.ai.service.EdgeTtsSpeaker
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel backing [UltronVoiceAssistantScreen], connecting the UI to
 * [VoiceInputManager], [CommandExecutor], [SendMessageUseCase],
 * [SubagentStateHolder], and [EdgeTtsSpeaker].
 */
class VoiceAssistantViewModel(
    private val voiceInput: VoiceInputManager,
    private val commands: CommandExecutor,
    private val sendMessage: SendMessageUseCase,
    private val subagentState: SubagentStateHolder = SubagentStateHolder(),
    appContext: Context
) : ViewModel() {

    data class UiState(
        val voiceState: VoiceState = VoiceState.LISTENING,
        val isRecording: Boolean = false,
        val transcript: String = "Tap the orb and speak...",
        val response: String = "\"At your service. All systems operational.\"",
        val activeAgent: String = "ULTRON",
        val subagentStatus: String = "STANDBY // CORE READY",
        val reticleSpeedMultiplier: Float = 1.0f,
        val error: String? = null
    )

    private val speaker = EdgeTtsSpeaker(appContext)
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null

    init {
        viewModelScope.launch {
            subagentState.state.collect { sub ->
                _uiState.update {
                    it.copy(
                        activeAgent = sub.activeAgent,
                        subagentStatus = sub.statusText,
                        reticleSpeedMultiplier = sub.reticleSpeedMultiplier
                    )
                }
            }
        }
        viewModelScope.launch {
            voiceInput.isListening.collect { listening ->
                _uiState.update { state ->
                    state.copy(
                        isRecording = listening,
                        voiceState = if (listening) VoiceState.LISTENING else state.voiceState
                    )
                }
            }
        }
        viewModelScope.launch {
            voiceInput.error.collect { err ->
                if (!err.isNullOrBlank()) {
                    subagentState.updateFromKit(ToolKit.Kit.LIGHT, VoicePhase.ERROR)
                    _uiState.update {
                        it.copy(
                            isRecording = false,
                            voiceState = VoiceState.LISTENING,
                            error = err,
                            response = err
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            voiceInput.recognizedText.collect { text ->
                if (!text.isNullOrBlank()) {
                    voiceInput.clearResult()
                    handleTranscript(text)
                }
            }
        }
    }

    fun onSelectAgent(agentName: String) {
        subagentState.selectAgent(agentName)
    }

    fun onMicToggle() {
        val current = _uiState.value
        when {
            current.voiceState == VoiceState.SPEAKING -> {
                speaker.stop()
                subagentState.updateFromKit(ToolKit.Kit.LIGHT, VoicePhase.LISTENING)
                _uiState.update { it.copy(voiceState = VoiceState.LISTENING) }
                voiceInput.startListening()
            }
            voiceInput.isListening.value -> {
                voiceInput.stopListening()
            }
            current.voiceState == VoiceState.PROCESSING -> {
                activeJob?.cancel()
                subagentState.updateFromKit(ToolKit.Kit.LIGHT, VoicePhase.LISTENING)
                _uiState.update { it.copy(voiceState = VoiceState.LISTENING) }
            }
            else -> {
                subagentState.updateFromKit(ToolKit.Kit.LIGHT, VoicePhase.LISTENING)
                _uiState.update { it.copy(error = null, voiceState = VoiceState.LISTENING) }
                voiceInput.startListening()
            }
        }
    }

    private fun handleTranscript(text: String) {
        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            subagentState.updateFromKit(ToolKit.Kit.FULL, VoicePhase.PROCESSING)
            _uiState.update {
                it.copy(
                    voiceState = VoiceState.PROCESSING,
                    transcript = "\"$text\"",
                    error = null
                )
            }
            try {
                val command = commands.route(text)
                val outcome = commands.execute(command, russian = false)
                val mode = when (_uiState.value.activeAgent.uppercase()) {
                    "JARVIS" -> AssistantMode.ANALYTICAL
                    "FRIDAY" -> AssistantMode.CODING
                    "EDITH" -> AssistantMode.FOCUS
                    else -> AssistantMode.DEFAULT
                }
                val reply = when (outcome) {
                    is CommandExecutor.Outcome.Reply -> outcome.text
                    is CommandExecutor.Outcome.Conversation -> {
                        val sb = StringBuilder()
                        sendMessage(outcome.text, emptyList(), mode).collect { token ->
                            sb.append(token)
                            _uiState.update { it.copy(response = sb.toString()) }
                        }
                        sb.toString().ifBlank { "I didn't get a response." }
                    }
                    CommandExecutor.Outcome.NeedsScreen -> "Screen analysis is available in Neural Chat."
                    is CommandExecutor.Outcome.NeedsFile -> "File analysis is available in Neural Chat."
                    CommandExecutor.Outcome.Silent -> "Done."
                }
                speakReply(reply)
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Voice processing failed"
                subagentState.updateFromKit(ToolKit.Kit.LIGHT, VoicePhase.ERROR)
                _uiState.update {
                    it.copy(
                        voiceState = VoiceState.LISTENING,
                        response = msg,
                        error = msg
                    )
                }
            }
        }
    }

    private fun speakReply(reply: String) {
        subagentState.updateFromKit(ToolKit.Kit.LIGHT, VoicePhase.SPEAKING)
        _uiState.update {
            it.copy(
                voiceState = VoiceState.SPEAKING,
                response = "\"$reply\""
            )
        }
        speaker.speak(reply) {
            subagentState.updateFromKit(ToolKit.Kit.LIGHT, VoicePhase.LISTENING)
            _uiState.update { state ->
                if (state.voiceState == VoiceState.SPEAKING) {
                    state.copy(voiceState = VoiceState.LISTENING)
                } else {
                    state
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeJob?.cancel()
        speaker.destroy()
    }
}
