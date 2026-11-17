# Milestone 4 Completion Report

## Delivered

Replaced the proof PDF route with `POST /api/invoices/pdf`, accepting a JSON request and returning an `application/pdf` attachment. Request validation covers required and nullable fields, year/month bounds, hours/rate ranges and precision, malformed/empty JSON, array roots, and unknown fields. Invalid input returns HTTP 400 `application/problem+json` with concise details. Unexpected failures receive a generic HTTP 500 problem response.

Added the request/controller/error-handler web layer, `InvoicePdfService`, `InvoicePdfRenderer`, and `InvoiceFilenameGenerator`. The service applies the configured default rate when the optional override is omitted or null, supplies configured VAT, calls the existing calculation service, renders a PDF, and constructs the attachment filename. `InvoiceCalculationService` was not modified.

The old proof template was replaced with a fixed German A4 portrait invoice template. It uses Thymeleaf and OpenHTMLtoPDF, explicitly registers bundled Noto Sans regular and bold fonts, loads no external assets, and renders configured issuer, recipient, payment and contract information with calculated invoice data. It preserves item index 1, German number/date formats, and omits hours and hourly rate. The footer was checked visually and positioned within the page.

Added required `invoice-generator.recipient.short-name` configuration validation. It accepts one or more Unicode letters/digits and is independent of the legal recipient name. Contract configuration requires a description, number, and date. The invoice description renders the fixed phrase `Teilzahlung für Projektwerkleistungen gemäß` after the sequence, followed by configured description, number, and formatted date. The filename format is `{short-name}_YYYY_MM.pdf`; synthetic `ExampleCo` for November 2026 produces `ExampleCo_2026_11.pdf`. Invalid names are rejected rather than modified.

Documentation now describes the API, configuration, generation workflow, filename convention, and completed milestone. The original invoice remains deleted; `INVOICE-TEMPLATE-ANALYSIS.md` remains the sole layout reference. The README includes a synthetic external YAML example and environment-variable/IntelliJ setup instructions.

## Files Created

- `src/main/java/com/invoicegenerator/config/InvoiceCalculationConfiguration.java`
- `src/main/java/com/invoicegenerator/pdf/InvoiceFilenameGenerator.java`
- `src/main/java/com/invoicegenerator/pdf/InvoicePdfDocument.java`
- `src/main/java/com/invoicegenerator/pdf/InvoicePdfRenderer.java`
- `src/main/java/com/invoicegenerator/pdf/InvoicePdfService.java`
- `src/main/java/com/invoicegenerator/web/InvoiceApiExceptionHandler.java`
- `src/main/java/com/invoicegenerator/web/InvoiceController.java`
- `src/main/java/com/invoicegenerator/web/InvoiceRequest.java`
- `src/main/resources/templates/invoice.html`
- `src/test/java/com/invoicegenerator/pdf/InvoiceFilenameGeneratorTest.java`
- `src/test/java/com/invoicegenerator/web/InvoiceApiExceptionHandlerTest.java`
- `src/test/java/com/invoicegenerator/web/InvoiceControllerIntegrationTest.java`
- `docs/milestones/MILESTONE4_PLAN.md`
- `docs/milestones/MILESTONE4_REPORT.md`

## Files Modified or Removed

- Modified: `AGENTS.md`, `README.md`, `docs/ARCHITECTURE.md`, `docs/DECISIONS.md`, `docs/INVOICE-TEMPLATE-ANALYSIS.md`, `docs/REQUIREMENTS.md`, `docs/SUMMARY.md`, `src/main/java/com/invoicegenerator/config/InvoiceGeneratorProperties.java`, `src/main/resources/application.yml`, and `src/test/java/com/invoicegenerator/config/InvoiceGeneratorPropertiesTest.java`.
- Removed: `src/main/java/com/invoicegenerator/pdf/PdfProofController.java`, `src/main/java/com/invoicegenerator/pdf/PdfProofService.java`, `src/main/resources/templates/invoice-proof.html`, and `src/test/java/com/invoicegenerator/pdf/PdfProofEndpointTest.java`.
- `src/main/java/com/invoicegenerator/invoice/InvoiceCalculationService.java` was left unchanged.

## Verification

Environment: OpenJDK `25.0.5.0.3` (Ubuntu).

- `mvn test` — **BUILD SUCCESS**; 27 tests run, 0 failures, 0 errors, 0 skipped.
- `mvn package` — **BUILD SUCCESS**; test lifecycle also ran 27 tests, 0 failures, 0 errors, 0 skipped; executable JAR created at `target/invoice-generator-0.1.0-SNAPSHOT.jar`.
- The sandboxed test attempt could not bind the embedded test server to loopback. Re-running the Maven test and package commands with the required loopback execution permission passed.
- Inspected `target/milestone4-generated-invoice.pdf` (created with synthetic test configuration): one page, A4 portrait, `595.275 × 841.875 pt`, rotation 0. `pdffonts` reports subset embedded `NotoSans-Regular` and `NotoSans-Bold` with Unicode mappings. `pdftotext -layout` confirms invoice number `20260011`, invoice date `30.11.2026`, sequence-based description and contract date, service period `11/2026`, German formatted net/VAT/gross totals, recipient/payment/footer content, and German characters. Hours and hourly rate are absent. Rendered PNG inspection confirmed the visual page and footer placement.
- Packaged JAR inspection confirmed the invoice template and both font resources are in `BOOT-INF/classes`.
- `git diff --check` passed.

## Deviations and Limits

No business-rule or scope deviations. To keep the approved calculation service unchanged, it continues to produce calculated `InvoiceData`; the renderer receives that data alongside `InvoiceGeneratorProperties` for static configured content. The retained layout analysis has approximate measurements because the confidential source PDF was deleted, so visual matching follows those documented measurements rather than a source-PDF overlay. React and Milestone 5 were not started.
