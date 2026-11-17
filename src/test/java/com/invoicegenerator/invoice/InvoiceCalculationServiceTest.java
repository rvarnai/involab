package com.invoicegenerator.invoice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;

class InvoiceCalculationServiceTest {

    private static final BigDecimal DEFAULT_HOURLY_RATE = new BigDecimal("80.00");
    private static final BigDecimal DEFAULT_VAT_RATE = new BigDecimal("0.20");

    private final InvoiceCalculationService service = new InvoiceCalculationService();

    @Test
    void derivesInvoiceNumberAndUnpaddedSequenceAcrossMonths() {
        assertInvoiceIdentity(YearMonth.of(2026, 1), "20260001", 1);
        assertInvoiceIdentity(YearMonth.of(2026, 9), "20260009", 9);
        assertInvoiceIdentity(YearMonth.of(2026, 10), "20260010", 10);
        assertInvoiceIdentity(YearMonth.of(2026, 12), "20260012", 12);
    }

    @Test
    void calculatesMonthEndDatesAndRetainsServicePeriod() {
        assertEquals(LocalDate.of(2026, 4, 30), calculate(2026, 4, "1", "80.00", "0.20").invoiceDate());
        assertEquals(LocalDate.of(2026, 1, 31), calculate(2026, 1, "1", "80.00", "0.20").invoiceDate());

        InvoiceData leapFebruary = calculate(2024, 2, "1", "80.00", "0.20");
        assertEquals(LocalDate.of(2024, 2, 29), leapFebruary.invoiceDate());
        assertEquals(YearMonth.of(2024, 2), leapFebruary.servicePeriod());
    }

    @Test
    void calculatesNetVatAndGrossUsingDefaultHourlyRateAndVat() {
        InvoiceData invoice = calculate(2026, 9, "10.00", "80.00", "0.20");

        assertMoney("800.00", invoice.netAmount());
        assertMoney("160.00", invoice.vatAmount());
        assertMoney("960.00", invoice.grossAmount());
    }

    @Test
    void roundsNetHalfUpAndCalculatesVatFromRoundedNet() {
        InvoiceData invoice = calculate(2026, 1, "1.00", "0.05", "0.20");

        assertMoney("0.05", invoice.netAmount());
        assertMoney("0.01", invoice.vatAmount());
        assertMoney("0.06", invoice.grossAmount());
    }

    @Test
    void roundsNetAndVatHalfUpAndKeepsEveryMonetaryResultAtScaleTwo() {
        InvoiceData invoice = calculate(2026, 1, "0.10", "0.05", "0.50");

        assertMoney("0.01", invoice.netAmount());
        assertMoney("0.01", invoice.vatAmount());
        assertMoney("0.02", invoice.grossAmount());
    }

    @Test
    void acceptsZeroHoursAndMaximumHoursAndMinimumRate() {
        InvoiceData zeroHours = calculate(2026, 1, "0.00", "80.00", "0.20");
        assertMoney("0.00", zeroHours.netAmount());
        assertMoney("0.00", zeroHours.vatAmount());
        assertMoney("0.00", zeroHours.grossAmount());

        InvoiceData boundary = calculate(2026, 1, "184.00", "0.01", "0.20");
        assertMoney("1.84", boundary.netAmount());
        assertMoney("0.37", boundary.vatAmount());
        assertMoney("2.21", boundary.grossAmount());
    }

    @Test
    void rejectsNullCalculationInput() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.calculate(null));

        assertEquals("Invoice calculation input must not be null", exception.getMessage());
    }

    @Test
    void rejectsNullFieldsWithMeaningfulMessages() {
        assertInvalidInput(null, new BigDecimal("1.00"), DEFAULT_HOURLY_RATE, DEFAULT_VAT_RATE,
                "Service period must not be null");
        assertInvalidInput(YearMonth.of(2026, 1), null, DEFAULT_HOURLY_RATE, DEFAULT_VAT_RATE,
                "Hours must not be null");
        assertInvalidInput(YearMonth.of(2026, 1), new BigDecimal("1.00"), null, DEFAULT_VAT_RATE,
                "Hourly rate must not be null");
        assertInvalidInput(YearMonth.of(2026, 1), new BigDecimal("1.00"), DEFAULT_HOURLY_RATE, null,
                "VAT rate must not be null");
    }

    @Test
    void rejectsInvalidHoursAndRates() {
        assertInvalidInput(YearMonth.of(2026, 1), new BigDecimal("184.01"), DEFAULT_HOURLY_RATE, DEFAULT_VAT_RATE,
                "Hours must not exceed 184 per month");
        assertInvalidInput(YearMonth.of(2026, 1), new BigDecimal("-0.01"), DEFAULT_HOURLY_RATE, DEFAULT_VAT_RATE,
                "Hours must not be negative");
        assertInvalidInput(YearMonth.of(2026, 1), new BigDecimal("1.001"), DEFAULT_HOURLY_RATE, DEFAULT_VAT_RATE,
                "Hours must have no more than two decimal places");
        assertInvalidInput(YearMonth.of(2026, 1), new BigDecimal("1.00"), new BigDecimal("0.00"), DEFAULT_VAT_RATE,
                "Hourly rate must be at least 0.01 EUR");
        assertInvalidInput(YearMonth.of(2026, 1), new BigDecimal("1.00"), new BigDecimal("1.001"), DEFAULT_VAT_RATE,
                "Hourly rate must have no more than two decimal places");
        assertInvalidInput(YearMonth.of(2026, 1), new BigDecimal("1.230"), DEFAULT_HOURLY_RATE, DEFAULT_VAT_RATE,
                "Hours must have no more than two decimal places");
    }

    private void assertInvoiceIdentity(YearMonth servicePeriod, String expectedNumber, int expectedSequence) {
        InvoiceData invoice = service.calculate(new InvoiceCalculationInput(
                servicePeriod, BigDecimal.ZERO, DEFAULT_HOURLY_RATE, DEFAULT_VAT_RATE));

        assertEquals(expectedNumber, invoice.invoiceNumber());
        assertEquals(expectedSequence, invoice.sequenceNumber());
    }

    private InvoiceData calculate(int year, int month, String hours, String rate, String vatRate) {
        return service.calculate(new InvoiceCalculationInput(
                YearMonth.of(year, month),
                new BigDecimal(hours),
                new BigDecimal(rate),
                new BigDecimal(vatRate)));
    }

    private void assertInvalidInput(
            YearMonth servicePeriod,
            BigDecimal hours,
            BigDecimal hourlyRate,
            BigDecimal vatRate,
            String expectedMessage) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.calculate(new InvoiceCalculationInput(servicePeriod, hours, hourlyRate, vatRate)));

        assertEquals(expectedMessage, exception.getMessage());
    }

    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(new BigDecimal(expected), actual);
        assertEquals(2, actual.scale());
    }
}
