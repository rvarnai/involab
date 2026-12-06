# Project at a glance

InvoLab is a local Java 25/Spring Boot application with a React + TypeScript frontend. It generates German A4 invoice PDFs using a fixed Thymeleaf template and OpenHTMLtoPDF. The framework-independent `InvoiceCalculationService` is the authoritative source for invoice-derived fields and financial totals.

The app reads business details from an external local YAML file, binds to `127.0.0.1`, and has no database, authentication, cloud service, or invoice history. It is an engineering showcase, not a production-ready commercial product.

Milestones 1–7 are documented as complete. GitHub Actions provides CI, SonarCloud analysis, release automation, GHCR publishing, and the synthetic-data Render demo. For commands and configuration, start at the [README](../README.md); for current implementation detail, see [architecture](ARCHITECTURE.md), [requirements](REQUIREMENTS.md), and [roadmap](ROADMAP.md).
