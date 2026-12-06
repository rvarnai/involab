package at.rvarnai.involab.invoice;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Inputs required to calculate one invoice. */
public record InvoiceCalculationInput(
        YearMonth servicePeriod,
        BigDecimal hours,
        BigDecimal hourlyRate,
        BigDecimal vatRate) {
}
