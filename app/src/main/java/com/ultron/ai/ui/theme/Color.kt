package com.ultron.ai.ui.theme

import androidx.compose.ui.graphics.Color

// --- NeoClay (Claymorphism + Neomorphism) Core Palette ---
val NeoBg = Color(0xFF0A0A0A)                  // Void black canvas
val NeoSurface = Color(0xFF161619)             // Tactile 3D clay surface
val NeoSurfaceElevated = Color(0xFF1E1E22)     // Raised clay cards & buttons
val NeoSurfacePressed = Color(0xFF121214)      // Recessed / inset neomorphic wells
val NeoLightShadow = Color(0xFF28282C)         // Top-left soft highlight / outline
val NeoDarkShadow = Color(0xFF040405)          // Bottom-right deep drop shadow
val NeoClayBevel = Color(0x18FFFFFF)           // Soft puffy clay top-left rim bevel
val NeoGunmetal = Color(0xFF787776)            // Gunmetal mechanical bracket arc
val NeoCrimsonBand = Color(0xFFB01018)         // Wide crimson sector band

// --- Surface Hierarchy Aliases ---
val SurfaceDim = NeoDarkShadow
val SurfaceLow = NeoBg
val SurfaceContainer = NeoSurface
val SurfaceContainerHigh = NeoSurfaceElevated
val SurfaceContainerHighest = NeoSurfacePressed

@Deprecated("Use SurfaceLow", ReplaceWith("SurfaceLow"))
val BackgroundDark = SurfaceLow
@Deprecated("Use SurfaceContainer", ReplaceWith("SurfaceContainer"))
val SurfaceDark = SurfaceContainer
@Deprecated("Use SurfaceContainerHigh", ReplaceWith("SurfaceContainerHigh"))
val SurfaceContainerLow = SurfaceContainerHigh
@Deprecated("Use SurfaceContainerHigh", ReplaceWith("SurfaceContainerHigh"))
val SurfaceVariant = SurfaceContainerHigh
@Deprecated("Use SurfaceLow", ReplaceWith("SurfaceLow"))
val Surface = SurfaceLow

// --- Outlines ---
val OutlineDim = NeoLightShadow
val Outline = OutlineDim
val OutlineVariant = NeoLightShadow
val OutlineFocus = Color(0xFF4F5870)

// --- Text ---
val OnBackground = Color(0xFFF3F5FA)
val OnSurface = Color(0xFFF3F5FA)
val OnSurfaceMuted = Color(0xFF8E95A8)
val OnPrimary = Color(0xFFFFFFFF)
val ErrorColor = Color(0xFFFF2A2A)

// --- Accents (Sharp ULTRON Red #FF2A2A) ---
val UltronRed = Color(0xFFFF2A2A)
val UltronRedGlow = Color(0x55FF2A2A)
val CrimsonRed = Color(0xFFA80D0D)
val UltronRedHot = Color(0xFFFFD6D6)
val ArcAmber = Color(0xFFF59E0B)
val SuccessGreen = Color(0xFF22C55E)
val JarvisBlue = Color(0xFF3B82F6)
val FridayAmber = Color(0xFFF59E0B)
val EdithGreen = Color(0xFF22C55E)

// --- 4-Tier Accent-Alpha Scale ---
fun agentAccent(a: Color) = a
fun agentAccentState(a: Color) = a.copy(alpha = 0.34f)
fun agentAccentSoft(a: Color) = a.copy(alpha = 0.20f)
fun agentAccentGhost(a: Color) = a.copy(alpha = 0.10f)

val GlowRed = agentAccentState(UltronRed)

fun agentAccentColor(agentName: String): Color = when (agentName.uppercase()) {
    "JARVIS" -> JarvisBlue
    "FRIDAY" -> FridayAmber
    "EDITH" -> EdithGreen
    else -> UltronRed
}

// --- Chat ---
val UserBubble = Color(0xFF2B1015)
val AssistantBubble = NeoSurfaceElevated

// --- Legacy aliases ---
val ArcCyan = UltronRed
val ArcCyanDim = CrimsonRed
val ArcCyanHot = UltronRedHot
val Crimson = CrimsonRed
val MetallicGrey = OnSurfaceMuted
val RouterGrey = OnSurfaceMuted
val PrimaryDark = UltronRed
val PrimaryVariant = UltronRedHot
val SecondaryDark = ArcAmber
