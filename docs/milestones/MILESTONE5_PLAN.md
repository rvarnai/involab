# Milestone 5 Plan: React Frontend

## Scope

Add a React + TypeScript interface under `frontend/` and two small, non-sensitive backend endpoints for defaults and authoritative invoice preview. Keep `POST /api/invoices/pdf` compatible. The finished production application remains one Spring Boot process bound to `127.0.0.1`. No database, authentication, persistence, cloud service, UI framework, or separate Git repository is introduced.

This plan was approved and implemented. The completed implementation and verification results are recorded in [MILESTONE5_REPORT.md](MILESTONE5_REPORT.md).

## Repository Findings

- The Java 25/Spring Boot Maven application already binds to `127.0.0.1`; its PDF endpoint is `POST /api/invoices/pdf` and accepts `InvoiceRequest`.
- `InvoiceCalculationService` is framework-independent and calculates the invoice number, month sequence, invoice date, service period, and rounded monetary values into `InvoiceData`.
- `InvoicePdfService` currently selects the configured default rate, builds calculation input, calls that service, then renders and names the PDF.
- `InvoiceGeneratorProperties.Defaults` contains only the non-sensitive values the UI needs: hourly rate, VAT rate, and currency. Issuer, recipient, contract, and payment values must remain private.
- Existing integration tests use synthetic settings and verify the PDF endpoint and validation. Maven currently has only the Spring Boot build plugin.
- Node `v26.13.1` and npm `11.20.0` are available in the development environment. Vite's current guide lists Node 20.19+ or 22.12+ as supported minimums.
- The Milestone 5 external configuration path is `~/.config/invoice-generator/application-local.yml`; documentation and startup examples will use this exact path and extension. It remains outside version control and must retain mode `600`.

## Proposed Backend API

### `GET /api/invoices/defaults`

Return only the settings required by the form; never serialize the complete configuration object.

```json
{
  "hourlyRate": "80.00",
  "vatRate": "0.20",
  "currency": "EUR"
}
```

Use decimal strings to preserve the configured `BigDecimal` values without JavaScript floating-point conversion. The response DTO maps only `InvoiceGeneratorProperties.defaults()` fields. Tests will assert that issuer, recipient, contract, payment, and banking values are absent.

### `POST /api/invoices/preview`

Accept the same request shape and validations as `POST /api/invoices/pdf`:

```json
{
  "year": 2026,
  "month": 11,
  "hours": 152.50,
  "hourlyRate": 80.00
}
```

`year` is 2025–2050, `month` is 1–12, `hours` is 0–184 with at most two decimals, and `hourlyRate` is optional/null or at least EUR 0.01 with at most two decimals. An omitted/null rate uses the configured default. Return HTTP 200 `application/json` with a deliberately limited response:

```json
{
  "invoiceNumber": "20260011",
  "sequenceNumber": 11,
  "invoiceDate": "2026-11-30",
  "servicePeriod": "2026-11",
  "netAmount": "12200.00",
  "vatRate": "0.20",
  "vatAmount": "2440.00",
  "grossAmount": "14640.00",
  "currency": "EUR"
}
```

`invoiceDate` and `servicePeriod` use ISO values so the UI can format them for German display. Amounts and rates use decimal strings. Invalid requests reuse the existing `application/problem+json` handler. The response must not include hours, applied hourly rate, issuer/recipient data, contract details, or payment information.

### Shared calculation flow

Do not calculate totals or derive invoice fields in the React client or preview controller. Add a small Spring-managed calculation coordinator that resolves an omitted rate, combines request values with configured VAT, and calls the existing `InvoiceCalculationService`. Refactor `InvoicePdfService` to use that same coordinator, and use it from the preview service. Keep `InvoiceCalculationService` itself unchanged and framework-independent. This prevents the PDF and preview paths from drifting and preserves the current PDF route contract.

Proposed focused components: `InvoiceDefaultsController` / `InvoiceDefaultsResponse`, `InvoicePreviewController` / `InvoicePreviewResponse`, a preview response mapper/service, and a shared calculation coordinator. The existing request model and exception handler should be reused where appropriate rather than defining a second set of rules.

## Frontend Structure and Behavior

```text
frontend/
  index.html
  package.json
  package-lock.json
  tsconfig.json
  vite.config.ts
  src/
    main.tsx
    App.tsx
    styles.css
    api/invoiceApi.ts
    api/types.ts
    validation/invoiceValidation.ts
    formatting/germanFormat.ts
    components/InvoiceForm.tsx
    components/InvoicePreview.tsx
    test/...
```

Use a small controlled React form; no router, state-management package, or component framework is needed. Initialize year/month from the current local date, fetch defaults at startup, and prefill the editable hourly-rate field. Keep hours initially blank to avoid suggesting a zero-hour invoice. Use accessible labels, field-level validation, keyboard-friendly controls, visible loading/error states, and responsive CSS.

After defaults load, the UI may request a preview with zero hours to obtain the backend-derived invoice number/date for the initial selected month; hide totals until the user has entered valid hours. Thereafter refresh the preview when year, month, hours, or rate changes. Debounce requests and abort/suppress stale responses. Preserve user numeric input as text; accept a decimal comma or point, validate precision and bounds, and normalize to JSON decimal syntax. Do not perform financial arithmetic in TypeScript. Format the exact decimal strings returned by the server for German display without converting money to JavaScript `number`.

