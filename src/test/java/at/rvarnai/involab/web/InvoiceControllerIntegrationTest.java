package at.rvarnai.involab.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ContentDisposition;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("local")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "involab.company.name=Example Issuer Ltd",
        "involab.company.address.street=Issuer Street 1",
        "involab.company.address.postal-code=1010",
        "involab.company.address.city=Beispielstadt",
        "involab.company.address.country=Austria",
        "involab.company.phone=00000000",
        "involab.company.email=issuer@example.invalid",
        "involab.company.vat-number=EXAMPLE-ISSUER-VAT",
        "involab.recipient.name=Example Recipient GmbH",
        "involab.recipient.short-name=ExampleCo",
        "involab.recipient.address.street=Recipient Street 2",
        "involab.recipient.address.postal-code=1020",
        "involab.recipient.address.city=Beispielstadt",
        "involab.recipient.address.country=Austria",
        "involab.recipient.attention-line=Example Contact",
        "involab.recipient.vat-number=EXAMPLE-RECIPIENT-VAT",
        "involab.payment.bank-name=Example Bank",
        "involab.payment.account-holder=Example Account Holder",
        "involab.payment.iban=TEST-IBAN-ONLY",
        "involab.payment.bic=TESTBIC",
        "involab.contract.description=Beispielprojekt für Häuser, Gärten und Größe",
        "involab.contract.number=SYNTH-42",
        "involab.contract.date=2025-01-15",
        "involab.defaults.hourly-rate=80.00",
        "involab.defaults.vat-rate=0.20",
        "involab.defaults.currency=EUR"
})
class InvoiceControllerIntegrationTest {

    private static final String INVOICE_ENDPOINT = "/api/invoices/pdf";
    private static final String PREVIEW_ENDPOINT = "/api/invoices/preview";
    private static final String DEFAULTS_ENDPOINT = "/api/invoices/defaults";

    @LocalServerPort
    private int port;

    @Value("${server.address}")
    private String serverAddress;

