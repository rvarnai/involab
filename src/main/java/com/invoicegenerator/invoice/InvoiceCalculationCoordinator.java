package com.invoicegenerator.invoice;

import java.math.BigDecimal;
import java.time.YearMonth;

import com.invoicegenerator.config.InvoiceGeneratorProperties;
import org.springframework.stereotype.Service;

/** Applies configured defaults and delegates every invoice calculation to the pure calculation service. */
@Service
public class InvoiceCalculationCoordinator {

    private final InvoiceCalculationService calculationService;
    private final InvoiceGeneratorProperties properties;

    public InvoiceCalculationCoordinator(
            InvoiceCalculationService calculationService,
            InvoiceGeneratorProperties properties) {
        this.calculationService = calculationService;
        this.properties = properties;
    }

    public InvoiceData calculate(
            YearMonth servicePeriod,
            BigDecimal hours,
            BigDecimal hourlyRateOverride) {
        BigDecimal effectiveHourlyRate = hourlyRateOverride != null
                ? hourlyRateOverride
                : properties.defaults().hourlyRate();

        return calculationService.calculate(new InvoiceCalculationInput(
                servicePeriod,
                hours,
                effectiveHourlyRate,
                properties.defaults().vatRate()));
    }
}
