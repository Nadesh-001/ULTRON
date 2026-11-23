# ULTRON AI // Comprehensive UI/UX Design System & Architecture Specification

> **Document Version:** 2.4.0  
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
1. **Depth Without Heaviness**: Surfaces layer across 5 discrete tonal steps. Borders are crisp 1dp hairlines (`#2A2F3A`), complemented by soft ambient colored halos instead of dark drop shadows.
2. **Accent Discipline**: Each agent's signature accent is earned, not sprayed. Accents appear at 100% saturation on only 1–2 focal elements per viewport; all other applications use 20% alpha (`agentAccentSoft`) or 8% alpha (`agentAccentGhost`).
3. **Micro-Typography & Density**: Text adheres strictly to a compact technical density scale. All screens utilize **Space Grotesk**, eliminating visual fragmentation.
4. **Dynamic Fluid Motion**: Every tappable element responds within 100ms. All animations include a zero-delay static fallback under `LocalReduceMotion`.
5. **Zero Mockup Intrusion**: No artificial device notches or dummy text blocks obscure viewport readouts; sensors and telemetry are live.

---

## 2. Unified Typography System

To resolve multi-font fragmentation, all UI modules across both the Android application and the Web Preview Suite standardize on **Space Grotesk** as the universal primary typeface.

### Typeface Role
- **Universal Typeface**: `Space Grotesk` (Weights: 400 Regular, 500 Medium, 600 SemiBold, 700 Bold)
- **Code & Monospace Overlines**: `Space Mono` / `FontFamily.Monospace` (Reserved strictly for hex counters, memory addresses, and timestamps)

### Compact Density Scale

| Token Name | Font Family | Size (sp/px) | Line Height | Letter Spacing | Weight | Usage |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `displayLarge` | Space Grotesk | **20sp / 20px** | 24sp | `-0.5sp` | Bold (700) | Main Hero Headlines |
| `headlineLarge` | Space Grotesk | **18sp / 18px** | 22sp | `0.0sp` | SemiBold (600) | Major Section Headers |
| `headlineMedium`| Space Grotesk | **16sp / 16px** | 20sp | `0.1sp` | SemiBold (600) | Card Titles, Sheet Headers |
| `titleLargeAccent`| Space Grotesk| **14sp / 14px** | 18sp | `1.2sp` | Bold (700) | Agent Role Tags (`// RESEARCH`) |
| `bodyMedium` | Space Grotesk | **12sp / 12px** | 17sp | `0.15sp` | Regular (400) | Conversational Messages, Body Text |
| `bodySmall` | Space Grotesk | **11sp / 11px** | 15sp | `0.1sp` | Regular (400) | Metadata, Subtitles, Tool Args |
| `labelLarge` | Space Grotesk | **11sp / 11px** | 14sp | `0.8sp` | Bold (700) | Primary Buttons, Active Tabs |
| `labelMedium` | Space Grotesk | **10sp / 10px** | 13sp | `0.6sp` | Medium (500) | Telemetry Metrics, Badges |
| `labelMicro` | Space Mono | **9sp / 9px** | 12sp | `1.5sp` | Bold (700) | Technical Overlines (`TOOL`, `SOURCE`) |

---

## 3. Color Token System & 5-Step Surface Hierarchy

The surface scale avoids flat black surfaces by utilizing a 5-step metallic gunmetal palette:

```
[#020202] SurfaceDim (Underlying void)
   └─ [#050505] Surface (Default root background)
       └─ [#0B0C0F] SurfaceBright / ContainerLow (Headers & Navigation docks)
           └─ [#101216] SurfaceContainer (Cards, Message bubbles, Tool panels)
               └─ [#181B22] SurfaceContainerHigh (Hover, Active states, Floating menus)
                   └─ [#222630] SurfaceContainerHighest (Pills, Input backgrounds)
```

### Color Palette Reference

```
/* Base Canvas & Surfaces */
--surface-dim:               #020202;
--surface:                   #050505;
--surface-container-low:     #0B0C0F;
--surface-container:         #101216;
--surface-container-high:    #181B22;
--surface-container-highest: #222630;

/* Outlines & Structural Borders */
--outline-dim:               #2A2F3A;
--outline-variant:           #1A1D24;

/* Text & Readouts */
--on-surface:                #FFFFFF;
--on-surface-muted:          #929292;
--on-primary:                #050505;

/* Primary Core Accent (ULTRON) */
--ultron-red:                #FF3030;
--ultron-crimson:            #A50000;
--ultron-red-glow:           rgba(255, 48, 48, 0.30);

/* Sub-Agent Branded Accents */
--jarvis-blue:               #3B82F6; /* Research & Web Sources */
--friday-amber:              #F59E0B; /* Security, Audit & Refusal */
--edith-green:               #22C55E; /* Structured Data, CV & Jobs */
```

### Alpha Derivation Rules
- `agentAccentSoft(accent)`: `accent.copy(alpha = 0.20f)` — card badges, chip backgrounds.
- `agentAccentGhost(accent)`: `accent.copy(alpha = 0.08f)` — ambient background radials, press halos.
- `GlowRed`: `UltronRed.copy(alpha = 0.30f)` — scanline bloom, FAB breathing rings.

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
- **Visual Spec**: Compact floating card (`#16181D`), 1dp border (`#2A2F3A`), 12dp radius, elevation 8dp.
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
- **User Bubble**: Aligned right, `#181B22`, border `#2A2F3A`, 16dp radius with 2dp corner on bottom-right.
- **Agent Bubble**: Aligned left, `#101216`, 16dp radius with 2dp corner on top-left.
- **Agent Run Border**: 2dp left accent border appears **only on the first message in a run** from that agent.
- **Ambient Halo**: Soft colored shadow using Compose ambient colored shadow (`agentAccentGhost`).
- **File Badge**: Displays paperclip icon, filename, and file size in KB with 1-click preview.

### 5.3. RefusalCard (FRIDAY Security Trigger)
- **Hazard Tape Left Stripe**: 4dp canvas-drawn hatched column (45° diagonal lines in `#F59E0B` at 30% alpha).
- **Header**: Shield vector + `BLOCKED BY FRIDAY` + 1800ms pulsing amber status dot.
- **Reasoning**: Italicized `Reason:` prefix in `labelSmall` amber text.

### 5.4. CitationsSection & ToolAccordion
- **Citations**: Numbered 16dp circular badges (`1`, `2`, `3`) with `agentAccentSoft` background; expanded rows with URL, domain, and trailing `open_in_new` 14dp icon.
- **Tool Timeline**: Vertical 1dp line in `outlineVariant` running through tool steps; each tool invocation is a 4dp accent dot with tool name in Space Mono.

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

---

## 8. Verification & Maintenance

- **Live Preview URL**: `http://localhost:8080/`
- **Server Script**: `preview/server.ps1`
- **Android Repository**: `ULTRON-mobile-main/`
- **Git Branch**: `main` (clean, synchronized with `origin/main`)
- **Release Version**: `v0.21.0`
