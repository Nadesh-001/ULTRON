package com.ultron.ai.ui.modes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultron.ai.command.CommandExecutor
import com.ultron.ai.core.modes.Mode
import com.ultron.ai.core.modes.ModeStore
import com.ultron.ai.domain.model.CommandResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The Modes screen. Buttons go through [CommandExecutor] exactly like the
 * spoken phrase, so tapping "text" and saying "text text" do the
 * same thing and say the same thing.
 */
class ModesViewModel(
    store: ModeStore,
    private val commands: CommandExecutor,
    private val timetable: com.ultron.ai.core.modes.ModeSchedules? = null
) : ViewModel() {

    val modes: StateFlow<List<Mode>?> = store.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Each mode's schedules, by mode id. */
    val schedules: StateFlow<Map<String, List<com.ultron.ai.core.modes.Schedule>>> =
        (timetable?.observe() ?: kotlinx.coroutines.flow.flowOf(emptyList()))
            .map { all -> all.groupBy { it.modeId } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    /** Each mode's Bluetooth / Wi-Fi / charger triggers, by mode id. */
    val events: StateFlow<Map<String, List<com.ultron.ai.core.modes.ModeEvent>>> =
        (timetable?.observeEvents() ?: kotlinx.coroutines.flow.flowOf(emptyList()))
            .map { all -> all.groupBy { it.modeId } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun removeEvent(e: com.ultron.ai.core.modes.ModeEvent) {
        viewModelScope.launch { timetable?.deleteEvent(e.id) }
    }

    fun unschedule(s: com.ultron.ai.core.modes.Schedule) {
        viewModelScope.launch { timetable?.delete(s.id) }
    }

    private val _status = MutableStateFlow<String?>(null)
    /** What the last action reported, as ULTRON would have said it. */
    val status: StateFlow<String?> = _status.asStateFlow()

    private val _busy = MutableStateFlow<String?>(null)
    /** The id of the mode being run or stopped right now. */
    val busy: StateFlow<String?> = _busy.asStateFlow()

    fun run(mode: Mode) = act(mode, CommandResult.Mode.Run(mode.name))

    fun stop(mode: Mode) = act(mode, CommandResult.Mode.Exit(mode.name))

    fun delete(mode: Mode) = act(mode, CommandResult.Mode.Delete(mode.name))

    /** Opens the screen that writes the mode to an NFC tag. */
    fun tag(mode: Mode) = act(mode, CommandResult.Mode.Tag(mode.id))

    fun createMode(name: String, description: String) {
        val cleanName = name.trim()
        val cleanDesc = description.trim()
        if (cleanName.isBlank() || cleanDesc.isBlank()) {
            _status.value = "Enter both a mode name and what it should do."
            return
        }
        _busy.value = CREATING_ID
        viewModelScope.launch {
            val outcome = commands.execute(
                CommandResult.Mode.Create(cleanName, cleanDesc),
                russian = false
            )
            _status.value = (outcome as? CommandExecutor.Outcome.Reply)?.text
            _busy.value = null
        }
    }

    fun addStep(mode: Mode, stepDescription: String) {
        val cleanStep = stepDescription.trim()
        if (cleanStep.isBlank()) return
        act(mode, CommandResult.Mode.AddTo("${mode.name}: $cleanStep"))
    }

    fun scheduleMode(mode: Mode, exit: Boolean, hour: Int, minute: Int, daysMask: Int) {
        act(mode, CommandResult.Mode.Schedule(mode.id, exit, hour, minute, daysMask))
    }

    fun clearStatus() {
        _status.value = null
    }

    private fun act(mode: Mode, request: CommandResult.Mode) {
        _busy.value = mode.id
        viewModelScope.launch {
            val outcome = commands.execute(request, russian = false)
            _status.value = (outcome as? CommandExecutor.Outcome.Reply)?.text
            _busy.value = null
        }
    }

    companion object {
        const val CREATING_ID = "__creating__"
    }
}
