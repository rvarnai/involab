# Architecture

## Overview

One local Spring Boot process (Java 25, Maven) serves the packaged React + TypeScript frontend, invoice-generation API, and fixed Thymeleaf/OpenHTMLtoPDF invoice renderer. It binds only to `127.0.0.1`. Vite runs on loopback during development and proxies API requests. There is no database, cloud deployment, authentication, remote asset loading, or invoice history.

## Request and Generation Flow

1. `InvoiceController` accepts `POST /api/invoices/pdf` JSON and validates the request record.
2. `InvoicePdfService` chooses the optional hourly-rate override or configured default and combines request inputs with the configured VAT rate.
3. The framework-independent `InvoiceCalculationService` derives one immutable `InvoiceData` containing invoice number, sequence, invoice date, service period, and rounded net/VAT/gross amounts.
4. `InvoicePdfRenderer` receives `InvoiceData` and `InvoiceGeneratorProperties`, renders `templates/invoice.html` through Thymeleaf, explicitly registers bundled Noto Sans regular and bold fonts, then converts the HTML to A4 portrait PDF.
5. `InvoiceFilenameGenerator` combines `InvoiceData` year/month with the explicitly configured recipient short name.
6. The controller returns the PDF as an attachment. API errors use `ProblemDetail` responses without exposing configuration or internal exception details.

`GET /api/invoices/defaults` exposes only hourly rate, VAT rate, and currency. `POST /api/invoices/preview` returns safe invoice metadata and calculated totals from the same calculation coordinator used by the PDF path. Both APIs omit all issuer, recipient, contract, payment, and banking data.

## Responsibilities and Data

`web/InvoiceRequest` contains only `Integer year`, `Integer month`, `BigDecimal hours`, and nullable `BigDecimal hourlyRate`. It validates year 2025–2050, month 1–12, hours 0–184 with at most two decimal places, and supplied rate >= EUR 0.01 with at most two decimal places. Missing/null required values, malformed JSON, empty bodies, and unexpected structure produce HTTP 400 `application/problem+json`; unexpected generation errors produce generic HTTP 500.

`InvoiceCalculationService` remains unchanged and independent of Spring. It derives invoice number `YYYY00MM`, numeric month sequence 1–12, `YearMonth` month-end `LocalDate`, and service period `MM/yyyy`. It rounds net from hours × rate to two places with `HALF_UP`, calculates VAT from rounded net and rounds it likewise, then adds the rounded values for gross. It produces the single authoritative `InvoiceData`; rendering and filename logic do not repeat those calculations.

Configuration is bound to immutable nested `InvoiceGeneratorProperties` records under `invoice-generator`, with nested Jakarta validation. Contract description, contract number, and contract date are required external settings. The template renders `{sequence}. Teilzahlung für Projektwerkleistungen gemäß {contract.description} {contract.number} vom {contract.date}`; the configured date is formatted as `dd.MM.yyyy`. Renderer uses configuration for issuer, recipient, contract, payment, currency and VAT presentation; `InvoiceData` supplies all calculated values. It formats invoice dates as `dd.MM.yyyy` and amounts/percentages using German conventions. Template expressions only present data; they do not calculate it.

`InvoiceCalculationCoordinator` is the Spring-managed adapter that applies the configured default hourly rate and VAT rate before calling the existing plain Java `InvoiceCalculationService`. `InvoicePdfService` and the preview service both use it. The frontend sends input values and formats response strings; it never derives invoice numbers/dates or calculates money.

The filename format is `{recipient.short-name}_YYYY_MM.pdf`, e.g. `ExampleCo_2026_11.pdf`. `short-name` is required and explicitly configured, separate from legal recipient name, and restricted to Unicode letters and digits. No derivation or sanitization is used.

## External Configuration and Security

Store real business information only in `~/.config/invoice-generator/application-local.yml`, mode `600`, and load it with Spring Boot external configuration and the `local` profile. For example, set `SPRING_PROFILES_ACTIVE=local` and `SPRING_CONFIG_ADDITIONAL_LOCATION="file:$HOME/.config/invoice-generator/"`. Required issuer/recipient addresses, payment details, contract settings, and defaults fail validation at startup. Defaults are EUR 80.00 hourly rate, EUR currency, and 20% VAT. Tracked examples and tests use synthetic values only. Do not log banking details or expose configuration in errors.

## Project Structure

```text
src/main/java/com/invoicegenerator/
  config/       # External properties and calculation-service bean registration
  invoice/      # InvoiceData, input, and framework-independent calculations
  pdf/          # PDF orchestration, renderer, filename generation
  web/          # Request, controller, and API error mapping
src/main/resources/
  templates/    # Fixed Thymeleaf invoice
  fonts/        # Bundled Noto Sans regular and bold
src/test/java/  # Calculation, configuration, filename, and endpoint/PDF tests
frontend/       # React + TypeScript sources, Vite config, npm tests
docs/           # Requirements, decisions, retained template analysis, milestones
```

Maven invokes `npm ci`, Vite build, and Vitest; standard Maven resource processing copies `frontend/dist` to `target/classes/static`. The Spring Boot executable JAR serves the built `index.html` and assets from the same local process as the API.

Use only the renderer-supported HTML/CSS subset, A4 portrait layout, local resources, black text on white, and omit the configured address country line while retaining it in configuration. The confidential source PDF has been deleted; `INVOICE-TEMPLATE-ANALYSIS.md` is the only reference.
