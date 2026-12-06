# InvoLab

> **An AI-assisted full-stack engineering showcase.**
> Not a production-ready product. An engineering journey, documented milestone by milestone.

InvoLab is an AI-assisted full-stack engineering showcase exploring invoice generation, document rendering, software architecture, automated testing, and software delivery practices. It is also a local application that generates German A4 invoice PDFs from validated inputs and private local configuration.

The project is a practical exploration, not a production-ready commercial product. It has no database, authentication, cloud service, remote deployment, or invoice history. The application binds to loopback (`127.0.0.1`) and expects a single local operator.

## Project objectives

- Keep invoice calculations in the existing framework-independent Java calculation engine.
- Explore a clear React-to-Spring API boundary and a reproducible PDF rendering pipeline.
- Record implementation milestones, architectural constraints, testing, and lessons.
- Use AI assistance as part of a human-led engineering process; the maintainer owns requirements, decisions, review, and quality.

## Technology

| Area | Technologies |
| --- | --- |
| Backend and API | Java 25, Spring Boot, Maven |
| Frontend | React, TypeScript, Vite, npm |
| Invoice rendering | Thymeleaf, OpenHTMLtoPDF, PDFBox, bundled Noto Sans |
| Verification | JUnit / Spring Boot Test, PDFBox, Vitest, Testing Library |

Maven builds the frontend and packages its static assets into the executable Spring Boot JAR. Node.js and npm are required to build and test the project, but not to run the packaged JAR.

## Engineering model

The project follows a milestone-driven process. The maintainer's declared collaboration model assigns ChatGPT a peer-architect role for architectural discussions and technical brainstorming, and OpenAI Codex and GitHub Copilot peer-programmer roles for implementation assistance. This is not a claim that every tool contributed to every change. Human ownership remains central to scope, architecture, reviewing suggestions, integration, and validation.

See [AI collaboration](docs/AI-COLLABORATION.md), the [engineering approach](docs/ENGINEERING-APPROACH.md), and [milestone documentation](docs/milestones/README.md).

## Current application scope

- The React interface collects year, month, hours, and an optional hourly-rate override. It validates input and formats backend values; it does not calculate invoice amounts or derived invoice fields.
- `InvoiceCalculationService` is the authoritative calculation engine. Preview and PDF generation share the Spring calculation coordinator.
- `GET /api/invoices/defaults` exposes only the configured hourly rate, VAT rate, and currency. `GET /api/application-info` returns the Maven backend version and description for the footer. `POST /api/invoices/preview` returns backend-derived invoice fields and totals.
- `POST /api/invoices/pdf` generates a German A4 portrait PDF using a fixed Thymeleaf template, OpenHTMLtoPDF, and locally bundled fonts.
- Business, recipient, payment, and contract settings are loaded from an external local YAML file. Tests and tracked examples use synthetic data.
- The packaged application serves the UI and API from one Spring Boot process on `127.0.0.1:8080`. During frontend development, Vite runs on `127.0.0.1:5173` and proxies `/api` requests.

The application has no database, authentication, cloud service, remote deployment, multi-user support, or invoice history. Localhost binding and external configuration do not make it suitable for handling production financial records without further security, privacy, operational, and legal review.

## Project status and roadmap

Milestones 1–6 are recorded as completed in their reports. No active milestone plan or GitHub Actions workflow is present in the repository. Maven automates the local frontend/backend build and tests; this is not a hosted CI/CD or deployment pipeline.

See the evidence-based [roadmap](docs/ROADMAP.md) for completed scope, work in progress, candidate improvements, and explicit non-goals.

## Requirements

- JDK 25
- Maven 3.9 or newer
- For Maven builds, no system Node.js/npm installation is required: Maven installs the pinned Node.js `26.13.1` and npm `11.20.0` toolchain under the ignored `.frontend-tools/` directory. The first build requires network access to download them.
- For direct frontend commands and Vite development, install Node.js and npm. `.nvmrc` selects Node.js `26.13.1`, and `frontend/package.json` declares Node.js `>=22.12.0`.

Use the Node.js version from `.nvmrc` for direct frontend development. The frontend lockfile is installed with `npm ci`.

## Local configuration

Keep actual issuer, recipient, payment, banking, and contract values outside the repository in:

```text
~/.config/involab/application-local.yml
```

Create the parent directory and file, populate it with the `involab` property structure below, then restrict access:

```bash
mkdir -p ~/.config/involab
touch ~/.config/involab/application-local.yml
chmod 600 ~/.config/involab/application-local.yml
```

