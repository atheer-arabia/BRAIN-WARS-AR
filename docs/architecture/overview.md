# Architecture Overview

## Architectural decision
Use a native Android application with Unity embedded as a focused interactive module.

## Components

### Android application
- Kotlin
- Jetpack Compose
- Room for local persistence
- Planned modules: authentication, dashboard, beneficiaries, sessions, activities, reports, family access, security, and shared design components.

### Unity module
- Unity as a Library
- AR Foundation
- ARCore provider for supported Android devices
- 2D mode when AR capabilities are unavailable or unsuitable

### Backend
A synchronization backend is optional and is not part of the first proof of concept. Any backend selection and data flow must pass privacy, security, access-control, and retention reviews before real beneficiary data is used.

## Source of truth
The Android application owns beneficiary, session, consent, and report records. Unity receives activity instructions and returns structured activity events/results. Unity must not become the authoritative store for beneficiary records.

## Android–Unity message contract
Every message includes protocolVersion, sessionId, activityId, eventId, timestamp, and payload.

Android-to-Unity commands:
- StartActivity
- PauseActivity
- ResumeActivity
- EndActivity
- SetDifficulty
- SetAccessibilityOptions

Unity-to-Android events:
- ActivityReady
- ActivityStarted
- AttemptRecorded
- ActivityCompleted
- ActivityInterrupted
- ActivityError

The contract will be versioned and documented under contracts/.

## First technical proof
1. Unity exports as an Android library and integrates into the native app.
2. Camera permission and AR session lifecycle work correctly.
3. Unity can open, close, and return control without leaking resources.
4. Plane detection works on a supported ARCore device.
5. The 2D fallback works independently.
6. Memory use, application size, and repeated navigation are measured.

## Proposed repository layout
- android-app/ — native Android application
- unity-project/ — Unity project
- contracts/ — versioned bridge and event schemas
- backend/ — future backend migrations and policies
- docs/ — product, architecture, privacy, clinical review, and testing documentation
- .github/workflows/ — CI workflows
