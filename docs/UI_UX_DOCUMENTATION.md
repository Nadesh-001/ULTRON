# ULTRON AI // Comprehensive UI/UX Design System & Architecture Specification

> **Document Version:** 2.5.0  
> **Target Platforms:** Android (Jetpack Compose 1.7+, Material 3) & Web Preview Suite (`localhost:8080`)  
> **Design Philosophy:** Cyberpunk Tactical HUD meets Clean Modern Productivity  
> **Typography Policy:** Single Unified Typeface (**Space Grotesk**), Compact Density Scale  

---

## 1. Executive Vision & Design Philosophy

The **ULTRON AI** interface represents a fusion of high-precision tactical telemetry and frictionless productivity. Rather than adopting generic, flat dark modes or noisy neon cyberpunk tropes, ULTRON enforces an intentional, disciplined design language:

```
  ┌─────────────────────────────────────────────────────────────┐
  │                 HEAD AI: ULTRON (Core)                      │
  │           #FF3030 Ultron Red // Hexagonal Core              │
  └──────────────────────────────┬──────────────────────────────┘
                                 │
         ┌───────────────────────┼───────────────────────┐
         ▼                       ▼                       ▼
   ┌───────────┐           ┌───────────┐           ┌───────────┐
   │  JARVIS   │           │  FRIDAY   │           │   EDITH   │
   │ Research  │           │ Security  │           │   Data    │
   │  #3B82F6  │           │  #F59E0B  │           │  #22C55E  │
   │ Orbital   │           │  Shield   │           │ 3x3 Grid  │
   └───────────┘           └───────────┘           └───────────┘
```

### Core Design Pillars
1. **Depth Without Heaviness**: Surfaces layer across 5 discrete tonal steps (`#020202` to `#222630`). Borders are crisp 1dp hairlines, complemented by soft ambient colored halos instead of dark drop shadows.
2. **Accent Discipline**: Each agent's signature accent is earned, not sprayed. Accents appear at 100% saturation on only 1–2 focal elements per viewport; all other applications use 30% alpha (`agentAccentState`), 20% alpha (`agentAccentSoft`), or 8% alpha (`agentAccentGhost`).
3. **Micro-Typography & Density**: Text adheres strictly to a compact technical density scale. All screens utilize **Space Grotesk**, eliminating visual fragmentation.
4. **Dynamic Fluid Motion**: Every tappable element responds within 100ms. All animations include a zero-delay static fallback under `LocalReduceMotion`.
5. **Zero Mockup Intrusion**: No artificial device notches or dummy text blocks obscure viewport readouts; sensors and telemetry are live.

---

## 2. Unified Typography System (v2.5.0)

Universal typeface: **Space Grotesk** (400/500/600/700). **Space Mono** reserved for hex counters, memory addresses, timestamps.

| Token | Family | Size (sp/px) | Line Height | Tracking | Weight | Usage |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `displayLarge` | Space Grotesk | 20sp / 20px | 24sp | `-0.5sp` | Bold (700) | Hero headlines. Intentional density deviation from M3 default — do not "correct" upward. |
| `headlineLarge` | Space Grotesk | 18sp / 18px | 22sp | `0.0sp` | SemiBold (600) | Major section headers |
| `headlineMedium`| Space Grotesk | 16sp / 16px | 20sp | `0.1sp` | SemiBold (600) | Card titles, sheet headers |
| `titleLargeAccent`| Space Grotesk| 14sp / 14px | 18sp | `1.2sp` | Bold (700) | Agent role tags (`// RESEARCH`) |
| `bodyMedium` | Space Grotesk | 12sp / 12px | 17sp | `0.15sp` | Regular (400) | Conversational messages, body |
| `bodySmall` | Space Grotesk | 11sp / 11px | 15sp | `0.1sp` | Regular (400) | Metadata, subtitles, tool args |
| `labelLarge` | Space Grotesk | 11sp / 11px | 14sp | `0.8sp` | Bold (700) | Primary buttons, active tabs |
| `labelMedium` | Space Grotesk | 10sp / 10px | 13sp | `0.6sp` | Medium (500) | Telemetry metrics, badges |
| `labelSmall` | Space Grotesk | 10sp / 10px | 13sp | `0.4sp` | Regular (400) | Inline reasoning, refusal text, helper copy |
| `labelMicro` | Space Mono | 9sp / 9px | 12sp | `1.5sp` | Bold (700) | Technical overlines (`TOOL`, `SOURCE`) |

