package com.ultron.ai.ui.dashboard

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultron.ai.ui.components.UltronBottomNavDock
import com.ultron.ai.ui.components.UltronNavTab
import com.ultron.ai.ui.theme.LocalReduceMotion
import com.ultron.ai.ui.theme.NeoBg
import com.ultron.ai.ui.theme.NeoClayCard
import com.ultron.ai.ui.theme.NeoCrimsonBand
import com.ultron.ai.ui.theme.NeoGunmetal
import com.ultron.ai.ui.theme.NeoSurface
import com.ultron.ai.ui.theme.NeoSurfaceElevated
import com.ultron.ai.ui.theme.NeoSurfacePressed
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.UltronRed
import com.ultron.ai.ui.theme.UltronRedGlow
import com.ultron.ai.ui.theme.neoExtruded
import com.ultron.ai.ui.theme.neoRecessed

enum class UltronAiState(val label: String) {
    IDLE("IDLE"),
    ACTIVE("ACTIVE // STANDBY"),
    ANALYZING("ANALYZING"),
    LISTENING("LISTENING")
}

/**
 * ULTRON OS 4.2 — Core Dashboard matching UltronCore.html with 5-layer rotating HUD orb,
 * centered header, claymorphic Chat/Voice/Vision directive cards, and floating bottom dock.
 */
@Composable
fun UltronHomeDashboard(
    onNavigateToChat: () -> Unit,
    onNavigateToVoice: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigateToVision: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val states = UltronAiState.entries
    var statusIndex by remember { mutableIntStateOf(0) }
    val currentState = states[statusIndex]

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NeoBg)
    ) {
        // Subtle ambient dot-matrix grid texture
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 18.dp.toPx()
            val dotColor = OnBackground.copy(alpha = 0.04f)
            var y = step / 2f
            while (y < size.height) {
                var x = step / 2f
                while (x < size.width) {
                    drawCircle(color = dotColor, radius = 0.9.dp.toPx(), center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Centered Top App Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "ULTRON",
                    color = OnBackground,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.5.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "OS 4.2 // ALL SYSTEMS NOMINAL",
                    color = OnSurfaceMuted,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Center Hero 5-Layer Concentric Rotating HUD Orb
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    RotatingHudCoreOrb(
                        onClick = { statusIndex = (statusIndex + 1) % states.size }
                    )
                    Text(
                        text = currentState.label,
                        color = OnSurfaceMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 2.5.sp
                    )
                }
            }

            // 2-Column Top Row (Chat + Voice) + Full-Width Vision Row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    NeoDirectiveCard(
                        title = "Chat",
                        subtitle = "Send a directive",
                        icon = Icons.Outlined.ChatBubbleOutline,
                        onClick = onNavigateToChat,
                        modifier = Modifier.weight(1f)
                    )
                    NeoDirectiveCard(
                        title = "Voice",
                        subtitle = "Speak a command",
                        icon = Icons.Outlined.Mic,
                        onClick = onNavigateToVoice,
                        modifier = Modifier.weight(1f)
                    )
                }

                NeoDirectiveCard(
                    title = "Vision",
                    subtitle = "Analyze an image",
                    icon = Icons.Outlined.RemoveRedEye,
                    onClick = onNavigateToVision,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(10.dp))

            UltronBottomNavDock(
                currentTab = UltronNavTab.CORE,
                onNavigateToHome = {},
                onNavigateToVoice = onNavigateToVoice,
                onNavigateToChat = onNavigateToChat,
                onNavigateToSettings = onOpenSettings
            )
        }
    }
}

