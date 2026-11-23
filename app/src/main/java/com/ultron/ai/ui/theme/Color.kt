package com.ultron.ai.ui.theme

import androidx.compose.ui.graphics.Color

// --- 5-Step Surface Hierarchy (v2.5.0) ---
val SurfaceDim = Color(0xFF020202)              // Outermost void
val SurfaceLow = Color(0xFF0B0C0F)              // Default root background
val SurfaceContainer = Color(0xFF101216)        // Cards, bubbles, panels
val SurfaceContainerHigh = Color(0xFF181B22)    // Hover, active, floating menus
val SurfaceContainerHighest = Color(0xFF222630) // Pills, input backgrounds

// --- Aliases (temporary, documented) ---
@Deprecated("Use SurfaceLow", ReplaceWith("SurfaceLow"))
val BackgroundDark = SurfaceLow
@Deprecated("Use SurfaceContainer", ReplaceWith("SurfaceContainer"))
val SurfaceDark = SurfaceContainer
@Deprecated("Use SurfaceContainerHigh", ReplaceWith("SurfaceContainerHigh"))
val SurfaceContainerLow = SurfaceContainerHigh  // NOTE: see MIGRATION_NOTES §2
@Deprecated("Use SurfaceContainerHigh", ReplaceWith("SurfaceContainerHigh"))
val SurfaceVariant = SurfaceContainerHigh
@Deprecated("Use SurfaceLow", ReplaceWith("SurfaceLow"))
val Surface = SurfaceLow                        // legacy alias, keep for compile

// --- Outlines ---
val OutlineDim = Color(0xFF3A4150)              // ≥3:1 WCAG 1.4.11 non-text UI
val Outline = OutlineDim
val OutlineVariant = Color(0xFF1A1D24)          // Decorative hairline ONLY
val OutlineFocus = Color(0xFF5B6478)            // Keyboard focus ring

// --- Text ---
val OnBackground = Color(0xFFFFFFFF)
val OnSurface = Color(0xFFFFFFFF)
val OnSurfaceMuted = Color(0xFF929292)
val OnPrimary = Color(0xFF050505)
val ErrorColor = Color(0xFFFF3030)

// --- Accents ---
val UltronRed = Color(0xFFFF3030)
val CrimsonRed = Color(0xFFA50000)
val UltronRedHot = Color(0xFFFFDAD6)
val ArcAmber = Color(0xFFF59E0B)
val SuccessGreen = Color(0xFF22C55E)
val JarvisBlue = Color(0xFF3B82F6)
val FridayAmber = Color(0xFFF59E0B)
val EdithGreen = Color(0xFF22C55E)

// --- 4-Tier Accent-Alpha Scale (canonical) ---
fun agentAccent(a: Color) = a
fun agentAccentState(a: Color) = a.copy(alpha = 0.30f)
fun agentAccentSoft(a: Color) = a.copy(alpha = 0.20f)
fun agentAccentGhost(a: Color) = a.copy(alpha = 0.08f)

val GlowRed = agentAccentState(UltronRed)

fun agentAccentColor(agentName: String): Color = when (agentName.uppercase()) {
    "JARVIS" -> JarvisBlue
    "FRIDAY" -> FridayAmber
    "EDITH" -> EdithGreen
    else -> UltronRed
}

// --- Chat ---
val UserBubble = Color(0xFF3B0808)
val AssistantBubble = Color(0xFF101216)

// --- Legacy aliases (keep until Phase 5) ---
val ArcCyan = UltronRed
val ArcCyanDim = CrimsonRed
val ArcCyanHot = UltronRedHot
val Crimson = CrimsonRed
val MetallicGrey = OnSurfaceMuted
val RouterGrey = Color(0xFF929292)
val PrimaryDark = UltronRed
val PrimaryVariant = UltronRedHot
val SecondaryDark = ArcAmber
