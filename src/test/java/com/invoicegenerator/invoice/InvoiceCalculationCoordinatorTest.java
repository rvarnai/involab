package com.invoicegenerator.invoice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import com.invoicegenerator.config.InvoiceGeneratorProperties;
import org.junit.jupiter.api.Test;

class InvoiceCalculationCoordinatorTest {

    private final InvoiceCalculationCoordinator coordinator = new InvoiceCalculationCoordinator(
            new InvoiceCalculationService(),
            exampleProperties());

    @Test
    void usesConfiguredRateAndVatWhenNoOverrideIsProvided() {
        InvoiceData invoice = coordinator.calculate(
                YearMonth.of(2026, 11), new BigDecimal("1.00"), null);

        assertEquals(new BigDecimal("80.00"), invoice.netAmount());
        assertEquals(new BigDecimal("16.00"), invoice.vatAmount());
        assertEquals(new BigDecimal("96.00"), invoice.grossAmount());
    }

    @Test
    void usesOverrideButStillUsesConfiguredVat() {
        InvoiceData invoice = coordinator.calculate(
                YearMonth.of(2026, 11), new BigDecimal("1.00"), new BigDecimal("85.00"));

        assertEquals(new BigDecimal("85.00"), invoice.netAmount());
        assertEquals(new BigDecimal("17.00"), invoice.vatAmount());
        assertEquals(new BigDecimal("102.00"), invoice.grossAmount());
    }

    private static InvoiceGeneratorProperties exampleProperties() {
        var address = new InvoiceGeneratorProperties.Address("Example Street", "1010", "Example City", "Austria");
        return new InvoiceGeneratorProperties(
                new InvoiceGeneratorProperties.Company(
                        "Example Issuer", address, "00000000", "issuer@example.invalid", "EXAMPLE-ISSUER-VAT"),
                new InvoiceGeneratorProperties.Recipient(
                        "Example Recipient", "ExampleCo", address, "Example Contact", "EXAMPLE-RECIPIENT-VAT"),
                new InvoiceGeneratorProperties.Payment("Example Bank", "Example Holder", "TEST-IBAN", "TESTBIC"),
                new InvoiceGeneratorProperties.Contract("Example contract", "SYNTH-42", LocalDate.of(2025, 1, 15)),
                new InvoiceGeneratorProperties.Defaults(
                        new BigDecimal("80.00"), new BigDecimal("0.20"), "EUR"));
    }
}
