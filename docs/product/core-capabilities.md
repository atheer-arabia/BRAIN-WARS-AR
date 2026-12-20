# Core Capability Specification

This document defines the six core capabilities of BRAIN WARS AR for teachers, guardians, and students. It is a product specification, not evidence that all features have been implemented.

## 1. Activity Studio
**Primary user:** Teacher.

- Create and customize activities from approved templates and reusable blocks.
- Configure skill domain, learning objective, age band, instructions, localized assets, response type, accessibility options, and bounded difficulty.
- Preview in 2D and validate runtime compatibility.
- Save drafts, duplicate, version, and submit for review.

**Guardrails:** declarative definitions only; no arbitrary executable code. Scoring describes observable task performance. Content requiring specialist review cannot be published as reviewed until approval.

## 2. Smart Learning Planner
**Primary user:** Teacher; student and guardian receive assigned outputs.

- Set measurable educational goals and milestones.
- Build a lesson/practice session with ordered activities and planned duration.
- Assign activities to a student or a home-practice routine.
- Configure accommodations, instructions, and support options.
- Resume interrupted sessions and retain a local history.

**Guardrails:** recommendations are optional; teacher controls final assignments. No automatic clinical or treatment protocols.

## 3. Progress Analyzer
**Primary users:** Teacher and guardian (with different detail levels).

- Show attempts, correct responses where defined, completion, response time where meaningful, hints/support used, and participation.
- Display trends across repeated instances of the same activity/version.
- Distinguish school sessions from home practice.
- Indicate sample size, missing data, and changes in activity difficulty.
- Generate a teacher report and a simplified guardian summary.

**Guardrails:** do not infer diagnoses, disorders, intelligence, or clinical change from activity scores. Guardian view contains only teacher-approved fields.

## 4. Activity Library
**Primary users:** Teacher and student.

- Search by learning domain, skill, age band, difficulty, mode (2D/AR), and accessibility.
- Store downloaded content packs locally for offline use.
- Track version, author, review status, and retirement.
- Distinguish draft, in-review, approved, and retired content.
- Allow teachers to assign approved activities from the library.

**Guardrails:** label unreviewed content clearly. Do not claim an activity is a validated intervention without evidence.

## 5. Teacher Assistant
**Primary user:** Teacher.

- Draft lesson plans from teacher-selected goals and available activities.
- Organize teacher notes and suggest clearer measurable goal wording.
- Find relevant approved activities in the local library.
- Explain displayed metrics and flag missing information.
- Draft parent updates using only information selected for sharing.

**Guardrails:** outputs are suggestions requiring teacher confirmation. No diagnosis, treatment prescription, risk scoring, or autonomous decisions. Offline assistance uses local rules/search/templates; remote inference is optional, explicit, and separately reviewed.

## 6. Home–School Partnership
**Primary users:** Teacher and parent/guardian.

- Teacher links a guardian through a controlled invitation/verification process.
- Teacher chooses exactly which progress fields and notes are shared.
- Teacher assigns home activities and simple practice instructions.
- Guardian records completion and optional observations.
- Teacher reviews guardian feedback and can respond.
- Sharing can be revoked; guardian sees only linked student records and permitted content.

**Guardrails:** guardian access is not equivalent to teacher access. Private teacher notes, other students, and unshared records remain inaccessible. For minors, obtain appropriate guardian consent.

## Shared acceptance criteria
- Core planning, activity, and progress workflows function offline.
- Android owns student, assignment, session, and result records; Unity is an activity runtime only.
- All bridge messages are versioned and validated.
- Development and CI use synthetic data.
- Arabic RTL, accessible controls, and age-appropriate student interfaces.
- Export, correction, retention, and deletion paths are defined.
- No real student data until privacy, consent, and access controls are implemented and reviewed.
