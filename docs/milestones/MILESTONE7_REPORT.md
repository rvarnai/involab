# Milestone 7: GitHub Actions CI/CD and Synthetic Render Demo — Completion Report

## Objectives

Add repository-side CI, SonarCloud analysis, versioned container publishing, and a Render deployment path while preserving loopback as the local default. The unauthenticated remote demo is restricted to synthetic configuration.

## Scope

Milestone 7 is complete. The workflow, Maven, Docker, runtime, and documentation changes are implemented. This report records the local verification performed during implementation and distinguishes it from hosted behavior.

## Technical Decisions

- Follow the TaxFormula SonarCloud configuration pattern: organization/project metadata in the POM and a JaCoCo XML report for Java coverage.
- Continue to use Maven-managed Node.js/npm for the frontend; GitHub Actions does not need a separate system Node installation.
- Keep local server defaults at `127.0.0.1:8080`; environment variables can configure the host and Render-assigned port.
- Load Render's `application-local.yml` from `/etc/secrets/`, exclude that filename from Docker build context, and grant the non-root runtime user access to Render's secret-file group.
- Restrict the public unauthenticated demo to synthetic values. Do not configure real invoice, banking, or personal data remotely.
- Make next-version preparation serialized and safe to rerun by reusing existing branches and pull requests and skipping an already merged next-version PR.

## Implementation

- Added SonarCloud organization/project properties and Maven JaCoCo report generation. CI skips SonarCloud on fork pull requests, where secrets are unavailable, while still running build and test verification.
- Configured Dependabot for Maven, frontend npm dependencies, and GitHub Actions.
- Added runtime placeholders for `SERVER_ADDRESS` and `PORT`, retaining loopback and port 8080 as defaults.
- Configured the Docker image to activate the `local` profile and load external configuration from `/etc/secrets/`; the app remains non-root and is added to group `1000` for Render secret-file access.
- Added concurrency controls to release workflows and idempotent next-version branch/PR reuse.
- Updated `AGENTS.md`, README, architecture, requirements, decision baseline, roadmap, engineering approach, ADR index, and milestone documentation.

## Testing and Verification

| Check | Result |
| --- | --- |
| `./mvnw --batch-mode --no-transfer-progress clean verify` | **BUILD SUCCESS**; 19 frontend tests and 34 backend tests passed. |
| JaCoCo XML generation | Passed; `target/site/jacoco/jacoco.xml` was generated. |
| Changed workflow/Docker/POM/docs whitespace check | Passed for the selected changed paths. |
| Markdown link and whitespace check | Passed for 33 Markdown files across the README and `docs/`. |
| Workflow and Dependabot YAML parsing | Passed for all four workflows and the Dependabot configuration. |
| Embedded GitHub workflow shell syntax | Passed `bash -n` for block scripts in all four workflows. |

SonarCloud analysis, the release workflows, GHCR publishing, Render secret-file access, and Render deployment were not run from this local environment. Docker and `actionlint` were unavailable locally, so the image build and full workflow linting are not represented as locally verified checks.

## Challenges

The existing application defaults to loopback and validates required business configuration at startup. The container therefore needs explicit remote bind/port settings and an externally mounted profile configuration. Render's secret-file permission model also requires the non-root user to belong to group `1000`.

## Lessons Learned

- CI can use the Maven lifecycle to build and test both the Java backend and React frontend without a runner-installed npm.
- SonarCloud authentication alone is insufficient; the project key, organization, and coverage report configuration also belong in the repository's build setup.
- A remote container deployment changes the runtime boundary even when local defaults remain loopback-only; keep remote demo data synthetic while authentication is absent.
- Release automation should tolerate reruns and concurrent dispatches without creating duplicate branches or pull requests.

## Remaining Work

No Milestone 7 implementation work remains. The unauthenticated public demo remains synthetic-data-only; authentication and production use are outside this milestone.
