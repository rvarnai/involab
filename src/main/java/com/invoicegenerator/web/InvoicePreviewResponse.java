package com.invoicegenerator.web;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

import com.invoicegenerator.config.InvoiceGeneratorProperties;
import com.invoicegenerator.invoice.InvoiceData;

/** A deliberately limited, non-sensitive presentation of calculated invoice values. */
public record InvoicePreviewResponse(
        String invoiceNumber,
        int sequenceNumber,
        String invoiceDate,
        String servicePeriod,
        String netAmount,
        String vatRate,
        String vatAmount,
        String grossAmount,
        String currency) {

    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    static InvoicePreviewResponse from(InvoiceData invoice, InvoiceGeneratorProperties properties) {
        return new InvoicePreviewResponse(
                invoice.invoiceNumber(),
                invoice.sequenceNumber(),
                ISO_DATE.format(invoice.invoiceDate()),
                invoice.servicePeriod().toString(),
                decimal(invoice.netAmount()),
                decimal(invoice.vatRate()),
                decimal(invoice.vatAmount()),
                decimal(invoice.grossAmount()),
                properties.defaults().currency());
    }

    private static String decimal(BigDecimal value) {
        return value.toPlainString();
    }
}
