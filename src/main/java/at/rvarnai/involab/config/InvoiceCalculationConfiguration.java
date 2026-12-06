package at.rvarnai.involab.config;

import at.rvarnai.involab.invoice.InvoiceCalculationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class InvoiceCalculationConfiguration {

    @Bean
    InvoiceCalculationService invoiceCalculationService() {
        return new InvoiceCalculationService();
    }
}
