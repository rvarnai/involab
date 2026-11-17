# Invoice Generator PDF Proof of Concept

This local application is a Java 25/Spring Boot proof of concept for generating a simple German invoice-like PDF. It uses Thymeleaf, OpenHTMLtoPDF, and bundled Noto Sans fonts. It does not yet implement the final invoice workflow.

## Prerequisites

- JDK 25
- Maven 3.6.3 or newer

Check the active tools with:

```bash
java -version
mvn -version
```

## Local Configuration

The application requires the Spring `local` profile and an external configuration file at `~/.config/invoice-generator/application-local.yml`. Create a private configuration directory and file:

```bash
mkdir -p "$HOME/.config/invoice-generator"
chmod 700 "$HOME/.config/invoice-generator"
$EDITOR "$HOME/.config/invoice-generator/application-local.yml"
chmod 600 "$HOME/.config/invoice-generator/application-local.yml"
```

Use this structure, replacing every placeholder with your local values. Do not commit the file or copy personal/business values into repository files.

```yaml
invoice-generator:
  company:
    name: REPLACE_WITH_COMPANY_NAME
    address:
      street: REPLACE_WITH_STREET
      postal-code: REPLACE_WITH_POSTAL_CODE
      city: REPLACE_WITH_CITY
      country: REPLACE_WITH_COUNTRY
    phone: REPLACE_WITH_PHONE
    email: replace@example.invalid
    vat-number: REPLACE_WITH_VAT_NUMBER
  recipient:
    name: REPLACE_WITH_RECIPIENT_NAME
    address:
      street: REPLACE_WITH_STREET
      postal-code: REPLACE_WITH_POSTAL_CODE
      city: REPLACE_WITH_CITY
      country: REPLACE_WITH_COUNTRY
    attention-line: REPLACE_WITH_ATTENTION_LINE
    vat-number: REPLACE_WITH_VAT_NUMBER
  payment:
    bank-name: REPLACE_WITH_BANK_NAME
    account-holder: REPLACE_WITH_ACCOUNT_HOLDER
    iban: REPLACE_WITH_IBAN
    bic: REPLACE_WITH_BIC
  contract:
    description: REPLACE_WITH_CONTRACT_DESCRIPTION
    date: REPLACE_WITH_ISO_DATE
  defaults:
    hourly-rate: 80.00
    vat-rate: 0.20
    currency: EUR
```

The configuration prefix is `invoice-generator`. Company and recipient addresses require street, postal code, city, and country. The contract date must be a valid ISO date (`yyyy-MM-dd`). Missing or invalid required configuration prevents startup. Keep permissions restrictive; on Linux, use `chmod 600` for the YAML file.

## Build, Test, and Run

Run the full automated test suite:

```bash
mvn test
```

Start from a terminal. Spring Boot loads `application-local.yml` from the external directory using its standard additional-location support:

```bash
SPRING_PROFILES_ACTIVE=local \
SPRING_CONFIG_ADDITIONAL_LOCATION="file:$HOME/.config/invoice-generator/" \
mvn spring-boot:run
```

The server listens only on `127.0.0.1:8080`. Download the proof PDF from another terminal:

```bash
curl --fail --output invoice-poc.pdf http://127.0.0.1:8080/api/proof/invoice.pdf
```

### IntelliJ IDEA

Create or edit a Spring Boot run configuration for `com.invoicegenerator.InvoiceGeneratorApplication`:

1. Select a JDK 25 project SDK.
2. Set **Active profiles** to `local` (or add `SPRING_PROFILES_ACTIVE=local` to environment variables).
3. Add `SPRING_CONFIG_ADDITIONAL_LOCATION=file:/home/your-user/.config/invoice-generator/` to environment variables, replacing `your-user` with the absolute home directory name.
4. Run the application. Startup validation reports missing or invalid configuration.

To build the executable JAR:

```bash
mvn package
SPRING_PROFILES_ACTIVE=local \
SPRING_CONFIG_ADDITIONAL_LOCATION="file:$HOME/.config/invoice-generator/" \
java -jar target/invoice-generator-0.1.0-SNAPSHOT.jar
```

The PDF fonts are bundled classpath resources, so generation does not depend on system-installed fonts or internet access. Noto Sans is distributed under SIL Open Font License 1.1; see [OFL.txt](src/main/resources/fonts/OFL.txt).
