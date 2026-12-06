# Engineering approach

## Objectives and scope

InvoLab is an AI-assisted software engineering showcase and a local invoice-generation application. It explores separation of calculation, API, UI, and PDF rendering responsibilities, plus verification of a document-generation pipeline. It is not a production-ready commercial product.

The current application runs on loopback and reads business configuration from an external local file. It has no database, authentication, multi-user access, cloud service, or invoice history. See [requirements](REQUIREMENTS.md), [architecture](ARCHITECTURE.md), and [roadmap](ROADMAP.md) for implemented scope and limits.

## Milestone-driven development

The repository contains six milestone plans and completion reports:

1. Spring Boot PDF proof of concept.
2. Framework-independent invoice calculations.
3. Validated external configuration.
4. German invoice PDF generation.
5. React frontend, backend preview, and packaged frontend.
6. InvoLab identity, footer build metadata, Maven-managed frontend toolchain, and project documentation.

The reports are retained as historical records. Their environment details and test counts describe the verification recorded for those milestones; they are not current-run results. A consistent template for future reports is in [milestones/REPORT_TEMPLATE.md](milestones/REPORT_TEMPLATE.md).

## Architecture and decision-making

Requirements are documented in [REQUIREMENTS.md](REQUIREMENTS.md); current component responsibilities and request flows are in [ARCHITECTURE.md](ARCHITECTURE.md). The [decision baseline](DECISIONS.md) captures current constraints but is not a chronological ADR history. The repository had no ADR directory when inspected; [ADR guidance](architecture/decisions/README.md) establishes a forward-only format without inventing decision dates or historical rationale.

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

Maven currently automates frontend installation, Vite build, frontend tests, and Java tests during the local build lifecycle. No `.github/workflows/` directory, hosted CI workflow, release pipeline, or deployment automation is present. Do not describe the local Maven lifecycle as GitHub Actions CI/CD.

A future CI workflow could run the existing checks using synthetic configuration and avoid publishing secrets or generated invoice data. No workflow is currently approved or implemented.

## Engineering observations

The following lessons are grounded in the architecture and milestone reports:

- Keeping the calculation service framework-independent makes it reusable by preview and PDF paths.
- Sharing one coordinator avoids divergence in configured defaults between preview and PDF generation.
- Testing generated PDFs requires content/font/page verification in addition to HTTP assertions.
- External configuration and synthetic test values keep private business data out of source control and automated tests.
- Milestone plans and reports preserve decisions and verification context, but current behavior should still be confirmed against code.

These are synthesized observations, not quotations from undocumented AI conversations.
