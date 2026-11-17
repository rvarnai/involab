# Documentation Summary

The current project requirements specify a default hourly rate of EUR 80.00, a maximum of 184 hours per month, and no more than two decimal places for hours or rate. The minimum hourly rate is EUR 0.01.

Milestone 1 is implemented as a Java 25/Spring Boot Maven proof of concept bound to `127.0.0.1`. It exposes a PDF endpoint using Thymeleaf and OpenHTMLtoPDF with Noto Sans bundled as classpath resources. React and the business invoice calculations remain future work. The final architecture requirements remain documented in `ARCHITECTURE.md` and `REQUIREMENTS.md`.

Issuer, recipient, payment, and contract details are configured in `~/.config/invoice-generator/application-local.yml`, loaded through Spring Boot’s `local` profile and external configuration support. Required properties are validated at startup. The template follows the retained German A4 portrait layout and content specification in `INVOICE-TEMPLATE-ANALYSIS.md`, retains item index `1` and the configurable contract date, uses Noto Sans, and omits configured country lines. The confidential source PDF is not retained, and sensitive configuration values are not included in repository files.

The documentation set is:

- [REQUIREMENTS.md](REQUIREMENTS.md) — business and technical requirements.
- [ARCHITECTURE.md](ARCHITECTURE.md) — application flow, service boundaries, and `InvoiceData`.
- [DECISIONS.md](DECISIONS.md) — accepted architecture and calculation decisions.
- [INVOICE-TEMPLATE-ANALYSIS.md](INVOICE-TEMPLATE-ANALYSIS.md) — sole retained layout and content-structure specification for invoice reproduction.
- [ARCHITECTURE-PROPOSAL.md](ARCHITECTURE-PROPOSAL.md) — superseded proposal pointing to the current specifications.

The proof of concept does not implement the final invoice workflow. Current business requirements specify no minimum hours or maximum hourly rate; those limits remain intentionally unconstrained.
