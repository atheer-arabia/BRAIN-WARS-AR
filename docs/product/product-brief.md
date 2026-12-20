# Product Brief — BRAIN WARS AR

## Vision
Build an ATHEER Android platform that helps qualified specialists plan and deliver structured, engaging, measurable learning-support activities and review task-level performance. It combines professional workflows with interactive 2D and augmented-reality experiences where appropriate.

## Primary focus
Special education and learning difficulties. The architecture can expand into speech and language therapy, occupational therapy, clinical psychology support workflows, and cognitive rehabilitation. Each domain requires qualified content review and validation before its activities are released.

## Six core capabilities
1. **Activity Studio:** no-code creation and customization of activities using reviewed templates and constrained definitions.
2. **Session Planner:** organize goals, session duration, activity order, accessibility settings, and specialist notes.
3. **Performance Analytics:** transparent activity and longitudinal performance summaries based on recorded events.
4. **Professional Activity Library:** searchable, localized, versioned activities with explicit specialist-review status.
5. **Specialist Assistant:** assist with organizing notes, drafting summaries, and finding approved activities; all generated content requires specialist review.
6. **Centers & Teams:** future organization management, staff roles, beneficiary assignment, controlled collaboration, and tenant-isolated records.

## Roles
- **Specialist:** manages beneficiaries, goals, sessions, activities, observations, and reports.
- **Beneficiary:** participates in age-appropriate activities, in AR or 2D.
- **Parent / guardian:** accesses only information explicitly shared with them and permitted by consent.
- **Center administrator:** manages center membership and operational settings within a restricted tenant boundary.

## Product principles
1. The specialist remains responsible for professional decisions.
2. Activity scores describe performance within an activity; they are not diagnoses.
3. No clinical efficacy claims without appropriate evidence and validation.
4. Offline-first operation for core workflows.
5. Age-appropriate experiences for children, adolescents, and adults.
6. Accessibility, short sessions, and safe interaction are first-class requirements.
7. Collect the minimum data necessary; no continuous recording or facial/emotion analysis.
8. No advertising and no unnecessary personal data collection.
9. Cloud sync is optional and deferred until privacy and security controls are independently reviewed.
10. All six capabilities share one governed data model and permission system.

## Initial activity families
- Visual and auditory discrimination
- Shape and object matching
- Short-term memory and sequencing
- Attention and focus
- Phonological awareness and language foundations
- Number recognition and basic numerical concepts
- Visual-motor coordination

Activities must be reviewed by an appropriately qualified specialist before being described or used as intervention protocols.

## First prototype scope
- ATHEER-branded native Android shell
- Specialist dashboard shell
- Synthetic beneficiary profile
- One session workflow
- One Unity shape-matching activity
- 2D fallback for unsupported devices
- Validated local persistence of session and activity result
- CI-generated debug APK artifact

## Explicit non-goals
- Autonomous diagnosis or treatment recommendations
- Automated interpretation of emotion, facial expressions, or behavior from camera/microphone
- Always-on camera or microphone
- Cloud dependency for core use
- Unreviewed user scripts or arbitrary executable activities
- Public sharing of beneficiary data
