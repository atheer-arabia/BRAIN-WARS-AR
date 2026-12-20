# Delivery Roadmap

## Delivery principles
- Serve three direct users: teacher, parent/guardian, and student/beneficiary.
- No center, clinic, organization, or specialist-network dependency.
- Keep Android Native + Unity.
- Offline-first for core workflows; cloud sync is optional and deferred.
- Use synthetic data in development and CI.
- No diagnosis, treatment prescription, or unsupported efficacy claims.
- Every activity has a 2D fallback; AR is optional.
- Teacher controls assignments, interpretation, and guardian sharing.

## M0 — Build and integration foundation
- Maintain Kotlin + Jetpack Compose Android shell.
- Maintain Unity project and versioned bridge.
- Build debug APK in CI and upload artifact.
- Export Unity as Android library and embed it.
- Validate lifecycle and ARCore on supported devices.
- Demonstrate 2D fallback and persist one synthetic activity result.

**Exit:** Android build passes, APK artifact exists, Unity integration is tested on a supported device, 2D fallback works, and bridge events are persisted.

## M1 — Secure offline foundation and roles
- Arabic RTL design system and accessibility baseline.
- Room local database and repository layer.
- Three roles: teacher, guardian, student.
- Local student profiles, learning goals, guardian links, consent and sharing permissions.
- Teacher-private notes separated from guardian-visible summaries.
- Export, correction, retention, and deletion controls.

**Exit:** teacher can create and manage a synthetic student profile offline; guardian cannot access any unshared field; student mode exposes only assigned activities.

## M2 — Learning planner and first activity
- Create learning goals and milestones.
- Plan, start, pause, resume, and complete a learning session.
- Assign activity sequences and home practice.
- One complete shape-matching activity in Unity plus a 2D equivalent.
- Save session results and progress locally.
- Recover safely after app interruption.

**Exit:** teacher completes an offline learning session; student can launch assigned activity; results persist after restart.

## M3 — Activity Library
- Search and filter by domain, skill, age band, difficulty, mode, and accessibility.
- Downloadable offline content packs.
- Version history and review status.
- Initial activities: visual discrimination, shape matching, auditory discrimination, short-term memory, sequencing, and number recognition.
- Teacher assignment flow.

**Exit:** teacher can find and assign reviewed activities offline.

## M4 — Activity Studio
- No-code authoring from constrained templates.
- Configure instructions, assets, response types, difficulty bounds, and observable scoring.
- 2D preview and Unity runtime compatibility validation.
- Drafts, duplication, versioning, and review workflow.
- No arbitrary scripts or executable user code.

**Exit:** teacher can create and preview an activity from approved building blocks without programming.

## M5 — Progress Analyzer and reports
- Activity and session history.
- Accuracy, attempts, response time, completion, and support usage where appropriate.
- Trends with sample sizes and missing-data indicators.
- Separate school sessions from home practice.
- Teacher report and simplified guardian progress summary.
- PDF export.

**Exit:** each metric is traceable to source events; guardian receives only approved summary fields.

## M6 — Teacher Assistant
- Offline rules/templates for lesson preparation and library search.
- Draft goal wording and session summaries from authorized local records.
- Draft parent updates from explicitly selected information.
- Clearly mark generated content as a suggestion requiring teacher approval.
- Remote model processing, if ever added, is opt-in and separately reviewed.

**Exit:** assistant is useful offline for core tasks, permission-aware, editable, and never presented as a diagnostic authority.

## M7 — Home–School Partnership
- Guardian linking and verification.
- Teacher-controlled field-level sharing.
- Home activity assignments and instructions.
- Guardian completion records and observations.
- Teacher review and response.
- Revocable access and consent records.
- Optional encrypted synchronization only after security review; local-only use remains supported.

**Exit:** guardian can see and update only explicitly permitted information; revoke access immediately on the device and correctly queue remote revocation if sync is enabled.

## M8 — AR expansion and accessibility validation
- Additional stationary tabletop AR activities.
- Device capability matrix and reliable 2D fallback.
- Age-specific student experience and accessibility options.
- Qualified review for any specialist-domain activity packs.
- Usability testing with teachers, guardians, and representative student age groups.

**Exit:** supported devices, accessibility behavior, activity content review, and limitations are documented and tested.

## Release gates
No production release before:
- Android and Unity integration tests pass on supported devices.
- Offline behavior and data recovery are verified.
- Privacy, guardian consent, role boundaries, sharing, deletion, and access-control reviews pass.
- Accessibility and teacher/guardian/student usability reviews pass.
- Activity content is appropriately reviewed.
- No critical or high-severity defects remain open.
