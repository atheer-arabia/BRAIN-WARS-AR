# BRAIN WARS AR — Claude Code Handoff

## Mission
Continue development of BRAIN WARS AR in this repository. The product is an offline-first educational support application for exactly three direct user roles:
- Teacher
- Parent / guardian
- Student / beneficiary

Do not add center, clinic, organization, multi-tenant, or specialist-marketplace features.

## Critical user instruction
**Do not build an APK or run a release build yet.** Continue implementation, code review, static checks, and tests that do not create a distributable app. Wait until the user explicitly says development is complete and authorizes building.

## Repository workflow
- Repository: `atheer-arabia/BRAIN-WARS-AR`
- Active development branch: `prototype/android-unity-foundation`
- Existing PR #1 is open and draft. Do not merge it, change repository visibility, or modify branch protection without explicit user approval.
- Inspect the current branch head and working tree before editing. Do not assume earlier notes describe the latest code.
- Make focused commits with clear messages. Keep changes on the active development branch.
- Do not claim tests/builds passed unless you actually ran them and inspected the result.
- Do not use real student data in development or tests; use synthetic fixtures.

## Product capabilities
1. Activity Studio — teacher-authored activities from bounded, reviewed templates; no arbitrary user code.
2. Smart Learning Planner — goals, session plans, differentiated supports, and activity sequences.
3. Progress Analyzer — transparent task-level metrics only, with sample-size and missing-data caveats.
4. Activity Library — reviewed, versioned, searchable, offline activity packs.
5. Teacher Assistant — planning and organization suggestions only; never diagnosis, treatment advice, or clinical decisions.
6. Home–School Partnership — teacher-controlled, field-level sharing, home practice, guardian feedback, and revocable access.

## Roles and privacy boundaries
- Teacher: manages assigned student profiles, goals, plans, sessions, activities, observations, and reports.
- Guardian: sees only fields explicitly shared by the teacher after an appropriate verified link and consent; can view assigned home practice and submit feedback.
- Student: sees only their own assigned and approved activities and age-appropriate progress.
- Teacher-private notes must never appear in guardian or student views.
- Guardian access must be checked at every read and write, not only when a link is created. Enforce active role, verified non-revoked link, valid consent, active field grant, ownership, and expiry.
- Revoke and audit changes to consent, links, grants, assignments, and feedback.
- Do not use a locally generated ID as identity verification. Any same-device pairing flow must be clearly labelled prototype-only.
- No always-on camera/microphone, face or emotion recognition, ads, public rankings, or punitive mechanics.
- Do not claim database encryption or production-grade authentication until implemented and verified.

## Technical architecture
- Native Android: Kotlin + Jetpack Compose. Android owns roles, consent, student records, plans, sessions, assignments, local persistence, and authoritative results.
- Local persistence: Room/SQLite, offline-first.
- Unity: activity runtime only. Unity must not own identity, permissions, student records, or authoritative progress.
- Unity bridge: versioned structured event envelope. Validate protocol version, active session, student/teacher ownership, approved activity, session membership, event IDs, and payload bounds before persisting.
- AR: ARCore only on supported devices; always retain a usable 2D fallback. Request camera permission only when an AR activity is explicitly launched.
- Optional encrypted sync is deferred until a privacy/security review.

## Current development direction
Bring the code into line with the product docs and inspect existing implementation before adding duplicates:
- Complete secure role and guardian access model, consent and field-level sharing.
- Complete teacher-owned student and session workflows.
- Complete activity review/approval and student assignment flow.
- Complete guardian home-practice and feedback flow.
- Complete student-facing assigned activity experience.
- Add robust task-level progress summaries and transparent data-quality indicators.
- Add accessibility and age-appropriate interaction.
- Add Room migrations safely; never use destructive migration as a shortcut.
- Add unit/instrumentation tests for role boundaries, consent expiry/revocation, teacher ownership, assignment access, offline persistence, event deduplication, and malformed Unity events.
- Review every SQL query for cross-student and cross-role leakage.
- Review Compose UI for compile errors and state/lifecycle correctness.
- Keep Unity integration explicitly unverified until a real Unity Editor export and physical-device lifecycle test are completed. Do not pretend a scaffold is an integrated Unity library.

## Work sequence
1. Inspect latest branch, PR, all changed files, and CI state.
2. Perform a code-level audit first; identify compile blockers, schema mismatches, missing migrations, broken queries, and incomplete flows.
3. Fix foundational correctness and privacy issues before adding more UI.
4. Implement the three role workflows end-to-end with synthetic data.
5. Add and run tests that do not require producing an APK. If Android tests inherently require Gradle compilation, ask before running any task that creates an app package; do not build the APK.
6. Review docs against actual implementation and update status honestly.
7. Report what is implemented, what is tested, what remains blocked, and what requires Unity Editor/device access.

## Non-goals
- No diagnosis, treatment prescriptions, or claims of therapeutic efficacy.
- No center/clinic administration or specialist network.
- No APK/release build until the user explicitly authorizes it.
- No PR merge without explicit approval.

## Communication
Give concise, factual progress reports in Arabic when communicating with the user. Separate implemented, tested, and pending work. Never overstate readiness.
