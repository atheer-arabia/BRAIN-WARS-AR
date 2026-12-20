# Privacy and Data Protection Baseline

This document is an engineering baseline, not legal advice or a substitute for a jurisdiction-specific privacy assessment.

## Data minimization
- Use synthetic data in development, demos, screenshots, and automated tests.
- Do not collect data unless a defined product function requires it.
- Do not record audio or video continuously.
- Do not perform facial recognition or facial-emotion inference.
- Do not include advertising or third-party tracking in beneficiary workflows.

## Children and consent
Before deployment involving children, define and implement guardian consent, age-appropriate notices, role-based access, and processes for consent withdrawal and deletion requests. Obtain qualified legal and safeguarding review for deployment jurisdictions.

## Access control
- Separate specialist, beneficiary, guardian, and administrative permissions.
- Guardians see only information explicitly authorized for sharing.
- Specialist-only notes remain private unless deliberately shared through an approved workflow.
- Enforce authorization on the data layer, not only in the user interface.

## Storage and transmission
- Keep core workflows local-first.
- Protect local data at rest and secrets in platform-approved secure storage.
- Use authenticated, encrypted transport for any future synchronization.
- Define retention, backup, deletion, and incident-response procedures before production use.

## Repository rules
Never commit real beneficiary or guardian information, session notes, identifiable reports, access tokens, passwords, API keys, production environment files, Android signing keys, or keystore passwords.

## Release gate
No real beneficiary data may be used until a documented privacy and security review, threat assessment, consent flow, and access-control tests have been completed.
