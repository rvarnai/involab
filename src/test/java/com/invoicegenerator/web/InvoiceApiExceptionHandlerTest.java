package com.invoicegenerator.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

class InvoiceApiExceptionHandlerTest {

    private final InvoiceApiExceptionHandler handler = new InvoiceApiExceptionHandler();

    @Test
    void unexpectedFailuresReturnGenericInternalServerProblem() {
        ProblemDetail problem = handler.handleUnexpectedFailure(
                new IllegalStateException("synthetic confidential configuration detail"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), problem.getStatus());
        assertEquals("Invoice generation failed", problem.getTitle());
        assertEquals("Invoice PDF generation failed. Please try again.", problem.getDetail());
        assertFalse(problem.getDetail().contains("confidential"));
    }
}
