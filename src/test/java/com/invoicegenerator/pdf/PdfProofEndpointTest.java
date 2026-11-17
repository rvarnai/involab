package com.invoicegenerator.pdf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashSet;
import java.util.Set;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PdfProofEndpointTest {

    @LocalServerPort
    private int port;

    @Value("${server.address}")
    private String serverAddress;

    @Test
    void applicationContextStarts() {
        assertEquals("127.0.0.1", serverAddress);
    }

    @Test
    void endpointReturnsValidPdfWithEmbeddedNotoFontsAndGermanCharacters() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + "/api/proof/invoice.pdf"))
                .GET()
                .build();
        HttpResponse<byte[]> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofByteArray());

        assertEquals(200, response.statusCode());
        assertNotNull(response.headers().firstValue("Content-Type").orElse(null));
        assertTrue(response.headers().firstValue("Content-Type").orElseThrow().startsWith("application/pdf"));
        assertTrue(response.body().length > 0);
        assertTrue(new String(response.body(), 0, 5, java.nio.charset.StandardCharsets.US_ASCII).startsWith("%PDF-"));

        try (PDDocument document = PDDocument.load(response.body())) {
            assertEquals(1, document.getNumberOfPages());
            assertEquals(595.28f, document.getPage(0).getMediaBox().getWidth(), 1.0f);
            assertEquals(841.89f, document.getPage(0).getMediaBox().getHeight(), 1.0f);

            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains("Rechnung"));
            assertTrue(text.contains("20260009"));
            assertTrue(text.contains("30.09.2026"));
            assertTrue(text.contains("ä, ö, ü, ß"));
            assertTrue(text.contains("18,50 €"));
            assertTrue(text.contains("ÄÖÜ äöü ß €"));

            Set<String> embeddedFontNames = new HashSet<>();
            for (var fontName : document.getPage(0).getResources().getFontNames()) {
                PDFont font = document.getPage(0).getResources().getFont(fontName);
                if (font.isEmbedded()) {
                    embeddedFontNames.add(font.getName());
                }
            }

            assertFalse(embeddedFontNames.isEmpty(), "At least one font must be embedded");
            assertTrue(embeddedFontNames.stream().anyMatch(name -> name.contains("NotoSans-Regular")),
                    () -> "Embedded regular Noto Sans font not found: " + embeddedFontNames);
            assertTrue(embeddedFontNames.stream().anyMatch(name -> name.contains("NotoSans-Bold")),
                    () -> "Embedded bold Noto Sans font not found: " + embeddedFontNames);
        }
    }
}
