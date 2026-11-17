# Milestone 2: Invoice Domain Model and Calculation Engine

## Objective and Scope

Add an independently testable business model and calculation service for invoice-derived values and financial totals. Keep the existing PDF proof endpoint and template unchanged. Do not add the React frontend, production invoice configuration, database, or final invoice rendering in this milestone.

## Proposed Domain Model

Add immutable records in a focused `com.invoicegenerator.invoice` package:

- `InvoiceCalculationInput`: selected `YearMonth`, hours, effective hourly rate, and VAT rate, represented with `BigDecimal` where monetary/decimal precision is required. The caller supplies the effective rate; the user-facing default is EUR 80.00. Represent a 20% VAT rate as `0.20`.
- `InvoiceData`: selected service `YearMonth`, invoice number, integer sequence number, invoice date as `LocalDate`, input hours and rates, and calculated net, VAT, and gross amounts.

Keep `YearMonth` in `InvoiceData` so presentation can format the service period as `MM/yyyy` without duplicating date derivation. Keep `LocalDate` internally for the invoice date and format it as `dd.MM.yyyy` at presentation time.

## Calculation Service

Add a plain Java `InvoiceCalculationService` with no Spring, web, or PDF dependencies. It validates an `InvoiceCalculationInput` and returns one `InvoiceData` containing all derived values:

1. Invoice number is year + `00` + two-digit month (for example, `20260009`).
2. Sequence number is the month as an integer from 1 through 12, with no leading zero.
3. Invoice date is `YearMonth.atEndOfMonth()`.
4. Net is hours × hourly rate, rounded to two decimal places using `RoundingMode.HALF_UP`.
5. VAT is rounded net × VAT rate, rounded to two decimal places using `RoundingMode.HALF_UP`.
6. Gross is rounded net + rounded VAT.

Validate that hours and rate have no more than two decimal places, hours are non-negative and no greater than 184, and the hourly rate is at least EUR 0.01. Do not introduce a maximum rate or positive minimum hours requirement because neither is specified.

## Proposed Tests

Add JUnit unit tests for the service without starting the Spring application context:

- Invoice number and sequence for January, September, October, and December.
- Month-end date for a 30-day month, a 31-day month, and February in a leap year.
- Service period retained as the selected `YearMonth`.
- Typical net, VAT, and gross calculations using EUR 80.00 and 20% VAT.
- Half-up net rounding, verifying VAT is calculated from rounded net.
- Half-up VAT rounding and gross as the sum of rounded net and VAT.
- Rejection of hours above 184, negative hours, excess decimal places, rates below EUR 0.01, and rates with excess decimal places.
- Acceptance of zero hours and boundary values of 184 hours and EUR 0.01.

## Precision Validation Decision

Treat a `BigDecimal` with scale greater than two as having excess decimal places and reject it, including values with trailing zeroes such as `1.230`. This makes the precision rule explicit and testable.

## Implementation Sequence

1. Add the input and result records.
2. Implement input validation and calculations in `InvoiceCalculationService`.
3. Add focused unit tests for derived fields, rounding, and validation boundaries.
4. Run Maven tests using Java 25 and report the exact results.

## Completion Status

Milestone 2 is implemented. `InvoiceCalculationService` is plain Java with no framework dependencies, explicitly rejects null input and fields with meaningful `IllegalArgumentException` messages, applies the specified validation and HALF_UP rounding, and returns monetary totals at scale 2. The required example (`1.00` hours × `0.05` rate at `0.20` VAT) is covered and returns net `0.05`, VAT `0.01`, and gross `0.06`.

Verification used Java 25.0.5.0.3. `mvn test` completed successfully: 11 tests, 0 failures, 0 errors, 0 skipped (9 calculation unit tests and 2 existing PDF endpoint tests). The first sandboxed test run could not bind the existing local test server; the full suite passed when rerun with localhost socket permission.
