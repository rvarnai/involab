# Engineering approach

## Objectives and scope

InvoLab is an AI-assisted software engineering showcase and a local invoice-generation application. It explores separation of calculation, API, UI, and PDF rendering responsibilities, plus verification of a document-generation pipeline. It is not a production-ready commercial product.

The application runs on loopback by default and reads business configuration from an external file. An unauthenticated Render demo is configured for synthetic data only. It has no database, authentication, multi-user access, or invoice history. See [requirements](REQUIREMENTS.md), [architecture](ARCHITECTURE.md), and [roadmap](ROADMAP.md) for scope and limits.

## Milestone-driven development

The repository contains seven milestone plans and reports:

1. Spring Boot PDF proof of concept.
2. Framework-independent invoice calculations.
3. Validated external configuration.
4. German invoice PDF generation.
5. React frontend, backend preview, and packaged frontend.
6. InvoLab identity, footer build metadata, Maven-managed frontend toolchain, and project documentation.
7. GitHub Actions CI, SonarCloud analysis, container publishing, and synthetic Render demo deployment.

The reports are retained as historical records. Their environment details and test counts describe the verification recorded for those milestones; they are not current-run results. A consistent template for future reports is in [milestones/REPORT_TEMPLATE.md](milestones/REPORT_TEMPLATE.md).

## Architecture and decision-making

Requirements are documented in [REQUIREMENTS.md](REQUIREMENTS.md); current component responsibilities and request flows are in [ARCHITECTURE.md](ARCHITECTURE.md). The [decision baseline](DECISIONS.md) captures current constraints; [ADRs](architecture/decisions/README.md) record selected architectural decisions and identify retrospective evidence where applicable.

Important invariants include:

- `InvoiceCalculationService` owns invoice-derived fields and financial calculations.
- Preview and PDF flows share the same calculation coordinator.
- The frontend validates input and formats backend values; it does not calculate invoice totals or dates.
- Business and banking details remain in external local configuration; tests and tracked examples use synthetic values.
- The renderer uses the fixed template and bundled fonts, with the original supplied PDF no longer retained.

## Review and quality practices

The codebase has Java tests through Spring Boot Test/JUnit and PDFBox, and frontend tests through Vitest, jsdom, and Testing Library. Maven uses a pinned, project-local Node/npm toolchain to integrate frontend install/build/test phases with the backend lifecycle, without relying on a globally installed npm. `mvn test` is the documented combined test command; `mvn package` builds the executable JAR.

Recommended review checks for future changes:

- Verify behavior against requirements and inspect actual implementation rather than relying on plans.
- Preserve the shared calculation authority and avoid financial calculations in the frontend or template.
- Use synthetic configuration in tests and examples; do not log or commit real business/banking data.
- For PDF changes, check extracted text, dimensions, fonts, and layout—not just successful endpoint status.
- Run the relevant frontend/backend tests and build commands; report exact commands and results.
- Review documentation claims against source and current workflows before describing functionality as complete.

These are project quality expectations, not evidence that every historical contribution followed an identical review procedure.

## CI/CD philosophy and current state

Maven automates frontend installation, Vite build, frontend tests, and Java tests during the local build lifecycle. GitHub Actions runs the same Maven verification, then SonarCloud analysis; tagged releases publish Docker images to GHCR, create GitHub Releases, and trigger a Render deployment. GitHub secrets and Render secret files are configured outside the repository. Hosted verification is recorded separately from local checks; do not claim SonarCloud or Render succeeded without a confirmed remote run.

The public Render demo must use synthetic configuration because it has no authentication. It is an engineering showcase, not a secure production service. Keep remote access and real financial data out of scope unless security and access control are separately designed and reviewed.

## Engineering observations

The following lessons are grounded in the architecture and milestone reports:

- Keeping the calculation service framework-independent makes it reusable by preview and PDF paths.
- Sharing one coordinator avoids divergence in configured defaults between preview and PDF generation.
- Testing generated PDFs requires content/font/page verification in addition to HTTP assertions.
- External configuration and synthetic test values keep private business data out of source control and automated tests.
- Milestone plans and reports preserve decisions and verification context, but current behavior should still be confirmed against code.

These are synthesized observations, not quotations from undocumented AI conversations.
