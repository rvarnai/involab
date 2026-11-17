package com.invoicegenerator.invoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/** Immutable input and calculated values for one invoice. */
public record InvoiceData(
        YearMonth servicePeriod,
        String invoiceNumber,
        int sequenceNumber,
        LocalDate invoiceDate,
        BigDecimal hours,
        BigDecimal hourlyRate,
        BigDecimal vatRate,
        BigDecimal netAmount,
        BigDecimal vatAmount,
        BigDecimal grossAmount) {
}
