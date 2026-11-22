# Invoice Generator

A local Java 25/Spring Boot application that produces a German A4 invoice PDF. It uses a React + TypeScript frontend, the existing Java calculation engine, Thymeleaf, OpenHTMLtoPDF, and bundled Noto Sans fonts. The packaged application binds only to `127.0.0.1`; there is no database, authentication, cloud service, or invoice history.

## Requirements

- JDK 25
- Maven 3.9 or newer
- Node.js `26.13.1` and npm `11.20.0` (see `frontend/.nvmrc`)
- Local business configuration at `~/.config/invoice-generator/application-local.yml`

## Configure and run

Create the external configuration file using the properties and nested structure from `InvoiceGeneratorProperties` (issuer, recipient, payment, contract, and defaults). Do not put real business or banking details in the repository. The recipient configuration must include an explicit `short-name`; it is used for the PDF filename and must contain only Unicode letters and digits. Protect the file:

```bash
chmod 600 ~/.config/invoice-generator/application-local.yml
```

This synthetic example shows the required YAML structure; replace every example with your own local values. Its placeholder payment identifiers are not usable banking details.

```yaml
invoice-generator:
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

Run with Spring Boot's external config support and local profile:

```bash
SPRING_PROFILES_ACTIVE=local \
SPRING_CONFIG_ADDITIONAL_LOCATION="file:$HOME/.config/invoice-generator/" \
mvn spring-boot:run
```

For IntelliJ IDEA, create a Spring Boot run configuration for the application main class, set active profile `local`, and add `SPRING_CONFIG_ADDITIONAL_LOCATION=file:$HOME/.config/invoice-generator/` to its environment variables. Keep the configuration file outside the project.

When running Maven from IntelliJ, its Maven runner must also be able to find `npm`. If `npm` works in a terminal but the Maven build reports `Cannot run program "npm"`, check its location with `command -v npm` in that terminal, then add the directory containing it to `PATH` in **Settings | Build, Execution, Deployment | Build Tools | Maven | Runner**. Alternatively, start IntelliJ from a terminal where Node.js is already on `PATH`. This is especially relevant when Node.js is managed by `nvm` or another shell-initialized version manager; the Spring Boot run configuration does not set the Maven runner's environment.

## Frontend development

Install the locked frontend dependencies and run Vite:

```bash
cd frontend
npm ci
npm run dev
```

In a second terminal, start Spring Boot with the local configuration:

```bash
SPRING_PROFILES_ACTIVE=local \
SPRING_CONFIG_ADDITIONAL_LOCATION="file:$HOME/.config/invoice-generator/" \
mvn spring-boot:run
```

Open `http://127.0.0.1:5173`. Vite proxies `/api` calls to Spring Boot at `127.0.0.1:8080`. The UI reads non-sensitive rate/VAT/currency defaults from `GET /api/invoices/defaults`, requests authoritative calculations from `POST /api/invoices/preview`, and downloads PDFs from the existing `POST /api/invoices/pdf` endpoint. All invoice amounts and derived invoice values are calculated by Java.

## Generate a PDF

Send JSON to `POST /api/invoices/pdf` on `127.0.0.1:8080`. Omit `hourlyRate` or send `null` to use the configured default. The VAT rate is always configured server-side.

```bash
curl --fail-with-body -OJ \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/pdf' \
  --data '{"year":2026,"month":11,"hours":152.50,"hourlyRate":null}' \
  http://127.0.0.1:8080/api/invoices/pdf
```

The response is an attachment named `ExampleCo_2026_11.pdf` when the synthetic configured recipient short name is `ExampleCo`. Invalid requests return `application/problem+json` with HTTP 400; unexpected generation errors return a generic HTTP 500 problem response.

## Build and tests

```bash
npm --prefix frontend test      # Run frontend tests
npm --prefix frontend run build # Build frontend assets
mvn test                        # Run frontend and backend tests
mvn package                     # Build frontend and executable JAR
```

Maven runs `npm ci`, the Vite production build, frontend tests, and the Java test suite. Vite output is copied into the JAR's static resources. Run the packaged application as one local process:

```bash
SPRING_PROFILES_ACTIVE=local \
SPRING_CONFIG_ADDITIONAL_LOCATION="file:$HOME/.config/invoice-generator/" \
java -jar target/invoice-generator-0.1.0-SNAPSHOT.jar
```

Open `http://127.0.0.1:8080` for the frontend. Tests use synthetic configuration only and verify request validation, calculation integration, PDF content and dimensions, embedded fonts, frontend validation, preview, and PDF download. See `docs/INVOICE-TEMPLATE-ANALYSIS.md` for the retained layout specification and the [Milestone 4](docs/milestones/MILESTONE4_REPORT.md) and [Milestone 5](docs/milestones/MILESTONE5_REPORT.md) reports for implementation results.
