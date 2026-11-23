# ULTRON v2.5.0 Token Migration Notes (Android)

## 1. Overview
This document records all architectural and token migrations completed for the ULTRON AI Android client (`ULTRON-mobile-main/`) following the v2.5.0 token specification.

---

## 2. New & Canonical Tokens Introduced
- **5-Step Surface Hierarchy**:
  - `SurfaceDim = Color(0xFF020202)` (Outermost void)
  - `SurfaceLow = Color(0xFF0B0C0F)` (Default root background)
  - `SurfaceContainer = Color(0xFF101216)` (Cards, bubbles, panels)
  - `SurfaceContainerHigh = Color(0xFF181B22)` (Hover, active, floating menus)
  - `SurfaceContainerHighest = Color(0xFF222630)` (Pills, input backgrounds)
- **Contrast Framing Outlines**:
  - `OutlineDim = Color(0xFF3A4150)` (Raised from #2A2F3A to pass ≥3:1 WCAG 1.4.11 non-text UI)
  - `OutlineFocus = Color(0xFF5B6478)` (Keyboard focus ring, ≥3:1 on high surfaces)
  - `OutlineVariant = Color(0xFF1A1D24)` (Decorative hairline only)
- **4-Tier Canonical Accent-Alpha Scale**:
  - `agentAccent(a)`: 100% focal saturation
  - `agentAccentState(a)`: 30% alpha (hazard stripes, refusal stripe, state dots, error ring)
  - `agentAccentSoft(a)`: 20% alpha (chip/badge backgrounds, timeline dots)
  - `agentAccentGhost(a)`: 8% alpha (ambient radials, press halos, message bubble shadow)
  - `GlowRed = agentAccentState(UltronRed)`
- **Radius Tokens (§3A)**:
  - `radius-xs`: `2.dp` (bubble notched corner)
  - `radius-sm`: `8.dp` (chips, badges, small buttons)
  - `radius-md`: `12.dp` (floating menus, cards, HUD controls)
  - `radius-lg`: `16.dp` (message bubbles, sheets)
  - `radius-pill`: `999.dp` (status pills, FAB, command bar)

---

## 3. SurfaceContainerLow Resolution (Flag for Human Review)
- **Prior State**: Ambiguous mapping in legacy declarations (`SurfaceBright = #0B0C0F` vs `SurfaceLow = #0B0C0F`).
- **Resolution**: Deprecated alias mapped to `SurfaceContainerHigh` (`#181B22`) for semantic container contrast correctness on layered sheets and navigation bars.
- **Human Review Flag**: Non-mechanical decision; components relying on `SurfaceContainerLow` should be migrated to explicit `SurfaceContainer` or `SurfaceContainerHigh`.

---

## 4. Key Hex Mappings & Deduplications
1. **`#38BDF8` → `JarvisBlue` (`#3B82F6`)**:
   - Replaced Tailwind `sky-400` leftover in `AddContextPopup.kt` ("Set up" Drive badge) with the canonical JARVIS agent blue accent.
2. **`#16181D` in `AddContextPopup` → `SurfaceContainerHigh` (`#181B22`)**:
   - 2-point shift; visually imperceptible and restores strict 5-step surface hierarchy.
3. **`#8E95A5` → `OnSurfaceMuted` (`#929292`)**:
   - Normalized context popup header and secondary telemetry labels to the canonical muted text token.
4. **`#D0D7DE` in `SecurityDashboard` → `OnSurface` (`#FFFFFF`)**:
   - Normalized hardcoded GitHub-gray audit readout text to standard surface text.
5. **`#050505` and `#2A2F3A` Purge**:
   - Replaced private `UltronObsidian` with `SurfaceLow` and private `UltronOutline` with `OutlineDim`.
6. **`#3B0808` → `UserBubble`**:
   - Normalized bubble and avatar backgrounds in `MessageBubble.kt` and `ChatScreen.kt`.
7. **`#22C55E` → `SuccessGreen`**:
   - Replaced inline hexes in `SettingsScreen.kt`, `ChatScreen.kt`, and `SecurityDashboard.kt`.

---

## 5. Component Radius Standardization
- **`HudControls.kt`**: `ControlShape` updated from `RoundedCornerShape(10.dp)` to `RoundedCornerShape(12.dp)` (`radius-md`).
- **All Chips & Badges**: Normalized from `4.dp` and `6.dp` to `8.dp` (`radius-sm`).
- **Command Input**: Normalized from `26.dp` to `999.dp` (`radius-pill`).

---

## 6. Typography & Font Resources Status
- Standardized `ULTRONTypography` to the exact v2.5.0 density scale (`20sp` down to `9sp`).
- Exported top-level tokens `TitleLargeAccent` (14sp Bold, 1.2sp tracking) and `LabelMicro` (9sp Bold SpaceMono).
- **TODO Markers**:
  - `// TODO(font): add .ttf font files (space_grotesk_regular, space_grotesk_medium, space_grotesk_semibold, space_grotesk_bold, space_mono_regular, space_mono_bold) to app/src/main/res/font/ and wire with Font(R.font.space_grotesk_...)`
  - Fallback block points `SpaceGrotesk` to `FontFamily.SansSerif` and `SpaceMono` to `FontFamily.Monospace` until physical `.ttf` binaries are placed in `res/font`.
- All inline `fontFamily =` declarations across UI screens removed so text inherits from `MaterialTheme.typography`.

---

## 7. Reduced Motion Support (Phase 4)
- **`UltronVoiceAssistantScreen.kt`**:
  - Waveform: renders a static centered bar when `LocalReduceMotion.current` is true instead of the animated sine phase loop.
  - Mic ripple: renders a static base circle with 0.3f alpha ring instead of running `rememberInfiniteTransition`.
- **`VoicePanelCard.kt`**:
  - `ArcReactorView`: updates mood, but passes static `0f` to `view.level()` when `LocalReduceMotion.current` is true.

---

## 8. Verification Results
- `grep -rn "Color(0x" --include=*.kt app/src | grep -v "ui/theme/Color.kt"`: **0 violations**
- `grep -rn "fontFamily =" --include=*.kt app/src | grep -v "ui/theme/Type.kt"`: **0 violations**
- `awk '/^val /{print $2}' Color.kt | sort | uniq -d`: **0 duplicates**
- `grep -rn "RoundedCornerShape(" --include=*.kt app/src | grep -vE "RoundedCornerShape\((2|8|12|16|999)\.dp\)"`: **0 violations**
