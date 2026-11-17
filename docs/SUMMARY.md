# Documentation Summary

The current project requirements specify a default hourly rate of EUR 80.00, a maximum of 184 hours per month, and no more than two decimal places for hours or rate. The minimum hourly rate is EUR 0.01.

Milestone 1 is implemented as a Java 25/Spring Boot Maven proof of concept bound to `127.0.0.1`. It exposes a PDF endpoint using Thymeleaf and OpenHTMLtoPDF with Noto Sans bundled as classpath resources. React and the business invoice calculations remain future work. The final architecture requirements remain documented in `ARCHITECTURE.md` and `REQUIREMENTS.md`.

Company, recipient, payment, contract, and default values are bound under the `invoice-generator` prefix from `~/.config/invoice-generator/application-local.yml` using Spring Boot external configuration and the `local` profile. Jakarta Bean Validation rejects missing or invalid mandatory properties at startup. Keep the file private with mode 600 and do not include personal or business values in repository files. The template follows the retained German A4 portrait layout and content specification in `INVOICE-TEMPLATE-ANALYSIS.md`, retains item index `1` and the configurable contract date, uses Noto Sans, and omits configured country lines. The confidential source PDF is not retained.

The documentation set is:

- [REQUIREMENTS.md](REQUIREMENTS.md) — business and technical requirements.
- [ARCHITECTURE.md](ARCHITECTURE.md) — application flow, service boundaries, and `InvoiceData`.
- [DECISIONS.md](DECISIONS.md) — accepted architecture and calculation decisions.
- [INVOICE-TEMPLATE-ANALYSIS.md](INVOICE-TEMPLATE-ANALYSIS.md) — sole retained layout and content-structure specification for invoice reproduction.

The proof of concept does not implement the final invoice workflow. Current business requirements specify no minimum hours or maximum hourly rate; those limits remain intentionally unconstrained.
