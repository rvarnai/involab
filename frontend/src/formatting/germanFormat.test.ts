import { describe, expect, it } from "vitest";
import { formatGermanAmount, formatGermanDate, formatGermanPercent, formatGermanServicePeriod } from "./germanFormat";

describe("German preview formatting", () => {
  it("formats backend decimal strings without converting them to JavaScript numbers", () => {
    expect(formatGermanAmount("11426.80", "EUR")).toBe("11.426,80 €");
    expect(formatGermanAmount("14640.00", "EUR")).toBe("14.640,00 €");
  });

  it("formats backend VAT rates as German percentages", () => {
    expect(formatGermanPercent("0.20")).toBe("20 %");
    expect(formatGermanPercent("0.2")).toBe("20 %");
    expect(formatGermanPercent("1")).toBe("100 %");
    expect(formatGermanPercent("0.205")).toBe("20,5 %");
    expect(formatGermanPercent("0.0001")).toBe("0,01 %");
  });

  it("formats backend ISO dates and service periods for German display", () => {
    expect(formatGermanDate("2026-11-30")).toBe("30.11.2026");
    expect(formatGermanServicePeriod("2026-11")).toBe("11/2026");
  });
});
