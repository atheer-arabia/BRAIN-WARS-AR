# Prototype 0.1 — Android/Unity foundation

## Scope
This branch establishes the native Android shell and the versioned boundary for a later Unity runtime export. It is not yet an AR-enabled or clinically validated application.

## Android baseline
- Kotlin + Jetpack Compose.
- Android application ID: `com.atheer.brainwars`.
- Minimum Android API: 26.
- Java toolchain target: 17.
- Local-first data handling; no account, analytics, camera, microphone, or cloud sync in this shell.

## Unity integration gate
Do not embed Unity until a minimal Unity project has been exported and the following have been verified on a physical target device:
1. Unity as a Library can be loaded and released without lifecycle leaks.
2. Android can send a versioned start/pause/resume/end command.
3. Unity can return structured activity events.
4. Camera permission is requested only when an AR activity needs it.
5. A 2D fallback remains available when ARCore is unsupported.

## Safety and product boundary
The software records task performance only. It does not diagnose, prescribe treatment, or replace a qualified professional. Activity protocols require review by an appropriately qualified specialist before use with beneficiaries.

## Build validation
The Gradle project must be opened with a compatible Android Studio/Gradle/JDK setup and built before this branch is considered build-verified. The wrapper binaries are intentionally not fabricated; generate the Gradle wrapper from a verified Gradle installation as part of the first local build check.