**Tracking logic (documented)**: Overlines `+0.8–1.5sp`; body `+0.1–0.2sp`; negative only for `displayLarge` (`-0.5sp`). The `titleLargeAccent` `1.2sp` at 14sp is deliberate wide-tracking for role tags — keep, but never apply wide tracking to `bodyMedium`.

---

## 3. Color Token System & 5-Step Surface Hierarchy (v2.5.0)

```
[#020202] surface-dim        (underlying void)
   └─ [#0B0C0F] surface-low         (default root background)
       └─ [#101216] surface-container     (cards, message bubbles, tool panels)
           └─ [#181B22] surface-container-high   (hover, active, floating menus)
               └─ [#222630] surface-container-highest (pills, input backgrounds)
```

Five steps. The former surface `#050505` has been merged into `surface-dim` / `surface-low` — they were visually indistinguishable.

```css
/* Base Canvas & Surfaces (5) */
--surface-dim:               #020202;
--surface-low:               #0B0C0F;
--surface-container:         #101216;
--surface-container-high:    #181B22;
--surface-container-highest: #222630;

/* Outlines */
--outline-dim:               #3A4150;   /* raised from #2A2F3A for ≥3:1 non-text UI */
--outline-variant:           #1A1D24;   /* decorative hairline only */
--outline-focus:             #5B6478;   /* keyboard focus ring, ≥3:1 */

/* Text */
--on-surface:                #FFFFFF;
--on-surface-muted:          #929292;
--on-primary:                #050505;

/* Primary Core Accent (ULTRON) */
--ultron-red:                #FF3030;
--ultron-crimson:            #A50000;
--ultron-red-glow:           rgba(255, 48, 48, 0.30);  /* single name; see §3C */

/* Sub-Agent Branded Accents */
--jarvis-blue:               #3B82F6;
--friday-amber:              #F59E0B;
--edith-green:               #22C55E;
```

### Contrast Audit (WCAG 2.x)

| Pair | Ratio | Verdict |
| :--- | :--- | :--- |
| `#929292` on `#101216` | ≈ 5.6:1 | ✔ AA normal text |
| `#929292` on `#050505`→`#0B0C0F` | ≈ 7.0:1 | ✔ AA normal text |
| `#3A4150` on `#101216` | ≈ 3.2:1 | ✔ non-text UI (1.4.11) |
| `#3A4150` on `#181B22` | ≈ 2.4:1 | ✘ — do not use `outline-dim` on high; use `outline-focus` |
| `#F59E0B` on `#101216` | ≈ 6.8:1 | ✔ AA text & graphic |
| `#22C55E` on `#101216` | ≈ 6.1:1 | ✔ AA text & graphic |
| `#2A2F3A` hairline on any surface | ≤ 1.5:1 | ✘ decorative only — always pair with non-color state cue |

> **Rule**: `outline-variant` (`#1A1D24`) is decorative-only; any state-bearing border (focus, error, active) must use `outline-dim`, `outline-focus`, or an agent accent that passes 3:1 on its host surface.

---

### 3A. Radius Tokens

| Token | Value | Usage |
| :--- | :--- | :--- |
| `radius-xs` | 2dp | Bubble notched corner |
| `radius-sm` | 8dp | Chips, badges, small buttons |
| `radius-md` | 12dp | Floating menus, cards |
| `radius-lg` | 16dp | Message bubbles, sheets |
| `radius-pill` | 999dp | Status pills, FAB |

