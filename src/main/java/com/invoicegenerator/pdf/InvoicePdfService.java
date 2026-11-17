package com.invoicegenerator.pdf;

import java.time.YearMonth;

import com.invoicegenerator.config.InvoiceGeneratorProperties;
import com.invoicegenerator.invoice.InvoiceCalculationCoordinator;
import com.invoicegenerator.invoice.InvoiceData;
import com.invoicegenerator.web.InvoiceRequest;
import org.springframework.stereotype.Service;

@Service
public class InvoicePdfService {

    private final InvoiceCalculationCoordinator calculationCoordinator;
    private final InvoicePdfRenderer pdfRenderer;
    private final InvoiceFilenameGenerator filenameGenerator;
    private final InvoiceGeneratorProperties properties;

    public InvoicePdfService(
            InvoiceCalculationCoordinator calculationCoordinator,
            InvoicePdfRenderer pdfRenderer,
            InvoiceFilenameGenerator filenameGenerator,
            InvoiceGeneratorProperties properties) {
        this.calculationCoordinator = calculationCoordinator;
        this.pdfRenderer = pdfRenderer;
        this.filenameGenerator = filenameGenerator;
        this.properties = properties;
    }

    public InvoicePdfDocument generate(InvoiceRequest request) {
        YearMonth servicePeriod = YearMonth.of(request.year(), request.month());
        InvoiceData invoiceData = calculationCoordinator.calculate(
                servicePeriod,
                request.hours(),
                request.hourlyRate());

        byte[] pdf = pdfRenderer.render(invoiceData, properties);
        String filename = filenameGenerator.generate(properties.recipient().shortName(), invoiceData.servicePeriod());
        return new InvoicePdfDocument(pdf, filename);
    }
}
