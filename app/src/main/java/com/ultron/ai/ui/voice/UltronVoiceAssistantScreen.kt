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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.OutlineDim
import com.ultron.ai.ui.theme.OutlineVariant
import com.ultron.ai.ui.theme.SurfaceContainer
import com.ultron.ai.ui.theme.SurfaceContainerHigh
import com.ultron.ai.ui.theme.SurfaceLow
import com.ultron.ai.ui.theme.agentAccentColor
import com.ultron.ai.ui.theme.agentAccentGhost
import com.ultron.ai.ui.theme.agentAccentState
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
        badge = "LISTENING STATE",
        freq = "48.0 KHZ // LIVE",
        response = "\"At your service. All systems operational.\"",
        icon = Icons.Filled.Mic,
        hint = "TAP ORB TO SPEAK"
    ),
    PROCESSING(
        label = "PROCESSING",
        badge = "PROCESSING STATE",
        freq = "NEURAL SYNC // 14MS",
        response = "Analyzing directive and routing telemetry...",
        icon = Icons.Filled.Memory,
        hint = "SYNTHESIZING RESPONSE..."
    ),
    SPEAKING(
        label = "SPEAKING",
        badge = "SPEAKING STATE",
        freq = "VOCAL OUT // ACTIVE",
        response = "\"At your service. All systems operational.\"",
        icon = Icons.Filled.VolumeUp,
        hint = "TAP ORB TO INTERRUPT"
    )
}

/**
 * Immersive full-screen ULTRON Voice UI.
 * Includes Subagent selector (ULTRON / JARVIS / FRIDAY / EDITH), Extinction Core orb,
 * acoustic waveform, Voice Calibration shortcut, and shared UltronBottomNavDock.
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
            .background(SurfaceLow)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.40f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width / 2f, size.height * 0.40f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ── Top status strip + Voice Calibration shortcut ─────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = "${uiState.activeAgent} VOICE",
                        color = OnBackground,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SurfaceContainer)
                        .border(1.dp, OutlineDim, RoundedCornerShape(999.dp))
                        .clickable(onClick = onOpenSettings)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "Voice Calibration",
                        tint = accent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "CALIBRATE",
                        color = OnBackground,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // ── Subagent selector + live routing status ───────────────────
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AgentPicker(
                    selectedAgent = uiState.activeAgent,
                    onSelectAgent = viewModel::onSelectAgent
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SurfaceContainer)
                        .border(1.dp, agentAccentState(accent), RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = "${currentState.badge} // ${uiState.subagentStatus}",
                        color = OnBackground,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
            }

            // ── Central Extinction Core orb ───────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                VoiceOrb(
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

            // ── Waveform ──────────────────────────────────────────────────
            VoiceAcousticWaveform(
                state = currentState,
                accent = accent,
                reduceMotion = reduceMotion,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceContainer)
                    .border(1.dp, OutlineVariant, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            )

            Spacer(Modifier.height(10.dp))

            // ── Transcript + response ─────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (uiState.transcript.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceContainer)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "YOU",
                            color = OnSurfaceMuted,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = uiState.transcript,
                            color = OnBackground,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }

                if (uiState.response.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(agentAccentGhost(accent))
                            .border(1.dp, agentAccentState(accent), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = uiState.activeAgent,
                            color = accent,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = uiState.response,
                            color = OnBackground,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // ── Hint text ─────────────────────────────────────────────────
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

            // ── Bottom nav (shared, no duplicate) ─────────────────────────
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
private fun VoiceOrb(
    phase: VoicePhase,
    agentName: String,
    accent: Color,
    reticleSpeedMultiplier: Float,
    reduceMotion: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb")
    val ripple1 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "r1"
    )
    val ripple1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "r1a"
    )
    val ripple2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, 400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "r2"
    )
    val ripple2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, 400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "r2a"
    )

    val orbSize = 116.dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(210.dp)
    ) {
        if (!reduceMotion) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val base = orbSize.toPx() / 2f

                drawCircle(
                    color = accent.copy(alpha = ripple1Alpha),
                    radius = base * ripple1,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(
                    color = accent.copy(alpha = ripple2Alpha),
                    radius = base * ripple2,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }

        Box(
            modifier = Modifier
                .size(orbSize)
                .clip(CircleShape)
                .background(SurfaceContainerHigh)
                .border(1.5.dp, agentAccentState(accent), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            UltronExtinctionCore(
                modifier = Modifier.size(96.dp),
                phase = phase,
                agentName = agentName,
                reticleSpeedMultiplier = reticleSpeedMultiplier
            )
        }
    }
}

@Composable
private fun VoiceAcousticWaveform(
    state: VoiceState,
    accent: Color,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "ACOUSTIC MATRIX",
                color = OnSurfaceMuted,
                fontSize = 9.sp,
                letterSpacing = 1.5.sp
            )
            Text(
                text = state.freq,
                color = accent,
                fontSize = 9.sp,
                letterSpacing = 1.sp
            )
        }

        if (reduceMotion) {
            Canvas(modifier = Modifier.fillMaxWidth().height(52.dp)) {
                val bars = 40
                val bw = 3.dp.toPx()
                val gap = (size.width - bars * bw) / (bars - 1)
                val cy = size.height / 2f
                for (i in 0 until bars) {
                    val x = i * (bw + gap)
                    drawRoundRect(
                        color = if (i % 3 == 0) accent else accent.copy(alpha = 0.45f),
                        topLeft = Offset(x, cy - 10f),
                        size = Size(bw, 20f),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                }
            }
        } else {
            val it = rememberInfiniteTransition(label = "wf")
            val phase by it.animateFloat(
                initialValue = 0f,
                targetValue = 2 * PI.toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "phase"
            )
            Canvas(modifier = Modifier.fillMaxWidth().height(52.dp)) {
                val bars = 40
                val bw = 3.dp.toPx()
                val gap = (size.width - bars * bw) / (bars - 1)
                val cy = size.height / 2f
                for (i in 0 until bars) {
                    val norm = i.toFloat() / (bars - 1)
                    val envelope = sin(norm * PI.toFloat())
                    val amp = when (state) {
                        VoiceState.LISTENING -> (10f + abs(sin(phase + i * 0.4f)) * 22f) * envelope
                        VoiceState.PROCESSING -> (5f + abs(cos(phase * 1.3f + i * 0.6f)) * 14f) * (0.4f + 0.6f * envelope)
                        VoiceState.SPEAKING -> (14f + abs(sin(phase * 1.1f + i * 0.3f)) * 26f) * envelope
                    }
                    val x = i * (bw + gap)
                    drawRoundRect(
                        color = if (i % 3 == 0) accent else accent.copy(alpha = 0.45f),
                        topLeft = Offset(x, cy - amp),
                        size = Size(bw, amp * 2),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                }
            }
        }
    }
}
