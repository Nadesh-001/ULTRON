package com.ultron.ai.ui.settings

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultron.ai.assistant.MyAssistantService
import com.ultron.ai.core.VoiceProfile
import com.ultron.ai.service.ULTRONNotificationListener
import com.ultron.ai.service.VoiceCalibrator
import com.ultron.ai.service.VoskModelManager
import com.ultron.ai.ui.components.UltronBottomNavDock
import com.ultron.ai.ui.components.UltronNavTab
import com.ultron.ai.ui.theme.ArcAmber
import com.ultron.ai.ui.theme.NeoBg
import com.ultron.ai.ui.theme.NeoClayButton
import com.ultron.ai.ui.theme.NeoClayCard
import com.ultron.ai.ui.theme.NeoClayIconButton
import com.ultron.ai.ui.theme.NeoClayPill
import com.ultron.ai.ui.theme.NeoClayTopBar
import com.ultron.ai.ui.theme.NeoSurface
import com.ultron.ai.ui.theme.NeoSurfaceElevated
import com.ultron.ai.ui.theme.NeoSurfacePressed
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnPrimary
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.SuccessGreen
import com.ultron.ai.ui.theme.UltronRed
import com.ultron.ai.ui.theme.UltronRedGlow
import com.ultron.ai.ui.theme.hudFieldColors
import com.ultron.ai.ui.theme.neoRecessed
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