---

### 3B. Elevation Tokens

| Token | Elevation | Surface Pairing |
| :--- | :--- | :--- |
| `elev-0` | 0dp | `surface-dim`, `surface-low` |
| `elev-1` | 2dp | `surface-container` |
| `elev-2` | 4dp | `surface-container-high` |
| `elev-3` | 8dp | Floating menus (`AddContextPopup`) |
| `elev-4` | 12dp | Modals / sheets |

*Elevation is expressed as ambient colored halo + surface step, never a dark drop shadow (per Pillar 1).*

---

### 3C. Accent-Alpha Scale (4 Tiers — Canonical)

| Tier | Alpha | Token | Usage |
| :--- | :--- | :--- | :--- |
| **Focal** | 100% | `agentAccent(accent)` | Max 1–2 per viewport (lint-checked). Agent logo stroke, active agent run border, primary CTA. |
| **State** | 30% | `agentAccentState(accent)` | Hazard stripes, refusal stripe, state dots, error ring. |
| **Soft** | 20% | `agentAccentSoft(accent)` | Chip/badge backgrounds, citation number background. |
| **Ghost** | 8% | `agentAccentGhost(accent)` | Ambient radials, press halos, message bubble shadow. |

`GlowRed` = `agentAccentState(#FF3030)` — one name only (`--ultron-red-glow` is its CSS alias).

#### Component → Tier Mapping
- Agent run border (§5.2): **Focal**
- Hazard stripe (§5.3): **State**
- Refusal status dot (§5.3): **State**
- Citation number badge (§5.4): **Soft**
- Tool timeline dot (§5.4): **Soft** (not bare accent)
- Ambient message halo (§5.2): **Ghost**
- FAB breathing ring: **State**

---

## 4. Multi-Agent Identity & Iconography

To guarantee full accessibility for colorblind users, each agent is distinguishable by **shape**, **tool suite**, and **role** in addition to color:

```
┌───────────┬──────────────┬──────────┬────────────────────────────┬─────────────────────────────┐
│ Agent     │ Primary Role │ Accent   │ Monoline Vector Shape      │ Active Tools                │
├───────────┼──────────────┼──────────┼────────────────────────────┼─────────────────────────────┤
│ ULTRON    │ Router & Core│ #FF3030  │ Concentric Hexagonal Core  │ intent_classifier, orchestr │
│ JARVIS    │ Research     │ #3B82F6  │ Circular Orbital Ring+Dot  │ search_web, extract_sources │
│ FRIDAY    │ Security     │ #F59E0B  │ Angular Shield + Check Cut │ safety_guard, audit_trace   │
│ EDITH     │ Job & Data   │ #22C55E  │ 3x3 Square Node Grid       │ read_cv, search_jobs, match │
└───────────┴──────────────┴──────────┴────────────────────────────┴─────────────────────────────┘
```

### Monoline Logo Technical Specs
- Rendered via native Compose `Canvas` or inline SVG.
- Stroke width: 2dp at 48dp / 72dp; scaled to 1.5dp at 16dp / 24dp via `strokeScale`.
- Behind each logo is a two-layer ambient radial glow (`agentAccentGhost` decaying to transparent).

---

## 5. Core Component Architecture

### 5.1. AddContextPopup (Floating Dropdown Menu)
- **Visual Spec**: Compact floating card (`#16181D`), 1dp border (`#3A4150`), 12dp radius, elevation 8dp (`elev-3`).
- **Vertical Structure**:
  1. Header: `Add Context` (12sp, `#8E95A5`, Medium)
  2. Hairline divider: 1dp (`#222630`)
  3. `📎 Files` — triggers native OS file picker
  4. `📁 Folder` — triggers directory picker (`webkitdirectory`)
  5. `@ Mentions` — fast-inserts agent handles (`@JARVIS`, `@FRIDAY`, `@EDITH`)
  6. `📝 Actions` — triggers system automation commands
  7. `🌐 Browser` — opens live URL analysis context input
  8. `⏣ Drive` — displays blue `Set up` badge for Google Workspace OAuth

