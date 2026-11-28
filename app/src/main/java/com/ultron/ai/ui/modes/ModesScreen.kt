package com.ultron.ai.ui.modes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultron.ai.core.modes.Days
import com.ultron.ai.core.modes.Mode
import com.ultron.ai.core.modes.ModeEvent
import com.ultron.ai.core.modes.ModeSteps
import com.ultron.ai.core.modes.Schedule
import com.ultron.ai.core.modes.ScheduleMath
import com.ultron.ai.core.modes.Trigger
import com.ultron.ai.core.modes.describeEvent
import com.ultron.ai.ui.theme.*

@Composable
fun ModesScreen(
    viewModel: ModesViewModel = org.koin.androidx.compose.koinViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val modes by viewModel.modes.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
    val schedules by viewModel.schedules.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()

    ModesScreen(
        modes = modes,
        busy = busy,
        status = status,
        onCreateMode = viewModel::createMode,
        onAddStep = viewModel::addStep,
        onScheduleMode = viewModel::scheduleMode,
        onDismissStatus = viewModel::clearStatus,
        onRun = viewModel::run,
        onStop = viewModel::stop,
        onDelete = viewModel::delete,
        onNavigateBack = onNavigateBack,
        schedules = schedules,
        onUnschedule = viewModel::unschedule,
        events = events,
        onRemoveEvent = viewModel::removeEvent,
        onTag = viewModel::tag
    )
}

