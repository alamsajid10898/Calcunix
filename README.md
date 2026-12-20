# Calcunix

Calcunix is a native, offline-first Android calculator app built with **Kotlin**, **Jetpack Compose**, and **Material 3**.

> Status: **Phase 0 (project bootstrap)** — project scaffolding and CI are in place. Calculator features will be implemented in subsequent phases.

## Product direction

- Offline-only core functionality (no account, no Firebase, no backend, no network dependency)
- Standard calculator operations
- Scientific calculator mode
- Calculation history
- Dark and light themes
- Responsive phone UI with smooth interactions
- Accurate calculations

## Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** Clean, production-oriented structure (UI / domain / data separation planned)
- **Min SDK:** 26
- **Target / Compile SDK:** 35
- **Build system:** Gradle (wrapper) + Android Gradle Plugin

## Project configuration (Phase 0)

| Setting | Value |
|---|---|
| App name | Calcunix |
| Application ID | `com.alamsajid.calcunix` |
| Version | `1.0.0` (`versionCode` 1) |
| Min SDK | 26 |
| Target SDK | 35 |
| Compile SDK | 35 |
| AGP | 8.7.3 |
| Gradle | 8.9 |
| Kotlin | 2.0.21 |
| Java (CI) | 17 (Temurin) |

## Repository structure

```text
.
├─ .github/workflows/android-ci.yml   # GitHub Actions CI (tests, lint, debug APK)
├─ app/                               # Android application module
│  ├─ src/main/                       # App code, manifest, Compose UI, resources
│  └─ src/test/                       # Local unit tests
├─ gradle/wrapper/                    # Gradle wrapper
├─ build.gradle.kts                   # Root build config (plugin versions)
├─ settings.gradle.kts                # Project/module settings
└─ gradle.properties                  # Gradle/Android build properties
```

## CI / Builds (GitHub Actions)

Android builds are handled by **GitHub Actions** (no local Android SDK required).

Workflow: `.github/workflows/android-ci.yml`

- Triggers: `push` and `pull_request` on `master`, and manual `workflow_dispatch`
- Runs: unit tests (`testDebugUnitTest`) + lint (`lintDebug`) + debug APK build (`assembleDebug`)
- Artifact: downloadable **debug APK** (`app/build/outputs/apk/debug/*.apk`)

> Note: The release variant is configured but **unsigned** by default (no signing secrets committed). Debug APK is the primary CI artifact.

## Local validation (without Android SDK)

This environment does not install the Android SDK. Local Android builds are intentionally not supported.
The following checks are possible without an Android SDK:

- File/project structure inspection
- Kotlin/Gradle configuration review
- Shell/YAML/basic syntax sanity checks

Full build, lint, and APK generation are verified in GitHub Actions.

## Development notes

- Core calculator logic will be implemented as pure Kotlin (domain/engine) with unit tests.
- No network permissions or third-party runtime services are added for core functionality.
- Keep changes small, testable, and CI-verified.