The following is synthetic documentation data, not usable business or banking information. Replace every value locally; never commit personal or business configuration.

```yaml
involab:
  company:
    name: Example Issuer Ltd
    address:
      street: Issuer Street 1
      postal-code: '1010'
      city: Beispielstadt
      country: Austria
    phone: '00000000'
    email: issuer@example.invalid
    vat-number: EXAMPLE-ISSUER-VAT
  recipient:
    name: Example Recipient GmbH
    short-name: ExampleCo
    address:
      street: Recipient Street 2
      postal-code: '1020'
      city: Beispielstadt
      country: Austria
    attention-line: Example Contact
    vat-number: EXAMPLE-RECIPIENT-VAT
  payment:
    bank-name: Example Bank
    account-holder: Example Account Holder
    iban: TEST-IBAN-ONLY
    bic: TESTBIC
  contract:
    description: Synthetic project services
    number: SYNTH-42
    date: 2025-01-15
  defaults:
    hourly-rate: 80.00
    vat-rate: 0.20
    currency: EUR
```

Run the backend with the `local` profile and external configuration directory:

```bash
SPRING_PROFILES_ACTIVE=local \
SPRING_CONFIG_ADDITIONAL_LOCATION="file:$HOME/.config/involab/" \
mvn compile spring-boot:run
```

For IntelliJ IDEA, use the application main class as a Spring Boot run configuration, set active profile `local`, and add `SPRING_CONFIG_ADDITIONAL_LOCATION=file:$HOME/.config/involab/` to its environment variables. Maven builds use the project-pinned Node/npm toolchain and do not require npm on IntelliJ's `PATH`. Direct frontend commands still require Node/npm on the terminal's `PATH`.

## Frontend development

Start the backend using the command above. In another terminal:

```bash
npm --prefix frontend ci
npm --prefix frontend run dev
```

Open <http://127.0.0.1:5173>. Vite proxies `/api` calls to Spring Boot at `127.0.0.1:8080`.

## Generate a PDF

With the backend running and local configuration loaded, submit a request to `POST /api/invoices/pdf`. Omit `hourlyRate` or send `null` to use the configured default; VAT always comes from configuration.

```bash
curl --fail-with-body -OJ \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/pdf' \
  --data '{"year":2026,"month":11,"hours":152.50,"hourlyRate":null}' \
  http://127.0.0.1:8080/api/invoices/pdf
```

With the synthetic recipient short name `ExampleCo`, the attachment filename is `ExampleCo_2026_11.pdf`. Invalid requests return HTTP 400 with `application/problem+json`; unexpected generation failures return a generic HTTP 500 problem response.

## Build and tests

```bash
npm --prefix frontend test
npm --prefix frontend run build
mvn test
mvn package
```

`mvn test` downloads the pinned Node/npm toolchain when needed, runs `npm ci`, the frontend production build, frontend tests, and backend tests. The toolchain is cached under `.frontend-tools/` and is not removed by `mvn clean`. `mvn package` creates `target/involab-0.1.0-SNAPSHOT.jar` and includes the built frontend. Tests use synthetic configuration; they do not require real business or banking values.

Run the packaged application with the external local configuration:

```bash
SPRING_PROFILES_ACTIVE=local \
SPRING_CONFIG_ADDITIONAL_LOCATION="file:$HOME/.config/involab/" \
java -jar target/involab-0.1.0-SNAPSHOT.jar
```

Open <http://127.0.0.1:8080>.

## CI/CD status

There is currently no `.github/workflows/` directory, automated GitHub Actions workflow, release pipeline, or deployment automation. The Maven lifecycle provides local build/test automation only. Any future hosted CI should run the documented checks and avoid using real configuration data.

## Documentation map

- [Architecture](docs/ARCHITECTURE.md) — components, request flows, configuration, and build/package model.
- [Requirements](docs/REQUIREMENTS.md) — implemented API and invoice behavior constraints.
- [Decision baseline](docs/DECISIONS.md) and [ADR guidance](docs/architecture/decisions/README.md).
- [AI collaboration](docs/AI-COLLABORATION.md) and [engineering approach](docs/ENGINEERING-APPROACH.md).
- [Roadmap](docs/ROADMAP.md) — current status and uncommitted candidate improvements.
- [Invoice template analysis](docs/INVOICE-TEMPLATE-ANALYSIS.md) — retained layout reference; the original supplied PDF was deleted.
- [Milestones](docs/milestones/README.md) — plans, historical reports, and a report template.

Historical milestone reports record the state and verification from their respective periods; they are not a substitute for checking the current code or current build.
