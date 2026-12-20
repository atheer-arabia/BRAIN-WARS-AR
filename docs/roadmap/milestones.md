# Delivery Roadmap

## Delivery principles
- Keep Android Native + Unity as the approved architecture.
- Offline-first for all core workflows; cloud sync is optional and deferred.
- Deliver a usable vertical slice before expanding the feature surface.
- Use synthetic data in development and CI. Do not onboard real beneficiary records before privacy and access controls are implemented.
- No diagnosis, treatment prescription, or unsupported efficacy claims.
- Every activity has a 2D fallback; AR is an optional enhancement.
- Specialist review is required before professional activity content is marked approved.

## M0 — Build and integration foundation
- Maintain the Kotlin + Jetpack Compose Android shell.
- Maintain the minimal Unity project and versioned bridge.
- Build a reproducible Android debug APK in CI and upload it as a workflow artifact.
- Export Unity as an Android library and embed it.
- Validate camera permissions, ARCore availability, scene lifecycle, and return navigation on physical devices.
- Demonstrate a 2D fallback and persist one synthetic activity result locally.

**Exit criteria:** Android build passes; APK artifact is available; Unity integration is proven on a supported device; 2D fallback works; bridge events are validated and persisted.

## M1 — Secure offline core
- Arabic RTL design system and accessibility baseline.
- Local data model and Room repositories.
- Role/permission foundation and specialist dashboard.
- Synthetic beneficiary profile, consent model, goals, and audit events.
- Local export, correction, and deletion design.

**Exit criteria:** specialist can manage a synthetic beneficiary and goals offline; access boundaries are tested; no real beneficiary data is required.

## M2 — Session Planner and first activity
- Create, configure, start, pause, resume, and end a session.
- Select goals and order reviewed activities.
- Save notes and structured results locally.
- Recover safely from interruption.
- Deliver one complete non-clinical shape-matching activity in Unity and a 2D equivalent.

**Exit criteria:** complete session lifecycle works offline and results remain available after app restart.

## M3 — Professional Activity Library
- Search and filter by domain, skill, age band, interaction mode, and difficulty.
- Activity templates, localization, accessibility metadata, and version history.
- Specialist review workflow: draft → in review → approved → retired.
- Initial reviewed activities: visual discrimination, shape matching, auditory discrimination, short-term memory, sequencing, and basic number recognition.

**Exit criteria:** specialists can select approved activities; unreviewed content is visibly marked and cannot be presented as an approved protocol.

## M4 — Activity Studio
- No-code authoring using constrained templates and declarative definitions.
- Configure instructions, assets, response types, difficulty bounds, and observable scoring rules.
- Preview in 2D; validate compatibility with Unity runtime.
- Versioning, duplication, draft saving, and review submission.
- No arbitrary scripts or executable user code.

**Exit criteria:** a specialist can create and preview a valid activity from approved building blocks without programming.

## M5 — Performance Analytics and reports
- Session history and activity-level performance metrics.
- Accuracy, attempts, response time, completion, and prompt/support usage where appropriate.
- Longitudinal views with clear sample sizes and missing-data indicators.
- Specialist observations and PDF export.
- Separate measured task performance from specialist interpretation; no diagnostic labels or automated clinical conclusions.

**Exit criteria:** every displayed metric is traceable to source events and can be reviewed by a specialist.

## M6 — Specialist Assistant
- Draft session summaries from authorized local records.
- Help organize notes and formulate measurable educational goals.
- Retrieve relevant approved activities from the local library.
- Mark all generated content as a draft and require specialist approval before saving or sharing.
- Default to offline-safe functions; any remote model processing is explicit, optional, and subject to separate privacy review.

**Exit criteria:** assistant outputs are traceable, editable, permission-aware, and never presented as diagnoses or treatment instructions.

## M7 — Centers and multidisciplinary teams
- Center and team structures, staff invitations, role assignment, and beneficiary assignment.
- Tenant isolation and organization-level audit.
- Guardian access with revocable, field-limited sharing and consent.
- Optional encrypted sync, conflict handling, and user-visible sync state after security review.
- Organization reporting without exposing unauthorized beneficiary details.

**Exit criteria:** tenant isolation, permission tests, consent workflows, auditability, and security review pass before pilot deployment.

## M8 — AR expansion and validated domain packs
- Additional AR scenes and stationary tabletop interactions.
- Device capability matrix and reliable 2D fallback.
- Domain-specific content packs for speech/language, occupational therapy, and cognitive rehabilitation only after qualified review.
- Accessibility and usability testing across age groups and supported devices.

**Exit criteria:** each pack has named reviewers, versioned content, test evidence, accessibility review, and documented limitations.

## Release gates
No production release before:
- Android and Unity integration tests pass on the supported device matrix.
- Offline behavior and data recovery are verified.
- Privacy, security, consent, deletion, and access-control reviews pass.
- Accessibility and specialist usability reviews pass.
- Activity content is reviewed by qualified domain specialists.
- No critical or high-severity defects remain open.
