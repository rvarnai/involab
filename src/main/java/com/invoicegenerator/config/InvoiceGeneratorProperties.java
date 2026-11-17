package com.invoicegenerator.config;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "invoice-generator")
public record InvoiceGeneratorProperties(
        @NotNull @Valid Company company,
        @NotNull @Valid Recipient recipient,
        @NotNull @Valid Payment payment,
        @NotNull @Valid Contract contract,
        @NotNull @Valid Defaults defaults) {

    public record Company(
            @NotBlank String name,
            @NotNull @Valid Address address,
            @NotBlank String phone,
            @NotBlank @Email String email,
            @NotBlank String vatNumber) {
    }

    public record Recipient(
            @NotBlank String name,
            @NotBlank @Pattern(regexp = "[\\p{L}\\p{N}]+", message = "must contain only letters and digits") String shortName,
            @NotNull @Valid Address address,
            @NotBlank String attentionLine,
            @NotBlank String vatNumber) {
    }

    public record Address(
            @NotBlank String street,
            @NotBlank String postalCode,
            @NotBlank String city,
            @NotBlank String country) {
    }

    public record Payment(
            @NotBlank String bankName,
            @NotBlank String accountHolder,
            @NotBlank String iban,
            @NotBlank String bic) {
    }

    public record Contract(
            @NotBlank String description,
            @NotBlank String number,
            @NotNull LocalDate date) {
    }

    public record Defaults(
            @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal hourlyRate,
            @NotNull @DecimalMin(value = "0", inclusive = false) @DecimalMax("1") BigDecimal vatRate,
            @NotBlank @Pattern(regexp = "EUR", message = "must be EUR") String currency) {

        @AssertTrue(message = "hourly rate must have no more than two decimal places")
        public boolean isHourlyRatePrecisionValid() {
            return hourlyRate == null || hourlyRate.scale() <= 2;
        }
    }
}
