package com.ultron.ai.ui.voice

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.ultron.ai.core.voice.VoicePhase
import com.ultron.ai.ui.theme.ErrorColor
import com.ultron.ai.ui.theme.LocalReduceMotion
import com.ultron.ai.ui.theme.SurfaceContainerHigh
import com.ultron.ai.ui.theme.SurfaceDim
import com.ultron.ai.ui.theme.agentAccent
import com.ultron.ai.ui.theme.agentAccentColor
import com.ultron.ai.ui.theme.agentAccentSoft
import com.ultron.ai.ui.theme.agentAccentState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Procedurally generated "Extinction Core" orb for ULTRON, drawn entirely in
 * Compose [Canvas] with no external image assets. Tinted dynamically by
 * [agentAccentColor(agentName)] and animated per [VoicePhase].
 */
@Composable
fun UltronExtinctionCore(
    modifier: Modifier = Modifier,
    phase: VoicePhase,
    agentName: String = "ULTRON",
    reticleSpeedMultiplier: Float = 1.0f
) {
    val reduceMotion = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "ultron_extinction_core")
    val baseAccent = if (phase == VoicePhase.ERROR) ErrorColor else agentAccent(agentAccentColor(agentName))

    // Slow ominous pulse for LISTENING eye
    val listeningPulse by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "listening_pulse"
    )

    // Rapid targeting reticle spin for PROCESSING, slow drift for LISTENING
    val fastDuration = (1400f / reticleSpeedMultiplier.coerceAtLeast(0.5f)).toInt().coerceAtLeast(450)
    val fastRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = fastDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "reticle_fast_spin"
    )
    val slowRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "reticle_slow_spin"
    )

    // Aggressive mouth grill pulse for SPEAKING
    val grillPulse by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "grill_pulse"
    )

    // Sharp crimson flash for ERROR
    val errorFlash by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 220, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "error_flash"
    )

    val reticleAngle = when {
        reduceMotion -> 0f
        phase == VoicePhase.PROCESSING -> fastRotation
        phase == VoicePhase.LISTENING -> slowRotation
        else -> 0f
    }

    val eyeAlpha = when {
        phase == VoicePhase.ERROR -> 1f
        phase == VoicePhase.LISTENING && !reduceMotion -> listeningPulse
        else -> 0.92f
    }

    val eyeHeightScale = if (phase == VoicePhase.PROCESSING) 0.42f else 1.0f

    val grillAlpha = when {
        phase == VoicePhase.SPEAKING && !reduceMotion -> grillPulse
        phase == VoicePhase.SPEAKING -> 1f
        phase == VoicePhase.ERROR -> errorFlash
        else -> 0.55f
    }

    Canvas(
        modifier = modifier.semantics {
            liveRegion = LiveRegionMode.Polite
        }
    ) {
        val minDim = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        val orbRadius = minDim * 0.36f
        val reticleRadius = minDim * 0.45f

        // 1. Targeting Reticle (dashed persona-colored ring + 4 outward crosshairs)
        rotate(degrees = reticleAngle, pivot = center) {
            val dashLen = (minDim * 0.07f).coerceAtLeast(3f)
            val gapLen = (minDim * 0.05f).coerceAtLeast(2f)
            drawCircle(
                color = if (phase == VoicePhase.PROCESSING) baseAccent.copy(alpha = 0.95f) else agentAccentState(baseAccent),
                radius = reticleRadius,
                center = center,
                style = Stroke(
                    width = (minDim * 0.025f).coerceAtLeast(1.5f),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLen, gapLen), 0f)
                )
            )

            val crosshairInner = reticleRadius * 0.90f
            val crosshairOuter = minDim * 0.495f
            val crosshairStroke = (minDim * 0.028f).coerceAtLeast(1.5f)
            val crosshairColor = baseAccent.copy(alpha = 0.9f)

            drawLine(
                color = crosshairColor,
                start = Offset(center.x, center.y - crosshairInner),
                end = Offset(center.x, center.y - crosshairOuter),
                strokeWidth = crosshairStroke,
                cap = StrokeCap.Square
            )
            drawLine(
                color = crosshairColor,
                start = Offset(center.x, center.y + crosshairInner),
                end = Offset(center.x, center.y + crosshairOuter),
                strokeWidth = crosshairStroke,
                cap = StrokeCap.Square
            )
            drawLine(
                color = crosshairColor,
                start = Offset(center.x - crosshairInner, center.y),
                end = Offset(center.x - crosshairOuter, center.y),
                strokeWidth = crosshairStroke,
                cap = StrokeCap.Square
            )
            drawLine(
                color = crosshairColor,
                start = Offset(center.x + crosshairInner, center.y),
                end = Offset(center.x + crosshairOuter, center.y),
                strokeWidth = crosshairStroke,
                cap = StrokeCap.Square
            )
        }

        // 2. Jagged Faceted Obsidian / Vibranium Orb
        val facetCount = 12
        val orbPath = Path().apply {
            for (i in 0 until facetCount) {
                val angle = (i * 2.0 * PI / facetCount) - (PI / 2.0)
                val jaggedRadius = if (i % 2 == 0) orbRadius else orbRadius * 0.89f
                val x = center.x + (cos(angle) * jaggedRadius).toFloat()
                val y = center.y + (sin(angle) * jaggedRadius).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }

        drawPath(
            path = orbPath,
            brush = Brush.linearGradient(
                colors = listOf(SurfaceContainerHigh, SurfaceDim, Color.Black),
                start = Offset(center.x - orbRadius, center.y - orbRadius),
                end = Offset(center.x + orbRadius, center.y + orbRadius)
            )
        )

        // Subtle metallic edge bevel
        drawPath(
            path = orbPath,
            color = SurfaceContainerHigh.copy(alpha = 0.9f),
            style = Stroke(width = (minDim * 0.02f).coerceAtLeast(1f))
        )

        // 3. The Eye: Outer persona glow + solid core + black vertical slit pupil
        val eyeCenter = Offset(center.x, center.y - orbRadius * 0.14f)
        val eyeWidth = orbRadius * 0.96f
        val eyeHeight = orbRadius * 0.50f * eyeHeightScale
        val glowWidth = eyeWidth * 1.28f
        val glowHeight = eyeHeight * 1.45f

        drawOval(
            color = agentAccentSoft(baseAccent).copy(alpha = 0.35f * eyeAlpha),
            topLeft = Offset(eyeCenter.x - glowWidth / 2f, eyeCenter.y - glowHeight / 2f),
            size = Size(glowWidth, glowHeight)
        )
        drawOval(
            color = baseAccent.copy(alpha = eyeAlpha),
            topLeft = Offset(eyeCenter.x - eyeWidth / 2f, eyeCenter.y - eyeHeight / 2f),
            size = Size(eyeWidth, eyeHeight)
        )

        val pupilWidth = eyeWidth * 0.14f
        val pupilHeight = eyeHeight * 0.86f
        drawOval(
            color = Color.Black,
            topLeft = Offset(eyeCenter.x - pupilWidth / 2f, eyeCenter.y - pupilHeight / 2f),
            size = Size(pupilWidth, pupilHeight)
        )

        // 4. The Mouth Grill: 5 vertical glowing lines below the eye
        val grillCount = 5
        val grillSpacing = orbRadius * 0.20f
        val grillTop = center.y + orbRadius * 0.26f
        val grillBaseHeight = orbRadius * 0.34f
        val grillStroke = (minDim * 0.03f).coerceAtLeast(1.5f)
        val startX = center.x - ((grillCount - 1) * grillSpacing) / 2f

        for (i in 0 until grillCount) {
            val x = startX + i * grillSpacing
            val heightFactor = when (i) {
                0, 4 -> 0.65f
                1, 3 -> 0.85f
                else -> 1.0f
            }
            val barAlpha = if (phase == VoicePhase.SPEAKING && !reduceMotion) {
                if (i % 2 == 0) grillAlpha else (1.25f - grillAlpha).coerceIn(0.25f, 1f)
            } else {
                grillAlpha
            }
            val barH = grillBaseHeight * heightFactor
            drawLine(
                color = baseAccent.copy(alpha = barAlpha),
                start = Offset(x, grillTop),
                end = Offset(x, grillTop + barH),
                strokeWidth = grillStroke,
                cap = StrokeCap.Round
            )
        }

        // 5. ERROR state: entire orb flashes bright ErrorColor
        if (phase == VoicePhase.ERROR) {
            val flash = if (reduceMotion) 0.55f else errorFlash
            drawCircle(
                color = ErrorColor.copy(alpha = flash * 0.45f),
                radius = orbRadius * 1.05f,
                center = center
            )
            drawPath(
                path = orbPath,
                color = ErrorColor.copy(alpha = flash * 0.75f),
                style = Stroke(width = (minDim * 0.04f).coerceAtLeast(2f))
            )
        }
    }
}
