# Architecture

## System context

InvoLab is a single-user local application by default. Local runs bind to `127.0.0.1`; the Docker image can be configured for an unauthenticated Render demo that must use synthetic configuration. There is no database, authentication layer, or persistent invoice store.

```mermaid
flowchart LR
    Browser[Local or demo browser]
    UI[React + TypeScript UI]
    API[Spring Boot API]
    Coordinator[Invoice calculation coordinator]
    Engine[InvoiceCalculationService]
    Data[InvoiceData]
    PDF[Thymeleaf + OpenHTMLtoPDF renderer]
    Config[External YAML configuration]
    Fonts[Bundled Noto Sans fonts]

    Browser --> UI
    UI -->|defaults, application info, preview, PDF request| API
    Config --> API
    API --> Coordinator
    Coordinator --> Engine
    Engine --> Data
    Data --> API
    API --> PDF
    Config --> PDF
    Fonts --> PDF
    PDF -->|PDF attachment| UI
```

In development, Vite serves the UI at `127.0.0.1:5173` and proxies `/api` to Spring Boot at `127.0.0.1:8080`. In the packaged application, Maven-built Vite assets are served by the same Spring Boot process as the API.

## Components and responsibilities

| Component | Responsibility |
| --- | --- |
| React + TypeScript frontend | Collects inputs, performs input validation, formats backend values, requests previews, and downloads the returned PDF. It does not derive invoice fields or perform financial calculations. |
| Web/API layer | Validates invoice requests, exposes only the non-sensitive defaults and preview values, serves application build metadata, and returns PDF/problem responses. |
| `InvoiceCalculationCoordinator` | Combines request values with configured defaults and delegates to the calculation engine. Preview and PDF generation use the shared coordinator. |
| `InvoiceCalculationService` | Framework-independent authority for invoice number, sequence, invoice date, service period, and rounded net/VAT/gross values. Produces `InvoiceData`. |
| `InvoicePdfService` and renderer | Orchestrate calculation, construct the attachment filename, render the Thymeleaf template, and convert it to an A4 portrait PDF with OpenHTMLtoPDF. |
| `InvoiceGeneratorProperties` | Binds and validates external issuer, recipient, payment, contract, and default values under the `involab` prefix. |

The invoice template presents calculated data; it does not calculate it. `InvoiceData` supplies calculated values, while validated configuration supplies static business and contract content.

## Request and calculation flows

### Preview

1. The frontend fetches `GET /api/invoices/defaults` for the hourly rate, VAT rate, and currency. It fetches `GET /api/application-info` for the backend version and description shown in the footer.
2. The frontend sends validated year, month, hours, and optional hourly rate to `POST /api/invoices/preview`.
3. The coordinator uses the supplied hourly-rate override or configured default, applies configured VAT, then calls `InvoiceCalculationService`.
4. The preview response contains only backend-derived invoice fields and totals. Amounts/rates are represented as strings; issuer, recipient, contract, payment, and banking configuration are not returned.

### PDF generation

1. `InvoiceController` accepts `POST /api/invoices/pdf` with JSON and validates the request record.
2. `InvoicePdfService` uses the shared coordinator and receives authoritative `InvoiceData`.
3. `InvoicePdfRenderer` passes `InvoiceData` and `InvoiceGeneratorProperties` to Thymeleaf, registers the bundled Noto Sans regular and bold fonts, and renders the fixed template to A4 portrait PDF via OpenHTMLtoPDF.
4. `InvoiceFilenameGenerator` uses the explicit recipient short name and `InvoiceData` year/month to create `{short-name}_YYYY_MM.pdf`.
5. The controller returns an `application/pdf` attachment. Invalid requests return HTTP 400 `application/problem+json`; unexpected failures return a generic HTTP 500 problem response.

`InvoiceCalculationService` derives invoice number `YYYY00MM`, month sequence 1–12, month-end invoice date (`LocalDate`), and service period (`YearMonth`). It calculates net from hours × effective rate, rounds net to two places using `HALF_UP`, calculates VAT from rounded net and rounds likewise, then adds the rounded net and VAT for gross. The frontend, renderer, filename generator, and API responses do not independently reproduce these calculations.

`InvoiceRequest` accepts year 2025–2050, month 1–12, hours 0–184 with at most two decimal places, and an optional rate of at least EUR 0.01 with at most two decimal places. A missing or null rate uses the configured default. VAT is always configured server-side.

## PDF rendering

The renderer combines `InvoiceData` with `InvoiceGeneratorProperties`. The fixed Thymeleaf template renders German text and dates, configured issuer/recipient/payment/contract fields, and backend-calculated totals. It uses bundled Noto Sans fonts and local resources; it does not load external assets. Hours and hourly rate are inputs and are not printed.

The original supplied invoice PDF was deleted. [Invoice template analysis](INVOICE-TEMPLATE-ANALYSIS.md) is the retained layout specification and records approximate measurements and extraction limits.

## Configuration and data handling

The `local` profile reads configuration from outside the repository. Local runs use `~/.config/involab/application-local.yml`; the Render container reads `/etc/secrets/application-local.yml`. Startup validation requires issuer, recipient, payment, contract, and default groups. The recipient short name is an explicit setting restricted to Unicode letters and digits; it is not derived from the legal name. Protect local files with mode `600`; use synthetic values in the public Render demo.

Automated tests and tracked examples use synthetic values. The defaults and preview APIs intentionally omit sensitive configuration. The application does not persist invoices, calculations, or configuration to a database. See [the README](../README.md#local-configuration) for local setup and [Docker and Render demo configuration](../README.md#docker-and-render-demo-configuration) for remote runtime settings.

## Build and runtime packaging

The `frontend-maven-plugin` installs the project-pinned Node.js/npm versions under the ignored `.frontend-tools/` directory, then invokes `npm ci`, the Vite production build, and frontend tests at their configured lifecycle phases. This removes a system npm/PATH requirement for Maven builds; the first build needs network access to download the toolchain. Resource processing copies `frontend/dist` to `target/classes/static`; the Spring Boot Maven plugin packages those files in the executable JAR. Maven build-info metadata supplies the backend version and POM description to `GET /api/application-info`.

The packaged application runs as one Spring Boot process and serves both frontend and API on `127.0.0.1:8080` by default. `SERVER_ADDRESS` and `PORT` allow the container to bind to Render's network interface and assigned port without changing local defaults. Node.js and npm are required for Maven's frontend build/test lifecycle, not for running the completed JAR. GitHub Actions verifies builds, runs SonarCloud analysis, publishes tagged images to GHCR, and triggers the Render deploy hook.

## Project structure

```text
src/main/java/at/rvarnai/involab/
  config/       # Validated external properties and calculation bean registration
  invoice/      # InvoiceData, calculation input, and framework-independent engine
  pdf/          # PDF orchestration, renderer, and filename generation
  web/          # API controllers, request/response types, and error mapping
src/main/resources/
  templates/    # Fixed Thymeleaf invoice template
  fonts/        # Bundled Noto Sans regular/bold and license
src/test/java/  # Calculation, configuration, filename, API, and PDF tests
frontend/       # React + TypeScript sources, Vite configuration, and tests
docs/           # Requirements, architecture, process, roadmap, and milestones
```

## Constraints

- The application is an engineering showcase, not a production-ready commercial service.
- Local runs bind to loopback; the remote Render demo is unauthenticated and synthetic-data-only.
- There is no database, authentication, user management, or invoice history.
- Real business and banking details must remain in external local configuration and must never be supplied to the public demo.
- PDF layout fidelity is constrained by the approximate measurements in the retained analysis.
