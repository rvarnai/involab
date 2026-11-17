package com.invoicegenerator.pdf;

import java.time.YearMonth;

import com.invoicegenerator.config.InvoiceGeneratorProperties;
import com.invoicegenerator.invoice.InvoiceCalculationInput;
import com.invoicegenerator.invoice.InvoiceCalculationService;
import com.invoicegenerator.invoice.InvoiceData;
import com.invoicegenerator.web.InvoiceRequest;
import org.springframework.stereotype.Service;

@Service
public class InvoicePdfService {

    private final InvoiceCalculationService calculationService;
    private final InvoicePdfRenderer pdfRenderer;
    private final InvoiceFilenameGenerator filenameGenerator;
    private final InvoiceGeneratorProperties properties;

    public InvoicePdfService(
            InvoiceCalculationService calculationService,
            InvoicePdfRenderer pdfRenderer,
            InvoiceFilenameGenerator filenameGenerator,
            InvoiceGeneratorProperties properties) {
        this.calculationService = calculationService;
        this.pdfRenderer = pdfRenderer;
        this.filenameGenerator = filenameGenerator;
        this.properties = properties;
    }

    public InvoicePdfDocument generate(InvoiceRequest request) {
        YearMonth servicePeriod = YearMonth.of(request.year(), request.month());
        var effectiveHourlyRate = request.hourlyRate() != null
                ? request.hourlyRate()
                : properties.defaults().hourlyRate();

        InvoiceData invoiceData = calculationService.calculate(new InvoiceCalculationInput(
                servicePeriod,
                request.hours(),
                effectiveHourlyRate,
                properties.defaults().vatRate()));

        byte[] pdf = pdfRenderer.render(invoiceData, properties);
        String filename = filenameGenerator.generate(properties.recipient().shortName(), invoiceData.servicePeriod());
        return new InvoicePdfDocument(pdf, filename);
    }
}
