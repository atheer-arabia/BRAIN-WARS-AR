# Privacy and Data Protection Baseline

This document is an engineering baseline, not legal advice or a substitute for a jurisdiction-specific privacy assessment.

## Data minimization
- Use synthetic data in development, demos, screenshots, and automated tests.
- Do not collect data unless a defined product function requires it.
- Do not record audio or video continuously.
- Do not perform facial recognition or facial-emotion inference.
- Do not include advertising or third-party tracking in beneficiary workflows.

## Three-role access model
- **Teacher:** manages assigned student profiles, goals, learning plans, sessions, and progress records.
- **Guardian:** accesses only linked student profiles and individual fields explicitly shared by the teacher, after verification and valid consent where required.
- **Student:** accesses only their own age-appropriate assigned activities and permitted progress feedback.
- Role values are constrained to teacher, guardian, and student. No center, clinic, organization, or staff-network role is part of the current product scope.

## Children and consent
Before deployment involving children, define and implement guardian consent, age-appropriate notices, role-based access, and processes for consent withdrawal and deletion requests. Obtain qualified legal and safeguarding review for deployment jurisdictions. A guardian link alone is not consent to disclose every student record.

## Field-level sharing
- A guardian link must be verified and active.
- A valid consent record is required for student data sharing.
- Each guardian-visible field requires a separate active sharing grant.
- Revoked links, consent, or grants must immediately deny access in the local data layer.
- Teacher-private notes are never shared by default.
- Guardian home-practice feedback is visible to the teacher, not other guardians or students.
- UI hiding is not an access-control boundary; every read path must enforce authorization.

## Storage and transmission
- Keep core workflows local-first.
- Protect local data at rest and secrets in platform-approved secure storage.
- Use authenticated, encrypted transport for any future synchronization.
- Define retention, backup, deletion, and incident-response procedures before production use.

## Repository rules
Never commit real beneficiary or guardian information, session notes, identifiable reports, access tokens, passwords, API keys, production environment files, Android signing keys, or keystore passwords.

## Release gate
No real beneficiary data may be used until a documented privacy and security review, threat assessment, consent flow, and access-control tests have been completed.
