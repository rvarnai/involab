# ADR 0004: Render invoice PDFs on the backend

- Status: Accepted
- Date: 2026-11-17 (implementation commit date; exact decision date not recorded)

## Context

Milestone 4 replaces the proof PDF route with the invoice PDF workflow, retaining server-side template rendering and bundled fonts for the fixed German invoice layout.

Evidence: [Milestone 4 report](../../milestones/MILESTONE4_REPORT.md)

## Decision

Generate invoice PDFs in the Spring Boot backend. Render the fixed invoice template using external business configuration.

## Consequences

- PDF creation uses the same backend-calculated invoice data as the preview workflow.
- The fixed document layout is maintained in the server-side template and is subject to the rendering limitations documented in the invoice template analysis.
- PDF layout and text extraction are verified in backend tests.
