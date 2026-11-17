import { describe, expect, it } from "vitest";
import { validateHours, validateHourlyRate, validateInvoiceValues } from "./invoiceValidation";

describe("invoice input validation", () => {
  it("normalizes a German decimal comma without changing its value", () => {
    expect(validateHours("152,50")).toEqual({ normalized: "152.50" });
    expect(validateHourlyRate("85,00")).toEqual({ normalized: "85.00" });
  });

  it("accepts the permitted hours boundaries", () => {
    expect(validateHours("0").error).toBeUndefined();
    expect(validateHours("184").error).toBeUndefined();
    expect(validateHours("184,01").error).toContain("184");
  });

  it("requires non-negative hours and limits decimal precision", () => {
    expect(validateHours("-1").error).toBeDefined();
    expect(validateHours("1.001").error).toBeDefined();
    expect(validateHours("").error).toBeDefined();
  });

  it("requires a rate of at least one cent and permits any larger rate", () => {
    expect(validateHourlyRate("0,01").error).toBeUndefined();
    expect(validateHourlyRate("0").error).toContain("0,01");
    expect(validateHourlyRate("12345678901234567890,99").error).toBeUndefined();
    expect(validateHourlyRate("1.001").error).toBeDefined();
  });

  it("reports both required form fields", () => {
    const result = validateInvoiceValues({ year: 2026, month: 11, hours: "", hourlyRate: "" });
    expect(result.isValid).toBe(false);
    expect(result.errors.hours).toBeDefined();
    expect(result.errors.hourlyRate).toBeDefined();
  });
});
