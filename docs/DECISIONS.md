# Architecture Decisions

## Accepted Decisions

### Local single-process application

Use Java 25, Spring Boot, and Maven for a local application serving a packaged React + TypeScript interface. Bind only to `127.0.0.1`. No cloud, database, authentication, or invoice history is in scope.

### React for the form; Thymeleaf for invoice HTML

React handles user interaction; Thymeleaf renders the fixed invoice template; OpenHTMLtoPDF converts the template to PDF. Keep HTML/CSS within the PDF renderer's supported subset and bundle fonts/assets locally.

### One calculation service and one data object

`InvoiceCalculationService` derives all calculated values and creates the single immutable `InvoiceData`. PDF rendering and filename generation consume it. No other layer independently calculates invoice number, sequence, service period, date, description, or totals. Financial calculations must be independently unit-testable.

### Numbering, description, date, and service period

- Invoice number: `YYYY00MM`, e.g. September 2026 is `20260009`.
- Sequence: selected month as `1`–`12`, without zero padding.
- Description: `[sequence]. ` followed by a configurable description held in external local configuration; do not commit actual contract text or dates.
- Invoice date: backend uses `YearMonth` to derive month-end; retain `LocalDate` and present using pattern `dd.MM.yyyy`.
- Service period: `MM/yyyy`.

### Calculation and visible totals

Net = hours × hourly rate; round net to two decimals with `HALF_UP`; VAT = rounded net × VAT rate, rounded to two decimals with `HALF_UP`; gross = rounded net + rounded VAT. Use `BigDecimal`. Hours allow at most two decimal places and 184 maximum per month. Hourly rate allows at most two decimals and has a EUR 0.01 minimum; its default is EUR 80.00. Hours and rate are user inputs but are not printed. The template displays net as `Projektwerklohn`, VAT rate and amount, and gross as `Gesamt`.

### YAML configuration outside version control

Issuer (name, structured address: street, postal code, city, country; phone, email, VAT number), recipient (name, structured address: street, postal code, city, country; attention line, VAT number), payment (bank name, account holder, IBAN, BIC), contract description/date, default hourly rate (EUR 80.00), currency (EUR), and VAT rate (20%) are YAML-backed properties. Actual issuer, recipient, payment, and contract values reside only in `~/.config/invoice-generator/application-local.yml`, outside version control. Do not include confidential values in tracked files. All issuer, recipient, payment, contract-description, and contract-date values are required and validated at startup. Use standard Spring Boot external loading with the `local` profile and additional config location. The configured issuer name is also used in the PDF filename. User edits to the hourly rate apply to one invoice only. Keep country configured but do not render a country line.

### Filename and fixed visual template

Filename format is `<sanitized-company-name>_YYYY_MM.pdf`. Replace spaces with underscores, remove filesystem-invalid characters, and use `invoice` if the sanitized name is empty. Format numbers and currency in German style, dates using pattern `dd.MM.yyyy`, and the service period using `MM/yyyy`. Use `INVOICE-TEMPLATE-ANALYSIS.md` as the sole retained layout and content-structure reference; do not retain the confidential source PDF. Reproduce it in German, A4 portrait, using Noto Sans and matching layout/spacing. Retain amount item index `1` and the configurable contract-date line.

## Remaining Decisions Before Implementation

No unresolved business or architecture questions are currently recorded. The supplied rules define a maximum of 184 hours and minimum rate of EUR 0.01, but do not impose a minimum hours value or maximum rate; do not invent those bounds.
