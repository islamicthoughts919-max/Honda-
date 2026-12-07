# Unicorn Ride — Hyderabad Kids Honda Unicorn Simulator

[![Android CI](https://img.shields.io/badge/Android-Jetpack%20Compose-3DDC84?logo=android&logoColor=white)](https://developer.android.com/compose)
[![Kotlin](https://img.shields.io/badge/Kotlin-Clean%20Architecture-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-FFB300.svg)](LICENSE)

**Unicorn Ride** is a vibrant, console-style **Honda Unicorn 160 motorcycle simulator built for kids**, set across colorful, authentic **Hyderabad, India** roads. It combines 60 FPS stylized 2.5D Jetpack Compose graphics, multi-touch speed & balance controls, real-time procedural 162.7cc single-cylinder engine audio synthesis, and Clean Architecture.

---

## Key Features

- **4 Iconic Hyderabad Environments** (with Sunny Morning, Golden Sunset, and Festive Evening skies):
  - **Charminar Old City** — Sandstone minarets, Laad Bazaar awnings, frequent speed breakers, yellow-green auto-rickshaws, friendly roadside cows, and Irani Chai stalls.
  - **Necklace Road & Tank Bund** — Sparkling Hussain Sagar Lake shimmer, distant Buddha statue island, palm-lined promenade, and sunset water reflections.
  - **HITEC Cable Bridge** — Illuminated Durgam Cheruvu Cable-Stayed Bridge, Cyber Towers skyline, and an animated teal-and-white **Hyderabad Metro** train gliding overhead.
  - **Deccan Hills ORR** — Rolling granite boulders, vibrant orange Gulmohar trees, and playful hills for safe kid-friendly air-time jumps.
- **Realistic Yet Kid-Friendly Honda Unicorn 160 Physics**:
  - Smooth 5-speed automatic-assisted gearbox (`N`, `1`–`5`) with authentic tachometer RPM response.
  - Simple multi-touch console controls: **WHEELIE**, **LEAN**, **HORN ("PEEP-PEEP!")**, **BRAKE**, and **GAS**.
  - **Easy Kids** auto-balance assist mode and **Pro Stunt** wheelie mode with frustration-free bouncy wobble recovery (no harsh crash screens).
  - Interactive Indian road elements: black-and-yellow striped **Speed Breakers**, **Rumble Strips**, **Road Patches**, **TSRTC Buses**, **Auto-Rickshaws**, and **Irani Chai Turbo Boosts**.
- **Real-Time Procedural Engine & Horn Audio Synthesizer**:
  - Built directly with Android `AudioTrack` (16-bit PCM, zero external `.mp3`/`.wav` bloat).
  - Synthesizes a 4-stroke single-cylinder combustion pulse (`RPM / 120 Hz`), exhaust harmonics, muffler cavity resonance, gear-shift ignition dips, dual-tone Indian reed horn (`415 Hz + 523 Hz`), suspension thuds, and arcade star chimes.
- **Interactive Unicorn Garage**:
  - Customize paint (`Imperial Red`, `Igneous Black`, `Axis Metallic`, `Deccan Blue`), rider helmet styles, and ride assist mode — with live showroom revving and horn test buttons persisted locally via **Jetpack DataStore**.

---

## Clean Architecture Overview

The codebase is strictly separated into testable layers under `app/src/main/java/com/example/`:

```text
com.example
├── domain/                       # Pure Kotlin (zero Android SDK dependencies)
│   ├── model/
│   │   └── SimulatorModels.kt    # Immutable state, Hyderabad routes, traffic & events
│   ├── engine/
│   │   ├── BikePhysicsEngine.kt  # Deterministic 5-speed physics, wheelies & obstacles
│   │   └── HyderabadRoadGenerator.kt # Procedural elevation curves & street-life chunks
│   └── repository/
│       └── SimulatorPreferencesRepository.kt
├── data/
│   └── preferences/
│       └── DataStorePreferencesRepository.kt # Local Jetpack DataStore persistence
├── audio/
│   ├── EngineSoundPlayer.kt      # Audio abstraction interface
│   └── UnicornAudioEngine.kt     # Real-time PCM 162.7cc engine + horn synthesizer
├── di/
│   └── AppContainer.kt           # Lightweight manual constructor injection
└── ui/
    ├── theme/                    # Material 3 ColorScheme, Fredoka/Jakarta/JetBrains Mono
    ├── navigation/               # Navigation Compose routes (Home, Garage, Game)
    ├── home/                     # HomeScreen & HomeViewModel
    ├── garage/                   # GarageScreen with live interactive bike stage
    └── game/
        ├── GameScreen.kt         # 60 FPS Compose Canvas + lifecycle-safe audio loop
        ├── GameViewModel.kt      # Unidirectional StateFlow game coordinator
        ├── ConsoleHudAndControls.kt # Unicorn 3-pod HUD & multi-touch arcade pads
        └── renderer/
            ├── UnicornBikeRenderer.kt
            ├── HyderabadEnvironmentRenderer.kt
            └── HyderabadTrafficRenderer.kt
```

---

## Prerequisites

- **Android Studio** Ladybug (2024.2+) or newer
- **JDK 21** (recommended for Gradle 9.3.1 / Android Gradle Plugin 9.x)
- **Gradle 9.3.1** (or Android Studio's embedded Gradle runner)
- **Android SDK 36** (`minSdk = 24`, `targetSdk = 36`)
- No API keys, cloud accounts, or external backend setup are required — the simulator runs 100% offline out of the box.

---

## Local Build & Testing

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/unicorn-ride-hyderabad.git
   cd unicorn-ride-hyderabad
   ```

2. **Run JVM Unit Tests** (tests physics, 5-speed shifting, wheelies, speed breakers, collectibles, road generation, and horn reactions):
   ```bash
   gradle :app:testDebugUnitTest
   ```

3. **Build & Install Debug APK** on a connected device or emulator:
   ```bash
   gradle :app:assembleDebug
   # Output: app/build/outputs/apk/debug/app-debug.apk
   ```

---

## Release Build & Google Play Deployment Guide

### 1. Generate an Upload Keystore (First Time Only)
Keep your keystore file outside Git (never commit `.jks` files or passwords):
```bash
keytool -genkey -v \
  -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

### 2. Configure Signing Environment Variables
The `app/build.gradle.kts` `release` signing config reads credentials safely from environment variables:
```bash
export KEYSTORE_PATH="/absolute/path/to/my-upload-key.jks"
export STORE_PASSWORD="your-store-password"
export KEY_PASSWORD="your-key-password"
```

### 3. Build a Signed Android App Bundle (`.aab`) for Google Play
```bash
gradle :app:bundleRelease
# Output: app/build/outputs/bundle/release/app-release.aab
```

Or build a signed APK for direct distribution:
```bash
gradle :app:assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

### 4. Publish to Google Play Console
1. Open [Google Play Console](https://play.google.com/console) and create a new app named **Unicorn Ride**.
2. Complete the **App Content** declarations (Zero dangerous permissions required; offline kids game with no ads or personal data collection).
3. Upload `app/build/outputs/bundle/release/app-release.aab` to an **Internal Testing** track first to verify on physical devices.
4. Promote to **Production** once verified.

### 5. GitHub Actions CI/CD
This repository includes `.github/workflows/android-ci.yml`, which automatically runs `:app:testDebugUnitTest`, builds the debug APK, and uploads it as a downloadable workflow artifact on every push and pull request.

---

## Contributing

Contributions are welcome! Ideas for future PRs:
- Additional Hyderabad routes (Golconda Fort climb, Jubilee Hills Road No. 45, Tank Bund monsoon drizzle).
- Optional gyroscope tilt-to-balance mode.
- Local two-player split-screen time trial on tablets.

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/golconda-route`)
3. Add unit tests for any physics or generator changes
4. Open a Pull Request

---

## License

Licensed under the [MIT License](LICENSE).
