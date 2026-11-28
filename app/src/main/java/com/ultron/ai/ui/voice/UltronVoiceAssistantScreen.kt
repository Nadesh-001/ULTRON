package com.ultron.ai.ui.voice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ultron.ai.core.voice.VoicePhase
import com.ultron.ai.ui.components.UltronBottomNavDock
import com.ultron.ai.ui.components.UltronNavTab
import com.ultron.ai.ui.theme.LocalReduceMotion
import com.ultron.ai.ui.theme.NeoBg
import com.ultron.ai.ui.theme.NeoClayCard
import com.ultron.ai.ui.theme.NeoClayIconButton
import com.ultron.ai.ui.theme.NeoClayPill
import com.ultron.ai.ui.theme.NeoClayTopBar
import com.ultron.ai.ui.theme.NeoSurface
import com.ultron.ai.ui.theme.NeoSurfaceElevated
import com.ultron.ai.ui.theme.NeoSurfacePressed
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.agentAccentColor
import com.ultron.ai.ui.theme.neoExtruded
import com.ultron.ai.ui.theme.neoRecessed
import org.koin.androidx.compose.koinViewModel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class VoiceState(
    val label: String,
    val badge: String,
    val freq: String,
    val response: String,
    val icon: ImageVector,
    val hint: String
) {
    LISTENING(
        label = "LISTENING",
        badge = "LISTENING",
        freq = "48.0 KHZ // LIVE",
        response = "\"At your service. All systems operational.\"",
        icon = Icons.Filled.Mic,
        hint = "TAP ORB TO SPEAK"
    ),
    PROCESSING(
        label = "PROCESSING",
        badge = "PROCESSING",
        freq = "NEURAL SYNC // 14MS",
        response = "Analyzing directive and routing telemetry...",
        icon = Icons.Filled.Memory,
        hint = "SYNTHESIZING RESPONSE..."
    ),
    SPEAKING(
        label = "SPEAKING",
        badge = "SPEAKING",
        freq = "VOCAL OUT // ACTIVE",
        response = "\"At your service. All systems operational.\"",
        icon = Icons.Filled.VolumeUp,
        hint = "TAP ORB TO INTERRUPT"
    )
}

/**
 * ULTRON Voice Screen — rebuilt from scratch in NeoClay (Claymorphism + Neomorphism).
 */
@Composable
fun UltronVoiceAssistantScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToChat: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VoiceAssistantViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentState = uiState.voiceState
    val accent = agentAccentColor(uiState.activeAgent)
    val reduceMotion = LocalReduceMotion.current

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) viewModel.onMicToggle()
    }

    val voicePhase = when (currentState) {
        VoiceState.LISTENING -> VoicePhase.LISTENING
        VoiceState.PROCESSING -> VoicePhase.PROCESSING
        VoiceState.SPEAKING -> VoicePhase.SPEAKING
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NeoBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width / 2f, size.height * 0.38f),
                    radius = size.width * 0.62f
                ),
                radius = size.width * 0.62f,
                center = Offset(size.width / 2f, size.height * 0.38f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            NeoClayTopBar(
                title = "${uiState.activeAgent} VOICE",
                subtitle = currentState.freq,
                actions = {
                    NeoClayIconButton(
                        icon = Icons.Filled.Tune,
                        contentDescription = "Voice Calibration",
                        onClick = onOpenSettings,
                        tint = accent,
                        shape = CircleShape
                    )
                }
            )

            // Subagent picker + NeoClay status pill
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AgentPicker(
                    selectedAgent = uiState.activeAgent,
                    onSelectAgent = viewModel::onSelectAgent
                )

                NeoClayPill(
                    label = "${currentState.badge} // ${uiState.subagentStatus}",
                    selected = false,
                    accent = accent
                )
            }

            // Central 3D NeoClay Voice Orb
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                NeoVoiceOrb(
                    phase = voicePhase,
                    agentName = uiState.activeAgent,
                    accent = accent,
                    reticleSpeedMultiplier = uiState.reticleSpeedMultiplier,
                    reduceMotion = reduceMotion,
                    onClick = {
                        if (hasAudioPermission) viewModel.onMicToggle()
                        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                )
            }

            // NeoClay Acoustic Matrix card
            NeoClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                cornerRadius = 16.dp,
                elevation = 6.dp,
                containerColor = NeoSurface,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ACOUSTIC MATRIX",
                        color = OnSurfaceMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp
                    )
                    Text(
                        text = currentState.freq,
                        color = accent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                NeoVoiceWaveform(state = currentState, accent = accent, reduceMotion = reduceMotion)
            }

            Spacer(Modifier.height(10.dp))

            // Transcript & Response NeoClay cards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (uiState.transcript.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .neoRecessed(cornerRadius = 12.dp, containerColor = NeoSurfacePressed)
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("YOU", color = OnSurfaceMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(uiState.transcript, color = OnBackground, fontSize = 13.sp, lineHeight = 19.sp)
                        }
                    }
                }

                if (uiState.response.isNotBlank()) {
                    NeoClayCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 12.dp,
                        elevation = 5.dp,
                        containerColor = NeoSurfaceElevated,
                        glowColor = accent.copy(alpha = 0.20f),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Text(uiState.activeAgent, color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(uiState.response, color = OnBackground, fontSize = 14.sp, lineHeight = 20.sp)
                    }
                }
            }

            Text(
                text = when {
                    !hasAudioPermission -> "TAP ORB TO GRANT MICROPHONE ACCESS"
                    uiState.isRecording -> "RECORDING — TAP ORB TO SEND"
                    else -> currentState.hint
                },
                color = OnSurfaceMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            UltronBottomNavDock(
                currentTab = UltronNavTab.VOICE,
                onNavigateToHome = onNavigateToHome,
                onNavigateToVoice = {},
                onNavigateToChat = onNavigateToChat,
                onNavigateToSettings = onOpenSettings
            )
        }
    }
}

