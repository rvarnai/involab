package com.invoicegenerator.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Locale;

/** Pure Java invoice derivation and financial calculation logic. */
public class InvoiceCalculationService {

    private static final int MONEY_SCALE = 2;
    private static final BigDecimal MINIMUM_HOURLY_RATE = new BigDecimal("0.01");
    private static final BigDecimal MAXIMUM_MONTHLY_HOURS = new BigDecimal("184");

    public InvoiceData calculate(InvoiceCalculationInput input) {
        validate(input);

        YearMonth servicePeriod = input.servicePeriod();
        BigDecimal netAmount = input.hours()
                .multiply(input.hourlyRate())
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        BigDecimal vatAmount = netAmount
                .multiply(input.vatRate())
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        BigDecimal grossAmount = netAmount
                .add(vatAmount)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        return new InvoiceData(
                servicePeriod,
                invoiceNumber(servicePeriod),
                servicePeriod.getMonthValue(),
                servicePeriod.atEndOfMonth(),
                input.hours(),
                input.hourlyRate(),
                input.vatRate(),
                netAmount,
                vatAmount,
                grossAmount);
    }

    private void validate(InvoiceCalculationInput input) {
        if (input == null) {
            throw new IllegalArgumentException("Invoice calculation input must not be null");
        }
        if (input.servicePeriod() == null) {
            throw new IllegalArgumentException("Service period must not be null");
        }
        if (input.hours() == null) {
            throw new IllegalArgumentException("Hours must not be null");
        }
        if (input.hourlyRate() == null) {
            throw new IllegalArgumentException("Hourly rate must not be null");
        }
        if (input.vatRate() == null) {
            throw new IllegalArgumentException("VAT rate must not be null");
        }

        validateScale(input.hours(), "Hours");
        if (input.hours().signum() < 0) {
            throw new IllegalArgumentException("Hours must not be negative");
        }
        if (input.hours().compareTo(MAXIMUM_MONTHLY_HOURS) > 0) {
            throw new IllegalArgumentException("Hours must not exceed 184 per month");
        }

        validateScale(input.hourlyRate(), "Hourly rate");
        if (input.hourlyRate().compareTo(MINIMUM_HOURLY_RATE) < 0) {
            throw new IllegalArgumentException("Hourly rate must be at least 0.01 EUR");
        }
    }

    private void validateScale(BigDecimal value, String fieldName) {
        if (value.scale() > MONEY_SCALE) {
            throw new IllegalArgumentException(fieldName + " must have no more than two decimal places");
        }
    }

    private String invoiceNumber(YearMonth servicePeriod) {
        return String.format(Locale.ROOT, "%04d00%02d", servicePeriod.getYear(), servicePeriod.getMonthValue());
    }
}
