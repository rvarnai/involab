# Milestone 2 Completion Report

## Outcome

Milestone 2 adds an independently testable invoice calculation engine in `com.invoicegenerator.invoice`. The existing PDF proof endpoint and template remain unchanged. No React frontend, production invoice configuration, database, or final invoice rendering was added.

## Implementation

- Added immutable `InvoiceCalculationInput` and `InvoiceData` records.
- Added a plain Java `InvoiceCalculationService` with no Spring or other framework dependencies.
- Derived invoice number (`YYYY00MM`), unpadded month sequence number, month-end `LocalDate`, and selected `YearMonth` service period.
- Calculated net, VAT from rounded net, and gross with `BigDecimal`, `RoundingMode.HALF_UP`, and scale 2 for all monetary results.
- Validated null fields, hours from zero through 184, maximum two decimal places for hours and rate, and minimum hourly rate EUR 0.01. Invalid values produce descriptive `IllegalArgumentException` messages.
- Added unit coverage for month boundaries, leap year, calculations, rounding, scale, and input validation. The required case of `1.00` hours × EUR `0.05` at `0.20` VAT returns net EUR `0.05`, VAT EUR `0.01`, and gross EUR `0.06`.

## Verification

Verification ran with Java 25.0.5.0.3:

- `mvn test` — **BUILD SUCCESS**; 11 tests, 0 failures, 0 errors, 0 skipped.
- Breakdown: 9 calculation unit tests and 2 existing PDF endpoint tests.

The initial sandboxed run could not open the localhost socket required by the existing endpoint tests. The full suite passed when rerun with localhost socket permission.

## Files Created or Updated

- `src/main/java/com/invoicegenerator/invoice/InvoiceCalculationInput.java`
- `src/main/java/com/invoicegenerator/invoice/InvoiceData.java`
- `src/main/java/com/invoicegenerator/invoice/InvoiceCalculationService.java`
- `src/test/java/com/invoicegenerator/invoice/InvoiceCalculationServiceTest.java`
- `docs/milestones/MILESTONE2_PLAN.md` — updated with implementation status and verification results.
- `docs/milestones/MILESTONE2_REPORT.md` — this report.

## Deviations

No deviations from the approved plan. The caller supplies the effective hourly rate; EUR 80.00 is used in tests as the default rate because configuration and UI wiring are outside this milestone.
