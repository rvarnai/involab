# Milestone 3: External Application Configuration

## Objective and Scope

Add typed Spring Boot configuration for company, recipient, payment, contract, and defaults. Load personal and business details from `~/.config/invoice-generator/application-local.yml` using Spring Boot external configuration and the `local` profile. Validate required values at startup and document setup. Keep `InvoiceCalculationService`, the PDF proof endpoint, and its template unchanged. Do not add React, final invoice rendering, or a database.

## Configuration Model

Add `com.invoicegenerator.config.InvoiceGeneratorProperties` as an immutable Java record annotated with `@ConfigurationProperties(prefix = "invoice-generator")` and `@Validated`. Enable configuration-properties scanning from the main application class. Use nested records for:

- `Company`: name, structured address, phone, email, and VAT number.
- `Recipient`: name, structured address, attention line, and VAT number.
- `Payment`: bank name, account holder, IBAN, and BIC.
- `Contract`: description and contract date.
- `Defaults`: hourly rate, VAT rate, and currency.

YAML uses the matching `invoice-generator` root. Add `@Valid` and `@NotNull` to nested groups and address objects. Use Jakarta Bean Validation annotations for all mandatory values. Keep addresses structured; do not add custom bank-account validation or a currency/money library. Represent monetary rates as `BigDecimal` and currency as the string `EUR`.

Add `spring-boot-starter-validation`. Keep the configuration model separate from the framework-independent calculation service.

## Validation Rules

- Company and recipient names and all structured address fields (street, postal code, city, country) are required and non-blank.
- Company phone, email, and VAT number are required; email must be syntactically valid.
- Recipient attention line and VAT number are required.
- Payment bank name, account holder, IBAN, and BIC are required and non-blank. Do not add complex IBAN/BIC validation.
- Contract description is required and non-blank; contract date binds as `LocalDate` and is required, so malformed dates fail binding.
- Default hourly rate is required, greater than zero, and has no more than two decimal places.
- Default VAT rate is required, greater than zero, and no greater than `1` (20% is `0.20`).
- Currency is required and must equal `EUR`.

Nested validation must be enabled so invalid address and group fields fail application startup.

## External Loading and Security

Run with `SPRING_PROFILES_ACTIVE=local` and `SPRING_CONFIG_ADDITIONAL_LOCATION=file:$HOME/.config/invoice-generator/`. Spring Boot then loads the profile-specific `application-local.yml`. README must show equivalent environment-variable commands and IntelliJ run-configuration fields. Secure the local file with:

```bash
chmod 600 ~/.config/invoice-generator/application-local.yml
```

Keep all personal and business information exclusively in that external file. Use synthetic values in tests and placeholders only in tracked examples. Add explicit ignore rules so a workspace-local copy of `application-local.yml` cannot be committed.

## Documentation and Tests

Update README with prerequisites, external YAML structure, directory/file creation, permissions, local profile activation, environment-variable startup, and IntelliJ setup. Update all existing docs that mention the prior config path or configuration prefix so they consistently specify `~/.config/invoice-generator/application-local.yml` and `invoice-generator`.

Test successful configuration binding and defaults with synthetic data. Test startup/binding failures for missing mandatory groups or fields and invalid values, including malformed email/date, non-positive hourly rate/VAT rate, VAT over 1, and non-EUR currency. Provide synthetic properties to the existing PDF endpoint test so its application context still starts; retain its endpoint assertions. Verify the local configuration ignore rule. Run the full Maven test suite using Java 25.

## Planned Files

- Create `src/main/java/com/invoicegenerator/config/InvoiceGeneratorProperties.java`.
- Modify `pom.xml`, `InvoiceGeneratorApplication.java`, `src/main/resources/application.yml`, `.gitignore`, and `README.md`.
- Update configuration references in `docs/REQUIREMENTS.md`, `docs/ARCHITECTURE.md`, `docs/DECISIONS.md`, `docs/SUMMARY.md`, and this plan.
- Add focused configuration tests and safe test configuration for the existing PDF endpoint test.

## Completion Status

Implemented and verified with Java 25.0.5.0.3. Configuration binds through immutable records under `invoice-generator`, Jakarta Bean Validation rejects the specified missing/invalid values at startup, README documents external setup for terminal and IntelliJ, and Git ignores local `application-local.yml` files.

`mvn test` completed successfully: 17 tests, 0 failures, 0 errors, 0 skipped. This includes 6 configuration tests, 9 calculation tests, and 2 PDF endpoint tests. Tests ran with Java 25.0.5.0.3. The sandboxed run could not bind the existing local test server; the full suite passed when rerun with localhost socket permission.

The calculation service, PDF proof endpoint, and PDF proof template were not modified. No React frontend or final invoice template was added.
