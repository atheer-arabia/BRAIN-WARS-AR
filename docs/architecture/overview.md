# Architecture Overview

## Architectural decision
Use **Android Native + Unity**: Kotlin and Jetpack Compose own the application, workflows, permissions, and records. Unity is an embedded activity runtime for interactive 2D/3D and AR experiences. The architecture is modular, offline-first, privacy-by-design, and specialist-led.

## Product domains
The product is organized around six connected capabilities:
1. **Activity Studio** — specialist-authored activities using reusable templates and a constrained activity-definition format.
2. **Session Planner** — goals, session structure, activity sequence, duration, and specialist adjustments.
3. **Performance Analytics** — transparent task-level metrics and longitudinal views; no diagnostic inference.
4. **Professional Activity Library** — reviewed, versioned, searchable activity content and templates.
5. **Specialist Assistant** — optional assistive tools for drafting, summarizing, and organizing specialist-authored information. It does not diagnose, prescribe, or autonomously make clinical decisions.
6. **Centers & Teams** — later multi-tenant organization support, staff roles, beneficiary assignment, and controlled collaboration.

These capabilities share a common platform foundation rather than maintaining separate beneficiary records or competing sources of truth.

## Android application
- Kotlin + Jetpack Compose; Arabic RTL and accessible UI.
- Room is the local source of truth for beneficiaries, consent records, goals, sessions, activity definitions, results, observations, and audit events.
- Data/domain layers expose repository interfaces; feature modules must not access one another's database tables directly.
- Proposed feature modules: dashboard, beneficiaries, goals, sessions, activity-studio, activity-library, analytics, assistant, reports, family-access, centers, and team-management.
- Shared modules: core-model, core-database, core-domain, core-security, core-sync, core-ui, and unity-bridge.
- Use encrypted storage for sensitive local records, Android Keystore-backed key management, minimal data collection, and explicit retention/deletion controls.
- No advertising, continuous camera/microphone capture, facial recognition, or emotion inference.

## Unity activity runtime
- Unity as a Library; AR Foundation and ARCore provider for supported devices.
- Unity owns rendering and moment-to-moment activity interaction only. It does not own beneficiary identity, consent, session history, or authoritative results.
- Android sends a validated activity configuration and session-scoped pseudonymous identifiers. Unity returns structured events and task-level results.
- Every activity must have a 2D mode. AR is optional and launched only after an explicit user action and runtime/device capability check.
- Camera permission is requested only when the selected AR activity requires it. Avoid movement while looking at the screen; use stationary tabletop experiences by default.

## Core domain model
- Organization / Center (future multi-tenant boundary)
- User, Role, Permission, TeamMembership
- Beneficiary, GuardianLink, ConsentRecord
- SkillDomain, Goal, GoalReview
- ActivityDefinition, ActivityVersion, ActivityTemplate, ActivityReview
- Session, SessionActivity, SessionObservation
- AttemptEvent, ActivityResult, PerformanceSummary
- AuditEvent, SyncOutbox, SyncCursor

All records use stable IDs, created/updated timestamps, schema versions, and explicit ownership/tenant scope where applicable. Store only data needed for the product purpose. Development and CI use synthetic data only.

## Activity definition and authoring
Activity Studio produces versioned, declarative activity definitions rather than executable user code. A definition may include:
- skill domain and intended task objective
- age band and accessibility options
- instructions, localized text, assets, and audio prompts
- interaction type and allowed input modes
- difficulty parameters and adaptation bounds
- scoring rules that describe observable task performance
- review status, author, version, and change history

Only approved definition types can be interpreted by the runtime. User-authored scripts, arbitrary code execution, and unreviewed activity publication are out of scope.

## Session and analytics flow
1. Specialist selects goals and reviewed activities.
2. Session Planner creates an ordered session plan.
3. Android validates permissions, consent, and activity compatibility.
4. Unity executes the activity or Android launches its 2D implementation.
5. Unity emits versioned events through the bridge.
6. Android validates and persists events locally.
7. Analytics derives transparent summaries from persisted task-level records.
8. Specialist reviews and interprets the information; no automated diagnosis or treatment decision is produced.

## Android–Unity message contract
Every message includes protocolVersion, sessionId, activityId, eventId, timestamp, and payload. Add a correlationId and schemaVersion when the contract evolves.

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

Validate message size, schema, event identity, and session ownership. Reject unknown protocol versions safely. The contract is versioned under contracts/.

## Offline-first and synchronization
- Core beneficiary, planning, activity, session, and reporting workflows must function offline.
- Room is authoritative on the device. A future sync engine uses an explicit outbox/inbox, idempotent event IDs, conflict records, retry limits, and user-visible sync status.
- No cloud account or remote sync is required for the first prototype.
- Cloud synchronization is opt-in and deferred until threat modeling, encryption, tenant isolation, access policies, retention, deletion, backup, and incident-response reviews are complete.
- Do not sync raw audio/video or unnecessary sensitive data. No real beneficiary data in development environments.

## Privacy, security, and governance
- Role-based access with least privilege: specialist, beneficiary, guardian, center administrator, and platform administrator.
- Guardian access for minors requires documented consent and revocable, field-limited sharing.
- Centers are isolated tenants; users see only records assigned to their center and role.
- Audit access to sensitive records and changes to consent, permissions, goals, and reports.
- Provide export, correction, retention, and deletion workflows.
- Activity content requires review by an appropriately qualified domain specialist before being marked approved. Keep review status and version history.
- The Specialist Assistant may process only authorized context; show source context, mark generated drafts, and require specialist confirmation before saving or sharing.

## Backend
A backend is optional and not part of the first proof of concept. A later service may provide authentication, encrypted synchronization, organization/tenant management, and approved content distribution. Backend selection and every data flow must pass privacy, security, access-control, retention, and legal review before real beneficiary data is used.

## First technical proof
1. Unity exports as an Android library and integrates into the native app.
2. Camera permission and AR session lifecycle work correctly.
3. Unity can open, close, and return control without leaking resources.
4. Plane detection works on a supported ARCore device.
5. The 2D fallback works independently.
6. A sample activity result is validated and persisted by Android.
7. Offline session creation and result retrieval work.
8. Memory use, application size, and repeated navigation are measured.

## Proposed repository layout
- android-app/ — native Android application and feature modules
- unity-project/ — Unity project and activity runtime
- contracts/ — versioned bridge, activity definitions, and event schemas
- backend/ — future backend migrations and access policies
- docs/product/ — product brief and capability specifications
- docs/architecture/ — architecture, integration, and ADRs
- docs/privacy/ — data protection and threat model
- docs/clinical-review/ — domain review records and approval criteria
- docs/testing/ — test plans and device matrix
- .github/workflows/ — CI workflows