@Composable
private fun NeoVoiceOrb(
    phase: VoicePhase,
    agentName: String,
    accent: Color,
    reticleSpeedMultiplier: Float,
    reduceMotion: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "neoVoiceOrb")
    val ripple by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "r"
    )
    val rippleAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ra"
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(196.dp)) {
        if (!reduceMotion) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val base = 66.dp.toPx()
                drawCircle(
                    color = accent.copy(alpha = rippleAlpha),
                    radius = base * ripple,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }

        Box(
            modifier = Modifier
                .size(144.dp)
                .neoExtruded(
                    cornerRadius = 999.dp,
                    elevation = 10.dp,
                    containerColor = NeoSurface,
                    glowColor = accent.copy(alpha = 0.28f)
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .neoRecessed(cornerRadius = 999.dp, containerColor = NeoSurfacePressed),
                contentAlignment = Alignment.Center
            ) {
                UltronExtinctionCore(
                    modifier = Modifier.size(92.dp),
                    phase = phase,
                    agentName = agentName,
                    reticleSpeedMultiplier = reticleSpeedMultiplier
                )
            }
        }
    }
}

@Composable
private fun NeoVoiceWaveform(
    state: VoiceState,
    accent: Color,
    reduceMotion: Boolean
) {
    if (reduceMotion) {
        Canvas(modifier = Modifier.fillMaxWidth().height(48.dp)) {
            val bars = 36
            val bw = 3.dp.toPx()
            val gap = (size.width - bars * bw) / (bars - 1)
            val cy = size.height / 2f
            for (i in 0 until bars) {
                val x = i * (bw + gap)
                drawRoundRect(
                    color = if (i % 3 == 0) accent else accent.copy(alpha = 0.4f),
                    topLeft = Offset(x, cy - 8f),
                    size = Size(bw, 16f),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
            }
        }
    } else {
        val it = rememberInfiniteTransition(label = "neoWf")
        val phase by it.animateFloat(
            initialValue = 0f,
            targetValue = 2 * PI.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
        Canvas(modifier = Modifier.fillMaxWidth().height(48.dp)) {
            val bars = 36
            val bw = 3.dp.toPx()
            val gap = (size.width - bars * bw) / (bars - 1)
            val cy = size.height / 2f
            for (i in 0 until bars) {
                val norm = i.toFloat() / (bars - 1)
                val envelope = sin(norm * PI.toFloat())
                val amp = when (state) {
                    VoiceState.LISTENING -> (8f + abs(sin(phase + i * 0.4f)) * 20f) * envelope
                    VoiceState.PROCESSING -> (4f + abs(cos(phase * 1.3f + i * 0.6f)) * 12f) * (0.4f + 0.6f * envelope)
                    VoiceState.SPEAKING -> (12f + abs(sin(phase * 1.1f + i * 0.3f)) * 24f) * envelope
                }
                val x = i * (bw + gap)
                drawRoundRect(
                    color = if (i % 3 == 0) accent else accent.copy(alpha = 0.4f),
                    topLeft = Offset(x, cy - amp),
                    size = Size(bw, amp * 2),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
            }
        }
    }
}
