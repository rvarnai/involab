# Milestone 4: Real Invoice PDF Generation

## Objective and Scope

Replace the static PDF proof with an actual German invoice generated from request data, the existing calculation engine, and external configuration. Follow the retained layout specification in `docs/INVOICE-TEMPLATE-ANALYSIS.md`. Use synthetic values exclusively in source, tests, tracked YAML, and documentation examples. Do not implement React or begin Milestone 5.

## API Contract

Replace `GET /api/proof/invoice.pdf` with `POST /api/invoices/pdf`. The request uses `Content-Type: application/json`; the client requests `Accept: application/pdf`.

```json
{
  "year": 2026,
  "month": 11,
  "hours": 152.50,
  "hourlyRate": null
}
```

Use a `web.InvoiceRequest` record with `Integer year`, `Integer month`, `BigDecimal hours`, and nullable `BigDecimal hourlyRate`. Apply Bean Validation:

- `year`: required, inclusive range 2025–2050 (`@NotNull`, `@Min`, `@Max`).
- `month`: required, inclusive range 1–12 (`@NotNull`, `@Min`, `@Max`).
- `hours`: required, inclusive range 0–184, at most two decimal places (`@NotNull`, `@DecimalMin`, `@DecimalMax`, `@Digits(integer = 3, fraction = 2)`).
- `hourlyRate`: optional; null or omitted selects the configured default. A supplied value must be at least EUR 0.01 and have at most two decimal places. Use `@DecimalMin` and scale validation while avoiding an arbitrary maximum rate.

Malformed numeric values, missing/null required fields, invalid month/year, excess precision, malformed JSON, an empty body, an unexpected JSON root, and unknown request properties all return HTTP 400 with `application/problem+json` and concise input-specific details. Enable strict unknown-property handling for this API. Use Spring `ProblemDetail` support. Do not include configuration or exception details in errors. Unexpected rendering failures return a generic HTTP 500 problem response.

Successful requests return HTTP 200, `Content-Type: application/pdf`, `Content-Disposition: attachment`, and PDF bytes. The filename is `ExampleCo_2026_11.pdf` for the synthetic example.

## Configuration Update

Extend `InvoiceGeneratorProperties.Recipient` with required `shortName`, bound from `invoice-generator.recipient.short-name`. Keep it separate from the legal `name`; never derive it automatically. Validate it as one non-blank word containing only Unicode letters and digits. Reject spaces, slashes, angle brackets, punctuation, and filesystem-special characters. No filename sanitization is needed after this validation. Update configuration binding tests and all external-configuration examples using synthetic data only.

The filename format follows the supplied example: `{recipient.short-name}_{YYYY}_{MM}.pdf`. It uses the explicit short name, the year from `InvoiceData.servicePeriod`, and a two-digit month. For November 2026 and `ExampleCo`, the result is `ExampleCo_2026_11.pdf`.

## Service and Class Structure

- `web/InvoiceRequest`: JSON request record and Bean Validation constraints.
- `web/InvoiceController`: handles `POST /api/invoices/pdf`, validates/deserializes the body, delegates PDF generation, and returns the download response.
- `web/InvoiceApiExceptionHandler`: maps validation, malformed JSON, empty body, and unexpected request shape to 400 `ProblemDetail`; maps unexpected renderer failures to a generic 500.
- `pdf/InvoicePdfService`: selects configured default or override rate, creates calculation input with configured VAT, calls calculation, renderer, and filename generator.
- `invoice/InvoiceCalculationService`: keep the existing plain Java service unchanged. Register it through a small separate Spring `@Configuration` bean if needed.
- `pdf/InvoicePdfRenderer`: renders Thymeleaf and converts HTML to PDF with OpenHTMLtoPDF. It receives `InvoiceData` and `InvoiceGeneratorProperties` as authoritative sources.
- `pdf/InvoiceFilenameGenerator`: uses `recipient.shortName` and `InvoiceData.servicePeriod`; contains no independent date or invoice-number derivation.

The current `InvoiceData` contains calculated fields but not issuer, recipient, or payment configuration. To preserve the existing calculation service, the renderer will receive `InvoiceData` and `InvoiceGeneratorProperties` separately. The template will format values for presentation but will not recalculate business values.

