package com.invoicegenerator.web;

import com.invoicegenerator.config.InvoiceGeneratorProperties;

/** Only the non-sensitive settings needed by the local invoice form. */
public record InvoiceDefaultsResponse(String hourlyRate, String vatRate, String currency) {

    static InvoiceDefaultsResponse from(InvoiceGeneratorProperties properties) {
        return new InvoiceDefaultsResponse(
                properties.defaults().hourlyRate().toPlainString(),
                properties.defaults().vatRate().toPlainString(),
                properties.defaults().currency());
    }
}
