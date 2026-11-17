package com.invoicegenerator.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.ConfigurableApplicationContext;

import com.invoicegenerator.InvoiceGeneratorApplication;

class InvoiceGeneratorPropertiesTest {

    @TempDir
    private Path temporaryDirectory;

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(InvoiceGeneratorApplication.class);

    @Test
    void bindsAllConfigurationGroupsAndDefaults() {
        contextRunner.withPropertyValues(validProperties()).run(context -> {
            assertThat(context).hasNotFailed();

            InvoiceGeneratorProperties properties = context.getBean(InvoiceGeneratorProperties.class);
            assertThat(properties.company().name()).isEqualTo("Example Company");
            assertThat(properties.company().address().postalCode()).isEqualTo("1010");
            assertThat(properties.recipient().shortName()).isEqualTo("ExampleCo");
            assertThat(properties.recipient().attentionLine()).isEqualTo("Example Contact");
            assertThat(properties.payment().iban()).isEqualTo("TEST-IBAN");
            assertThat(properties.payment().bic()).isEqualTo("TESTBIC");
            assertThat(properties.contract().date().toString()).isEqualTo("2025-01-15");
            assertThat(properties.contract().number()).isEqualTo("SYNTH-42");
            assertThat(properties.defaults().hourlyRate()).isEqualByComparingTo("80.00");
            assertThat(properties.defaults().vatRate()).isEqualByComparingTo("0.20");
            assertThat(properties.defaults().currency()).isEqualTo("EUR");
        });
    }

    @Test
    void loadsApplicationLocalYamlFromExternalDirectoryWithLocalProfile() throws IOException {
        Files.writeString(temporaryDirectory.resolve("application-local.yml"), externalConfiguration());
        String configLocation = "file:" + temporaryDirectory.toAbsolutePath() + "/";

        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(
                InvoiceGeneratorApplication.class)
                .web(WebApplicationType.NONE)
                .run("--spring.profiles.active=local", "--spring.config.additional-location=" + configLocation)) {
            InvoiceGeneratorProperties properties = context.getBean(InvoiceGeneratorProperties.class);
            assertThat(properties.company().name()).isEqualTo("External Example Company");
            assertThat(properties.defaults().currency()).isEqualTo("EUR");
        }
    }

    @Test
    void rejectsMissingMandatoryProperties() {
        String[] propertiesWithoutIban = Arrays.stream(validProperties())
                .filter(property -> !property.startsWith("invoice-generator.payment.iban="))
                .toArray(String[]::new);

        contextRunner.withPropertyValues(propertiesWithoutIban).run(context -> assertThat(context).hasFailed());
    }

    @Test
    void rejectsBlankAddressAndPaymentFields() {
        assertConfigurationFailsWith("invoice-generator.company.address.city=");
        assertConfigurationFailsWith("invoice-generator.recipient.address.country=");
        assertConfigurationFailsWith("invoice-generator.payment.bic=");
    }

    @Test
    void validatesRecipientShortNameAndAllowsUnicodeLettersAndDigits() {
        contextRunner.withPropertyValues(withOverride("invoice-generator.recipient.short-name=Möbius7"))
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(InvoiceGeneratorProperties.class).recipient().shortName())
                            .isEqualTo("Möbius7");
                });

        Stream.of("", "Example Co", "Example/Co", "Example.Co", "Example-Co", "Example<Co>")
                .forEach(value -> assertConfigurationFailsWith("invoice-generator.recipient.short-name=" + value));
    }

    @Test
    void rejectsInvalidEmailAndContractDate() {
        assertConfigurationFailsWith("invoice-generator.company.email=not-an-email");
        assertConfigurationFailsWith("invoice-generator.contract.date=not-a-date");
    }

    @Test
    void rejectsInvalidDefaultValues() {
        Stream.of(
                "invoice-generator.defaults.hourly-rate=0",
                "invoice-generator.defaults.hourly-rate=-0.01",
                "invoice-generator.defaults.hourly-rate=80.001",
                "invoice-generator.defaults.vat-rate=0",
                "invoice-generator.defaults.vat-rate=-0.01",
                "invoice-generator.defaults.vat-rate=1.01",
                "invoice-generator.defaults.currency=USD")
                .forEach(this::assertConfigurationFailsWith);

        contextRunner.withPropertyValues(withOverride("invoice-generator.defaults.vat-rate=1.00"))
                .run(context -> assertThat(context).hasNotFailed());
    }

    private void assertConfigurationFailsWith(String overridingProperty) {
        String[] baseProperties = validProperties();
        String[] properties = Arrays.copyOf(baseProperties, baseProperties.length + 1);
        properties[properties.length - 1] = overridingProperty;
        contextRunner.withPropertyValues(properties).run(context -> assertThat(context).hasFailed());
    }

    private String[] withOverride(String overridingProperty) {
        String[] baseProperties = validProperties();
        String[] properties = Arrays.copyOf(baseProperties, baseProperties.length + 1);
        properties[properties.length - 1] = overridingProperty;
        return properties;
    }

    private String externalConfiguration() {
        return """
                invoice-generator:
                  company:
                    name: External Example Company
                    address:
                      street: Example Street 1
                      postal-code: '1010'
                      city: Example City
                      country: Example Country
                    phone: '00000000'
                    email: company@example.invalid
                    vat-number: EXAMPLE-VAT
                  recipient:
                    name: Example Recipient
                    short-name: ExampleCo
                    address:
                      street: Recipient Street 2
                      postal-code: '1020'
                      city: Example City
                      country: Example Country
                    attention-line: Example Contact
                    vat-number: EXAMPLE-RECIPIENT-VAT
                  payment:
                    bank-name: Example Bank
                    account-holder: Example Holder
                    iban: TEST-IBAN
                    bic: TESTBIC
                  contract:
                    description: Example service description
                    number: SYNTH-42
                    date: 2025-01-15
                  defaults:
                    hourly-rate: 80.00
                    vat-rate: 0.20
                    currency: EUR
                """;
    }

    private String[] validProperties() {
        return new String[] {
                "invoice-generator.company.name=Example Company",
                "invoice-generator.company.address.street=Example Street 1",
                "invoice-generator.company.address.postal-code=1010",
                "invoice-generator.company.address.city=Example City",
                "invoice-generator.company.address.country=Austria",
                "invoice-generator.company.phone=+43000000000",
                "invoice-generator.company.email=company@example.invalid",
                "invoice-generator.company.vat-number=ATU00000000",
                "invoice-generator.recipient.name=Example Recipient",
                "invoice-generator.recipient.short-name=ExampleCo",
                "invoice-generator.recipient.address.street=Recipient Street 2",
                "invoice-generator.recipient.address.postal-code=1020",
                "invoice-generator.recipient.address.city=Example City",
                "invoice-generator.recipient.address.country=Austria",
                "invoice-generator.recipient.attention-line=Example Contact",
                "invoice-generator.recipient.vat-number=ATU00000001",
                "invoice-generator.payment.bank-name=Example Bank",
                "invoice-generator.payment.account-holder=Example Holder",
                "invoice-generator.payment.iban=TEST-IBAN",
                "invoice-generator.payment.bic=TESTBIC",
                "invoice-generator.contract.description=Example service description",
                "invoice-generator.contract.number=SYNTH-42",
                "invoice-generator.contract.date=2025-01-15",
                "invoice-generator.defaults.hourly-rate=80.00",
                "invoice-generator.defaults.vat-rate=0.20",
                "invoice-generator.defaults.currency=EUR"
        };
    }
}
