package com.invoicegenerator.web;

import com.invoicegenerator.config.InvoiceGeneratorProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InvoiceDefaultsController {

    private final InvoiceGeneratorProperties properties;

    public InvoiceDefaultsController(InvoiceGeneratorProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/api/invoices/defaults")
    public InvoiceDefaultsResponse getDefaults() {
        return InvoiceDefaultsResponse.from(properties);
    }
}
