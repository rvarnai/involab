# ADR 0001: Create proof of concept backend PDF rendering capability

- Status: Accepted
- Date: 2026-11-17

## Context

Milestone 1 establishes a Spring Boot proof of concept that renders Thymeleaf HTML to an A4 PDF using OpenHTMLtoPDF and bundled fonts.

Evidence: [Milestone 1 report](../../milestones/MILESTONE1_REPORT.md)

## Decision

Generate PDFs in the Spring Boot backend. Render the proof of concept template with OpenHTMLtoPDF and use bundled fonts rather than relying on external assets or machine-installed fonts.

## Consequences

- Basic PDF rendering works using a proof of concept template.
- Font availability does not depend on the host operating system or network access.
- PDF layout and text extraction are verified in backend test.