### 5.2. MessageBubble & Chat Architecture
- **User Bubble**: Aligned right, `#181B22`, border `#3A4150`, 16dp radius with 2dp corner on bottom-right (`radius-xs`).
- **Agent Bubble**: Aligned left, `#101216`, 16dp radius with 2dp corner on top-left.
- **Agent Run Border**: 2dp left accent border appears **only on the first message in a run** from that agent (Focal tier).
- **Ambient Halo**: Soft colored shadow using Compose ambient colored shadow (`agentAccentGhost` — Ghost tier).
- **File Badge**: Displays paperclip icon, filename, and file size in KB with 1-click preview.

### 5.3. RefusalCard (FRIDAY Security Trigger)
- **Hazard Tape Left Stripe**: 4dp canvas-drawn hatched column (45° diagonal lines in `#F59E0B` at 30% alpha — State tier).
- **Header**: Shield vector + `BLOCKED BY FRIDAY` + 1800ms pulsing amber status dot (State tier).
- **Reasoning**: Italicized `Reason:` prefix in `labelSmall` amber text.

### 5.4. CitationsSection & ToolAccordion
- **Citations**: Numbered 16dp circular badges (`1`, `2`, `3`) with `agentAccentSoft` background (Soft tier); expanded rows with URL, domain, and trailing `open_in_new` 14dp icon.
- **Tool Timeline**: Vertical 1dp line in `outlineVariant` running through tool steps; each tool invocation is a 4dp accent dot in Soft tier (`agentAccentSoft`) with tool name in Space Mono.

---

## 6. Screen Specifications & Flow

```mermaid
flowchart TD
    Index["Preview Suite Shell (localhost:8080)"] --> Core["Core HUD (core.html)"]
    Index --> Agents["Sub-Agents Matrix (agents.html)"]
    Index --> Chat["Neural Chat (chat.html)"]
    Index --> Voice["Voice Assistant (voice.html)"]
    Index --> Settings["Systems Settings (settings.html)"]
    Index --> Vision["Vision AI (vision.html)"]
    Index --> Control["Control Center (control_center.html)"]

    Core -->|"Tune Button"| Settings
    Core -->|"Telemetry Card"| Agents
    Agents -->|"Engage Agent"| Chat
    Chat -->|"Attach/Context"| AddContext["Add Context Menu"]
    Control -->|"Tabs"| CCTabs["Overview | Usage | Models | Health"]
```

### Screen Inventory
1. **Core HUD (`core.html` / `HomeScreen.kt`)**: Central dynamic Arc Reactor orb with real-time particle matrix, 4 AI states (standby/listening/thinking/speaking), 2x2 telemetry grid, and Sub-Agents status card.
2. **Sub-Agents Matrix (`agents.html` / `AgentDetailSheet.kt`)**: Showcase for JARVIS, FRIDAY, and EDITH with interactive cards, capability chips, and sliding detail sheet.
3. **Neural Chat (`chat.html` / `ChatScreen.kt`)**: Real-time thread with Sub-Agent dispatch strip, paperclip file picker, vertical Add Context menu, and live Markdown citation renderer.
4. **Voice Assistant (`voice.html` / `InAppVoiceLayer.kt`)**: Dual mode (`VOICE TO VOICE` with Web Speech synthesis vs `VOICE TO TEXT` dictation), kinetic audio waveform canvas driven by live `AudioContext`.
5. **Vision AI (`vision.html` / `VisionCamera.kt`)**: Defensive ML scanner with camera facing flip (`scaleX(-1)`), flash toggle, and mode strip (Object, OCR, Translate, Math).
6. **Systems Settings (`settings.html` / `SettingsScreen.kt`)**: Sectioned lists with micro-overlines, M3 switch toggles, Gmail Workspace OAuth, and mic voice calibration.
7. **Control Center (`control_center.html` / `AIControlCenter.kt`)**: 4-tab dashboard (Overview, Usage, Models, Health) with Groq API connection telemetry and RPM/TPM rate meters.

