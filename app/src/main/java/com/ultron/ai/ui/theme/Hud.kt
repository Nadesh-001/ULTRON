package com.ultron.ai.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val HudLabelStyle = ULTRONTypography.labelMedium.copy(letterSpacing = 1.2.sp)
val HudBrandStyle = ULTRONTypography.headlineMedium.copy(letterSpacing = 3.sp)

@Composable
fun HudLabel(text: String, modifier: Modifier = Modifier, color: Color = OnSurfaceMuted) {
    Text(text = text.uppercase(), style = HudLabelStyle, color = color, modifier = modifier)
}

@Composable
fun HudBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NeoBg, NeoDarkShadow)))
    ) {
        content()
    }
}

@Composable
fun HudPanel(
    title: String? = null,
    index: Int? = null,
    accent: Color = UltronRed,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    NeoClayCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        elevation = 6.dp,
        containerColor = NeoSurface,
        contentPadding = PaddingValues(16.dp)
    ) {
        if (title != null) {
            val prefix = if (index != null) "%02d // ".format(index) else ""
            Text(
                text = "$prefix${title.uppercase()}",
                style = HudLabelStyle,
                color = accent
            )
        }
        content()
    }
}

fun Modifier.hudFrame(accent: Color = OutlineVariant): Modifier =
    this.neoRecessed(cornerRadius = 16.dp, containerColor = NeoSurfacePressed)

@Composable
fun rememberReducedMotion(): Boolean = LocalReduceMotion.current