The PDF action calls the existing endpoint with the validated request, reads the response as a `Blob`, extracts the filename from `Content-Disposition` (including `filename*` where provided), triggers an anchor download, and releases the object URL. For non-PDF responses, parse `ProblemDetail` and show its concise message and field errors. Disable duplicate submissions while generating.

Use plain CSS for a restrained invoice-entry layout. Ensure narrow-screen stacking, visible focus indicators, sufficient contrast, semantic headings, and status/error announcements for screen readers.

## Development and Production Build

### Development

- Run Spring Boot on `127.0.0.1:8080` with the `local` profile and external configuration at `~/.config/invoice-generator/application-local.yml`.
- Run Vite at `127.0.0.1:5173`; configure its `/api` proxy to `http://127.0.0.1:8080`. This avoids CORS configuration and keeps API calls same-origin from the browser's perspective.
- `npm run dev` starts the frontend; `mvn spring-boot:run` starts the backend. Do not expose either development server beyond loopback.

### Production

Build Vite output to `frontend/dist`. Integrate `npm ci` and `npm run build` in Maven before resource processing, then use Maven's resources plugin to copy `frontend/dist` into `target/classes/static`. Spring Boot's standard static-resource handling then packages `index.html` and assets in the executable JAR; no separate frontend server is needed at runtime. Do not commit generated assets or `node_modules`.

Use a pinned Node/npm toolchain (documented in `.nvmrc` and `package.json` engines) and committed `package-lock.json`. The implementation uses `exec-maven-plugin` 3.7.0 to invoke `npm ci` and `npm run build` from `frontend/` during `generate-resources`; Maven resource processing copies `frontend/dist` to `target/classes/static`. `npm test` runs during `generate-test-resources`, so `mvn test` also runs frontend tests. This avoids a separate frontend-specific Maven plugin and adds no runtime dependency. Maven builds require the documented Node/npm toolchain; the executable JAR does not.

The executable JAR continues to use `SPRING_PROFILES_ACTIVE=local` and `SPRING_CONFIG_ADDITIONAL_LOCATION="file:$HOME/.config/invoice-generator/"`; Spring Boot loads the existing `application-local.yml`. The documented setup command protects that file with `chmod 600 ~/.config/invoice-generator/application-local.yml`.

## Test Strategy

### Frontend

Use Vitest, jsdom, and React Testing Library with user-event; keep test-only dependencies limited to this setup.

- Defaults: current local year/month are selected; GET defaults prefills hourly rate and shows currency/VAT.
- Input validation: missing hours, negative/excess hours, values above 184, more than two decimal places, invalid rate, and comma/point normalization.
- Preview: valid input calls the preview API; displays backend invoice number/date/net/VAT/gross; month/hour/rate changes refresh results; stale responses do not replace newer ones.
- API errors: defaults/preview/PDF ProblemDetail errors display an understandable message without exposing configuration.
- Download: PDF response is downloaded as a Blob with the server-provided filename and its object URL is released.

### Backend

- Extend Spring integration tests for defaults DTO contents and absence of sensitive properties.
- Test preview with the configured default rate and explicit override; assert preview fields match expected `InvoiceCalculationService` results and use decimal strings.
- Test preview invalid/malformed requests return the existing ProblemDetail 400 contract.
- Retain all current PDF endpoint tests unchanged in behavior; assert filename, content type, and generated PDF remain compatible.
- Test that shared calculation coordination uses the same `InvoiceCalculationService` path for preview and PDF.

### Build and packaged application

- Run `npm ci`, `npm test`, and `npm run build`.
- Run `mvn test` and `mvn package` on Java 25; package must invoke frontend build and include static files in the executable JAR.
- Inspect JAR entries for `BOOT-INF/classes/static/index.html` and built assets, then launch the packaged JAR with external local config and verify the UI and API are served from `127.0.0.1:8080`.

## Documentation and Approval Gate

After approval, update README instructions for Node/npm, frontend tests, Vite proxy development, exact external `application-local.yml` setup, Maven production build, and running the packaged JAR. Update `AGENTS.md` and architecture/requirements/decisions/summary only where current structure or milestone status requires it. Add no confidential business data to tracked files.

The implementation uses decimal strings for exact display, reuses the existing invoice request rules for preview, and hides totals until valid hours are entered. The external configuration remains at `~/.config/invoice-generator/application-local.yml`, matching the existing setup.

## Sources Consulted

- [Vite Getting Started](https://vite.dev/guide/) — current Node.js engine requirements.
- [Exec Maven Plugin](https://www.mojohaus.org/exec-maven-plugin/) — Maven lifecycle integration for the installed npm toolchain.

## Implementation Status

Completed in the approved order: backend defaults and preview, shared calculation coordinator, Vite/React skeleton, validated form, backend-driven preview, PDF download, Maven packaging, and full integration verification. No frontend financial calculations or confidential configuration were introduced. See [MILESTONE5_REPORT.md](MILESTONE5_REPORT.md) for exact results and packaged-JAR checks.
