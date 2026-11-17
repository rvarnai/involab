# Project Summary

The application is a local Java 25/Spring Boot service that generates one German A4 invoice PDF from a fixed Thymeleaf template. Milestone 4 replaces the static proof PDF with `POST /api/invoices/pdf`, request validation and consistent ProblemDetail errors, configured default-rate selection, calculation integration, invoice rendering, and attachment filename generation. React remains deferred.

`InvoiceCalculationService` remains framework-independent and is the single source for `InvoiceData` calculations. The PDF renderer combines that data with validated external issuer, recipient, payment, and contract configuration, formats German dates and amounts, and uses bundled Noto Sans fonts. The generated file uses the explicitly configured recipient short name, such as `ExampleCo_2026_11.pdf`.

Real personal and business settings belong only in `~/.config/invoice-generator/application-local.yml`, loaded with Spring's `local` profile and external configuration support. Protect it with mode 600. Source, tests, and tracked examples use synthetic data only. The original invoice PDF is deleted; `INVOICE-TEMPLATE-ANALYSIS.md` is the sole retained layout specification.

See [REQUIREMENTS.md](REQUIREMENTS.md), [ARCHITECTURE.md](ARCHITECTURE.md), [DECISIONS.md](DECISIONS.md), [INVOICE-TEMPLATE-ANALYSIS.md](INVOICE-TEMPLATE-ANALYSIS.md), and [the Milestone 4 report](milestones/MILESTONE4_REPORT.md).
