# InvoLab Requirements and Implemented Behavior

This document describes the current application contract and business rules. It is not a claim that InvoLab is production-ready. The project runs locally by default and supports an unauthenticated, synthetic-data-only Render demo; see the [README](../README.md) and [roadmap](ROADMAP.md) for scope and status.

## Scope and Runtime

Generate one German PDF invoice from a fixed template. Local runs bind to `127.0.0.1`; the Docker image can be configured for a public Render demo that uses synthetic configuration only. The application uses Java 25, Spring Boot, Maven, React, TypeScript, Vite, npm, Thymeleaf, OpenHTMLtoPDF, and bundled Noto Sans fonts. The built frontend is packaged in the Spring Boot executable JAR. Do not add a database, authentication, or invoice history. Remote hosting does not imply production readiness or permission to use real business data.

## API and Inputs

`POST /api/invoices/pdf` accepts `application/json` and returns an `application/pdf` attachment. The JSON fields are integer `year` (required, 2025–2050), integer `month` (required, 1–12), decimal `hours` (required, 0–184 inclusive, at most two decimal places), and optional decimal `hourlyRate` (minimum EUR 0.01, at most two decimal places). Omitted or null rate uses the configured default. The VAT rate is always configured. Malformed, empty, incomplete, invalid, or unexpected request data returns HTTP 400 with `application/problem+json`; unexpected generation failures return a generic HTTP 500 problem response.

`GET /api/invoices/defaults` returns only the configured hourly rate, VAT rate, and currency. `POST /api/invoices/preview` accepts the same input and validation as the PDF endpoint and returns backend-derived invoice metadata and net/VAT/gross totals. Decimal values are returned as strings. Neither endpoint may expose issuer, recipient, contract, payment, or banking configuration. Preview and PDF generation use the same calculation coordinator and existing `InvoiceCalculationService`.

`GET /api/application-info` returns the backend build version and the description from the Maven project metadata. It does not expose business configuration.

The React UI may validate inputs and format server-provided values but must not calculate amounts, VAT, gross totals, invoice number, or invoice date. Issuer, recipient and payment details, invoice number, sequence, dates, description, and totals are configuration or backend-derived values, never client-controlled fields. Hours and hourly rate are not displayed in the PDF.

## Invoice Rules

- Invoice number: `YYYY00MM`; September 2026 is `20260009`.
- Sequence number: month as an integer from 1–12 with no leading zero.
- Description: `{sequence}. Teilzahlung für Projektwerkleistungen gemäß {configured contract description} {configured contract number} vom {configured contract date}`. Contract description, number, and date are mandatory external configuration.
- Invoice date: last day of month from backend `YearMonth`, retained as `LocalDate`, displayed `dd.MM.yyyy`.
- Service period: `MM/yyyy`.
- Net = hours × effective hourly rate, rounded to scale 2 using `HALF_UP`.
- VAT = rounded net × configured VAT rate, rounded to scale 2 using `HALF_UP`.
- Gross = rounded net + rounded VAT. Monetary results have scale 2.
- Display `Projektwerklohn` (net), VAT percentage and amount, and `Gesamt` (gross); preserve item index `1`.

The existing framework-independent `InvoiceCalculationService` is the single calculation authority and produces `InvoiceData`. Filename and PDF rendering consume that data; no layer duplicates invoice/date/sequence calculations.

## Filename

Use the explicitly configured `involab.recipient.short-name`, never the legal recipient name. It must be a non-blank single word containing only Unicode letters and digits. The filename format is `{short-name}_YYYY_MM.pdf`, with a two-digit month; `ExampleCo` and November 2026 yield `ExampleCo_2026_11.pdf`. Invalid short names fail configuration validation; do not derive or sanitize one from the legal name.

## Configuration and Security

Bind required YAML properties under `involab` using `@ConfigurationProperties` and nested Jakarta validation. Groups are issuer, recipient (including short name), payment, contract (description, number, and date), and defaults. Require complete structured addresses, mandatory contact/payment fields, non-blank IBAN and BIC, non-blank contract description and number, valid contract date, positive default hourly rate with no more than two decimal places, VAT greater than zero and at most 1, and currency EUR. The documented defaults are EUR 80.00, EUR currency, and 20% VAT.

Keep actual local personal and business information only in `~/.config/involab/application-local.yml`, outside version control, with mode `600`. Use the `local` profile and Spring Boot external configuration (`SPRING_CONFIG_ADDITIONAL_LOCATION="file:$HOME/.config/involab/"`). The Render demo loads `/etc/secrets/application-local.yml`; it must contain synthetic values only. Required settings must fail validation at startup. Use synthetic values only in source, tests, tracked configuration, and documentation examples. Do not expose configuration or internal exceptions in API errors.

## Frontend

During development, run Vite on `127.0.0.1:5173` with `/api` proxied to Spring Boot on `127.0.0.1:8080`. Maven runs npm install/build/test steps and copies the Vite output into the executable JAR. The packaged application defaults to `127.0.0.1:8080`; `SERVER_ADDRESS` and `PORT` can override the address and port for the Render container.

## PDF Template

Reproduce `INVOICE-TEMPLATE-ANALYSIS.md`, the sole retained reference, as closely as measurements allow: German, A4 portrait, black on white, Noto Sans, analyzed layout and spacing. Use Thymeleaf and OpenHTMLtoPDF with locally bundled regular and bold fonts explicitly registered; no internet, external assets, or OS-font dependency. Render issuer, recipient, attention line, VAT numbers, invoice metadata, configured description/date, payment details, amounts, and footer. Keep configured address country available but omit the country line. Never render hours or hourly rate.
