# Milestone 6: InvoLab Identity, Footer Metadata, Build Portability, and Documentation

## Objective and Context

Align the application and repository documentation with the InvoLab identity and its role as a human-led, AI-assisted engineering showcase. Add a footer that displays application identity and both frontend and backend build metadata without embedding the Maven description or backend version as frontend literals. Make Maven frontend builds independent of a machine-specific Node/npm `PATH`.

This plan describes the work represented by the uncommitted changes and the implementation history recorded in this session. It does not imply a commit, release, deployment, or production-readiness claim.

## Scope

- Align Maven coordinates, Java package paths, frontend package identity, and launcher script names with InvoLab.
- Generate Spring Boot build metadata including the main POM description.
- Expose the backend version and description through a small application-info API response.
- Add the application footer with the repository link, current-year copyright, frontend package version, backend Maven version, and POM description.
- Install the pinned Node.js/npm toolchain through Maven so clean builds work in IntelliJ, terminal, and CI environments without a system npm installation.
- Improve project documentation, navigation, roadmap status, AI-collaboration guidance, and milestone reporting.
- Preserve Milestones 1–5 as historical records; avoid inventing AI contributions, ADR dates, or unverified future commitments.

## Out of Scope

- Changing invoice calculation rules, PDF behavior, configuration semantics, or frontend invoice workflows.
- Adding application/runtime dependencies, a database, authentication, cloud hosting, or invoice persistence.
- Adding a GitHub Actions workflow, release pipeline, or deployment automation.
- Reconstructing missing historical AI conversations or ADR rationale.

## Proposed Implementation

1. **Project identity:** Update Maven project coordinates/name/description, Java package declarations and paths, frontend package name, and launcher script names to use InvoLab.
2. **Build portability:** Use `frontend-maven-plugin` to install pinned Node.js/npm versions in an ignored project-local directory and run frontend install/build/test goals without depending on system `PATH`.
3. **Build metadata:** Configure the Spring Boot Maven plugin to generate backend build information and include `${project.description}` as an additional property.
4. **Application info API:** Add `GET /api/application-info`, returning the Maven backend version and description without exposing business configuration.
5. **Footer:** Read the frontend version from `frontend/package.json`; fetch the backend version and description from the API; render the InvoLab footer and report metadata load errors rather than substituting a fabricated backend value.
6. **Verification:** Add focused frontend and backend coverage; run the Maven lifecycle that builds/tests the frontend and backend.
7. **Documentation:** Make the README the project entry point, document the Maven-managed frontend toolchain and actual CI/CD status, add AI-collaboration, engineering approach, roadmap, ADR guidance, and a milestone index/report template.

## Verification Plan

- Run the frontend TypeScript/Vite build and frontend tests.
- Run `mvn clean verify` to verify Maven-managed Node/npm installation, generated build metadata, application-info API, frontend/backend suites, and JAR packaging.
- Validate local Markdown paths/anchors and run `git diff --check`.
- Do not claim hosted CI or deployment verification unless separately performed.

## Completion Status

The implementation represented by this plan is present in the current worktree. The completion report records the changes and verification evidenced in this session. No new invoice calculation behavior or deployment pipeline is included.