@Composable
private fun RotatingHudCoreOrb(onClick: () -> Unit) {
    val reduceMotion = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "ultronCore")

    val cw10s by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(10_000, easing = LinearEasing), RepeatMode.Restart),
        label = "cw10s"
    )
    val ccw14s by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Restart),
        label = "ccw14s"
    )
    val ccw8s by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(8_000, easing = LinearEasing), RepeatMode.Restart),
        label = "ccw8s"
    )
    val cw6s by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6_000, easing = LinearEasing), RepeatMode.Restart),
        label = "cw6s"
    )
    val cw12s by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(12_000, easing = LinearEasing), RepeatMode.Restart),
        label = "cw12s"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(3600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe"
    )

    Box(
        modifier = Modifier
            .size(256.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Soft red radial glow + Layers 1..4
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val c = Offset(cx, cy)
            val s = size.minDimension / 260f

            // Radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        UltronRed.copy(alpha = 0.24f * (if (reduceMotion) 0.9f else breathe)),
                        UltronRed.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = c,
                    radius = size.minDimension * 0.56f
                ),
                radius = size.minDimension * 0.56f,
                center = c
            )

            // Layer 1: Outer stepped crimson rim + vent dots (Clockwise 10s)
            rotate(if (reduceMotion) 0f else cw10s, pivot = c) {
                drawCircle(
                    color = UltronRed.copy(alpha = 0.70f),
                    radius = 122f * s,
                    center = c,
                    style = Stroke(width = 1.5f * s)
                )
                val arcR = 119f * s
                val arcRectTopLeft = Offset(cx - arcR, cy - arcR)
                val arcRectSize = Size(arcR * 2f, arcR * 2f)
                val arcStroke = Stroke(width = 10f * s, cap = StrokeCap.Butt)
                drawArc(UltronRed.copy(alpha = 0.90f), -90f, 70f, false, arcRectTopLeft, arcRectSize, style = arcStroke)
                drawArc(UltronRed.copy(alpha = 0.88f), 20f, 95f, false, arcRectTopLeft, arcRectSize, style = arcStroke)
                drawArc(UltronRed.copy(alpha = 0.85f), 155f, 80f, false, arcRectTopLeft, arcRectSize, style = arcStroke)

                // Vent cutouts
                listOf(212f, 220f, 228f, 236f).forEach { deg ->
                    val rad = Math.toRadians(deg.toDouble())
                    val vx = cx + (119f * s * kotlin.math.cos(rad)).toFloat()
                    val vy = cy + (119f * s * kotlin.math.sin(rad)).toFloat()
                    drawCircle(color = NeoBg, radius = 2.4f * s, center = Offset(vx, vy))
                }
            }

            // Layer 2: Radial tick ring (Counter-Clockwise 14s)
            rotate(if (reduceMotion) 0f else ccw14s, pivot = c) {
                drawCircle(
                    color = UltronRed.copy(alpha = 0.80f),
                    radius = 105f * s,
                    center = c,
                    style = Stroke(
                        width = 7f * s,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f * s, 16.3f * s))
                    )
                )
            }

            // Layer 3: Wide crimson sector band + gunmetal bracket (Counter-Clockwise 8s)
            rotate(if (reduceMotion) 0f else ccw8s, pivot = c) {
                drawCircle(
                    color = NeoCrimsonBand.copy(alpha = 0.72f),
                    radius = 86f * s,
                    center = c,
                    style = Stroke(
                        width = 18f * s,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(310f * s, 240f * s), 20f * s)
                    )
                )
                drawCircle(
                    color = NeoBg.copy(alpha = 0.65f),
                    radius = 86f * s,
                    center = c,
                    style = Stroke(
                        width = 8f * s,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.5f * s, 14f * s))
                    )
                )
                drawCircle(
                    color = NeoGunmetal.copy(alpha = 0.85f),
                    radius = 75f * s,
                    center = c,
                    style = Stroke(
                        width = 5f * s,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(135f * s, 340f * s), -155f * s)
                    )
                )
            }

            // Layer 4: Bright inner neon red ring (Clockwise 6s)
            rotate(if (reduceMotion) 0f else cw6s, pivot = c) {
                drawCircle(
                    color = UltronRed,
                    radius = 67f * s,
                    center = c,
                    style = Stroke(
                        width = 4f * s,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(180f * s, 28f * s, 110f * s, 28f * s, 70f * s, 28f * s)
                        )
                    )
                )
                drawCircle(
                    color = UltronRed.copy(alpha = 0.45f),
                    radius = 58f * s,
                    center = c,
                    style = Stroke(width = 1f * s)
                )
            }
        }

        // Layer 5: Dark Clay Core Center + Concentric Target Rings & Crosshair (Clockwise 12s)
        Box(
            modifier = Modifier
                .size(112.dp)
                .neoExtruded(
                    cornerRadius = 999.dp,
                    elevation = 10.dp,
                    containerColor = NeoSurface,
                    glowColor = UltronRedGlow
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val c = Offset(cx, cy)
                val s = size.minDimension / 112f

                rotate(if (reduceMotion) 0f else cw12s, pivot = c) {
                    drawCircle(NeoGunmetal.copy(alpha = 0.55f), 46f * s, c, style = Stroke(1f * s))
                    drawCircle(NeoGunmetal.copy(alpha = 0.65f), 34f * s, c, style = Stroke(1.2f * s))
                    drawCircle(
                        UltronRed.copy(alpha = 0.40f),
                        22f * s,
                        c,
                        style = Stroke(1f * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * s, 4f * s)))
                    )
                    drawCircle(UltronRed.copy(alpha = 0.70f), 10f * s, c, style = Stroke(1f * s))

                    // Precision crosshair lines
                    drawLine(UltronRed.copy(alpha = 0.55f), Offset(cx, 8f * s), Offset(cx, 104f * s), 1f * s)
                    drawLine(UltronRed.copy(alpha = 0.55f), Offset(8f * s, cy), Offset(104f * s, cy), 1f * s)
                    drawCircle(UltronRed, 2.5f * s, c)
                }
            }
        }
    }
}

@Composable
private fun NeoDirectiveCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NeoClayCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        elevation = 8.dp,
        containerColor = NeoSurface,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .neoRecessed(cornerRadius = 12.dp, containerColor = NeoSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = UltronRed,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = OnBackground,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = OnSurfaceMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
