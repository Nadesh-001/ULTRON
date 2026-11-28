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
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultron.ai.ui.components.UltronBottomNavDock
import com.ultron.ai.ui.components.UltronNavTab
import com.ultron.ai.ui.theme.LocalReduceMotion
import com.ultron.ai.ui.theme.OnBackground
import com.ultron.ai.ui.theme.OnSurfaceMuted
import com.ultron.ai.ui.theme.OutlineDim
import com.ultron.ai.ui.theme.OutlineVariant
import com.ultron.ai.ui.theme.SurfaceContainer
import com.ultron.ai.ui.theme.SurfaceLow
import com.ultron.ai.ui.theme.ULTRONTypography
import com.ultron.ai.ui.theme.UltronRed
import com.ultron.ai.ui.theme.UserBubble
import com.ultron.ai.ui.theme.agentAccentGhost
import com.ultron.ai.ui.theme.agentAccentState

enum class UltronAiState(val label: String) {
    IDLE("Idle"),
    LISTENING("Listening"),
    THINKING("Thinking"),
    RESPONDING("Responding")
}

/**
 * ULTRON Home Dashboard — full-bleed radial glow, spinning core mark, 2x2 quick actions.
 */
@Composable
fun UltronHomeDashboard(
    onNavigateToChat: () -> Unit,
    onNavigateToVoice: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigateToVision: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currentState by remember { mutableStateOf(UltronAiState.IDLE) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceLow)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        UltronRed.copy(alpha = 0.07f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.36f),
                    radius = size.width * 0.70f
                ),
                radius = size.width * 0.70f,
                center = Offset(size.width / 2f, size.height * 0.36f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ULTRON",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = OnBackground,
                        letterSpacing = 4.sp
                    )
                    Text(
                        text = "OS 4.2 // ALL SYSTEMS NOMINAL",
                        fontSize = 10.sp,
                        color = OnSurfaceMuted,
                        letterSpacing = 1.5.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceContainer)
                        .border(1.dp, OutlineDim, RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = OnSurfaceMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    UltronIdentityMark(
                        state = currentState,
                        modifier = Modifier.size(130.dp)
                    )
                    Text(
                        text = currentState.label.uppercase(),
                        style = ULTRONTypography.labelMedium,
                        color = if (currentState == UltronAiState.IDLE) OnSurfaceMuted else UltronRed,
                        letterSpacing = 3.sp
                    )
                }
            }

            QuickActionGrid(
                onNavigateToChat = onNavigateToChat,
                onNavigateToVoice = onNavigateToVoice,
                onNavigateToVision = onNavigateToVision,
                onOpenSettings = onOpenSettings,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(8.dp))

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
private fun UltronIdentityMark(
    state: UltronAiState,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current

    val rotSpeed = when (state) {
        UltronAiState.IDLE -> 24_000
        UltronAiState.LISTENING -> 9_000
        UltronAiState.THINKING -> 5_000
        UltronAiState.RESPONDING -> 7_000
    }

    val pulseAlpha by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pa"
    )

    val rotation by rememberInfiniteTransition(label = "ring").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(rotSpeed, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rot"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension / 2f

            drawCircle(
                color = OutlineVariant,
                radius = r * 0.99f,
                style = Stroke(1.dp.toPx())
            )

            rotate(if (reduceMotion) 0f else rotation, pivot = Offset(cx, cy)) {
                drawCircle(
                    color = UltronRed.copy(alpha = if (state == UltronAiState.IDLE) 0.25f else 0.7f),
                    radius = r * 0.78f,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 18f))
                    )
                )
                drawLine(
                    color = UltronRed,
                    start = Offset(cx, cy - r * 0.86f),
                    end = Offset(cx, cy - r * 0.70f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            drawCircle(
                color = UltronRed.copy(alpha = (if (state == UltronAiState.IDLE) 0.06f else 0.14f) * pulseAlpha),
                radius = r * 0.60f
            )
        }

        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            UserBubble,
                            SurfaceContainer
                        )
                    )
                )
                .border(
                    1.dp,
                    if (state == UltronAiState.IDLE) OutlineDim else UltronRed.copy(alpha = 0.6f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(26.dp)) {
                val s = size.width
                drawLine(
                    color = UltronRed,
                    start = Offset(s * 0.2f, s * 0.5f),
                    end = Offset(s * 0.8f, s * 0.5f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = UltronRed,
                    start = Offset(s * 0.5f, s * 0.2f),
                    end = Offset(s * 0.5f, s * 0.8f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private data class QuickAction(
    val label: String,
    val description: String,
    val icon: ImageVector,
    val action: () -> Unit
)

@Composable
private fun QuickActionGrid(
    onNavigateToChat: () -> Unit,
    onNavigateToVoice: () -> Unit,
    onNavigateToVision: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val actions = listOf(
        QuickAction("Chat", "Send a directive", Icons.Outlined.ChatBubbleOutline, onNavigateToChat),
        QuickAction("Voice", "Speak a command", Icons.Outlined.Mic, onNavigateToVoice),
        QuickAction("Vision", "Analyze an image", Icons.Outlined.RemoveRedEye, onNavigateToVision),
        QuickAction("Settings", "Configure ULTRON", Icons.Outlined.Settings, onOpenSettings)
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(0.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        items(actions) { qa -> QuickActionCard(qa) }
    }
}

@Composable
private fun QuickActionCard(qa: QuickAction) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceContainer)
            .border(1.dp, OutlineVariant, RoundedCornerShape(16.dp))
            .clickable(onClick = qa.action)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(agentAccentGhost(UltronRed))
                .border(1.dp, agentAccentState(UltronRed), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = qa.icon,
                contentDescription = null,
                tint = UltronRed,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = qa.label,
                style = ULTRONTypography.labelLarge,
                color = OnBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = qa.description,
                style = ULTRONTypography.bodySmall,
                color = OnSurfaceMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
