package com.invoicegenerator.web;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InvoicePreviewController {

    private final InvoicePreviewService previewService;

    public InvoicePreviewController(InvoicePreviewService previewService) {
        this.previewService = previewService;
    }

    @PostMapping("/api/invoices/preview")
    public InvoicePreviewResponse preview(@Valid @RequestBody InvoiceRequest request) {
        return previewService.preview(request);
    }
}
