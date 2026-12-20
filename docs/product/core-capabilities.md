# Core Capability Specification

This document defines the six approved core capabilities of BRAIN WARS AR. It is a product and architecture specification, not evidence that the features have already been implemented.

## 1. Activity Studio
**Purpose:** allow specialists to author and customize activities without programming.

**Initial scope**
- Build from approved templates and reusable blocks.
- Configure skill domain, objective, age band, instructions, localized assets, response type, accessibility options, and bounded difficulty.
- Preview in 2D and validate runtime compatibility.
- Save drafts, duplicate, version, and submit for review.

**Guardrails**
- Definitions are declarative data, never arbitrary executable code.
- Scoring describes observable task performance only.
- Publication requires qualified review and explicit approval.

## 2. Session Planner
**Purpose:** organize a specialist-led session.

**Initial scope**
- Select beneficiary, goals, and approved activities.
- Order activities and set planned duration.
- Configure accessibility and support options.
- Record observations and interruptions.
- Resume safely after app interruption.

**Guardrails**
- Suggestions are optional; specialist controls the final plan.
- No automatic treatment protocol generation.

## 3. Performance Analytics
**Purpose:** make activity and session results understandable and traceable.

**Initial metrics**
- Attempts, correct responses where defined, completion, response time where meaningful, hint/prompt usage, and session participation.
- Trends across repeated instances of the same activity version.
- Missing-data and sample-size indicators.

**Guardrails**
- Do not infer diagnoses, disorders, intelligence, or clinical change from activity scores.
- Show definitions and source records for every metric.
- Specialist interpretation remains separate from measured data.

## 4. Professional Activity Library
**Purpose:** provide reviewed, reusable activity content.

**Initial scope**
- Search by domain, skill, age band, difficulty, mode (2D/AR), and accessibility.
- Local downloadable content packs for offline use.
- Version history, author, review status, and retirement.
- Separate draft, in-review, approved, and retired states.

**Guardrails**
- Clearly label unreviewed content.
- Do not describe an activity as a validated intervention without evidence.

## 5. Specialist Assistant
**Purpose:** reduce administrative work and help specialists navigate approved content.

**Initial scope**
- Draft session summaries from authorized records.
- Organize notes and suggest clearer measurable goal wording.
- Find relevant approved activities in the library.
- Explain displayed metrics and identify missing information.

**Guardrails**
- Outputs are drafts requiring specialist confirmation.
- No diagnosis, treatment prescription, risk scoring, or autonomous decisions.
- Process only data the current specialist is authorized to access.
- Offline functions should remain available; any remote inference is explicit, optional, and separately reviewed.

## 6. Centers & Teams
**Purpose:** support future adoption by centers and multidisciplinary teams.

**Initial scope**
- Center workspaces and staff membership.
- Roles and least-privilege permissions.
- Assign beneficiaries to authorized specialists.
- Controlled collaboration and audit trail.
- Guardian links and field-limited sharing with revocable consent.

**Guardrails**
- Strict tenant isolation.
- No cross-center discovery of beneficiary records.
- Remote sync and multi-tenant cloud services are deferred until security review.

## Shared acceptance criteria
- Works offline for core workflows.
- Uses Android as the authoritative data owner; Unity is an activity runtime only.
- All bridge messages are versioned and validated.
- Uses synthetic data in development and CI.
- Supports Arabic RTL and accessibility options.
- Provides data export, correction, retention, and deletion paths.
- No real beneficiary data until privacy, consent, and access controls are implemented and reviewed.
