# ADR 0006: Rebrand the project

- Status: Accepted
- Date: 2026-12-06

## Context

Milestone 6 rebrands the project to InvoLab as an AI-assisted engineering showcase and renames packages. A footer is added to UI to display frontend/backend build metadata. Project documentation is improved and Maven-managed Node.js/npm provisioning is introduced to make the project platform independent.

Evidence: [Milestone 5 report](../../milestones/MILESTONE5_REPORT.md), [Milestone 6 report](../../milestones/MILESTONE6_REPORT.md), commit `dac3b19`.

## Decision

- Rebrand the project to InvoLab and update documents accordingly.
- Rename groupId to `at.rvarnai:involab` and artifactId to `involab`.
- Rename packages to `at.rvarnai.involab`.
- Rename script files to `*-involab.sh`.
- Add a footer with InvoLab branding, the GitHub repository link, copyright year, and build version.
- Integrate Node.js/npm provisioning in Maven build.

## Consequences

- The project is rebranded.
- Footer displays copyright and build information.
- Maven configuration provisions Node.js/npm for the build.
- Documentation is improved and reorganized to reflect the current project identity and engineering approach.
