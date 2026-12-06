# Architecture Decision Records

## Retrospective records

The following records reconstruct decisions from existing milestone reports and implementation commits. Their dates identify the cited implementation commit dates, not necessarily when the original discussions or decisions took place. They do not reconstruct undocumented rationale or alternatives.

- [ADR 0001: Keep invoice calculations in one authoritative Java engine](0002-invoice-calculation-engine.md)
- [ADR 0002: Keep business configuration external to the repository](0003-external-business-configuration.md)
- [ADR 0003: Render invoice PDFs on the backend](0004-final-pdf-rendering.md)
- [ADR 0004: Package the frontend with the Spring Boot application](0005-packaged-frontend.md)

[`docs/DECISIONS.md`](../../DECISIONS.md) remains the current implementation baseline. It describes constraints and behavior that are not necessarily architectural decisions with a recoverable historical rationale.

## When to write an ADR

Use an ADR for a consequential architectural choice with alternatives or long-term effects—not for routine implementation details. Create files as `NNNN-short-title.md`, link them from this directory, and update the status when superseded.

For new decisions, use the date the decision is accepted. When recording a past decision, only do so when implementation and milestone evidence support it; label the date as an implementation commit date if the exact decision date is unknown. Do not invent historical discussion, authorship, or alternatives. For decisions without verifiable history, describe only the current implementation constraint.

Suggested structure:

```markdown
# ADR NNNN: Short decision title

- Status: Proposed | Accepted | Superseded
- Date: YYYY-MM-DD

## Context
Problem and constraints, with links to evidence.

## Decision
The selected approach and its scope.

## Consequences
Benefits, tradeoffs, and follow-up work.

## Alternatives considered
Only alternatives that were actually considered.
```

For decisions already implemented without reliable historical context, say so explicitly and avoid assigning an invented date, author, or rationale.
