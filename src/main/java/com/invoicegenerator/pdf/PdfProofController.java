package com.invoicegenerator.pdf;

import java.io.IOException;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PdfProofController {

    private final PdfProofService pdfProofService;

    public PdfProofController(PdfProofService pdfProofService) {
        this.pdfProofService = pdfProofService;
    }

    @GetMapping(value = "/api/proof/invoice.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generateProofInvoice() throws IOException {
        byte[] pdf = pdfProofService.generatePdf();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("invoice-poc.pdf").build().toString())
                .body(pdf);
    }
}