---

## 7. Motion & Accessibility Inventory

| Interaction | Trigger | Animation Spec | Reduced-Motion Fallback |
| :--- | :--- | :--- | :--- |
| **Radar Scan Line** | Continuous | 4.2s sweep, ease-in-out, 800ms pause | Static 1dp line at 50% height, 20% alpha |
| **Audio Waveform** | Mic input | 60fps Web Audio API analyser | Static center standby bar |
| **Agent Logo Pulse** | Agent loading | 1800ms breathing loop, scale 1.0f–1.15f | Fixed 1.0f scale, static 20% glow |
| **Card Press** | Touch/Click | 150ms `animateFloatAsState` (0.98 scale) | Static 1dp accent border change |
| **Add Context Menu** | `+` click | 200ms `fadeIn + expandVertically` | Immediate render without transition |
| **Error Shake** | Error state | Keyframes: 0 → -6 → 6 → -4 → 4 → 0 dp (320ms) | Static red outline |

### Global Motion & State Rules
1. **Triple State Guarantee**: Every async surface has `loading → success → error` triple; error always offers retry + Settings/deep-link where relevant.
2. **List Integrity**: Every list has an empty state with a primary action (never a blank box).
3. **Reduced-Motion Enforcement**: Reduced-motion is a single boolean (`LocalReduceMotion` / `prefers-reduced-motion`); all animation specs must declare a static equivalent, and static equivalents must still convey state (not just freeze the frame).
4. **Overflow Discipline**: Lists `>5` collapse with explicit `+N more`; text `>12 lines` collapses with `show more`; filenames ellipsize mid-string (`filename...ext`).

---

## 8. Verification & Maintenance

- **Live Preview URL**: `http://localhost:8080/`
- **Server Script**: `preview/server.ps1` (Windows) / `preview/server.sh` (Linux/macOS)
- **Android Repository**: `ULTRON-mobile-main/`
- **Git Branch**: `main` (clean, synchronized with `origin/main`)
- **Release Version**: `v0.21.0`

---

## 9. Platform Parity Matrix (v2.5.0)

| Component / Screen | Android | Web Preview | Shared Spec |
| :--- | :--- | :--- | :--- |
| **Core HUD orb + particles** | Compose Canvas | Canvas/WebGL | State model §9.1 shared |
| **Sub-Agents Matrix** | `AgentDetailSheet.kt` | `agents.html` | Data shape shared |
| **Neural Chat thread** | `ChatScreen.kt` | `chat.html` | Markdown renderer shared spec |
| **File attach** | Native SAF picker | `<input webkitdirectory>` + drag-drop | Different — see §9.2 |
| **Drive OAuth** | Native OAuth (stub v0.21) | Set up badge → Google OAuth web flow | Different — see §9.3 |
| **Voice dual-mode** | `InAppVoiceLayer.kt` (`SpeechRecognizer`) | Web Speech API | State machine shared |
| **Vision AI scanner** | CameraX | `getUserMedia` | Mode strip shared |
| **Settings toggles** | M3 Switch | Custom toggle | Visual parity required |
| **Control Center tabs** | Compose | HTML tabs | Tab enum shared |
| **Reduced-motion** | `LocalReduceMotion` | `prefers-reduced-motion` | Both map to one flag |

### 9.1. AI State Model (Shared, Must Be Static-Renderable)

| State | Icon | Color | Text Label | Reduced-Motion Fallback |
| :--- | :--- | :--- | :--- | :--- |
| **Standby** | hex core, dim | `--on-surface-muted` | `STANDBY` | same |
| **Listening** | hex core + ring | `--ultron-red` 30% | `LISTENING` | static ring, no pulse |
| **Thinking** | hex core, rotating ghost | `--ultron-red` 8% | `THINKING` | static dot-in-ring |
| **Speaking** | hex core + wave | `--ultron-red` | `SPEAKING` | static 3-bar icon |

