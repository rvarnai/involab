# Milestone 3 Completion Report

## Outcome

Implemented typed external application configuration for the company, recipient, payment, contract, and defaults groups. Spring Boot loads `~/.config/invoice-generator/application-local.yml` using the `local` profile and the `invoice-generator` configuration prefix. Personal and business values remain external to the repository.

## Configuration and Validation

- Added immutable nested Java records bound with `@ConfigurationProperties(prefix = "invoice-generator")`.
- Added Jakarta Bean Validation via `spring-boot-starter-validation` and enabled configuration-properties scanning.
- Required company and recipient names and full structured addresses, company contact/tax fields, recipient attention/tax fields, payment fields, contract description/date, and defaults.
- Validated non-blank IBAN/BIC without complex banking checks, email syntax, valid ISO `LocalDate`, hourly rate greater than zero with at most two decimal places, VAT rate greater than zero and at most 1, and currency exactly `EUR`.
- Updated `.gitignore` to cover local `application-local.yml` files. Verified the rule with `git check-ignore`.
- Updated README with the external YAML structure, restrictive `chmod 600` guidance, terminal environment-variable startup, and IntelliJ run configuration.

## Verification

`mvn test` completed with Java 25.0.5.0.3:

- **BUILD SUCCESS**
- 17 tests, 0 failures, 0 errors, 0 skipped.
- 6 configuration tests, 9 calculation tests, and 2 PDF endpoint tests.

The tests cover valid binding, loading an external `application-local.yml` under the `local` profile, missing and invalid values, and the existing PDF endpoint. All configuration test values are synthetic. The PDF endpoint test uses synthetic properties so it does not need personal or business configuration.

## Files Created or Updated

- `src/main/java/com/invoicegenerator/config/InvoiceGeneratorProperties.java`
- `src/test/java/com/invoicegenerator/config/InvoiceGeneratorPropertiesTest.java`
- `src/test/java/com/invoicegenerator/pdf/PdfProofEndpointTest.java` — synthetic configuration for the existing endpoint test.
- `pom.xml`
- `src/main/java/com/invoicegenerator/InvoiceGeneratorApplication.java`
- `.gitignore`
- `README.md`
- `AGENTS.md`
- `docs/REQUIREMENTS.md`
- `docs/ARCHITECTURE.md`
- `docs/DECISIONS.md`
- `docs/SUMMARY.md`
- `docs/milestones/MILESTONE3_PLAN.md`
- `docs/milestones/MILESTONE3_REPORT.md` — this report.

## Scope and Deviations

No deviations from the corrected plan. `InvoiceCalculationService`, the PDF proof endpoint implementation, and its template were not modified. No React frontend, final invoice rendering, or database was added.
