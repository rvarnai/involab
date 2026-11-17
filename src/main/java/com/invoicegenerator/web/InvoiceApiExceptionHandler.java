package com.invoicegenerator.web;

import java.util.LinkedHashMap;
import java.util.Map;

import tools.jackson.core.JacksonException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class InvoiceApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleInvalidRequest(MethodArgumentNotValidException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request validation failed.");
        problem.setTitle("Invalid invoice request");
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        exception.getBindingResult().getGlobalErrors().forEach(error ->
                errors.putIfAbsent("request", error.getDefaultMessage()));
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail handleUnreadableRequest(HttpMessageNotReadableException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, unreadableDetail(exception));
        problem.setTitle("Invalid JSON request");
        return problem;
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpectedFailure(Exception exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Invoice PDF generation failed. Please try again.");
        problem.setTitle("Invoice generation failed");
        return problem;
    }

    private String unreadableDetail(HttpMessageNotReadableException exception) {
        String message = exception.getMessage();
        if (message != null && message.contains("Required request body is missing")) {
            return "A JSON request body is required.";
        }
        Throwable cause = exception.getMostSpecificCause();
        if (cause instanceof JacksonException mappingException && !mappingException.getPath().isEmpty()) {
            String field = mappingException.getPath().getLast().getPropertyName();
            if (field != null && !field.isBlank()) {
                return "Invalid value or structure for field '%s'.".formatted(field);
            }
        }
        return "Request body must be valid JSON matching the invoice request structure.";
    }
}
