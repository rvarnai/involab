# ADR 0007: Add GitHub Actions CI/CD and a synthetic Render demo

- Status: Accepted
- Date: 2026-12-06

## Context

The project has Maven-managed frontend and backend verification, a Docker image, and an external-configuration model. Milestone 7 adds hosted CI and a tagged delivery path. The current application has no authentication and is not production-ready, so remote use is restricted to synthetic configuration.

Evidence: [Milestone 7 report](../../milestones/MILESTONE7_REPORT.md)

## Decision

- Use GitHub Actions to run Maven verification and SonarCloud analysis, prepare releases, publish tagged Docker images to GHCR, create GitHub Releases, and trigger the Render demo deployment.
- Keep SonarCloud and deployment credentials in GitHub Actions secrets; do not store secret values in the repository.
- Load Render configuration from an external secret file at `/etc/secrets/application-local.yml`.
- Use synthetic configuration only in the public unauthenticated Render demo. Keep local server binding at loopback by default and configure the remote bind address and port through environment variables.

## Consequences

- Frontend build/tests and backend tests run through the same Maven lifecycle locally and in CI.
- The Render service requires maintainer-side configuration for the secret file, assigned port, public bind address, and GHCR image.
- Hosted workflow and deployment success must be verified independently; repository configuration alone is not evidence that the remote service is operational.
- The public demo must not contain real invoice, banking, or personal data.
