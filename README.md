# BRAIN WARS AR

**An ATHEER product** — an Android-first, specialist-guided support platform focused initially on special education and learning difficulties.

## Product boundary
BRAIN WARS AR supports qualified specialists with structured activities, session management, and performance tracking. It does not diagnose conditions, prescribe treatment, or replace professional judgment.

## Initial platform
- Android native application: Kotlin + Jetpack Compose
- Interactive 3D / augmented reality module: Unity + AR Foundation + ARCore
- Local-first data storage: Room
- Optional synchronization backend: evaluated after privacy and security review
- 2D alternative for devices that do not support AR

## Development status
Prototype in progress on `prototype/android-unity-foundation`. Status, verified honestly:

- Implemented (code exists, not compiled or run in the last session): teacher-owned student, goal and session flows; activity draft review; student assignment lookup; guardian linking, consent and field-level sharing with read-time checks; guardian home-practice feedback; Unity event validation and bounds.
- Tested: only the `AccessControlTest` instrumented cases exist. They have not been run.
- Not verified: Room migrations (schemas are exported on build but not yet committed), Unity runtime on a physical device, and the Unity Editor export.
- Prototype-only: local identifiers for teachers, guardians and students are not authentication.

The first engineering milestone remains a technical proof of concept for integrating Unity as a Library into the Android application.

See the product brief, architecture overview, delivery roadmap, and privacy baseline in docs/.

## Important
Do not commit real beneficiary records, health information, session notes, credentials, signing keys, or production secrets. Use synthetic test data only.