### 9.2. File Attach Behavior

| Category | Android | Web |
| :--- | :--- | :--- |
| **Files** | SAF `OpenDocument` (multi-select) | `<input type="file" multiple>` |
| **Folder** | SAF `OpenDocumentTree` | `webkitdirectory` |
| **Drag-drop** | n/a (note in UI) | Supported |
| **Size Cap** | 25 MB/file (UI-validated) | 25 MB/file |
| **Unsupported Fallback**| Folder picker hidden on API<21 | `webkitdirectory` absent in Firefox → fall back to multi-file picker |

### 9.3. Drive OAuth

| Scope | Android | Web |
| :--- | :--- | :--- |
| **v0.21 Status** | Stub: Set up badge, toast "coming in v0.22" | Live web OAuth |
| **Token Storage** | Keystore (planned) | `httpOnly` cookie (planned) |
| **OAuth Scope** | `drive.file` | `drive.file` |

### 9.4. Preview Tooling
`preview/server.ps1` is Windows-optimized. For Linux/macOS environments, use `python3 -m http.server 8080 --directory preview` or execute `preview/server.sh`.

---

## 10. State Matrix (Per Screen / Component)

> **Legend:** ✔ specified · ✘ missing / addressed · → fix note

| Screen / Component | Empty State | Loading State | Error State | Overflow Behavior | Reduced-Motion Fallback |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Core HUD** | ✘ → "No telemetry — check API key" with Settings link | ✔ skeleton grid | ✔ error shake + retry | n/a | ✔ static states (§9.1) |
| **Sub-Agents Matrix** | ✘ → "Agents offline" card, retry | ✔ skeleton cards | ✔ amber card | n/a | ✘ → static logo, no pulse |
| **Neural Chat Thread**| ✘ → "Start a thread" empty state + 3 suggestion chips | ✔ typing indicator (static under RM) | ✔ failed-message bubble + retry | ✔ virtualized list; long message collapses at 12 lines + "show more" | ✔ typing indicator → static "…" |
| **Citations** | ✘ → hide section entirely if 0 | ✘ → skeleton 2 rows | ✘ → "Sources unavailable" muted row | ✘ → show 3, +N more expands | ✔ no expand animation, instant |
| **Tool Timeline** | ✘ → hide if no tools | ✔ running step = pulsing dot (static under RM) | ✘ → failed step = amber/red dot + retry inline | ✘ → collapse >5 steps, expand | ✔ pulse → static dot |
| **RefusalCard** | n/a (only on refusal) | n/a | ✔ is the error state | ✔ long reason scrolls, max 6 lines + expand | ✔ pulse dot → static dot |
| **AddContextPopup** | n/a | n/a | ✘ → picker cancel = silent; picker fail = inline toast | ✘ → scroll if >8 items | ✔ no fade/expand, instant |
| **Voice Assistant** | ✔ "Tap to speak" | ✔ listening waveform | ✔ mic-permission denied card + Settings link | n/a | ✔ waveform → static bar |
| **Vision AI** | ✔ "Point camera at subject" | ✔ scanning overlay | ✔ "Camera unavailable" + retry | n/a | ✔ scan → static crosshair |
| **Settings** | n/a | ✘ → skeleton toggles while loading prefs | ✘ → save-fail inline error | ✔ long sections scroll | ✔ switch anim → instant |
| **Control Center** | ✘ → "Connect Groq API" CTA per tab | ✔ skeleton meters | ✔ per-tab error banner + retry | ✔ RPM/TPM meters clamp with + suffix | ✔ meters animate → static bar |
| **File Badge** | n/a | ✘ → upload progress ring | ✘ → red ring + retry | ✘ → long filename ellipsis mid-string | ✔ progress ring → static % |
