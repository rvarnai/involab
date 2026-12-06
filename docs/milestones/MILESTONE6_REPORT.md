# Milestone 6: InvoLab Identity, Footer Metadata, Build Portability, and Documentation — Completion Report

## Objectives

Align the repository and application presentation with the InvoLab identity, show authoritative frontend/backend build metadata in the footer, and improve the project documentation as an AI-assisted engineering showcase.

## Scope

The current worktree contains the InvoLab project/package rename, the footer and application metadata API, and the documentation improvements described below. This report reflects changes staged or created in the worktree during the session; it does not imply that they have been committed, merged, released, or deployed.

No invoice calculation rules, PDF generation behavior, or business configuration semantics were changed as part of this milestone. No application/runtime dependency or CI workflow was added; the existing Maven frontend invocation was replaced with a build plugin that manages Node/npm.

## Technical Decisions

- Keep the frontend version sourced from `frontend/package.json`.
- Generate backend version metadata with the Spring Boot Maven `build-info` goal and include the root POM description as build metadata.
- Pin Node.js `26.13.1` and npm `11.20.0` in the Maven frontend build and cache them under the ignored project-local `.frontend-tools/` directory. This avoids reliance on an IDE or system `PATH`; initial setup requires downloads.
- Serve the backend version and description from `GET /api/application-info`; do not duplicate them as frontend constants.
- Preserve the established human-led AI collaboration model while clearly separating declared roles from unrecorded historical contributions.
- Do not create retrospective ADRs where dates or original rationale are unavailable. Add forward-looking ADR guidance instead.
- Report the absence of GitHub Actions, release, and deployment workflows explicitly; Maven build lifecycle automation is local automation, not hosted CI/CD.

## Implementation

### Project identity

- Maven coordinates and project metadata now identify `at.rvarnai:involab`.
- Java application and test packages use `at.rvarnai.involab`.
- Frontend package metadata and launcher script names use InvoLab naming.
- The repository guidance and overview use the current package and project identity.
- Replaced the system-`npm` `exec-maven-plugin` calls with `frontend-maven-plugin` executions for Node/npm installation, `npm ci`, frontend build, and frontend tests.

### Footer and application metadata

- Added a footer with InvoLab branding, the GitHub repository link, copyright year, and frontend version.
- The backend supplies its build version and description through `GET /api/application-info`; the description comes from the main POM.
- The frontend fetches this metadata and displays the backend version alongside the frontend package version. Metadata-load errors are surfaced rather than hidden behind a hardcoded backend value.
- Added frontend and backend coverage for footer rendering and Maven build metadata.

### Documentation

- Reworked `README.md` as the project entry point with accurate setup, external configuration, frontend development, PDF request, build/test, scope, status, Maven-managed toolchain, and documentation links.
- Reorganized architecture and clarified the current decision baseline and implemented API requirements.
- Added AI-collaboration, engineering-approach, and roadmap documentation.
- Added forward-only ADR guidance without backdating historical decisions.
- Added a milestone index and future report template; preserved the historical meaning of Milestones 1–5 and corrected the Milestone 1 report's obsolete self-reference.
- Clarified that “production build” in historical docs refers to build/package output, not commercial or production readiness.

## Testing and Verification

The following checks were run during this session:

| Check | Result |
| --- | --- |
| `npm --prefix frontend run build` | Passed: TypeScript check and Vite production build. |
| `npm --prefix frontend test` | Passed: 5 test files, 19 tests. |
| `mvn clean verify -Dstyle.color=never` with NVM's Node/npm removed from `PATH` | `BUILD SUCCESS`; Maven used the pinned Node.js/npm toolchain, ran the frontend build and all 19 frontend tests, ran 34 backend tests with 0 failures, 0 errors, and 0 skipped, and produced the repackaged executable JAR. |
| Markdown link/anchor validation | Passed for 24 Markdown documents, including the root README. |
| `git diff --check HEAD` | Passed for staged and unstaged changes. |

No packaged-JAR launch smoke test, GitHub Actions workflow, release automation, or deployment was performed or implemented as part of this milestone. Historical test results in Milestones 1–5 remain period-specific.

## Challenges

The footer is part of a static React frontend, while its backend version and description are Maven build properties. The implementation therefore generates Spring Boot build metadata and exposes the required values through an API instead of relying on duplicated frontend literals. IntelliJ's Maven process did not inherit the NVM-managed npm path, so the Maven build was changed to install the pinned toolchain itself. Frontend type-checking and tests also caught JSX/test callback issues during implementation; these were corrected before the successful combined Maven run.

## Lessons Learned

- A static frontend can display authoritative backend metadata through a narrow API while sourcing its own version from its own package manifest.
- Maven build metadata must include the POM description explicitly when the frontend needs that value at runtime.
- Repository documentation should distinguish generated production-mode artifacts from production readiness and local build automation from hosted CI/CD.
- Maven-managed frontend tooling avoids IDE-specific PATH configuration and makes the project build reproducible across supported operating systems.
- Historical milestones should not be retroactively rewritten to suggest tools, decisions, or verification that were not recorded.

## Remaining Work

- No future milestone priority, owner, or target date is established.
- GitHub Actions CI remains a candidate only; no workflow is present.
- Historical ADR dates/rationales and per-tool contribution history are unavailable and remain undocumented.
- A packaged-JAR launch smoke check after these changes was not performed in this milestone.

## Files Changed

- **Project identity/build:** `pom.xml`, `.gitignore`, `frontend/package.json`, `frontend/package-lock.json`, `AGENTS.md`, `scripts/launch-involab.sh`, `scripts/stop-involab.sh`, Java packages under `src/main/java/at/rvarnai/involab/` and `src/test/java/at/rvarnai/involab/`.
- **Footer/API:** `frontend/src/App.tsx`, `frontend/src/App.test.tsx`, `frontend/src/styles.css`, `frontend/src/api/invoiceApi.ts`, `frontend/src/api/types.ts`, `frontend/tsconfig.json`, `src/main/java/at/rvarnai/involab/web/ApplicationInfoController.java`, `src/main/java/at/rvarnai/involab/web/ApplicationInfoResponse.java`, and `src/test/java/at/rvarnai/involab/web/InvoiceControllerIntegrationTest.java`.
- **Documentation:** `README.md`, `AGENTS.md`, architecture/requirements/decision/summary docs, AI collaboration, engineering approach, roadmap, ADR guidance, milestone index/template, and `MILESTONE6_PLAN.md` / `MILESTONE6_REPORT.md`.

The file inventory describes the worktree at the time of this report; some paths are renames of existing files. It is not a claim that the changes have been committed.
