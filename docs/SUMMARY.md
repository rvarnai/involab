# Project Summary

The application is a local Java 25/Spring Boot service that serves a React + TypeScript frontend and generates one German A4 invoice PDF from a fixed Thymeleaf template. `POST /api/invoices/pdf` validates inputs and returns a PDF attachment. The defaults and preview APIs expose only safe values; preview and PDF generation share the backend calculation coordinator.

`InvoiceCalculationService` remains framework-independent and is the single source for `InvoiceData` calculations. The PDF renderer combines that data with validated external issuer, recipient, payment, and contract configuration, formats German dates and amounts, and uses bundled Noto Sans fonts. React only validates and formats backend values. Maven builds the Vite frontend into the executable JAR; the JAR serves the UI and API on `127.0.0.1:8080`. The generated file uses the explicitly configured recipient short name, such as `ExampleCo_2026_11.pdf`.

Real personal and business settings belong only in `~/.config/invoice-generator/application-local.yml`, loaded with Spring's `local` profile and external configuration support. Protect it with mode 600. Source, tests, and tracked examples use synthetic data only. The original invoice PDF is deleted; `INVOICE-TEMPLATE-ANALYSIS.md` is the sole retained layout specification.

See [REQUIREMENTS.md](REQUIREMENTS.md), [ARCHITECTURE.md](ARCHITECTURE.md), [DECISIONS.md](DECISIONS.md), [INVOICE-TEMPLATE-ANALYSIS.md](INVOICE-TEMPLATE-ANALYSIS.md), [the Milestone 4 report](milestones/MILESTONE4_REPORT.md), and [the Milestone 5 report](milestones/MILESTONE5_REPORT.md).
