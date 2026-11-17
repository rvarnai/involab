package com.invoicegenerator.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.invoicegenerator.config.InvoiceGeneratorProperties;
import com.invoicegenerator.invoice.InvoiceData;
import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Component
public class InvoicePdfRenderer {

    private static final String REGULAR_FONT = "fonts/NotoSans-Regular.ttf";
    private static final String BOLD_FONT = "fonts/NotoSans-Bold.ttf";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.GERMANY);
    private static final DateTimeFormatter SERVICE_PERIOD_FORMAT = DateTimeFormatter.ofPattern("MM/yyyy", Locale.GERMANY);

    private final SpringTemplateEngine templateEngine;

    public InvoicePdfRenderer(SpringTemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    public byte[] render(InvoiceData invoice, InvoiceGeneratorProperties properties) {
        Context context = new Context(Locale.GERMANY);
        context.setVariable("company", properties.company());
        context.setVariable("recipient", properties.recipient());
        context.setVariable("payment", properties.payment());
        context.setVariable("invoiceNumber", invoice.invoiceNumber());
        context.setVariable("invoiceDate", DATE_FORMAT.format(invoice.invoiceDate()));
        context.setVariable("issuerCity", properties.company().address().city());
        context.setVariable("description", "%d. %s vom %s".formatted(
                invoice.sequenceNumber(),
                properties.contract().description(),
                DATE_FORMAT.format(properties.contract().date())));
        context.setVariable("servicePeriod", SERVICE_PERIOD_FORMAT.format(invoice.servicePeriod()));
        context.setVariable("currency", properties.defaults().currency());
        context.setVariable("netAmount", formatAmount(invoice.netAmount()));
        context.setVariable("vatRate", formatPercent(invoice.vatRate()));
        context.setVariable("vatAmount", formatAmount(invoice.vatAmount()));
        context.setVariable("grossAmount", formatAmount(invoice.grossAmount()));

        String html = templateEngine.process("invoice", context);
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFont(() -> openFont(REGULAR_FONT), "Noto Sans", 400, FontStyle.NORMAL, true);
            builder.useFont(() -> openFont(BOLD_FONT), "Noto Sans", 700, FontStyle.NORMAL, true);
            builder.withHtmlContent(html, null);
            builder.toStream(output);
            builder.run();
        } catch (IOException exception) {
            throw new UncheckedIOException("Invoice PDF rendering failed", exception);
        }

        return output.toByteArray();
    }

    private String formatAmount(java.math.BigDecimal amount) {
        DecimalFormat format = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.GERMANY));
        return format.format(amount) + " €";
    }

    private String formatPercent(java.math.BigDecimal rate) {
        DecimalFormat format = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.GERMANY));
        return format.format(rate.movePointRight(2)) + " %";
    }

    private InputStream openFont(String fontPath) {
        try {
            return new ClassPathResource(fontPath).getInputStream();
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not load bundled font resource", exception);
        }
    }
}
