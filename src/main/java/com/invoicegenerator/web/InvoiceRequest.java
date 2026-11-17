package com.invoicegenerator.web;

import java.math.BigDecimal;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record InvoiceRequest(
        @NotNull @Min(2025) @Max(2050) Integer year,
        @NotNull @Min(1) @Max(12) Integer month,
        @NotNull @DecimalMin("0") @DecimalMax("184") @Digits(integer = 3, fraction = 2) BigDecimal hours,
        @DecimalMin("0.01") BigDecimal hourlyRate) {

    @AssertTrue(message = "hourlyRate must have no more than two decimal places")
    public boolean isHourlyRatePrecisionValid() {
        return hourlyRate == null || hourlyRate.scale() <= 2;
    }
}
