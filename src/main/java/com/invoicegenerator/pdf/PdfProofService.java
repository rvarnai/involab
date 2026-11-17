package com.invoicegenerator.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
public class PdfProofService {

    private static final String REGULAR_FONT = "fonts/NotoSans-Regular.ttf";
    private static final String BOLD_FONT = "fonts/NotoSans-Bold.ttf";

    private final SpringTemplateEngine templateEngine;

    public PdfProofService(SpringTemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    public byte[] generatePdf() throws IOException {
        String html = templateEngine.process("invoice-proof", new Context());
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        PdfRendererBuilder builder = new PdfRendererBuilder();
        builder.useFont(() -> openFont(REGULAR_FONT), "Noto Sans", 400, FontStyle.NORMAL, true);
        builder.useFont(() -> openFont(BOLD_FONT), "Noto Sans", 700, FontStyle.NORMAL, true);
        builder.withHtmlContent(html, null);
        builder.toStream(output);
        builder.run();

        return output.toByteArray();
    }

    private InputStream openFont(String fontPath) {
        try {
            return new ClassPathResource(fontPath).getInputStream();
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not load bundled font: " + fontPath, exception);
        }
    }
}
