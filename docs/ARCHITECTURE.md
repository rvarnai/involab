# Architecture

## Overview

Use one local Spring Boot application (Java 25, Maven) to serve the React + TypeScript UI and generate invoice PDFs. Package the compiled UI into the application for one-process use. Bind the server explicitly to `127.0.0.1`. There is no database, remote service, cloud deployment, authentication, or invoice history.

React handles interactive data entry. The server supplies the configured default hourly rate; the user can override it for a generation request. Thymeleaf renders the fixed German invoice HTML. OpenHTMLtoPDF converts that HTML to PDF. Its supported HTML/CSS subset is narrower than a browser's and it does not run JavaScript, so use simple renderer-compatible layout, local Noto Sans font files, and local assets only.

## Request and Calculation Flow

1. React submits only year, month, hours worked (maximum 2 decimal places, at most 184 per month), and the applied hourly rate (minimum EUR 0.01, maximum 2 decimal places).
2. The web layer validates these inputs and invokes the single `InvoiceCalculationService`.
3. `InvoiceCalculationService` reads typed YAML-backed properties and creates one immutable `InvoiceData` containing every configured, entered, and derived value needed by the template and filename.
4. The PDF renderer renders the Thymeleaf template from `InvoiceData` and converts it to PDF.
5. The filename generator consumes that same `InvoiceData` and returns `<sanitized-issuer-name>_YYYY_MM.pdf`.
6. The web layer returns the PDF with a download content disposition.

The frontend must not submit company or recipient data, invoice number, sequence, invoice date, service period, or monetary totals. The backend is authoritative. Do not duplicate derivation in the controller, template, or filename generator.

## Calculation Service and InvoiceData

`InvoiceCalculationService` is the single owner of invoice derivation and financial calculations. Given the validated user inputs and configuration, it calculates:

- Invoice number `YYYY00MM`.
- Sequence number as the selected month from `1` to `12` (no zero padding).
- Invoice description by prefixing the configured contract description with `[sequence]. `; the actual contract description and date are required YAML-backed properties kept only in the external local configuration. Do not commit their values.
- Invoice date using `YearMonth.atEndOfMonth()`, retained as `LocalDate`.
- Service period from selected year/month.
- Net, VAT, and gross amounts using `BigDecimal` and `RoundingMode.HALF_UP` to scale 2: calculate hours × rate and round net; calculate VAT from rounded net and round VAT; add rounded net and VAT for gross.

`InvoiceData` should be immutable (a Java record is suitable) and include all render/download data: issuer identity and structured address/contact/VAT values; recipient identity/structured address/attention/VAT values; payment details; configured contract description and date; selected year/month; sequence and final description; invoice number; `LocalDate` invoice date; service period; entered hours and applied rate; currency and VAT rate; net, VAT, and gross amounts. Present the invoice date with the Java pattern `dd.MM.yyyy` and service period with `MM/yyyy`; German number/currency formatting produces forms such as `11.426,80 €`. Formatting does not recalculate values.

Keep request/input types separate from `InvoiceData` so clients cannot provide derived or configured fields. Keep financial calculations independently unit-testable by testing `InvoiceCalculationService` without the web, PDF, or template layers.

## External Configuration and Security

Bind immutable, nested Java configuration records using `@ConfigurationProperties(prefix = "invoice-generator")` and Jakarta Bean Validation. Company, recipient, payment, contract, and defaults groups are required. Cascade validation into nested addresses; require all company and recipient address fields, non-blank IBAN/BIC, a valid contract `LocalDate`, a positive hourly rate with at most two decimal places, a VAT rate greater than zero and no greater than 1, and currency EUR. Store all personal and business values only in `~/.config/invoice-generator/application-local.yml`, outside version control, with file mode 600. Load it through Spring Boot external configuration by activating the `local` profile and adding the expanded absolute directory (for example, `SPRING_PROFILES_ACTIVE=local` and `SPRING_CONFIG_ADDITIONAL_LOCATION="file:$HOME/.config/invoice-generator/"`). Do not rely on literal `~` expansion. Do not log or expose bank details unnecessarily. Never load remote HTML, CSS, fonts, or images during PDF generation.

## Suggested Structure

```text
src/main/java/.../
  config/       # Typed configuration properties
  web/          # Input validation and PDF download endpoint
  invoice/      # Request model, InvoiceData, InvoiceCalculationService
  pdf/          # Thymeleaf/OpenHTMLtoPDF renderer and filename generator
src/main/resources/
  templates/    # Fixed invoice template and print CSS
  static/       # Compiled React application
src/test/java/  # Unit and integration tests
frontend/       # React + TypeScript source/build configuration
docs/           # Requirements, architecture, decisions, reference analysis
```

## PDF Reproduction

Use A4 portrait and match the reference's margins, positions, whitespace, line breaks, typography, and footer. Bundle Noto Sans regular and bold font files. Retain item index `1` and the configurable contract date line. Keep country as a structured address property but do not display a country line. Keep the invoice calculation output as the single data source for the template and filename. Sanitize the issuer name for the filename by replacing spaces with underscores, removing filesystem-invalid characters, and falling back to `invoice` if empty. Compare generated PDFs visually with the reference and verify text, page size, and download filename.
