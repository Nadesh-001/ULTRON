<div align="center">

<img src="app/src/main/res/drawable-nodpi/ultron_logo.jpg" alt="ULTRON Logo" width="220"/>

<h1>U.L.T.R.O.N</h1>

<sub>Unified Learning & Task Response Operative Network</sub>

<br>

[![Release](https://img.shields.io/github/v/release/Nadesh-001/ULTRON?include_prereleases&style=for-the-badge&logo=github&color=FF2233&labelColor=090203)](https://github.com/Nadesh-001/ULTRON/releases/latest)
[![Android Build](https://img.shields.io/github/actions/workflow/status/Nadesh-001/ULTRON/android-build.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=APK%20Build&labelColor=090203)](https://github.com/Nadesh-001/ULTRON/actions/workflows/android-build.yml)
[![Health Check](https://img.shields.io/github/actions/workflow/status/Nadesh-001/ULTRON/android-health-check.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=QA%20Pipeline&labelColor=090203)](https://github.com/Nadesh-001/ULTRON/actions/workflows/android-health-check.yml)
[![Token Guard](https://img.shields.io/github/actions/workflow/status/Nadesh-001/ULTRON/token-guard.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=Token%20Guard&labelColor=090203)](https://github.com/Nadesh-001/ULTRON/actions/workflows/token-guard.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-FF2233?style=for-the-badge&labelColor=090203)](LICENSE)

[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026--35)-3DDC84?style=flat-square&logo=android&logoColor=white)](#-installation--setup)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-FF2233?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Groq](https://img.shields.io/badge/LLM-Groq%20API-F55036?style=flat-square)](https://groq.com)
[![CameraX + ML Kit](https://img.shields.io/badge/Vision-CameraX%20%2B%20ML%20Kit-4285F4?style=flat-square&logo=google&logoColor=white)](#-ultron-vision-ai)
[![ONNX Runtime](https://img.shields.io/badge/ONNX%20Runtime-1.20.0-005CED?style=flat-square&logo=onnx&logoColor=white)](https://onnxruntime.ai)

<br>

*Say "Ultron". He sees, listens, verifies your voice, routes AI models with automatic failover,  
and commands your Android device — with ruthless precision.*

<br>

**[⬇️ Download Latest APK (v0.21.0)](https://github.com/Nadesh-001/ULTRON/releases/download/v0.21.0/Ultron-v0.21.0-debug.apk)** · **[📋 Release Notes](https://github.com/Nadesh-001/ULTRON/releases/tag/v0.21.0)** · **[📜 Changelog](CHANGELOG.md)** · **[🏗️ Full Architecture](docs/PROJECT_ARCHITECTURE.md)**

</div>

---

**ULTRON** (`com.ultron.ai`) is an autonomous, hands-free personal AI assistant and multimodal control system for Android. Engineered in **Kotlin 2.1.0** and **Jetpack Compose (Material 3)** with a dark obsidian and crimson metallic HUD (`#050505` / `#101216` / `#FF3030`), ULTRON combines offline wake-word detection, on-device biometric speaker verification, a Google Lens-inspired **Vision AI** suite, an **AI Control Center** with real-time API telemetry and multi-model failover routing, a **Security & Permission Engine**, and **English + Tanglish** natural voice control.

> [!NOTE]
> ULTRON requires a free [Groq API key](https://console.groq.com/keys) and a 64-bit (`arm64-v8a`) Android device running **Android 8.0 (API 26) or higher**. API keys are entered in Settings and stored locally via Android Keystore — never hardcoded in the APK.

---

## 🚀 What's New in v0.21.0

| Feature | Details |
|---|---|
| **🎛️ AI Control Center** | Live Groq telemetry, RPM/TPM rate meters, usage charts, Model Manager, `AIModelRouter` with automatic failover |
| **👁️ Vision AI** | CameraX viewfinder + 6 visual intelligence modes + multi-turn VQA with ML Kit |
| **🛡️ Security Engine** | 14 runtime permissions + 5 special privileges, Keystore AES-256 vault, risk auth, kill switches |
| **🤖 Extinction Core Subagent UI** | Procedural `UltronExtinctionCore` Canvas orb, `AgentPicker` (ULTRON/JARVIS/FRIDAY/EDITH), `SubagentState` |
| **📊 Real-Time API Telemetry** | `GroqApiService` streams rate-limit headers live → `ModelHealthMonitor` → `ControlCenterUsageScreen` |
| **🎙️ VoiceAssistantViewModel** | Proper STT ↔ Command ↔ TTS ViewModel replacing stub placeholder state |
| **📱 Modes UI overhaul** | In-app Create/Add Step/Schedule dialogs, day-mask picker, preset tap-to-fill |
| **✅ CI Token Guard** | No inline `fontFamily`, `Color(0x`, or off-token `RoundedCornerShape` values allowed in any PR |
| **🖼️ New App Logo** | Cinematic red-ring U.L.T.R.O.N identity mark as adaptive icon |

---

## ✨ Core Capabilities

<table>
<tr>
<td width="50%" valign="top">

### 🎛️ ULTRON AI Control Center
- **Live Telemetry:** Real-time Groq API latency, HTTP status, RPM/TPM rate-limit meters parsed from response headers and surfaced in the Overview tab.
- **Usage & Analytics:** Room-backed reactive `UsageTracker.observeSummary()` stream — request counts, token totals, model-wise breakdown, latency trend, error frequency.
- **Model Manager:** Primary, Backup, Vision, Voice, Lightweight & Reasoning model slots; verified capability badges (`TEXT`, `VISION`, `TOOL CALLING`, `REASONING`, `AUDIO`, `STREAMING`); confirmation dialog before swapping.
- **Intelligent Failover (`AIModelRouter`):** Automatic retry + backup routing on `HTTP 429`, `502/503/504`, and network timeouts with health monitoring.

### 👁️ ULTRON Vision AI
- **Live CameraX Viewfinder:** Cybernetic HUD reticle, flash toggle (front-camera aware), front/rear switching, gallery picker, EXIF-aware image normalization.
- **6 Specialized Modes:** Object Recognition, OCR Text Extraction (ML Kit), Live Translation & Language ID, Math & Homework Solver, QR/Barcode Scanner, Document Intelligence.
- **Multi-Turn Visual Q&A:** Keeps visual context alive across follow-up questions with quick prompt chips.

### 🛡️ Security & Privacy Engine
- **Security Dashboard:** Centralized view of 14 runtime permissions, 5 special Android privileges (Overlay, Notification Listener, Accessibility, DND, Exact Alarms), and system posture.
- **Zero-Leak Storage:** API keys encrypted via Android Keystore (`AES-256`); automated CI secret scanning blocks leaked credentials.
- **AI Risk Authorization & Kill Switches:** Tri-level risk confirmation for sensitive device actions plus instant hardware/automation kill switches.

</td>
<td width="50%" valign="top">

### 🤖 Voice Engine & Subagent UI
- **Offline Wake Word:** Local grammar-constrained [Vosk](https://alphacephei.com/vosk/) spotting — zero audio leaves the phone until you say **"Ultron"** or **"Hey Ultron"**.
- **Biometric Speaker Verification:** On-device wespeaker ResNet34 (`ONNX Runtime 1.20.0`) validates your 256-D voiceprint.
- **Extinction Core Orb:** Procedural `Canvas`-drawn animated orb tinted per active persona (`UltronExtinctionCore`).
- **Agent Picker:** Switch between ULTRON / JARVIS / FRIDAY / EDITH personas with per-persona accent colors from `agentAccentColor()`.
- **VoiceAssistantViewModel:** Full STT → offline command → LLM streaming → Edge Neural TTS pipeline with mic permission handling.
- **Voice Calibration:** Live energy/phase feedback during 3-phase microphone calibration; cancel-at-any-time support.

### ➕ Add Context & Productivity
- **Universal `(+)` Context Picker:** Attach files (SAF), analyze folders, `@` mentions, predefined actions, web extraction, Google Drive.
- **Smart Communications:** SMS via `Intent.ACTION_SENDTO` (no restricted SEND_SMS permission needed), WhatsApp, Telegram, Gmail OAuth + consent.
- **Modes v2:** In-app mode creation dialog, step editor, schedule picker with day-of-week mask, NFC tag linking, voice creation flow.
- **Morning Briefing & WorkManager:** Scheduled proactive briefings via WorkManager.

### 🌐 Live Tools & Automations
- **Dual-Tier Execution:** 40+ device actions run offline in milliseconds; complex queries escalate to the streaming tool-calling LLM agent.
- **Real-Time Web & Weather:** Live web search, math evaluation, [Open-Meteo](https://open-meteo.com) forecasts.
- **Public APIs & iLovePDF:** Built-in `public-apis` catalog search and PDF document workflows.

</td>
</tr>
</table>

---

## 🗣️ Example Voice Commands

| You say | ULTRON executes |
|---|---|
| *"Ultron… set an alarm for 7:30 and tell Mom I'll be late"* | Creates the alarm and drafts the WhatsApp message to Mom |
| *"Call Dad"* / *"Dad-ku phone pannu"* | Places direct cellular or WhatsApp call based on country code |
| *"What did Mom write?"* → *"Reply: I am on my way"* → *"Yes"* | Reads incoming chat, confirms reply, opens SMS app prefilled |
| *"Play Believer on Spotify"* · *"Paatu stop pannu"* | Controls media playback and reports now-playing status |
| *"Volume to 50"* · *"Torch podu"* · *"Open Bluetooth"* | Executes instantly on-device with zero network latency |
| *"Weather epdi irukku tomorrow?"* | Fetches live forecast from Open-Meteo |
| *"Create rest mode: silent, DND, lowest brightness"* | Saves reusable device automation mode |
| *"Remind me tomorrow at 9 to call the doctor"* | Schedules calendar reminder with exact notification timing |

---

## 🧠 System Architecture

```mermaid
flowchart TD
    A([🎙️ Microphone / Wake Word<br/>Vosk Offline]) --> B{Owner Voice?<br/>ONNX ResNet34}
    B -->|No| X([Ignored])
    B -->|Yes| C[Whisper STT<br/>English & Tanglish]
    V([👁️ Vision AI<br/>CameraX + ML Kit]) --> R[AIModelRouter<br/>Primary / Backup Failover]
    CTX([➕ Add Context<br/>Files · Folders · Web · Drive]) --> R
    C --> D{Command Router<br/>Offline + Learned Cache}
    D -->|Offline Match| E[⚡ Direct Device Actions<br/>40+ Local Controls]
    D -->|Complex / Multimodal| R
    R -->|Groq Primary / Backup| G[🧠 LLM Agent & Vision VQA<br/>Streaming Tool Calls]
    G -->|Risk Gate| SEC{🛡️ Security Engine<br/>Permissions & Risk Check}
    SEC -->|Approved| E
    R -.->|Rate-limit Headers<br/>Live Telemetry| DB[(📊 Control Center Room DB<br/>Telemetry & Health)]
    DB -.->|Reactive Flow| UI[ControlCenterUsageScreen]
    E --> H[🔊 Neural TTS & HUD UI<br/>UltronExtinctionCore]
    G --> H
```

For the full package map and module breakdown, see **[docs/PROJECT_ARCHITECTURE.md](docs/PROJECT_ARCHITECTURE.md)**.

---

## 📂 Project Structure

**317 Kotlin source files** (`app/src/main/java`) · **91 unit test suites** (`app/src/test/java`)

```text
ULTRON/
├── .github/workflows/
│   ├── android-build.yml           # Builds Ultron-v0.21.0-debug.apk & publishes GitHub Release
│   ├── android-health-check.yml    # Secret scan, clean build, unit tests, lint, detekt & QA report
│   └── token-guard.yml             # Kotlin token discipline (no inline fontFamily / Color(0x) / off-radius)
├── app/src/main/java/com/ultron/ai/
│   ├── agent/                      # Streaming LLM agent, ToolKit subagent routing (TIME, PEOPLE, MEDIA) & orchestration
│   ├── command/                    # Offline command router & natural language matchers
│   ├── controlcenter/              # AI Control Center (router, failover, health, telemetry, Room DB, UI)
│   ├── core/                       # Audio, voice, apps, context (+), mail, messages, modes, PDF, people, capabilities
│   ├── data/                       # Repositories, Room DB, Retrofit/OkHttp DTOs, Keystore secure vault, backups
│   ├── di/                         # Koin 4.0 dependency injection modules
│   ├── domain/                     # Clean domain models, repository interfaces & use cases
│   ├── service/                    # Wake-word foreground service, accessibility, VPN, notification listener, WorkManager
│   ├── ui/                         # Compose screens: Dashboard, Voice (ExtinctionCore + AgentPicker), Chat,
│   │                               #   Security, Modes, Notebook, Diagnostics, Settings, Control Center
│   └── vision/                     # CameraX controller, ML Kit OCR/Barcode/Translate, ImageProcessor & VQA UI
├── app/src/main/res/
│   ├── drawable/                   # ic_launcher_foreground.xml (adaptive → ultron_logo.jpg), ic_reactor_small.xml
│   ├── drawable-nodpi/             # ultron_logo.jpg — cinematic red-ring identity mark
│   ├── mipmap-anydpi-v26/          # Adaptive icon (background + foreground + monochrome)
│   └── xml/                        # accessibility_service_config.xml, device_admin_receiver.xml
├── app/src/test/java/              # 91 JUnit/MockK/Turbine/Robolectric test suites
├── config/detekt/                  # Detekt rules & baseline
├── docs/                           # Architecture docs & screen previews
├── keystore/                       # Local signing guide (keys strictly gitignored)
├── build_apk.bat                   # Windows one-click debug APK build helper
├── CHANGELOG.md                    # Complete version release history
└── README.md
```

---

## 📥 Installation & Setup

1. **Download the APK:** Grab **[Ultron-v0.21.0-debug.apk](https://github.com/Nadesh-001/ULTRON/releases/download/v0.21.0/Ultron-v0.21.0-debug.apk)** from the [Releases page](https://github.com/Nadesh-001/ULTRON/releases/latest) and install it on your 64-bit Android 8.0+ device.
2. **Configure API & Models:** Open **Settings** (or **AI Control Center**) and enter your free [Groq API key](https://console.groq.com/keys). Optionally configure a backup provider and customize Primary, Backup, Vision, and Voice models.
3. **Set Up Wake Word & Voice ID:** Download the offline Vosk voice model (~40 MB), enable **Wake Word**, and record your voice calibration profile (3-phase: silence → speech → result).
4. **Review Permissions:** Open the **Security Dashboard** to inspect and grant only the permissions you want (Microphone, Camera, Overlay, Notifications, Contacts, Location, etc.).
5. **Activate:** Say **"Ultron"**, tap the Voice Orb, or launch **Vision** from the HUD.

---

## 🛠️ Tech Stack

| Layer | Technologies & Versions |
|---|---|
| **Language & Build** | Kotlin `2.1.0`, Android Gradle Plugin `8.12.3`, Gradle `8.13`, KSP `2.1.0-1.0.29`, JDK 17 |
| **Android Target** | `compileSdk 35`, `targetSdk 35`, `minSdk 26` (Android 8.0+), `arm64-v8a` |
| **UI & Navigation** | Jetpack Compose BOM `2024.12.01`, Material 3, Material Icons Extended, Navigation Compose `2.8.5` |
| **Architecture & DI** | Clean Architecture, MVVM + `StateFlow`, Koin `4.0.0`, Coroutines `1.9.0` |
| **Local Persistence** | Room `2.6.1`, Android Keystore AES-256 Vault, WorkManager `2.9.1` |
| **Networking** | Retrofit `2.11.0`, OkHttp `4.12.0`, `kotlinx-serialization-json 1.7.3` |
| **Voice & Biometrics** | Vosk `0.3.47` (offline wake word), ONNX Runtime `1.20.0` (wespeaker ResNet34), Groq Whisper, Edge Neural TTS |
| **Vision AI** | CameraX `1.4.1`, ML Kit Text Recognition `16.0.1`, Barcode Scanning `17.3.0`, Language ID `17.0.6`, ExifInterface `1.3.7` |
| **Communications** | Google Play Services Auth `21.6.0` (Gmail), `libphonenumber 8.13.52` |
| **Permissions & Services** | Accessibility Service, Device Admin, VPN Service, Notification Listener, Overlay, Wake Lock |
| **Testing & Quality** | 91 test suites (JUnit `4.13.2`, MockK `1.13.13`, Turbine `1.2.0`, Robolectric `4.14.1`), Android Lint, Detekt `1.23.8` |

---

## 🔨 Building from Source

### Prerequisites
- **JDK 17** (Eclipse Temurin recommended)
- **Android SDK Platform 35** & Build-Tools `35.0.0`

### Option A: Automated Cloud Build (GitHub Actions)
Every push to `main` automatically runs three workflows:
- **[Android Build & Quality Validation](.github/workflows/android-build.yml)** — Compiles `Ultron-v0.21.0-debug.apk`, uploads the build artifact, and publishes to [GitHub Releases](https://github.com/Nadesh-001/ULTRON/releases).
- **[Android Health Check & Build QA Pipeline](.github/workflows/android-health-check.yml)** — Secret leak scanning, clean compilation, unit tests, Android Lint, Detekt, APK verification, and QA health report.
- **[Token Discipline](.github/workflows/token-guard.yml)** — Enforces no inline `fontFamily =`, hardcoded `Color(0x…)`, or off-token `RoundedCornerShape(…dp)` values outside designated theme files.

### Option B: Command Line
```bash
git clone https://github.com/Nadesh-001/ULTRON.git
cd ULTRON/ULTRON-mobile-main
./gradlew assembleDebug          # Output: app/build/outputs/apk/debug/Ultron-v0.21.0-debug.apk
./gradlew testDebugUnitTest      # Run all 91 unit test suites
./gradlew lintDebug              # Run Android Lint checks
./gradlew detekt                 # Run Detekt static code analysis
./gradlew ownerRelease           # Owner-signed R8-minified release APK (see keystore/README.md)
```

### Option C: Windows Helper Script
```cmd
build_apk.bat
```

---

## 🔐 Security Policy

- **No Secrets in Git:** `local.properties`, `.env*`, `*.keystore`, `*.jks`, and `google-services.json` are strictly gitignored and enforced by CI secret scanning.
- **Local-First Audio & Biometrics:** Wake-word spotting and 256-D speaker verification run 100% on-device.
- **SMS without Restricted Permission:** Messages are prefilled via `Intent.ACTION_SENDTO` — ULTRON never holds the `SEND_SMS` permission.
- **Release Signing:** See [keystore/README.md](keystore/README.md) for setting up `ULTRON.keystore` via `local.properties` or CI secrets.

---

## 📄 License

Released under the [MIT License](LICENSE).

<div align="center">
<sub>ULTRON v0.21.0 · Extinction Core Online. All systems operational.</sub>
</div>
