package com.invoicegenerator.web;

import java.time.YearMonth;

import com.invoicegenerator.config.InvoiceGeneratorProperties;
import com.invoicegenerator.invoice.InvoiceCalculationCoordinator;
import org.springframework.stereotype.Service;

@Service
public class InvoicePreviewService {

    private final InvoiceCalculationCoordinator calculationCoordinator;
    private final InvoiceGeneratorProperties properties;

    public InvoicePreviewService(
            InvoiceCalculationCoordinator calculationCoordinator,
            InvoiceGeneratorProperties properties) {
        this.calculationCoordinator = calculationCoordinator;
        this.properties = properties;
    }

    public InvoicePreviewResponse preview(InvoiceRequest request) {
        var invoice = calculationCoordinator.calculate(
                YearMonth.of(request.year(), request.month()),
                request.hours(),
                request.hourlyRate());
        return InvoicePreviewResponse.from(invoice, properties);
    }
}
