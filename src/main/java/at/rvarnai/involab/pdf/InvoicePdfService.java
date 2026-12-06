package at.rvarnai.involab.pdf;

import java.time.YearMonth;

import at.rvarnai.involab.config.InvoiceGeneratorProperties;
import at.rvarnai.involab.invoice.InvoiceCalculationCoordinator;
import at.rvarnai.involab.invoice.InvoiceData;
import at.rvarnai.involab.web.InvoiceRequest;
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