    @Autowired
    private BuildProperties buildProperties;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Test
    void servesBuiltFrontendFromTheSpringWelcomePage() throws Exception {
        HttpResponse<byte[]> response = get("/");

        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElseThrow().startsWith("text/html"));
        String html = new String(response.body(), StandardCharsets.UTF_8);
        assertTrue(html.contains("<div id=\"root\"></div>"));
        assertTrue(html.contains("/assets/index-"));
    }

    @Test
    void defaultsEndpointReturnsOnlyTheNonSensitiveFormDefaults() throws Exception {
        HttpResponse<byte[]> response = get(DEFAULTS_ENDPOINT);

        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElseThrow().startsWith("application/json"));
        String body = new String(response.body(), StandardCharsets.UTF_8);
        assertEquals("{\"hourlyRate\":\"80.00\",\"vatRate\":\"0.20\",\"currency\":\"EUR\"}", body);
        assertFalse(body.contains("Example Issuer Ltd"));
        assertFalse(body.contains("Example Recipient GmbH"));
        assertFalse(body.contains("TEST-IBAN-ONLY"));
        assertFalse(body.contains("SYNTH-42"));
    }

    @Test
    void applicationInfoEndpointReturnsTheMavenBuildVersionAndDescription() throws Exception {
        HttpResponse<byte[]> response = get("/api/application-info");

        assertEquals(200, response.statusCode());
        String body = new String(response.body(), StandardCharsets.UTF_8);
        assertTrue(body.contains("\"backendVersion\":\"" + buildProperties.getVersion() + "\""));
        assertTrue(body.contains("\"description\":\"AI-assisted full-stack engineering showcase exploring invoice generation, document rendering, and automated software delivery\""));
    }

    @Test
    void previewEndpointUsesConfiguredRateAndReturnsOnlyCalculatedInvoiceValues() throws Exception {
        HttpResponse<byte[]> response = postJson(PREVIEW_ENDPOINT, """
                {"year":2026,"month":11,"hours":152.50}
                """);

        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElseThrow().startsWith("application/json"));
        String body = new String(response.body(), StandardCharsets.UTF_8);
        assertTrue(body.contains("\"invoiceNumber\":\"20260011\""));
        assertTrue(body.contains("\"sequenceNumber\":11"));
        assertTrue(body.contains("\"invoiceDate\":\"2026-11-30\""));
        assertTrue(body.contains("\"servicePeriod\":\"2026-11\""));
        assertTrue(body.contains("\"netAmount\":\"12200.00\""));
        assertTrue(body.contains("\"vatRate\":\"0.20\""));
        assertTrue(body.contains("\"vatAmount\":\"2440.00\""));
        assertTrue(body.contains("\"grossAmount\":\"14640.00\""));
        assertTrue(body.contains("\"currency\":\"EUR\""));
        assertFalse(body.contains("hourlyRate"));
        assertFalse(body.contains("hours"));
        assertFalse(body.contains("Example Issuer Ltd"));
        assertFalse(body.contains("Example Recipient GmbH"));
        assertFalse(body.contains("TEST-IBAN-ONLY"));
        assertFalse(body.contains("SYNTH-42"));
    }

    @Test
    void previewEndpointSupportsAnHourlyRateOverrideAndValidatesItsRequest() throws Exception {
        HttpResponse<byte[]> response = postJson(PREVIEW_ENDPOINT, """
                {"year":2026,"month":11,"hours":1.00,"hourlyRate":85.00}
                """);

        assertEquals(200, response.statusCode());
        String body = new String(response.body(), StandardCharsets.UTF_8);
        assertTrue(body.contains("\"netAmount\":\"85.00\""));
        assertTrue(body.contains("\"vatAmount\":\"17.00\""));
        assertTrue(body.contains("\"grossAmount\":\"102.00\""));
        assertProblem(postJson(PREVIEW_ENDPOINT, """
                {"year":2051,"month":11,"hours":1.00}
                """));
    }

    @Test
    void generatesInvoicePdfUsingConfiguredDefaultRate() throws Exception {
        HttpResponse<byte[]> response = postJson("""
                {"year":2026,"month":11,"hours":152.50}
                """);

        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElseThrow().startsWith("application/pdf"));
        String disposition = response.headers().firstValue("Content-Disposition").orElseThrow();
        assertEquals("ExampleCo_2026_11.pdf", ContentDisposition.parse(disposition).getFilename());
        assertTrue(new String(response.body(), 0, 5, StandardCharsets.US_ASCII).startsWith("%PDF-"));
        Files.write(Path.of("target", "milestone4-generated-invoice.pdf"), response.body());

        try (PDDocument document = PDDocument.load(response.body())) {
            assertEquals(1, document.getNumberOfPages());
            assertEquals(595.28f, document.getPage(0).getMediaBox().getWidth(), 1.0f);
            assertEquals(841.89f, document.getPage(0).getMediaBox().getHeight(), 1.0f);

            String text = normalizeWhitespace(new PDFTextStripper().getText(document));
            assertContains(text, "Rechnung");
            assertContains(text, "20260011");
            assertContains(text, "30.11.2026");
            assertContains(text, "11. Teilzahlung für Projektwerkleistungen gemäß");
            assertContains(text, "Beispielprojekt für Häuser, Gärten und");
            assertContains(text, "Größe");
            assertContains(text, "SYNTH-42");
            assertContains(text, "15.01.2025");
            assertContains(text, "11/2026");
            assertContains(text, "12.200,00 €");
            assertContains(text, "20 %");
            assertContains(text, "2.440,00 €");
            assertContains(text, "14.640,00 €");
            assertContains(text, "1.");
            assertContains(text, "Beispielstadt");
            assertContains(text, "Example Recipient GmbH");
            assertContains(text, "TEST-IBAN-ONLY");
            assertContains(text, "00000000");
            assertContains(text, "EXAMPLE-ISSUER-VAT");
            assertContains(text, "ä");
            assertContains(text, "ü");
            assertContains(text, "ß");
            assertContains(text, "ö");
            assertFalse(text.contains("152,50"), "Hours must not appear in the PDF");
            assertFalse(text.contains("80,00"), "Hourly rate must not appear in the PDF");
            assertEmbeddedNotoFonts(document);

        }
    }

    @Test
    void usesExplicitHourlyRateOverride() throws Exception {
        HttpResponse<byte[]> response = postJson("""
                {"year":2026,"month":11,"hours":1.00,"hourlyRate":85.00}
                """);

        assertEquals(200, response.statusCode());
        try (PDDocument document = PDDocument.load(response.body())) {
            String text = normalizeWhitespace(new PDFTextStripper().getText(document));
            assertContains(text, "85,00 €");
            assertContains(text, "17,00 €");
            assertContains(text, "102,00 €");
            assertFalse(text.contains("1,00"), "Hours must not appear in the PDF");
        }
    }

    @Test
    void acceptsNullOptionalRateAndValidatesTheLocalServerAddress() throws Exception {
        assertEquals("127.0.0.1", serverAddress);
        HttpResponse<byte[]> response = postJson("""
                {"year":2026,"month":11,"hours":1.00,"hourlyRate":null}
                """);
        assertEquals(200, response.statusCode());
    }

    @Test
    void missingRequiredFieldsReturnInputSpecificProblemDetails() throws Exception {
        HttpResponse<byte[]> response = postJson("{\"year\":2026,\"month\":11}");

        assertProblem(response);
        String body = new String(response.body(), StandardCharsets.UTF_8);
        assertTrue(body.contains("hours"));
    }

    @Test
    void nullRequiredFieldsReturnBadRequest() throws Exception {
        assertProblem(postJson("""
                {"year":null,"month":11,"hours":1.00}
                """));
        assertProblem(postJson("""
                {"year":2026,"month":11,"hours":null}
                """));
    }

    @Test
    void invalidRangesAndDecimalPrecisionReturnBadRequest() throws Exception {
        for (String json : new String[] {
                "{\"year\":2024,\"month\":11,\"hours\":1}",
                "{\"year\":2051,\"month\":11,\"hours\":1}",
                "{\"year\":2026,\"month\":0,\"hours\":1}",
                "{\"year\":2026,\"month\":13,\"hours\":1}",
                "{\"year\":2026,\"month\":11,\"hours\":-0.01}",
                "{\"year\":2026,\"month\":11,\"hours\":184.01}",
                "{\"year\":2026,\"month\":11,\"hours\":1.001}",
                "{\"year\":2026,\"month\":11,\"hours\":1,\"hourlyRate\":0.00}",
                "{\"year\":2026,\"month\":11,\"hours\":1,\"hourlyRate\":80.001}",
                "{\"year\":2026,\"month\":11,\"hours\":\"not-a-number\"}"
        }) {
            assertProblem(postJson(json));
        }
    }

    @Test
    void malformedEmptyAndUnexpectedJsonRequestsReturnBadRequest() throws Exception {
        assertProblem(postJson("{\"year\":2026,"));
        assertProblem(postJson(""));
        assertProblem(postJson("[]"));
        assertProblem(postJson("{\"year\":2026,\"month\":11,\"hours\":1,\"unexpected\":true}"));
    }

    private HttpResponse<byte[]> postJson(String json) throws Exception {
        return postJson(INVOICE_ENDPOINT, json);
    }

    private HttpResponse<byte[]> postJson(String endpoint, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + endpoint))
                .header("Content-Type", "application/json")
                .header("Accept", endpoint.equals(INVOICE_ENDPOINT)
                        ? "application/pdf"
                        : "application/json")
                .POST(json.isEmpty()
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(json))
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
    }

    private HttpResponse<byte[]> get(String endpoint) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + endpoint))
                .GET()
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
    }

    private void assertProblem(HttpResponse<byte[]> response) {
        assertEquals(400, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElseThrow()
                .startsWith("application/problem+json"));
        String body = new String(response.body(), StandardCharsets.UTF_8);
        assertFalse(body.contains("InvoiceCalculationService"));
        assertFalse(body.contains("TEST-IBAN-ONLY"));
    }

    private void assertEmbeddedNotoFonts(PDDocument document) throws Exception {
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

    private String normalizeWhitespace(String value) {
        return value.replace('\u00a0', ' ').replaceAll("\\s+", " ").trim();
    }

    private void assertContains(String text, String expected) {
        assertTrue(text.contains(expected), () -> "Expected text not found: " + expected + "\nActual: " + text);
    }
}
