# Repository Guidelines

## Project Structure & Module Organization

The Java application is under `src/main/java/at/rvarnai/involab`, organized into `config/`, `invoice/`, `pdf/`, and `web/`. The React + TypeScript frontend is under `frontend/`; Vite builds it into `frontend/dist`, which Maven copies into the Spring Boot static resources. The fixed Thymeleaf invoice template, server settings, bundled Noto Sans fonts, and font license are under `src/main/resources/`. Automated tests are under `src/test/java/` and `frontend/src/`.

## Build, Test, and Development Commands

Use JDK 25 and Maven. Maven installs pinned Node.js/npm versions under the ignored `.frontend-tools/` directory for Maven build and test goals, so Maven does not require a system npm on its `PATH`. Direct frontend commands (`npm --prefix frontend test`, `npm --prefix frontend run build`, and `npm --prefix frontend run dev`) require Node.js and npm; `.nvmrc` selects the project Node.js version. `mvn test` runs frontend and backend tests; `mvn package` builds the executable JAR. Vite proxies `/api` to Spring Boot. Run the backend with the `local` profile and external configuration described in `README.md`. The PDF endpoint is `POST http://127.0.0.1:8080/api/invoices/pdf`. GitHub Actions uses `./mvnw --batch-mode --no-transfer-progress clean verify`; run the documented checks before submitting changes and do not rely on IDE-only steps.

## Coding Style & Naming Conventions

Follow standard Java and TypeScript conventions, favor descriptive names, and keep modules focused. `InvoiceCalculationService` is framework-independent and owns invoice derivation and financial calculations; both preview and PDF flows must use the shared calculation coordinator. React may validate input and format backend values but must not calculate invoice amounts, VAT, gross totals, invoice numbers, or invoice dates. Use `InvoiceData` as the authoritative source for calculated values.

## Testing Guidelines

Backend tests use JUnit through Spring Boot Test and PDFBox; frontend tests use Vitest and Testing Library. Cover API validation, coordinator reuse, PDF structure/fonts/text, frontend validation, preview, errors, and download. Name tests for the behavior they verify and run `mvn test`. Add regression coverage when fixing a defect.

## Commit & Pull Request Guidelines

There is no Git history to establish a commit message convention. Use concise imperative commit subjects (for example, `Add invoice validation`) and keep each commit focused. Pull requests should explain the change and its motivation, list relevant checks and their results, and link related issues. Include screenshots for user-facing visual changes when applicable.

## Security & Configuration

Keep all personal and business configuration in `~/.config/involab/application-local.yml` for local runs, or in the externally mounted `/etc/secrets/application-local.yml` for the Render demo. Both use Spring Boot's `local` profile and the `involab` prefix. Protect local files with mode 600 and ensure configuration files remain ignored by Git and Docker. Never commit actual configuration values. The public Render demo must use synthetic values only because the application has no authentication. Do not log banking or personal configuration unnecessarily.

## GitHub Actions and Deployment

Workflows live under `.github/workflows/`. Keep action references pinned to full commit SHAs and job permissions limited to required operations. CI runs Maven verification and SonarCloud analysis; Sonar is skipped for fork pull requests where secrets are unavailable. The Sonar organization/project key belong in `pom.xml`, while `SONAR_TOKEN` is configured as a GitHub Actions secret. `GITHUB_TOKEN` is supplied by GitHub and its write permissions are declared in each workflow. Do not put secret values in workflow files or documentation.

The release workflow publishes versioned Docker images to GHCR and triggers the configured Render deploy hook. The container defaults to loopback locally; Render must set `SERVER_ADDRESS=0.0.0.0` and provide its assigned `PORT`. The Render secret file must be readable by the non-root container user. Keep this deployment synthetic-only; remote access does not make the application suitable for real financial records.
