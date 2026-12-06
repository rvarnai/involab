# ADR 0002: Create invoice calculation engine

- Status: Accepted
- Date: 2026-11-17

## Context

Milestone 2 introduces `InvoiceCalculationService` as a framework-independent Java component for deriving invoice values and calculating net, VAT, and gross totals.

Evidence: [Milestone 2 report](../../milestones/MILESTONE2_REPORT.md)

## Decision

Keep `InvoiceCalculationService` as the sole authority for invoice-derived values and financial calculations. Route preview and PDF generation through the shared calculation coordinator.

## Consequences

- Preview and PDF output use the same calculation rules.
- The calculation engine remains testable without Spring dependencies.
- Changes to invoice rules must be made and tested in the Java calculation engine.
