package com.invoicegenerator.pdf;

import java.time.YearMonth;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

@Component
public class InvoiceFilenameGenerator {

    private static final Pattern VALID_SHORT_NAME = Pattern.compile("[\\p{L}\\p{N}]+");

    public String generate(String recipientShortName, YearMonth servicePeriod) {
        if (recipientShortName == null || !VALID_SHORT_NAME.matcher(recipientShortName).matches()) {
            throw new IllegalArgumentException("Recipient short name must contain only letters and digits");
        }
        if (servicePeriod == null) {
            throw new IllegalArgumentException("Invoice service period must not be null");
        }

        return "%s_%04d_%02d.pdf".formatted(
                recipientShortName,
                servicePeriod.getYear(),
                servicePeriod.getMonthValue());
    }
}
