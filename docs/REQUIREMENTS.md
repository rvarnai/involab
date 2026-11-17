# Invoice Generator Requirements

## Scope and Runtime

Create and download one PDF invoice from a fixed template. The application runs locally only, binds to `127.0.0.1`, and uses Java 25, Spring Boot, Maven, React + TypeScript, Thymeleaf, and OpenHTMLtoPDF. Do not add a database, cloud hosting, authentication, or invoice history.

## User Inputs

- Year, defaulting to the current year.
- Month, defaulting to the current month.
- Hours worked.
- Hourly rate, initialized to the configured default of EUR 80.00 and editable for that invoice.

Hours must have no more than two decimal places and must not exceed 184 per month. Hourly rate must have no more than two decimal places and must be at least EUR 0.01.

Hours and hourly rate are inputs but are not printed explicitly in the PDF. The company name, issuer, recipient, and payment details are configuration, not UI inputs. Invoice number, sequence number, invoice date, service period, and totals are derived values, not editable inputs.

## Invoice Rules and Calculations

- **Invoice number:** `YYYY00MM`, with a two-digit month. September 2026 is `20260009`.
- **Sequence number:** numeric month without leading zero: January–September are `1`–`9`; October–December are `10`–`12`.
- **Description:** `[sequence]. {configured contract description}`; the sequence is inserted by the backend. Retain the contract-date line, with its date supplied by configuration. Actual contract text and date belong in the external local configuration and must not be committed.
- **Invoice date:** last calendar day of the selected month, calculated by the backend using `YearMonth`. Keep it internally as `LocalDate`; display it as `DD.MM.YYYY`.
- **Service period:** selected month/year displayed as `MM/YYYY`.
- **Net amount:** hours × hourly rate.
- **VAT amount:** net amount × configured VAT rate.
- **Gross amount:** net amount + VAT amount.
- Use `BigDecimal` for monetary arithmetic. Calculate hours × hourly rate, round net to two decimal places using `RoundingMode.HALF_UP`, calculate VAT from the rounded net and configured VAT rate, round VAT to two decimal places using `RoundingMode.HALF_UP`, then calculate gross as rounded net + rounded VAT.
- The PDF displays `Projektwerklohn` and the net amount, VAT percentage and amount, and `Gesamt` and the gross amount. It does not display hours or hourly rate.
- **PDF filename:** `<company_name>_YYYY_MM.pdf`, with a two-digit month; the configured issuer name is the company name. Replace spaces with underscores, remove filesystem-invalid characters, and use `invoice` if sanitization leaves an empty name.
- **Number formatting:** German number and currency formatting, e.g. `11.426,80 €`.
- **Date formatting:** `dd.MM.yyyy` for the invoice date and `MM/yyyy` for the service period.

## YAML Configuration and Sensitive Data

All invoice issuer, recipient, and payment details must be configurable through YAML:

- **Issuer:** name, structured address (street, postal code, city, country), phone, email, VAT number.
- **Recipient:** name, structured address (street, postal code, city, country), attention line, VAT number.
- **Payment:** bank name, account holder, IBAN, BIC.
- **Invoice description:** configurable contract description and contract date, stored in external local configuration. Do not include confidential contract values in tracked files. Prefix the description with the derived sequence and a period. Retain amount-block item index `1`.
- **Defaults:** hourly rate (EUR 80.00), currency (EUR), VAT rate (20%).

Keep the actual configuration in `~/.config/invoice-generator/application-local.yml`, outside version control. Load it through standard Spring Boot external configuration: activate the `local` profile and add `~/.config/invoice-generator/` as an external config location so Spring Boot loads `application-local.yml`. Expand `~` to the user's home directory in the launch environment; do not rely on Spring to expand a literal tilde. Require and validate issuer, recipient, payment, contract-description, and contract-date properties at startup; fail fast when the file or required values are missing or invalid. Defaults are provided for hourly rate, currency, and VAT. Never place real values in tracked files or examples. An edited hourly rate applies to the current invoice and need not persist.

## Template and Delivery

Reproduce the layout documented in `INVOICE-TEMPLATE-ANALYSIS.md` as closely as possible: German language, A4 portrait, Noto Sans, and matching layout and spacing. That analysis is the sole retained visual/content-structure reference; do not add or retain the confidential source PDF. Retain amount-block item index `1` and the configured contract-date line. Render addresses without a country line, even though country remains a structured configuration property. Generate the PDF in the backend and return it as a browser download. Keep all assets local; the application must not require a network service.