@Composable
fun ModesScreen(
    modes: List<Mode>?,
    busy: String?,
    status: String?,
    onCreateMode: (name: String, description: String) -> Unit = { _, _ -> },
    onAddStep: (Mode, String) -> Unit = { _, _ -> },
    onScheduleMode: (Mode, exit: Boolean, hour: Int, minute: Int, daysMask: Int) -> Unit = { _, _, _, _, _ -> },
    onDismissStatus: () -> Unit = {},
    onRun: (Mode) -> Unit,
    onStop: (Mode) -> Unit,
    onDelete: (Mode) -> Unit,
    onNavigateBack: () -> Unit,
    schedules: Map<String, List<Schedule>> = emptyMap(),
    onUnschedule: (Schedule) -> Unit = {},
    events: Map<String, List<ModeEvent>> = emptyMap(),
    onRemoveEvent: (ModeEvent) -> Unit = {},
    onTag: (Mode) -> Unit = {}
) {
    var deleting by remember { mutableStateOf<Mode?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var schedulingMode by remember { mutableStateOf<Mode?>(null) }
    var addingStepMode by remember { mutableStateOf<Mode?>(null) }
    val creating = busy == ModesViewModel.CREATING_ID

    HudBackground {
        Column(Modifier.fillMaxSize()) {
            HudTopBar(
                title = "MODES",
                status = when {
                    creating -> HudStatus("Compiling mode...")
                    modes == null -> HudStatus("Loading")
                    modes.isEmpty() -> HudStatus("None yet")
                    else -> HudStatus("Saved: ${modes.size} · active: ${modes.count { it.active }}")
                },
                navigation = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showCreateDialog = true },
                        enabled = !creating
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Create Mode", tint = ArcCyan)
                    }
                }
            )
            if (creating) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }
                status?.let {
                    item {
                        StatusStrip(it, onDismiss = onDismissStatus)
                    }
                }
                item {
                    HudButton(
                        onClick = { showCreateDialog = true },
                        enabled = !creating,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (creating) "COMPILING MODE..." else "CREATE NEW MODE")
                    }
                }
                if (modes != null && modes.isEmpty()) item { HowTo(onPresetClick = { showCreateDialog = true }) }
                items(modes.orEmpty(), key = { it.id }) { mode ->
                    ModePanel(
                        mode = mode,
                        index = modes.orEmpty().indexOf(mode) + 1,
                        busy = busy == mode.id,
                        onRun = { onRun(mode) },
                        onStop = { onStop(mode) },
                        onSchedule = { schedulingMode = mode },
                        onAddStep = { addingStepMode = mode },
                        onDelete = { deleting = mode },
                        schedules = schedules[mode.id].orEmpty(),
                        onUnschedule = onUnschedule,
                        events = events[mode.id].orEmpty(),
                        onRemoveEvent = onRemoveEvent,
                        onTag = { onTag(mode) }
                    )
                }
                if (!modes.isNullOrEmpty()) {
                    item {
                        HudNote("Tip: tap Activate/Deactivate, Schedule, or say '<name> mode' hands-free.")
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showCreateDialog) {
        CreateModeDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, desc ->
                onCreateMode(name, desc)
                showCreateDialog = false
            }
        )
    }

    schedulingMode?.let { mode ->
        ScheduleModeDialog(
            mode = mode,
            onDismiss = { schedulingMode = null },
            onConfirm = { exit, hour, minute, daysMask ->
                onScheduleMode(mode, exit, hour, minute, daysMask)
                schedulingMode = null
            }
        )
    }

    addingStepMode?.let { mode ->
        AddStepDialog(
            mode = mode,
            onDismiss = { addingStepMode = null },
            onConfirm = { step ->
                onAddStep(mode, step)
                addingStepMode = null
            }
        )
    }

    deleting?.let { mode ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete ${mode.name} mode?") },
            text = {
                Text(
                    if (mode.active) "It is currently active: settings it modified will remain as they are."
                    else "Its routine steps will be removed."
                )
            },
            confirmButton = { TextButton(onClick = { onDelete(mode); deleting = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ModePanel(
    mode: Mode,
    index: Int,
    busy: Boolean,
    onRun: () -> Unit,
    onStop: () -> Unit,
    onSchedule: () -> Unit,
    onAddStep: () -> Unit,
    onDelete: () -> Unit,
    schedules: List<Schedule> = emptyList(),
    onUnschedule: (Schedule) -> Unit = {},
    events: List<ModeEvent> = emptyList(),
    onRemoveEvent: (ModeEvent) -> Unit = {},
    onTag: () -> Unit = {}
) {
    HudPanel("${mode.name} mode", index = index, accent = if (mode.active) ArcCyan else ArcCyanDim) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusDot(if (mode.active) ArcCyan else OnSurfaceMuted, live = mode.active)
            Spacer(Modifier.width(6.dp))
            Text(
                if (mode.active) "ACTIVE" else "INACTIVE",
                style = HudLabelStyle,
                color = if (mode.active) ArcCyan else OnSurfaceMuted
            )
        }
        Text(
            "\"${mode.description}\"",
            style = MaterialTheme.typography.bodyMedium,
            fontStyle = FontStyle.Italic,
            color = OnSurfaceMuted
        )
        mode.steps.forEachIndexed { i, step ->
            Row {
                Text("%02d".format(i + 1), style = HudLabelStyle, color = ArcCyan.copy(alpha = 0.6f))
                Spacer(Modifier.width(10.dp))
                Text(
                    ModeSteps.describe(step, russian = false),
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnBackground
                )
            }
        }
        if (schedules.isNotEmpty() || events.isNotEmpty()) Triggers(schedules, onUnschedule, events, onRemoveEvent)
        HudReadout("Runs", mode.runCount.toString())
        if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (mode.active) {
                HudButton(onClick = onStop, enabled = !busy, modifier = Modifier.weight(1f)) { Text("Deactivate") }
            } else {
                HudButton(onClick = onRun, enabled = !busy, modifier = Modifier.weight(1f)) { Text("Activate") }
            }
            HudOutlinedButton(onClick = onSchedule, enabled = !busy) { Text("Schedule") }
            HudOutlinedButton(onClick = onAddStep, enabled = !busy) { Text("+ Step") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudOutlinedButton(onClick = onTag, enabled = !busy, modifier = Modifier.weight(1f)) { Text("NFC Tag") }
            HudOutlinedButton(onClick = onDelete, enabled = !busy, modifier = Modifier.weight(1f)) { Text("Delete") }
        }
    }
}

@Composable
private fun CreateModeDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, description: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val presets = listOf(
        "Focus" to "Enable Do Not Disturb, set brightness to 40%, mute media volume",
        "Sleep" to "Enable Do Not Disturb, set brightness to minimum, silent ringer",
        "Workout" to "Set media volume to 80% and play upbeat music on Spotify",
        "Driving" to "Set media volume to 70% and turn on Bluetooth"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Mode") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Describe what the phone should do. ULTRON compiles it into reusable steps.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { (presetName, presetDesc) ->
                        FilterChip(
                            selected = name.equals(presetName, ignoreCase = true),
                            onClick = {
                                name = presetName
                                description = presetDesc
                            },
                            label = { Text(presetName) }
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Mode Name") },
                    placeholder = { Text("e.g. Focus") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Actions") },
                    placeholder = { Text("e.g. Do Not Disturb, brightness to 30%, mute media") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(name, description) },
                enabled = name.isNotBlank() && description.isNotBlank()
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ScheduleModeDialog(
    mode: Mode,
    onDismiss: () -> Unit,
    onConfirm: (exit: Boolean, hour: Int, minute: Int, daysMask: Int) -> Unit
) {
    var exit by remember { mutableStateOf(false) }
    var hourText by remember { mutableStateOf("22") }
    var minuteText by remember { mutableStateOf("00") }
    var selectedDays by remember { mutableIntStateOf(Days.mask(Days.ALL)) }

    val hour = hourText.toIntOrNull()?.coerceIn(0, 23) ?: 22
    val minute = minuteText.toIntOrNull()?.coerceIn(0, 59) ?: 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule ${mode.name} mode") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !exit,
                        onClick = { exit = false },
                        label = { Text("Turn On") }
                    )
                    FilterChip(
                        selected = exit,
                        onClick = { exit = true },
                        label = { Text("Turn Off") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hourText,
                        onValueChange = { if (it.length <= 2) hourText = it.filter(Char::isDigit) },
                        label = { Text("Hour (0-23)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minuteText,
                        onValueChange = { if (it.length <= 2) minuteText = it.filter(Char::isDigit) },
                        label = { Text("Min (0-59)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val allMask = Days.mask(Days.ALL)
                    val weekMask = Days.mask(Days.WEEKDAYS)
                    val endMask = Days.mask(Days.WEEKEND)
                    FilterChip(
                        selected = selectedDays == allMask,
                        onClick = { selectedDays = allMask },
                        label = { Text("Every day") }
                    )
                    FilterChip(
                        selected = selectedDays == weekMask,
                        onClick = { selectedDays = weekMask },
                        label = { Text("Weekdays") }
                    )
                    FilterChip(
                        selected = selectedDays == endMask,
                        onClick = { selectedDays = endMask },
                        label = { Text("Weekends") }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(exit, hour, minute, selectedDays) }) {
                Text("Save Schedule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddStepDialog(
    mode: Mode,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var stepText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add step to ${mode.name}") },
        text = {
            OutlinedTextField(
                value = stepText,
                onValueChange = { stepText = it },
                label = { Text("Action") },
                placeholder = { Text("e.g. turn on flashlight or set brightness to 50%") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(stepText) },
                enabled = stepText.isNotBlank()
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun Triggers(
    schedules: List<Schedule>,
    onUnschedule: (Schedule) -> Unit,
    events: List<ModeEvent>,
    onRemoveEvent: (ModeEvent) -> Unit
) {
    Column {
        schedules.sortedBy { it.exit }.forEach { s ->
            TriggerRow(
                Icons.Filled.Schedule,
                verb(s.exit) + ScheduleMath.describe(s.days, s.time, russian = false),
                onRemove = { onUnschedule(s) }
            )
        }
        events.forEach { e ->
            val icon = when (e.trigger) {
                Trigger.CHARGER -> Icons.Filled.BatteryChargingFull
                Trigger.WIFI -> Icons.Filled.Wifi
                Trigger.BLUETOOTH -> Icons.Filled.Bluetooth
            }
            TriggerRow(icon, verb(e.exit) + describeEvent(e, russian = false), onRemove = { onRemoveEvent(e) })
        }
    }
}

private fun verb(exit: Boolean) = if (exit) "Turns off " else "Turns on "

@Composable
private fun TriggerRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, onRemove: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = ArcCyan, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = ArcCyan,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onRemove) {
            Icon(Icons.Filled.Close, contentDescription = "Remove: $text", tint = OnSurfaceMuted)
        }
    }
}

@Composable
private fun StatusStrip(text: String, onDismiss: () -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .hudFrame()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("ULTRON", style = HudLabelStyle, color = ArcCyan)
            Text(text, style = MaterialTheme.typography.bodyMedium, color = OnBackground)
        }
        IconButton(onClick = onDismiss) {
            Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = OnSurfaceMuted)
        }
    }
}

@Composable
private fun HowTo(onPresetClick: () -> Unit = {}) {
    HudPanel("How to create a mode") {
        HudNote(
            "A mode combines multiple phone actions under one name. Tap 'Create New Mode' above " +
                "or create it via voice, and Ultron will compile the steps."
        )
        Example("\"Create relaxing mode: silent ringer, Do Not Disturb, and brightness to minimum.\"", onPresetClick)
        Example("\"Create workout mode: play upbeat music on Spotify.\"", onPresetClick)
        HudNote("Then: tap Activate/Deactivate, Schedule it, or link it to an NFC Tag.")
    }
}

@Composable
private fun Example(text: String, onClick: () -> Unit = {}) {
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge,
        color = ArcCyan,
        modifier = Modifier.clickable(onClick = onClick)
    )
}
