# Current Architecture Decision Baseline

This document records current architectural constraints reflected in the implementation and milestone documentation. It is not a chronological Architecture Decision Record (ADR) log. The [retrospective ADRs](architecture/decisions/README.md) capture only decisions supported by milestone reports and implementation commits; their dates are commit dates, not claims about when the original decisions were made.

## Local application scope

Use Java 25, Spring Boot, Maven, React, TypeScript, Vite, npm, Thymeleaf, and OpenHTMLtoPDF. Local runs bind to `127.0.0.1`; the Docker image supports an unauthenticated Render demo using synthetic configuration only. Vite proxies to Spring Boot during development; Maven packages the built frontend assets into the executable JAR. No database, authentication, or invoice history is implemented, and remote hosting is not production deployment.

## API contract

The current PDF endpoint is `POST /api/invoices/pdf`, accepting JSON fields `year`, `month`, `hours`, and optional nullable `hourlyRate`. Year is limited to 2025–2050; month to 1–12; hours to 0–184 and two decimal places; an override rate must be at least EUR 0.01 and have at most two decimals. Omitted/null rate uses the configured default. VAT always comes from configuration. Invalid/malformed requests return concise HTTP 400 `application/problem+json`; unexpected generation failures return generic HTTP 500.

## Calculation ownership

Keep `InvoiceCalculationService` framework-independent and unchanged. It is the sole owner of derived invoice values and produces one immutable `InvoiceData`. Invoice number is `YYYY00MM`; sequence is month 1–12 without padding; date is `YearMonth` month-end retained as `LocalDate`; service period is `MM/yyyy`. Net is hours × rate rounded to scale 2 with `HALF_UP`; VAT is based on rounded net and rounded likewise; gross is rounded net plus rounded VAT. Keep hours and rate out of the PDF.

The defaults API exposes only hourly rate, VAT rate, and currency. The preview API and PDF service must use one shared Spring calculation coordinator that delegates to `InvoiceCalculationService`. React may validate and format but never calculate amounts, VAT, gross totals, invoice numbers, or invoice dates.

## Configuration and filename

Bind external settings using `@ConfigurationProperties(prefix = "involab")` with nested Jakarta validation. Keep real issuer, recipient, payment, and contract values only in `~/.config/involab/application-local.yml`, loaded with Spring's `local` profile and external config support; protect it with mode 600. The Render demo reads `/etc/secrets/application-local.yml` and must use synthetic values only. Tracked examples/tests must also be synthetic. Recipient `short-name` is a separate required setting, never derived from the legal name, and accepts only Unicode letters and digits. Filename format is `{short-name}_YYYY_MM.pdf`; e.g. `ExampleCo_2026_11.pdf`. Reject invalid names; do not sanitize or silently alter them.

## PDF rendering

Use `InvoiceData` as the sole source for calculated values and `InvoiceGeneratorProperties` for static configuration. Thymeleaf renders the German fixed template; the description is `{sequence}. Teilzahlung für Projektwerkleistungen gemäß {contract.description} {contract.number} vom {contract.date}`. OpenHTMLtoPDF generates A4 portrait PDF. Register bundled Noto Sans regular and bold fonts explicitly, with no network or OS-font dependencies. Follow `INVOICE-TEMPLATE-ANALYSIS.md`; retain item index 1, omit the address country line, format dates `dd.MM.yyyy` and period `MM/yyyy`, and use German monetary/percentage formatting. The analysis is the only retained reference because the original invoice was deleted.

## Defaults and validation

Defaults are EUR 80.00 hourly rate, EUR currency, and 20% VAT. Validate required structured addresses and payment values, nonblank IBAN/BIC, nonblank contract description/number, valid contract date, positive hourly rate with maximum two decimals, VAT greater than zero and no greater than 1, and EUR currency. Hours have a maximum of 184 and no minimum beyond zero; do not invent an hourly-rate maximum.