## Invoice Description and PDF Layout

Render the description as `{InvoiceData.sequenceNumber}. Teilzahlung für Projektwerkleistungen gemäß {configured contract description} {configured contract number} vom {configured contract date}`. Format the configured `LocalDate` as `dd.MM.yyyy`. Use `InvoiceData` for invoice number, sequence, invoice date, service period, and totals. Use `InvoiceGeneratorProperties` for all issuer, recipient, payment, contract, and currency details.

Replace the proof template with an A4 portrait German invoice using black text on white. Follow the analysis's measured margins, whitespace, block positions, and typography as closely as the available measurements allow. Preserve item index `1`, use Noto Sans regular and bold, and explicitly register both bundled font files from classpath resources with OpenHTMLtoPDF. Do not load operating-system fonts, network resources, or external assets.

Format invoice and contract dates as `dd.MM.yyyy`, service period as `MM/yyyy`, amounts using German number/currency conventions (for example, `11.426,80 €`), and VAT as a German percentage (for example, `20 %`). Display net, VAT percentage and amount, and gross. Keep issuer, recipient, attention line, VAT numbers, payment rows, and footer information in the analyzed positions. Do not render hours or hourly rate.

The confidential source PDF has been deleted; do not request or recreate it. The analysis contains approximate measurements, so verification will check the documented layout and PDF content rather than perform an exact source-PDF overlay.

## Test Strategy

- **Short-name/config tests:** valid `ExampleCo` binds; blank names, spaces, punctuation, slashes, and filesystem-special characters fail validation. Add a Unicode letters/digits case if supported by the chosen validation pattern.
- **Filename tests:** `ExampleCo` + November 2026 yields `ExampleCo_2026_11.pdf`; verify two-digit months and ensure the legal recipient name is not used.
- **API tests:** successful PDF attachment, media type and filename; configured default rate when rate is missing/null; explicit rate override; missing/null fields, numeric conversion, year/month bounds, hours/rate bounds, excess decimal places, malformed JSON, empty body, wrong root shape, and unknown properties return 400 ProblemDetail responses.
- **PDF tests:** generated PDF parses as A4 portrait; contains expected invoice number/date, sequence-based description and contract date, service period, German amount formatting, and all configured template fields; verifies Noto Sans regular/bold embedding and German special-character extraction; confirms distinctive test hours/rate are absent.
- Use synthetic company, recipient, payment, and contract data only. Run the complete Maven test suite using Java 25.

## Documentation and Files

Update `README.md`, `docs/REQUIREMENTS.md`, `docs/ARCHITECTURE.md`, `docs/DECISIONS.md`, and `docs/SUMMARY.md` with the JSON API, validation, workflow, filename convention, and `recipient.short-name`. Update this plan and add a Milestone 4 completion report. Expected code changes include the request/controller/problem handler, PDF orchestration/renderer/filename generator, configuration binding/test fixtures, and replacement of the proof endpoint/template. Do not add React or unrelated dependencies.

## Technical Notes and Risks

- The filename placeholder notation omits separators, but the provided filename example includes underscores. This plan follows the example and uses `ExampleCo_2026_11.pdf`.
- Strict unknown-property behavior must be verified for Spring Boot 4/Jackson 3 so unexpected JSON fields cannot silently pass.
- `@Digits` gives hours a natural three-integer-digit bound due the 184-hour maximum. For hourly rate, use a scale-only validator in addition to `@DecimalMin` rather than inventing a maximum rate.
- PDF generation will use only deterministic bundled classpath fonts and local template resources. Tests should assert stable rendered content and metadata-independent PDF validity, not raw byte equality unless the renderer's metadata can be fixed reliably.

## Status

Implemented and verified on Java 25. `mvn test` and `mvn package` each passed with 27 tests, zero failures, zero errors, and zero skips. The generated PDF was inspected: one A4 portrait page (595.275 × 841.875 pt), both Noto Sans regular and bold embedded, and expected German text/amounts extracted. See [MILESTONE4_REPORT.md](MILESTONE4_REPORT.md) for file inventory and results.
