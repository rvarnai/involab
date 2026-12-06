package at.rvarnai.involab.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.bind.BindException;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.bind.validation.ValidationBindHandler;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import at.rvarnai.involab.InvoiceGeneratorApplication;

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
                .filter(property -> !property.startsWith("involab.payment.iban="))
                .toArray(String[]::new);

        assertConfigurationFailsWith(propertiesWithoutIban);
    }

    @Test
    void rejectsBlankAddressAndPaymentFields() {
        assertConfigurationFailsWith("involab.company.address.city=");
        assertConfigurationFailsWith("involab.recipient.address.country=");
        assertConfigurationFailsWith("involab.payment.bic=");
    }

    @Test
    void validatesRecipientShortNameAndAllowsUnicodeLettersAndDigits() {
        contextRunner.withPropertyValues(withOverride("involab.recipient.short-name=Möbius7"))
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(InvoiceGeneratorProperties.class).recipient().shortName())
                            .isEqualTo("Möbius7");
                });

        Stream.of("", "Example Co", "Example/Co", "Example.Co", "Example-Co", "Example<Co>")
                .forEach(value -> assertConfigurationFailsWith("involab.recipient.short-name=" + value));
    }

    @Test
    void rejectsInvalidEmailAndContractDate() {
        assertConfigurationFailsWith("involab.company.email=not-an-email");
        assertConfigurationFailsWith("involab.contract.date=not-a-date");
    }

    @Test
    void rejectsInvalidDefaultValues() {
        Stream.of(
                "involab.defaults.hourly-rate=0",
                "involab.defaults.hourly-rate=-0.01",
                "involab.defaults.hourly-rate=80.001",
                "involab.defaults.vat-rate=0",
                "involab.defaults.vat-rate=-0.01",
                "involab.defaults.vat-rate=1.01",
                "involab.defaults.currency=USD")
                .forEach(this::assertConfigurationFailsWith);

        contextRunner.withPropertyValues(withOverride("involab.defaults.vat-rate=1.00"))
                .run(context -> assertThat(context).hasNotFailed());
    }

    private void assertConfigurationFailsWith(String overridingProperty) {
        assertConfigurationFailsWith(withOverride(overridingProperty));
    }

    private void assertConfigurationFailsWith(String[] properties) {
        Map<String, String> propertyValues = new LinkedHashMap<>();
        for (String property : properties) {
            int separator = property.indexOf('=');
            propertyValues.put(property.substring(0, separator), property.substring(separator + 1));
        }

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        try {
            assertThatThrownBy(() -> new Binder(new MapConfigurationPropertySource(propertyValues))
                    .bind("involab", Bindable.of(InvoiceGeneratorProperties.class),
                            new ValidationBindHandler(validator)))
                    .isInstanceOf(BindException.class);
        } finally {
            validator.close();
        }
    }

    private String[] withOverride(String overridingProperty) {
        String[] baseProperties = validProperties();
        String[] properties = Arrays.copyOf(baseProperties, baseProperties.length + 1);
        properties[properties.length - 1] = overridingProperty;
        return properties;
    }

    private String externalConfiguration() {
        return """
                involab:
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
                "involab.company.name=Example Company",
                "involab.company.address.street=Example Street 1",
                "involab.company.address.postal-code=1010",
                "involab.company.address.city=Example City",
                "involab.company.address.country=Austria",
                "involab.company.phone=+43000000000",
                "involab.company.email=company@example.invalid",
                "involab.company.vat-number=ATU00000000",
                "involab.recipient.name=Example Recipient",
                "involab.recipient.short-name=ExampleCo",
                "involab.recipient.address.street=Recipient Street 2",
                "involab.recipient.address.postal-code=1020",
                "involab.recipient.address.city=Example City",
                "involab.recipient.address.country=Austria",
                "involab.recipient.attention-line=Example Contact",
                "involab.recipient.vat-number=ATU00000001",
                "involab.payment.bank-name=Example Bank",
                "involab.payment.account-holder=Example Holder",
                "involab.payment.iban=TEST-IBAN",
                "involab.payment.bic=TESTBIC",
                "involab.contract.description=Example service description",
                "involab.contract.number=SYNTH-42",
                "involab.contract.date=2025-01-15",
                "involab.defaults.hourly-rate=80.00",
                "involab.defaults.vat-rate=0.20",
                "involab.defaults.currency=EUR"
        };
    }
}
