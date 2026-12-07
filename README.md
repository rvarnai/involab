# InvoLab

![CI](https://github.com/rvarnai/involab/actions/workflows/ci.yml/badge.svg)
[![Quality gate status](https://sonarcloud.io/api/project_badges/measure?project=rvarnai_involab&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=rvarnai_involab)
[![Latest Release](https://img.shields.io/github/v/release/rvarnai/involab)](https://github.com/rvarnai/involab/releases)

> **An AI-assisted full-stack engineering showcase.**
> Not a production-ready product. An engineering journey, documented milestone by milestone.

InvoLab is an AI-assisted full-stack engineering showcase exploring invoice generation, document rendering, software architecture, automated testing, and software delivery practices. It is a local application that generates German A4 invoice PDFs from validated inputs and external configuration. The repository also contains GitHub Actions workflows for CI, releases, and a synthetic-data Render demo.

The project is a practical exploration, not a production-ready commercial product. It has no database, authentication, multi-user access, or invoice history. Local runs bind to loopback (`127.0.0.1`) and expect a single operator. The remote demo is unauthenticated and must use synthetic configuration only; it is not suitable for real business or banking data.

## Live Demo

Try InvoLab: [https://involab-latest.onrender.com](https://involab-latest.onrender.com)

Hosted on Render. The free hosting instance may spin down after inactivity, so the first request can take a little longer.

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
- Business, recipient, payment, and contract settings are loaded from an external YAML file: a local config file for local runs or a Render secret file for the demo. Tests and tracked examples use synthetic data.
- Local packaged runs serve the UI and API from one Spring Boot process on `127.0.0.1:8080`. During frontend development, Vite runs on `127.0.0.1:5173` and proxies `/api` requests. The container supports a configurable bind address and port for the remote synthetic-data demo.

The application has no database, authentication, multi-user support, or invoice history. Remote hosting with external configuration does not make it suitable for handling production financial records; real-data use requires separate security, privacy, operational, and legal review.

## Project status and roadmap

Milestones 1–7 are recorded as complete. Milestone 7 adds GitHub Actions CI, SonarCloud analysis, release automation, GHCR publishing, and the synthetic-data Render demo. The [milestone report](docs/milestones/MILESTONE7_REPORT.md) records the verification evidence and its limits.

See the evidence-based [roadmap](docs/ROADMAP.md) for completed scope, future candidate improvements, and explicit non-goals.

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

## Docker and Render demo configuration

The Docker image runs as a non-root user and loads the `demo` profile from the externally supplied Render secret file:

```text
/etc/secrets/application-demo.yml
```

Configure the Render service with that secret file, containing the same `involab` YAML structure shown under [Local configuration](#local-configuration), but synthetic values only. The image sets `SPRING_PROFILES_ACTIVE=demo` and `SPRING_CONFIG_ADDITIONAL_LOCATION=file:/etc/secrets/`. Set `SERVER_ADDRESS=0.0.0.0`; Render supplies `PORT`, which the application uses. The container user is added to group `1000` so it can read Render-mounted secret files. `.dockerignore` excludes `application-local.yml` from the build context so the secret is not copied into the image.

The service must use the versioned image published to `ghcr.io/rvarnai/involab`. Configure registry credentials in Render if the GHCR package is private. The public demo has no authentication: **never provide real issuer, recipient, banking, or contract data to it.**

## CI/CD

GitHub Actions workflows are under `.github/workflows/`:

- **CI** runs on pushes and pull requests targeting `main`, and can be dispatched manually. It runs `./mvnw --batch-mode --no-transfer-progress clean verify`, including the Maven-managed frontend build and tests, then runs the SonarCloud quality gate. Sonar is skipped for fork pull requests, where repository secrets are unavailable. SonarCloud organization and project key are in `pom.xml`; configure the `SONAR_TOKEN` repository secret.
- **Release preparation** is manually dispatched. It creates or reuses a release branch, updates the Maven version, verifies the build, and opens a review PR. After merging, push the matching `vX.Y.Z` tag.
- **Release publishing** validates the tag against the POM and `main`, verifies the build, publishes versioned and `latest` images to GHCR, creates a GitHub Release, and triggers the Render deploy hook.
- **Next development version** runs after a successful release, calculates the requested next version, verifies it, and creates or reuses its PR.

`GITHUB_TOKEN` is provided automatically by GitHub Actions; each workflow declares the required permissions. Enable GitHub Actions permission to create pull requests in repository settings. Configure `RENDER_DEPLOY_HOOK_URL` as a GitHub Actions secret. No GitHub secrets are needed on a developer machine. Hosted workflow execution and the Render service still require maintainer-side setup and verification.

## Documentation map

- [Architecture](docs/ARCHITECTURE.md) — components, request flows, configuration, and build/package model.
- [Requirements](docs/REQUIREMENTS.md) — implemented API and invoice behavior constraints.
- [Decision baseline](docs/DECISIONS.md) and [ADR guidance](docs/architecture/decisions/README.md).
- [AI collaboration](docs/AI-COLLABORATION.md) and [engineering approach](docs/ENGINEERING-APPROACH.md).
- [Roadmap](docs/ROADMAP.md) — current status, future improvements, and non-goals.
- [Invoice template analysis](docs/INVOICE-TEMPLATE-ANALYSIS.md) — retained layout reference; the original supplied PDF was deleted.
- [Milestones](docs/milestones/README.md) — plans, historical reports, and a report template.

Historical milestone reports record the state and verification from their respective periods; they are not a substitute for checking the current code or current build.
