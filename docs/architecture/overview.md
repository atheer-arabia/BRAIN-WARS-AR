# Architecture Overview

## Architectural decision
Use **Android Native + Unity**. Kotlin and Jetpack Compose own application workflows, permissions, local records, and role-specific experiences. Unity is an embedded runtime for interactive 2D/3D and optional AR activities. The product is offline-first and designed for direct use by teachers, guardians, and students.

## Product domains
1. **Activity Studio** — teacher-authored activities using constrained templates.
2. **Smart Learning Planner** — goals, lesson/session structure, assignments, and home practice.
3. **Progress Analyzer** — transparent task-level metrics and progress summaries.
4. **Activity Library** — reviewed, versioned, searchable activities and offline packs.
5. **Teacher Assistant** — optional support for planning, organizing notes, finding activities, and drafting guardian updates.
6. **Home–School Partnership** — permission-controlled sharing, home activity assignments, guardian feedback, and progress summaries.

These capabilities share one local data model and permission system. Center/clinic administration, organization accounts, staff networks, and multi-tenant workflows are explicitly outside the current product scope.

## Primary roles and access
- **Teacher:** manages assigned student profiles, goals, plans, sessions, activity assignments, observations, and reports.
- **Guardian:** sees only teacher-approved fields for linked student(s), receives home assignments, and submits completion/observations.
- **Student:** accesses an age-appropriate simplified interface and only assigned/approved activities.
- **Local device owner:** manages app-level security, export, and deletion. This is not a center administrator role.

Use least-privilege access. Keep teacher-private notes separate from guardian-shared summaries. Guardian linking requires verification and documented consent where applicable, especially for minors. A student should not see teacher-only analytics, private notes, or another student's data.

## Android application
- Kotlin + Jetpack Compose; Arabic RTL and accessible UI.
- Room is the local source of truth for student profiles, guardian links, consent/sharing records, goals, assignments, sessions, activity definitions, results, and audit events.
- Data/domain layers expose repository interfaces; feature modules do not access each other's database tables directly.
- Proposed feature modules: teacher-dashboard, student-profiles, goals, learning-planner, activity-studio, activity-library, progress, teacher-assistant, guardian-portal, student-experience, reports.
- Shared modules: core-model, core-database, core-domain, core-security, core-sync, core-ui, and unity-bridge.
- Sensitive local records require encryption, Android Keystore-backed key management, minimal data collection, and explicit retention/deletion controls.
- No advertising, continuous camera/microphone capture, facial recognition, or emotion inference.

## Unity activity runtime
- Unity as a Library; AR Foundation and ARCore provider for supported devices.
- Unity owns rendering and activity interaction only. Android owns identity, guardian consent, assignment, session history, and authoritative results.
- Android sends a validated activity configuration and session-scoped pseudonymous identifiers. Unity returns structured events and task-level results.
- Every activity has a 2D mode. AR is optional and launched only after explicit action and device capability check.
- Camera permission is requested only when the selected AR activity requires it. Default to stationary tabletop use.

## Core domain model
- User, Role, Permission
- StudentProfile, GuardianLink, ConsentRecord, SharingGrant
- LearningDomain, LearningGoal, GoalProgress
- ActivityDefinition, ActivityVersion, ActivityTemplate, ContentReview
- ActivityAssignment, HomePracticeAssignment
- LearningSession, SessionActivity, SessionObservation
- AttemptEvent, ActivityResult, ProgressSummary
- GuardianFeedback, TeacherMessage
- AuditEvent, SyncOutbox, SyncCursor

Use stable IDs, timestamps, schema versions, and explicit ownership. Store only data needed for the product purpose. Development and CI use synthetic data only. Do not add organization/center tenancy to the current schema.

## Activity definition and authoring
Activity Studio produces versioned declarative definitions, never executable user code. A definition may include learning domain, objective, age band, instructions, localized text, assets, audio prompts, interaction type, accessibility options, difficulty bounds, and observable scoring rules. Review status is explicit. Only approved definition types can be assigned as reviewed activities.

## Learning, home practice, and progress flow
1. Teacher defines learning goals for a student.
2. Teacher selects approved activities and creates a lesson or home assignment.
3. Android checks role permissions and guardian consent/sharing settings.
4. Student runs the activity in Unity or its native 2D fallback.
5. Unity emits versioned events through the bridge.
6. Android validates and persists events locally.
7. Progress Analyzer derives transparent summaries from persisted task-level records.
8. Teacher reviews the result and chooses what, if anything, to share with the guardian.
9. Guardian may record home-practice completion and observations; teacher reviews them.

## Android–Unity message contract
Every message includes protocolVersion, sessionId, activityId, eventId, timestamp, and payload. Add correlationId and schemaVersion as the contract evolves.

Android-to-Unity commands: StartActivity, PauseActivity, ResumeActivity, EndActivity, SetDifficulty, SetAccessibilityOptions.

Unity-to-Android events: ActivityReady, ActivityStarted, AttemptRecorded, ActivityCompleted, ActivityInterrupted, ActivityError.

Validate message size, schema, event identity, and session/assignment ownership. Reject unknown protocol versions safely.

## Offline-first and synchronization
- Student profiles, goals, downloaded activities, planning, sessions, results, and guardian actions must work locally without internet.
- Room is authoritative on device. A future opt-in sync engine uses explicit outbox/inbox, idempotent event IDs, conflict handling, retry limits, and visible sync state.
- No cloud account or remote sync is required for initial releases.
- Sync is deferred until threat modeling, encryption, role isolation, guardian consent, revocation, retention, deletion, backup, and incident-response reviews pass.
- Never sync raw audio/video or unnecessary sensitive data.

## Privacy and safety
- Guardian access is explicit, field-limited, revocable, and scoped to linked student profiles.
- Student interface exposes only assigned and age-appropriate content.
- Teacher-private notes and internal observations are never implicitly shared.
- Audit sensitive access, sharing changes, consent, exports, and deletion.
- Provide correction, export, retention, and deletion workflows.
- Do not diagnose, prescribe treatment, rank children publicly, or use punitive loss mechanics.
- Avoid unsafe movement while looking at the screen; AR activities default to stationary use.
- No always-on camera/microphone, face recognition, or emotion inference.

## Backend
Backend is optional and outside the first proof of concept. A future service may support encrypted sync and content distribution, but not center administration. Every data flow must pass privacy, security, consent, retention, and access-control review before real student data is used.

## First technical proof
1. Unity exports as an Android library and integrates into the native app.
2. Camera permission and AR session lifecycle work correctly.
3. Unity opens/closes without leaking resources.
4. Plane detection works on a supported ARCore device.
5. 2D fallback works independently.
6. Sample activity result is validated and persisted by Android.
7. Offline student profile, assignment, session, and result retrieval work.
8. Memory, application size, and navigation are measured.

## Proposed repository layout
- android-app/ — native Android application and role-based features
- unity-project/ — Unity project and activity runtime
- contracts/ — versioned bridge, activity definitions, and event schemas
- backend/ — future optional sync and content distribution
- docs/product/ — product brief and capability specifications
- docs/architecture/ — architecture, integration, and ADRs
- docs/privacy/ — data protection and threat model
- docs/review/ — activity content review records and approval criteria
- docs/testing/ — test plans and device matrix
- .github/workflows/ — CI workflows
