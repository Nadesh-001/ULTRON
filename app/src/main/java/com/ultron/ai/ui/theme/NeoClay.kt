package com.ultron.ai.ui.theme

import android.graphics.BlurMaskFilter
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun neoShape(cornerRadius: Dp): RoundedCornerShape = when (cornerRadius) {
    2.dp -> RoundedCornerShape(2.dp)
    8.dp -> RoundedCornerShape(8.dp)
    12.dp -> RoundedCornerShape(12.dp)
    999.dp -> RoundedCornerShape(999.dp)
    else -> RoundedCornerShape(16.dp)
}

/**
 * Draws dual soft shadows (top-left light + bottom-right dark) plus a puffy
 * clay bevel for the NeoClay (Claymorphism + Neomorphism) design system.
 */
fun Modifier.neoExtruded(
    cornerRadius: Dp = 16.dp,
    elevation: Dp = 6.dp,
    containerColor: Color = NeoSurface,
    lightShadowColor: Color = NeoLightShadow.copy(alpha = 0.42f),
    darkShadowColor: Color = NeoDarkShadow.copy(alpha = 0.90f),
    glowColor: Color? = null
): Modifier = this
    .drawBehind {
        val radiusPx = cornerRadius.toPx()
        val elevPx = elevation.toPx()
        val blurPx = (elevPx * 1.8f).coerceAtLeast(1f)

        drawIntoCanvas { canvas ->
            val lightPaint = Paint().apply {
                asFrameworkPaint().apply {
                    isAntiAlias = true
                    color = android.graphics.Color.TRANSPARENT
                    setShadowLayer(blurPx, -elevPx * 0.65f, -elevPx * 0.65f, lightShadowColor.toArgb())
                }
            }
            val darkPaint = Paint().apply {
                asFrameworkPaint().apply {
                    isAntiAlias = true
                    color = android.graphics.Color.TRANSPARENT
                    setShadowLayer(blurPx, elevPx * 0.85f, elevPx * 0.85f, darkShadowColor.toArgb())
                }
            }
            canvas.drawRoundRect(0f, 0f, size.width, size.height, radiusPx, radiusPx, lightPaint)
            canvas.drawRoundRect(0f, 0f, size.width, size.height, radiusPx, radiusPx, darkPaint)

            if (glowColor != null) {
                val glowPaint = Paint().apply {
                    asFrameworkPaint().apply {
                        isAntiAlias = true
                        color = android.graphics.Color.TRANSPARENT
                        maskFilter = BlurMaskFilter(blurPx * 1.4f, BlurMaskFilter.Blur.NORMAL)
                        setShadowLayer(blurPx * 1.4f, 0f, 0f, glowColor.toArgb())
                    }
                }
                canvas.drawRoundRect(0f, 0f, size.width, size.height, radiusPx, radiusPx, glowPaint)
            }
        }
    }
    .clip(neoShape(cornerRadius))
    .background(
        Brush.linearGradient(
            colors = listOf(containerColor, NeoSurfacePressed.copy(alpha = 0.35f).let { containerColor })
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(NeoClayBevel, NeoDarkShadow.copy(alpha = 0.6f))
        ),
        shape = neoShape(cornerRadius)
    )

/**
 * Recessed neomorphic well modifier for inputs, active slots, and progress tracks.
 */
fun Modifier.neoRecessed(
    cornerRadius: Dp = 12.dp,
    containerColor: Color = NeoSurfacePressed
): Modifier = this
    .clip(neoShape(cornerRadius))
    .background(containerColor)
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(NeoDarkShadow.copy(alpha = 0.85f), NeoLightShadow.copy(alpha = 0.35f))
        ),
        shape = neoShape(cornerRadius)
    )

@Composable
fun NeoClayCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    elevation: Dp = 6.dp,
    containerColor: Color = NeoSurface,
    glowColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Column(
        modifier = modifier
            .neoExtruded(
                cornerRadius = cornerRadius,
                elevation = elevation,
                containerColor = containerColor,
                glowColor = glowColor
            )
            .then(clickMod)
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable
fun NeoClayButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val animElev by animateDpAsState(
        targetValue = if (pressed) 2.dp else 6.dp,
        animationSpec = tween(100),
        label = "neoBtnElev"
    )
    val bg = when {
        !enabled -> NeoSurfacePressed
        primary -> UltronRed
        else -> NeoSurfaceElevated
    }
    val fg = if (!enabled) OnSurfaceMuted else OnBackground

    Row(
        modifier = modifier
            .neoExtruded(
                cornerRadius = 12.dp,
                elevation = animElev,
                containerColor = bg,
                glowColor = if (primary && enabled) UltronRedGlow else null
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp).padding(end = 0.dp)
            )
            Box(Modifier.size(6.dp))
        }
        Text(
            text = label,
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun NeoClayIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    tint: Color = OnSurfaceMuted,
    containerColor: Color = NeoSurfaceElevated,
    glowColor: Color? = null,
    shape: Shape = CircleShape
) {
    val corner = if (shape == CircleShape) 999.dp else 12.dp
    Box(
        modifier = modifier
            .size(size)
            .neoExtruded(
                cornerRadius = corner,
                elevation = 5.dp,
                containerColor = containerColor,
                glowColor = glowColor
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.45f)
        )
    }
}

@Composable
fun NeoClayPill(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    accent: Color = UltronRed,
    onClick: (() -> Unit)? = null
) {
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .neoExtruded(
                cornerRadius = 999.dp,
                elevation = if (selected) 3.dp else 4.dp,
                containerColor = if (selected) accent else NeoSurfaceElevated,
                glowColor = if (selected) accent.copy(alpha = 0.35f) else null
            )
            .then(clickMod)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) OnPrimary else OnSurfaceMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.9.sp
        )
    }
}

@Composable
fun NeoClayTopBar(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    navigation: (@Composable () -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (navigation != null) navigation()
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = OnBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = OnSurfaceMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.4.sp
                    )
                }
            }
        }
        if (actions != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                actions()
            }
        }
    }
}
