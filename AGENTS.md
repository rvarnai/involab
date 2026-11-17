# Repository Guidelines

## Project Structure & Module Organization

The Java application is under `src/main/java/com/invoicegenerator/`; the PDF endpoint and renderer are in `pdf/`. The proof template, server settings, bundled Noto Sans fonts, and font license are under `src/main/resources/`. Automated tests are under `src/test/java/`. Project requirements and architecture references are in `docs/`; read them before extending the proof of concept.

## Build, Test, and Development Commands

Use JDK 25 and Maven. Run `mvn test` for the automated test suite, `mvn spring-boot:run` to start the local server, and `mvn package` to build the executable JAR. The PDF endpoint is `http://127.0.0.1:8080/api/proof/invoice.pdf`. See `README.md` for setup and download instructions. Run the documented checks before submitting changes; do not rely on IDE-only steps.

## Coding Style & Naming Conventions

Follow standard Java conventions, favor descriptive names, and keep modules focused. This milestone is only a PDF proof of concept; do not add React or business invoice logic unless requested. For later invoice work, follow the documented single-calculation-service/`InvoiceData` design and do not duplicate derived values.

## Testing Guidelines

Tests use JUnit through Spring Boot Test and PDFBox to verify the endpoint, PDF structure, embedded fonts, and extracted text. Name tests for the behavior they verify and run `mvn test`. Add regression coverage when fixing a defect.

## Commit & Pull Request Guidelines

There is no Git history to establish a commit message convention. Use concise imperative commit subjects (for example, `Add invoice validation`) and keep each commit focused. Pull requests should explain the change and its motivation, list relevant checks and their results, and link related issues. Include screenshots for user-facing visual changes when applicable.

## Security & Configuration

Keep all personal and business configuration in `~/.config/invoice-generator/application-local.yml`, loaded with Spring Boot's `local` profile and external configuration support under the `invoice-generator` prefix. Protect it with mode 600 and ensure local YAML files are ignored by Git. Never commit the file or actual configuration values. Document setup with placeholders only. Do not log banking or personal configuration unnecessarily.
