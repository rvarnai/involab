package com.invoicegenerator.pdf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.YearMonth;

import org.junit.jupiter.api.Test;

class InvoiceFilenameGeneratorTest {

    private final InvoiceFilenameGenerator generator = new InvoiceFilenameGenerator();

    @Test
    void generatesSyntheticExampleFilenameWithTwoDigitMonth() {
        assertEquals("ExampleCo_2026_11.pdf", generator.generate("ExampleCo", YearMonth.of(2026, 11)));
        assertEquals("ExampleCo_2026_09.pdf", generator.generate("ExampleCo", YearMonth.of(2026, 9)));
    }

    @Test
    void preservesUnicodeLettersAndDigits() {
        assertEquals("Möbius7_2026_11.pdf", generator.generate("Möbius7", YearMonth.of(2026, 11)));
    }

    @Test
    void rejectsBlankAndFilesystemUnsafeShortNames() {
        for (String shortName : new String[] {null, "", " ", "Example Co", "Example/Co", "Example.Co", "Example<Co>"}) {
            assertThrows(IllegalArgumentException.class,
                    () -> generator.generate(shortName, YearMonth.of(2026, 11)));
        }
    }
}
