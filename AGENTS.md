# Repository Guidelines

## Project Structure & Module Organization

The Java application is under `src/main/java/com/invoicegenerator/`, organized into `config/`, `invoice/`, `pdf/`, and `web/`. The fixed Thymeleaf invoice template, server settings, bundled Noto Sans fonts, and font license are under `src/main/resources/`. Automated tests are under `src/test/java/`. Project requirements, decisions, and the sole invoice layout specification are in `docs/`.

## Build, Test, and Development Commands

Use JDK 25 and Maven. Run `mvn test` for the automated test suite, `mvn spring-boot:run` to start the local server, and `mvn package` to build the executable JAR. Run the application with the `local` profile and external configuration described in `README.md`. The PDF endpoint is `POST http://127.0.0.1:8080/api/invoices/pdf`. Run the documented checks before submitting changes; do not rely on IDE-only steps.

## Coding Style & Naming Conventions

Follow standard Java conventions, favor descriptive names, and keep modules focused. `InvoiceCalculationService` is framework-independent and owns invoice derivation and financial calculations; do not duplicate those calculations in web, PDF, or template layers. Use `InvoiceData` as the authoritative source for calculated values. Do not add React unless requested.

## Testing Guidelines

Tests use JUnit through Spring Boot Test and PDFBox to verify calculation integration, request validation, PDF structure, embedded fonts, and extracted text. Name tests for the behavior they verify and run `mvn test`. Add regression coverage when fixing a defect.

## Commit & Pull Request Guidelines

There is no Git history to establish a commit message convention. Use concise imperative commit subjects (for example, `Add invoice validation`) and keep each commit focused. Pull requests should explain the change and its motivation, list relevant checks and their results, and link related issues. Include screenshots for user-facing visual changes when applicable.

## Security & Configuration

Keep all personal and business configuration in `~/.config/invoice-generator/application-local.yml`, loaded with Spring Boot's `local` profile and external configuration support under the `invoice-generator` prefix. Protect it with mode 600 and ensure local YAML files are ignored by Git. Never commit the file or actual configuration values. Document setup with placeholders only. Do not log banking or personal configuration unnecessarily.
