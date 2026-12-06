# ADR 0003: Keep business configuration external to the repository

- Status: Accepted
- Date: 2026-11-17

## Context

Milestone 3 adds typed, validated configuration for company, recipient, payment, contract, and default values. Local configuration is not stored in Git, the structure and synthetic values are documented in README.md.

Evidence: [Milestone 3 report](../../milestones/MILESTONE3_REPORT.md)

## Decision

Keep real business values in external local configuration, loaded with the `local` Spring profile. Keep tracked examples and automated test configuration synthetic.

## Consequences

- Personal and business configuration is kept separate from source code and version control.
- Developers must create and protect their own local configuration before running the application.
- Configuration is validated at startup, so incomplete or invalid local values prevent successful startup.
- Tests can run without real business data.