/**
 * ULTRON Settings Console — rebuilt from scratch in NeoClay (Claymorphism + Neomorphism).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
    transferViewModel: TransferViewModel = koinViewModel(),
    locationViewModel: LocationViewModel = koinViewModel(),
    quickLinksViewModel: QuickLinksViewModel = koinViewModel(),
    onNavigateToHome: () -> Unit = {},
    onNavigateToVoice: () -> Unit = {},
    onNavigateToChat: () -> Unit = {},
    onBack: () -> Unit = {},
    onOpenDiagnostics: () -> Unit = {},
    onOpenControlCenter: () -> Unit = {},
    onOpenModes: () -> Unit = {},
    onOpenMemory: () -> Unit = {}
) {
    val apiKey by viewModel.apiKey.collectAsStateWithLifecycle()
    val apiKey2 by viewModel.apiKey2.collectAsStateWithLifecycle()
    val isSaved by viewModel.isSaved.collectAsStateWithLifecycle()
    val models by viewModel.availableModels.collectAsStateWithLifecycle()
    val selectedModel by viewModel.selectedModel.collectAsStateWithLifecycle()
    val messagesSettings by viewModel.messages.collectAsStateWithLifecycle()
    val voiceSettings by viewModel.voice.collectAsStateWithLifecycle()
    val modelState by viewModel.modelState.collectAsStateWithLifecycle()
    val learned by viewModel.learnedCommands.collectAsStateWithLifecycle()
    val gmail by viewModel.gmail.collectAsStateWithLifecycle()
    val isCalibrated by viewModel.isCalibrated.collectAsStateWithLifecycle()
    val calibrationPhase by viewModel.calibrationPhase.collectAsStateWithLifecycle()
    val calibrationEnergy by viewModel.calibrationEnergy.collectAsStateWithLifecycle()
    val calibrationMessage by viewModel.calibrationMessage.collectAsStateWithLifecycle()
    val calibrationResult by viewModel.calibrationResult.collectAsStateWithLifecycle()
    val voiceProfile by viewModel.voiceProfile.collectAsStateWithLifecycle()
    val enrolment by viewModel.enrolment.collectAsStateWithLifecycle()
    val mapsProvider by viewModel.mapsProvider.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var isAutonomousModeActive by remember { mutableStateOf(true) }
    var directExecutionPolicy by remember { mutableStateOf(true) }
    var safetySafeguards by remember { mutableStateOf(true) }
    var apiKeyText by remember(apiKey) { mutableStateOf(apiKey) }
    var apiKey2Text by remember(apiKey2) { mutableStateOf(apiKey2) }
    var apiKeyVisible by remember { mutableStateOf(false) }
    var modelDropdownExpanded by remember { mutableStateOf(false) }

    fun showMsg(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    val gmailConsentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        viewModel.onGmailConsent(result.data, result.resultCode == Activity.RESULT_OK)
    }

    LaunchedEffect(gmail.consent) {
        val pending = gmail.consent ?: return@LaunchedEffect
        gmailConsentLauncher.launch(IntentSenderRequest.Builder(pending).build())
    }

    LaunchedEffect(gmail.message) { gmail.message?.let(::showMsg) }
    LaunchedEffect(calibrationMessage) { calibrationMessage?.let(::showMsg) }

    val calibrationMicLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.startCalibration()
        else showMsg("Microphone permission is required for voice calibration.")
    }

    val enrollMicLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.enrollVoice()
        else showMsg("Microphone permission is required for voice enrollment.")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeoBg)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            NeoClayTopBar(
                title = "SETTINGS",
                subtitle = "SYSTEMS & CONFIGURATION",
                navigation = {
                    NeoClayIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                        tint = OnBackground,
                        shape = CircleShape
                    )
                },
                actions = {
                    NeoClayIconButton(
                        icon = Icons.Filled.Favorite,
                        contentDescription = "Diagnostics",
                        onClick = onOpenDiagnostics,
                        tint = UltronRed,
                        shape = CircleShape
                    )
                    NeoClayIconButton(
                        icon = Icons.Filled.Tune,
                        contentDescription = "AI Control Center",
                        onClick = onOpenControlCenter,
                        tint = UltronRed,
                        shape = CircleShape
                    )
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 01 // AUTONOMOUS EXECUTION
                NeoClayCard(
                    cornerRadius = 16.dp,
                    elevation = 7.dp,
                    containerColor = NeoSurface,
                    glowColor = UltronRed.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("01 // PRIMARY HUD", color = UltronRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("AUTONOMOUS EXECUTION", color = OnBackground, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        NeoClayPill(
                            label = if (isAutonomousModeActive) "ACTIVE" else "OFF",
                            selected = isAutonomousModeActive,
                            accent = if (isAutonomousModeActive) SuccessGreen else UltronRed
                        )
                    }

                    NeoToggleRow("Global Autonomous Switch", "AGENTIC TOOL EXECUTION", isAutonomousModeActive) {
                        isAutonomousModeActive = it
                    }
                    NeoToggleRow("Direct Execution Policy", "AUTO-RUN VERIFIED INTENTS", directExecutionPolicy) {
                        directExecutionPolicy = it
                    }
                    NeoToggleRow("Safety Safeguards", "PROMPT ON IRREVERSIBLE ACTIONS", safetySafeguards) {
                        safetySafeguards = it
                    }

                    NeoClayButton(
                        label = "EMERGENCY STOP",
                        icon = Icons.Filled.Emergency,
                        primary = true,
                        onClick = {
                            isAutonomousModeActive = false
                            directExecutionPolicy = false
                            showMsg("EMERGENCY STOP ACTIVATED // All autonomous actions halted.")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 02 // DUAL PRIMARY API KEYS & MODEL
                NeoClayCard(cornerRadius = 16.dp, elevation = 6.dp, containerColor = NeoSurface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("02 // INTELLIGENCE · GROQ", color = OnSurfaceMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = when {
                                apiKey.isNotBlank() && apiKey2.isNotBlank() -> "DUAL PRIMARY ACTIVE"
                                apiKey.isNotBlank() || apiKey2.isNotBlank() -> "CONFIGURED"
                                else -> "NOT SET"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (apiKey.isNotBlank() || apiKey2.isNotBlank()) SuccessGreen else UltronRed
                        )
                    }

                    Text("PRIMARY API KEY 1", color = OnSurfaceMuted, fontSize = 10.sp)
                    OutlinedTextField(
                        value = apiKeyText,
                        onValueChange = { apiKeyText = it; viewModel.onApiKeyChange(it) },
                        visualTransformation = if (apiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { apiKeyVisible = !apiKeyVisible }) {
                                Icon(
                                    imageVector = if (apiKeyVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = "Toggle Visibility",
                                    tint = OnSurfaceMuted
                                )
                            }
                        },
                        singleLine = true,
                        colors = hudFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("PRIMARY API KEY 2 (DUAL ACTIVE)", color = OnSurfaceMuted, fontSize = 10.sp)
                    OutlinedTextField(
                        value = apiKey2Text,
                        onValueChange = { apiKey2Text = it; viewModel.onApiKey2Change(it) },
                        placeholder = { Text("Optional 2nd primary key (gsk_...)", color = OnSurfaceMuted, fontSize = 12.sp) },
                        visualTransformation = if (apiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = hudFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        NeoClayPill(
                            label = if (isSaved) "KEYS SAVED" else "SAVE KEYS",
                            selected = true,
                            accent = if (isSaved) SuccessGreen else UltronRed,
                            onClick = {
                                viewModel.saveApiKey()
                                showMsg("Primary API Keys Saved.")
                            }
                        )
                    }

                    Text("INFERENCE MODEL", color = OnSurfaceMuted, fontSize = 10.sp)
                    ExposedDropdownMenuBox(
                        expanded = modelDropdownExpanded,
                        onExpandedChange = { modelDropdownExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedModel,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelDropdownExpanded) },
                            colors = hudFieldColors(),
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = modelDropdownExpanded,
                            onDismissRequest = { modelDropdownExpanded = false },
                            modifier = Modifier.background(NeoSurfaceElevated)
                        ) {
                            models.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option, fontSize = 12.sp, color = OnBackground) },
                                    onClick = {
                                        viewModel.onSelectModel(option)
                                        modelDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // 03 // ACOUSTIC, DEFAULT ASSISTANT, VOICE CALIBRATION & PROFILE
                NeoClayCard(cornerRadius = 16.dp, elevation = 6.dp, containerColor = NeoSurface) {
                    Text("03 // VOICE, ASSISTANT & CALIBRATION", color = OnSurfaceMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)

                    val isDefaultAssist = MyAssistantService.isDefaultAssistant(context)
                    NeoActionRow(
                        title = "Default Assistant (Home Long-Press)",
                        subtitle = "DEFAULT ASSISTANT: ${if (isDefaultAssist) "YES" else "NO"}",
                        actionLabel = if (isDefaultAssist) "ACTIVE" else "SET DEFAULT",
                        onClick = { MyAssistantService.openAssistantSettings(context) }
                    )

                    NeoToggleRow("Wake Word Detection", "TRIGGER: \"HEY ULTRON\"", voiceSettings.wakeWord) {
                        viewModel.setWakeWord(it)
                    }

                    val modelSubtitle = when (val st = modelState) {
                        is VoskModelManager.DownloadState.NotDownloaded -> "NOT INSTALLED (~45 MB)"
                        is VoskModelManager.DownloadState.Downloading -> "DOWNLOADING ${st.progress}%"
                        is VoskModelManager.DownloadState.Extracting -> "UNPACKING..."
                        is VoskModelManager.DownloadState.Ready -> "READY // VOSK-EN-US"
                        is VoskModelManager.DownloadState.Error -> "ERROR: ${st.message}"
                    }
                    NeoActionRow(
                        title = "Acoustic Offline Model",
                        subtitle = modelSubtitle,
                        actionLabel = if (modelState is VoskModelManager.DownloadState.Ready) "READY" else "DOWNLOAD",
                        onClick = {
                            if (modelState is VoskModelManager.DownloadState.NotDownloaded ||
                                modelState is VoskModelManager.DownloadState.Error
                            ) {
                                viewModel.downloadVoiceModel()
                                showMsg("Downloading Vosk offline voice model...")
                            }
                        }
                    )

                    NeoActionRow(
                        title = "Voice Calibration",
                        subtitle = when (calibrationPhase) {
                            VoiceCalibrator.Phase.MEASURING_SILENCE -> "MEASURING ROOM (${calibrationEnergy.toInt()})"
                            VoiceCalibrator.Phase.WAITING_FOR_SPEECH -> "SPEAK NATURALLY (${calibrationEnergy.toInt()})"
                            VoiceCalibrator.Phase.MEASURING_SPEECH -> "CAPTURING VOICE (${calibrationEnergy.toInt()})"
                            VoiceCalibrator.Phase.DONE -> "CALIBRATION COMPLETE"
                            null -> when {
                                calibrationResult != null -> "VERIFIED · WAKE ${calibrationResult!!.wakeWordThreshold.toInt()}"
                                isCalibrated -> "CALIBRATED"
                                calibrationMessage != null -> calibrationMessage!!
                                else -> "TUNES WAKE & SPEECH THRESHOLDS"
                            }
                        },
                        actionLabel = if (calibrationPhase != null) "CANCEL" else if (isCalibrated) "RECALIBRATE" else "CALIBRATE",
                        onClick = {
                            if (calibrationPhase != null) viewModel.cancelCalibration()
                            else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                viewModel.startCalibration()
                            } else {
                                calibrationMicLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    )

                    if (calibrationPhase != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .neoRecessed(cornerRadius = 999.dp, containerColor = NeoSurfacePressed)
                                .padding(3.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { (calibrationEnergy.toFloat() / 3000f).coerceIn(0.05f, 1f) },
                                color = UltronRed,
                                trackColor = Color.Transparent,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp))
                            )
                        }
                    }

                    val profileSubtitle = when {
                        enrolment.recording -> enrolment.message ?: "RECORDING ${enrolment.recorded}/${enrolment.total}..."
                        enrolment.message != null -> enrolment.message!!
                        voiceProfile != null -> "ONLY YOU (${voiceProfile!!.sampleCount} SAMPLES)"
                        else -> "ANY VOICE — RECORD ${VoiceProfile.ENROLMENT_PHRASES.size} PHRASES"
                    }
                    NeoActionRow(
                        title = "Speaker Voice Profile",
                        subtitle = profileSubtitle,
                        actionLabel = if (enrolment.recording) "ACTIVE" else if (voiceProfile == null) "RECORD" else "RE-RECORD",
                        onClick = {
                            if (!enrolment.recording) {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                    viewModel.enrollVoice()
                                } else {
                                    enrollMicLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        }
                    )
                    if (voiceProfile != null && !enrolment.recording) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            NeoClayPill(label = "RESET PROFILE", selected = false, accent = ArcAmber) {
                                viewModel.clearVoiceProfile()
                                showMsg("Voice profile cleared.")
                            }
                        }
                    }
                }

                // 04 // MESSAGING & INTEGRATIONS
                NeoClayCard(cornerRadius = 16.dp, elevation = 6.dp, containerColor = NeoSurface) {
                    Text("04 // MESSAGING & INTEGRATIONS", color = OnSurfaceMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    NeoToggleRow("Context-Aware Intercept", "SUMMARIZE & PRIORITIZE ALERTS", messagesSettings.contextAwareMessaging) {
                        viewModel.setContextAwareMessaging(it)
                    }
                    NeoToggleRow("Call Announcer", "HANDS-FREE CALLER ID", messagesSettings.announceCalls) {
                        viewModel.setAnnounceCalls(it)
                    }
                    val hasNotifListener = ULTRONNotificationListener.isEnabled(context)
                    NeoActionRow(
                        title = "Notification Listener",
                        subtitle = if (hasNotifListener) "PERMISSION GRANTED" else "ACCESS REQUIRED",
                        actionLabel = if (hasNotifListener) "ACTIVE" else "GRANT",
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }
                    )
                    NeoActionRow(
                        title = "Google Workspace / Gmail",
                        subtitle = when {
                            gmail.busy -> "AUTHORIZING..."
                            gmail.account != null -> "CONNECTED: ${gmail.account}"
                            else -> "OAUTH DISCONNECTED"
                        },
                        actionLabel = if (gmail.busy) "WAIT" else if (gmail.account != null) "LOGOUT" else "CONNECT",
                        onClick = {
                            if (!gmail.busy) {
                                if (gmail.account != null) viewModel.disconnectGmail() else viewModel.connectGmail()
                            }
                        }
                    )
                    NeoActionRow(
                        title = "Maps Provider",
                        subtitle = mapsProvider.uppercase(),
                        actionLabel = "CHANGE",
                        onClick = {
                            val next = if (mapsProvider == "google") "waze" else "google"
                            viewModel.onMapsProviderChange(next)
                            showMsg("Maps provider changed to: $next")
                        }
                    )
                }

                // 05 // MEMORY & MODES
                NeoClayCard(cornerRadius = 16.dp, elevation = 6.dp, containerColor = NeoSurface) {
                    Text("05 // MEMORY & MODES", color = OnSurfaceMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    NeoActionRow("Learned Commands", "${learned.size} DIRECTIVES STORED", "CLEAR ALL") {
                        viewModel.forgetAllLearned()
                        showMsg("All learned directives cleared.")
                    }
                    NeoActionRow("Modes & Routines", "ACTIVE PROTOCOLS", "OPEN", onOpenModes)
                    NeoActionRow("Neural Knowledge Graph", "\"WHAT ULTRON KNOWS\"", "VIEW", onOpenMemory)
                }

                Spacer(Modifier.height(10.dp))
            }

            UltronBottomNavDock(
                currentTab = UltronNavTab.SETTINGS,
                onNavigateToHome = onNavigateToHome,
                onNavigateToVoice = onNavigateToVoice,
                onNavigateToChat = onNavigateToChat,
                onNavigateToSettings = {}
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 86.dp)
        )
    }
}

@Composable
private fun NeoToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = OnBackground)
            Text(subtitle, fontSize = 10.sp, color = OnSurfaceMuted)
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
private fun NeoActionRow(title: String, subtitle: String, actionLabel: String, onClick: () -> Unit) {
    val ok = subtitle.contains("CONNECTED") || subtitle.contains("GRANTED") ||
        subtitle.contains("VERIFIED") || subtitle.contains("CALIBRATED") ||
        subtitle.contains("READY") || subtitle.contains("YES")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = OnBackground)
            Text(subtitle, fontSize = 10.sp, color = if (ok) SuccessGreen else OnSurfaceMuted)
        }
        NeoClayPill(label = actionLabel, selected = false, onClick = onClick)
    }
}
