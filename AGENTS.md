# Repository Guidelines

## Project Structure & Module Organization

The Java application is under `src/main/java/at/rvarnai/involab`, organized into `config/`, `invoice/`, `pdf/`, and `web/`. The React + TypeScript frontend is under `frontend/`; Vite builds it into `frontend/dist`, which Maven copies into the Spring Boot static resources. The fixed Thymeleaf invoice template, server settings, bundled Noto Sans fonts, and font license are under `src/main/resources/`. Automated tests are under `src/test/java/` and `frontend/src/`.

## Build, Test, and Development Commands

Use JDK 25 and Maven. Maven installs pinned Node.js/npm versions under the ignored `.frontend-tools/` directory for Maven build and test goals, so Maven does not require a system npm on its `PATH`. Direct frontend commands (`npm --prefix frontend test`, `npm --prefix frontend run build`, and `npm --prefix frontend run dev`) require Node.js and npm; `.nvmrc` selects the project Node.js version. `mvn test` runs frontend and backend tests; `mvn package` builds the executable JAR. Vite proxies `/api` to Spring Boot. Run the backend with the `local` profile and external configuration described in `README.md`. The PDF endpoint is `POST http://127.0.0.1:8080/api/invoices/pdf`. Run the documented checks before submitting changes; do not rely on IDE-only steps.

## Coding Style & Naming Conventions

Follow standard Java and TypeScript conventions, favor descriptive names, and keep modules focused. `InvoiceCalculationService` is framework-independent and owns invoice derivation and financial calculations; both preview and PDF flows must use the shared calculation coordinator. React may validate input and format backend values but must not calculate invoice amounts, VAT, gross totals, invoice numbers, or invoice dates. Use `InvoiceData` as the authoritative source for calculated values.

## Testing Guidelines

Backend tests use JUnit through Spring Boot Test and PDFBox; frontend tests use Vitest and Testing Library. Cover API validation, coordinator reuse, PDF structure/fonts/text, frontend validation, preview, errors, and download. Name tests for the behavior they verify and run `mvn test`. Add regression coverage when fixing a defect.

## Commit & Pull Request Guidelines

There is no Git history to establish a commit message convention. Use concise imperative commit subjects (for example, `Add invoice validation`) and keep each commit focused. Pull requests should explain the change and its motivation, list relevant checks and their results, and link related issues. Include screenshots for user-facing visual changes when applicable.

## Security & Configuration

Keep all personal and business configuration in `~/.config/involab/application-local.yml`, loaded with Spring Boot's `local` profile and external configuration support under the `involab` prefix. Protect it with mode 600 and ensure local YAML files are ignored by Git. Never commit the file or actual configuration values. Document setup with placeholders only. Do not log banking or personal configuration unnecessarily.
