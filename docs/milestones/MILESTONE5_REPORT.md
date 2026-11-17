# Milestone 5: React Frontend — Completion Report

## Delivered

Implemented the approved frontend and backend preview workflow. The React + TypeScript application lives in `frontend/`, uses Vite, plain CSS, Fetch, and Vitest, and is packaged into the existing Spring Boot executable JAR. Development runs Vite on `127.0.0.1:5173`, proxying `/api` to Spring Boot on `127.0.0.1:8080`.

The UI initializes the selected year and month from the local current date, fetches and displays non-sensitive hourly-rate/VAT/currency defaults, validates inputs, previews amounts and invoice-derived fields from Java, and downloads the PDF using the server-provided attachment filename. React formats values but does not calculate invoice amounts, VAT, gross totals, invoice numbers, or invoice dates.

Added `GET /api/invoices/defaults` with only `hourlyRate`, `vatRate`, and `currency`, and `POST /api/invoices/preview` using the existing request validation. Both preview and PDF generation call `InvoiceCalculationCoordinator`, which delegates all invoice calculations to the unchanged, framework-independent `InvoiceCalculationService`. The existing `POST /api/invoices/pdf` contract remains compatible.

Maven invokes `npm ci`, `npm run build`, and `npm test`; Vite output is included under `BOOT-INF/classes/static/`. Node/npm are build-time requirements only. The existing external configuration is unchanged at `~/.config/invoice-generator/application-local.yml`, loaded with Spring's `local` profile and external configuration support.

## Main Files

- Backend: `InvoiceCalculationCoordinator`, `InvoiceDefaultsController` / response, `InvoicePreviewController` / service / response; `InvoicePdfService` now uses the shared coordinator.
- Frontend: `frontend/src/App.tsx`, `api/`, `components/`, `validation/`, `formatting/`, and their Vitest suites; Vite/npm configuration and lockfile are under `frontend/`.
- Build: `pom.xml` builds and tests the frontend; `.gitignore` excludes `frontend/node_modules/` and `frontend/dist/`.
- Docs: `README.md`, `AGENTS.md`, requirements, architecture, decisions, summary, and the Milestone 5 plan were updated.

## Verification

All commands ran with Java `25.0.5.0.3` and the configured Node.js/npm toolchain.

| Command | Result |
| --- | --- |
| `npm test` | Passed: 5 test files, 18 tests |
| `npm run build` | Passed: TypeScript check and Vite production build |
| `mvn test` | Passed: 33 tests, 0 failures, 0 errors, 0 skipped; Maven also ran all 18 frontend tests |
| `mvn package` | Passed; Maven also built the frontend, ran 18 frontend tests, and ran 33 Java tests |
| `mvn clean package` | Passed with the same test totals; clean build removed stale hashed assets |

The executable JAR contains `BOOT-INF/classes/static/index.html` and the current hashed JS/CSS assets. Launched the JAR using the existing external local configuration: `GET /` returned HTTP 200 HTML, the referenced JavaScript returned HTTP 200, defaults returned only the three approved fields, and a synthetic preview request returned HTTP 200 with backend-calculated fields. The listening socket was `[::ffff:127.0.0.1]:8080`, the IPv4-mapped loopback address; no non-loopback listener was present. The process was stopped after verification. No confidential invoice PDF was generated.

## Deviations and Notes

- Preserved the already existing `application-local.yml` filename and location; it was not renamed to `.yaml`.
- Maven uses `exec-maven-plugin` with the installed Node/npm toolchain, so Node/npm must be available for Maven builds but are not required to run the packaged JAR.
- Maven emits upstream JDK 25 warnings for Mockito's dynamic agent attachment and legacy `sun.misc.Unsafe`; these did not fail tests or packaging.
- No database, authentication, cloud service, Docker, or frontend financial-calculation implementation was added. No real business configuration was added to tracked files.
