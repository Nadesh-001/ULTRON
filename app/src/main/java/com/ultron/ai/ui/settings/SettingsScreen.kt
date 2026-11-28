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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.ultron.ai.core.VoiceProfile
import com.ultron.ai.service.ULTRONNotificationListener
import com.ultron.ai.service.VoiceCalibrator
import com.ultron.ai.service.VoskModelManager
import com.ultron.ai.ui.components.UltronBottomNavDock
import com.ultron.ai.ui.components.UltronNavTab
import com.ultron.ai.ui.theme.ArcAmber
import com.ultron.ai.ui.theme.ErrorColor
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnPrimary
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.OutlineDim
import com.ultron.ai.ui.theme.OutlineVariant
import com.ultron.ai.ui.theme.SuccessGreen
import com.ultron.ai.ui.theme.SurfaceContainer
import com.ultron.ai.ui.theme.SurfaceContainerHigh
import com.ultron.ai.ui.theme.SurfaceLow
import com.ultron.ai.ui.theme.UltronRed
import com.ultron.ai.ui.theme.agentAccentGhost
import com.ultron.ai.ui.theme.agentAccentState
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

/**
 * Redesigned ULTRON Systems & Configuration Console.
 * Clean obsidian cards, live Voice Calibration meter, Voice Profile Enrollment,
 * and shared UltronBottomNavDock.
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

    LaunchedEffect(gmail.message) {
        val msg = gmail.message ?: return@LaunchedEffect
        showMsg(msg)
    }

    LaunchedEffect(calibrationMessage) {
        val msg = calibrationMessage ?: return@LaunchedEffect
        showMsg(msg)
    }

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
            .background(SurfaceLow)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ── Top Bar ───────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceContainer)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHigh)
                            .border(1.dp, OutlineVariant, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = OnBackground,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = "SYSTEMS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = OnBackground,
                        letterSpacing = 2.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceContainerHigh)
                            .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenDiagnostics)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Diagnostics",
                            tint = UltronRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "DIAGNOSTICS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnBackground,
                            letterSpacing = 0.8.sp
                        )
                    }

                    IconButton(
                        onClick = onOpenControlCenter,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHigh)
                            .border(1.dp, OutlineDim, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "AI Control Center",
                            tint = UltronRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // ── Scrollable Sections ───────────────────────────────────────
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 01 // AUTONOMOUS EXECUTION
                SectionContainer(borderColor = agentAccentState(UltronRed)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            SectionHeader("01 // PRIMARY HUD", UltronRed)
                            Text(
                                text = "AUTONOMOUS EXECUTION",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnBackground
                            )
                        }
                        StatusBadge(
                            label = if (isAutonomousModeActive) "ACTIVE" else "DISABLED",
                            isActive = isAutonomousModeActive
                        )
                    }

                    Box(Modifier.fillMaxWidth().height(1.dp).background(OutlineVariant))

                    SettingToggleRow(
                        title = "Global Autonomous Switch",
                        subtitle = "AGENTIC TOOL EXECUTION",
                        checked = isAutonomousModeActive,
                        onCheckedChange = { isAutonomousModeActive = it }
                    )
                    SettingToggleRow(
                        title = "Direct Execution Policy",
                        subtitle = "AUTO-RUN VERIFIED INTENTS",
                        checked = directExecutionPolicy,
                        onCheckedChange = { directExecutionPolicy = it }
                    )
                    SettingToggleRow(
                        title = "Safety Safeguards",
                        subtitle = "PROMPT ON IRREVERSIBLE ACTIONS",
                        checked = safetySafeguards,
                        onCheckedChange = { safetySafeguards = it }
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(UltronRed)
                            .clickable {
                                isAutonomousModeActive = false
                                directExecutionPolicy = false
                                showMsg("EMERGENCY STOP ACTIVATED // All autonomous actions halted.")
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Emergency, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(18.dp))
                            Text(
                                text = "EMERGENCY STOP",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = OnPrimary,
                                letterSpacing = 1.2.sp
                            )
                        }
                    }
                }

                // 02 // INTELLIGENCE: GROQ
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionHeader("02 // INTELLIGENCE · GROQ CORE")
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

                    SectionContainer {
                        Text(
                            text = "PRIMARY API KEY 1",
                            fontSize = 10.sp,
                            color = OnSurfaceMuted,
                            letterSpacing = 1.sp
                        )

                        OutlinedTextField(
                            value = apiKeyText,
                            onValueChange = {
                                apiKeyText = it
                                viewModel.onApiKeyChange(it)
                            },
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
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceLow,
                                unfocusedContainerColor = SurfaceLow,
                                focusedBorderColor = UltronRed,
                                unfocusedBorderColor = OutlineDim,
                                focusedTextColor = OnBackground,
                                unfocusedTextColor = OnBackground
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "PRIMARY API KEY 2 (DUAL ACTIVE)",
                            fontSize = 10.sp,
                            color = OnSurfaceMuted,
                            letterSpacing = 1.sp
                        )

                        OutlinedTextField(
                            value = apiKey2Text,
                            onValueChange = {
                                apiKey2Text = it
                                viewModel.onApiKey2Change(it)
                            },
                            placeholder = { Text("Optional 2nd primary key (gsk_...)", color = OnSurfaceMuted, fontSize = 12.sp) },
                            visualTransformation = if (apiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceLow,
                                unfocusedContainerColor = SurfaceLow,
                                focusedBorderColor = UltronRed,
                                unfocusedBorderColor = OutlineDim,
                                focusedTextColor = OnBackground,
                                unfocusedTextColor = OnBackground
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            ActionPill(
                                label = if (isSaved) "KEYS SAVED" else "SAVE KEYS",
                                tint = if (isSaved) SuccessGreen else UltronRed,
                                onClick = {
                                    viewModel.saveApiKey()
                                    showMsg("Primary API Keys Saved Successfully.")
                                }
                            )
                        }

                        Text(
                            text = "INFERENCE MODEL",
                            fontSize = 10.sp,
                            color = OnSurfaceMuted,
                            letterSpacing = 1.sp
                        )

                        ExposedDropdownMenuBox(
                            expanded = modelDropdownExpanded,
                            onExpandedChange = { modelDropdownExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedModel,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelDropdownExpanded) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SurfaceLow,
                                    unfocusedContainerColor = SurfaceLow,
                                    focusedBorderColor = UltronRed,
                                    unfocusedBorderColor = OutlineDim,
                                    focusedTextColor = OnBackground,
                                    unfocusedTextColor = OnBackground
                                ),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )

                            ExposedDropdownMenu(
                                expanded = modelDropdownExpanded,
                                onDismissRequest = { modelDropdownExpanded = false },
                                modifier = Modifier.background(SurfaceContainerHigh)
                            ) {
                                models.forEach { modelOption ->
                                    DropdownMenuItem(
                                        text = { Text(text = modelOption, fontSize = 12.sp, color = OnBackground) },
                                        onClick = {
                                            viewModel.onSelectModel(modelOption)
                                            modelDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // 03 // ACOUSTIC, VOICE CALIBRATION & VOICE PROFILE
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader("03 // ACOUSTIC, CALIBRATION & VOICE PROFILE")

                    SectionContainer {
                        val isDefaultAssist = com.ultron.ai.assistant.MyAssistantService.isDefaultAssistant(context)
                        SettingActionRow(
                            title = "Default Assistant (Home Long-Press)",
                            subtitle = "DEFAULT ASSISTANT: ${if (isDefaultAssist) "YES" else "NO"}",
                            actionLabel = if (isDefaultAssist) "ACTIVE" else "SET DEFAULT",
                            onClick = { com.ultron.ai.assistant.MyAssistantService.openAssistantSettings(context) }
                        )

                        Box(Modifier.fillMaxWidth().height(1.dp).background(OutlineVariant))

                        SettingToggleRow(
                            title = "Wake Word Detection",
                            subtitle = "TRIGGER: \"HEY ULTRON\"",
                            checked = voiceSettings.wakeWord,
                            onCheckedChange = { viewModel.setWakeWord(it) }
                        )

                        val modelSubtitle = when (val st = modelState) {
                            is VoskModelManager.DownloadState.NotDownloaded -> "NOT INSTALLED (~45 MB)"
                            is VoskModelManager.DownloadState.Downloading -> "DOWNLOADING ${st.progress}%"
                            is VoskModelManager.DownloadState.Extracting -> "UNPACKING..."
                            is VoskModelManager.DownloadState.Ready -> "READY // VOSK-EN-US"
                            is VoskModelManager.DownloadState.Error -> "ERROR: ${st.message}"
                        }
                        val modelBtn = when (modelState) {
                            is VoskModelManager.DownloadState.Ready -> "READY"
                            is VoskModelManager.DownloadState.Downloading,
                            is VoskModelManager.DownloadState.Extracting -> "BUSY"
                            is VoskModelManager.DownloadState.Error -> "RETRY"
                            else -> "DOWNLOAD"
                        }
                        SettingActionRow(
                            title = "Acoustic Offline Model",
                            subtitle = modelSubtitle,
                            actionLabel = modelBtn,
                            onClick = {
                                if (modelState is VoskModelManager.DownloadState.NotDownloaded ||
                                    modelState is VoskModelManager.DownloadState.Error
                                ) {
                                    viewModel.downloadVoiceModel()
                                    showMsg("Downloading Vosk offline voice model...")
                                }
                            }
                        )

                        Box(Modifier.fillMaxWidth().height(1.dp).background(OutlineVariant))

                        // ── Voice Calibration ─────────────────────────────
                        SettingActionRow(
                            title = "Voice Calibration",
                            subtitle = when (calibrationPhase) {
                                VoiceCalibrator.Phase.MEASURING_SILENCE ->
                                    "STAY QUIET — MEASURING ROOM (${calibrationEnergy.toInt()})"
                                VoiceCalibrator.Phase.WAITING_FOR_SPEECH ->
                                    "SPEAK NATURALLY NOW (${calibrationEnergy.toInt()})"
                                VoiceCalibrator.Phase.MEASURING_SPEECH ->
                                    "CAPTURING VOICE SAMPLE (${calibrationEnergy.toInt()})"
                                VoiceCalibrator.Phase.DONE -> "CALIBRATION COMPLETE"
                                null -> when {
                                    calibrationResult != null ->
                                        "VERIFIED · WAKE ${calibrationResult!!.wakeWordThreshold.toInt()} / CMD ${calibrationResult!!.whisperThreshold.toInt()}"
                                    isCalibrated -> "CALIBRATED"
                                    calibrationMessage != null -> calibrationMessage!!
                                    else -> "TUNES WAKE & SPEECH THRESHOLDS"
                                }
                            },
                            actionLabel = if (calibrationPhase != null) "CANCEL" else if (isCalibrated) "RECALIBRATE" else "CALIBRATE",
                            onClick = {
                                if (calibrationPhase != null) {
                                    viewModel.cancelCalibration()
                                } else if (ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                ) {
                                    viewModel.startCalibration()
                                } else {
                                    calibrationMicLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        )

                        if (calibrationPhase != null) {
                            val normalizedEnergy = (calibrationEnergy.toFloat() / 3000f).coerceIn(0.05f, 1f)
                            LinearProgressIndicator(
                                progress = { normalizedEnergy },
                                color = UltronRed,
                                trackColor = SurfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                        }

                        if (calibrationResult != null) {
                            val r = calibrationResult!!
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(agentAccentGhost(UltronRed))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("AMBIENT ${r.ambientNoise.toInt()}", fontSize = 10.sp, color = OnSurfaceMuted)
                                Text("SPEECH ${r.speechEnergy.toInt()}", fontSize = 10.sp, color = OnSurfaceMuted)
                                Text("WAKE ${r.wakeWordThreshold.toInt()}", fontSize = 10.sp, color = SuccessGreen)
                            }
                        }

                        Box(Modifier.fillMaxWidth().height(1.dp).background(OutlineVariant))

                        // ── Speaker Verification / Voice Profile ──────────
                        val profileSubtitle = when {
                            enrolment.recording -> enrolment.message ?: "RECORDING ${enrolment.recorded}/${enrolment.total}..."
                            enrolment.message != null -> enrolment.message!!
                            voiceProfile != null -> "ONLY YOU (${voiceProfile!!.sampleCount} SAMPLES · THRESHOLD %.2f)".format(voiceProfile!!.threshold)
                            else -> "ANY VOICE — RECORD ${VoiceProfile.ENROLMENT_PHRASES.size} PHRASES TO LOCK"
                        }
                        SettingActionRow(
                            title = "Speaker Voice Profile",
                            subtitle = profileSubtitle,
                            actionLabel = if (enrolment.recording) "ACTIVE" else if (voiceProfile == null) "RECORD" else "RE-RECORD",
                            onClick = {
                                if (!enrolment.recording) {
                                    if (ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                    ) {
                                        viewModel.enrollVoice()
                                    } else {
                                        enrollMicLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                        )
                        if (voiceProfile != null && !enrolment.recording) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                ActionPill(
                                    label = "RESET PROFILE",
                                    tint = ArcAmber,
                                    onClick = {
                                        viewModel.clearVoiceProfile()
                                        showMsg("Voice profile cleared.")
                                    }
                                )
                            }
                        }
                    }
                }

                // 04 // MESSAGING & NOTIFICATIONS
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader("04 // MESSAGING & NOTIFICATIONS")

                    SectionContainer {
                        SettingToggleRow(
                            title = "Context-Aware Intercept",
                            subtitle = "SUMMARIZE & PRIORITIZE ALERTS",
                            checked = messagesSettings.contextAwareMessaging,
                            onCheckedChange = { viewModel.setContextAwareMessaging(it) }
                        )
                        SettingToggleRow(
                            title = "Call Announcer & Readback",
                            subtitle = "HANDS-FREE CALLER ID",
                            checked = messagesSettings.announceCalls,
                            onCheckedChange = { viewModel.setAnnounceCalls(it) }
                        )

                        val hasNotifListener = ULTRONNotificationListener.isEnabled(context)
                        SettingActionRow(
                            title = "Notification Listener Access",
                            subtitle = if (hasNotifListener) "PERMISSION GRANTED" else "ACCESS REQUIRED",
                            actionLabel = if (hasNotifListener) "ACTIVE" else "GRANT",
                            onClick = {
                                try {
                                    context.startActivity(
                                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                } catch (_: Exception) {
                                    showMsg("Unable to open notification settings.")
                                }
                            }
                        )
                    }
                }

                // 05 // INTEGRATIONS
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader("05 // INTEGRATIONS")

                    SectionContainer {
                        SettingActionRow(
                            title = "Google Workspace / Gmail",
                            subtitle = when {
                                gmail.busy -> "AUTHORIZING..."
                                gmail.account != null -> "CONNECTED: ${gmail.account}"
                                else -> "OAUTH DISCONNECTED"
                            },
                            actionLabel = when {
                                gmail.busy -> "WAIT"
                                gmail.account != null -> "LOGOUT"
                                else -> "CONNECT"
                            },
                            onClick = {
                                if (!gmail.busy) {
                                    if (gmail.account != null) viewModel.disconnectGmail()
                                    else viewModel.connectGmail()
                                }
                            }
                        )

                        SettingActionRow(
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
                }

                // 06 // MEMORY & MODES
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader("06 // MEMORY & MODES")

                    SectionContainer {
                        SettingActionRow(
                            title = "Learned Commands",
                            subtitle = "${learned.size} DIRECTIVES STORED",
                            actionLabel = "CLEAR ALL",
                            onClick = {
                                viewModel.forgetAllLearned()
                                showMsg("All learned directives cleared.")
                            }
                        )
                        SettingActionRow(
                            title = "Modes & Routines",
                            subtitle = "ACTIVE PROTOCOLS",
                            actionLabel = "OPEN",
                            onClick = onOpenModes
                        )
                        SettingActionRow(
                            title = "Neural Knowledge Graph",
                            subtitle = "\"WHAT ULTRON KNOWS\"",
                            actionLabel = "VIEW",
                            onClick = onOpenMemory
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // ── Shared Bottom Nav Dock (SETTINGS tab active) ──────────────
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
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp)
        )
    }
}

@Composable
private fun SectionHeader(text: String, color: Color = OnSurfaceMuted) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        letterSpacing = 1.sp
    )
}

@Composable
private fun SectionContainer(
    borderColor: Color = OutlineVariant,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceContainer)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        content()
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = OnBackground)
            Text(text = subtitle, fontSize = 10.sp, color = OnSurfaceMuted, letterSpacing = 0.8.sp)
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnPrimary,
                checkedTrackColor = UltronRed,
                uncheckedThumbColor = OnSurfaceMuted,
                uncheckedTrackColor = SurfaceContainerHigh
            )
        )
    }
}

@Composable
private fun SettingActionRow(
    title: String,
    subtitle: String,
    actionLabel: String,
    onClick: () -> Unit
) {
    val ok = subtitle.contains("HEALTHY") ||
        subtitle.contains("CONNECTED") ||
        subtitle.contains("GRANTED") ||
        subtitle.contains("VERIFIED") ||
        subtitle.contains("CALIBRATED") ||
        subtitle.contains("READY") ||
        subtitle.contains("ONLY YOU")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = OnBackground)
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = if (ok) SuccessGreen else OnSurfaceMuted,
                letterSpacing = 0.8.sp
            )
        }

        ActionPill(label = actionLabel, tint = UltronRed, onClick = onClick)
    }
}

@Composable
private fun ActionPill(label: String, tint: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceContainerHigh)
            .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = tint,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun StatusBadge(label: String, isActive: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(SurfaceContainerHigh)
            .border(1.dp, OutlineDim, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (isActive) SuccessGreen else ErrorColor)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = OnBackground,
            letterSpacing = 0.8.sp
        )
    }
}
