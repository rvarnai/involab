package com.invoicegenerator.config;

import com.invoicegenerator.invoice.InvoiceCalculationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class InvoiceCalculationConfiguration {

    @Bean
    InvoiceCalculationService invoiceCalculationService() {
        return new InvoiceCalculationService();
    }
}
