import type { InvoiceFormValues, InvoiceValidationErrors } from "../api/types";

export interface DecimalValidation {
  normalized?: string;
  error?: string;
}

export interface InvoiceValidation {
  errors: InvoiceValidationErrors;
  normalizedHours?: string;
  normalizedHourlyRate?: string;
  isValid: boolean;
}

export function validateHours(value: string): DecimalValidation {
  const parsed = parseDecimal(value);
  if (parsed.error) return parsed;

  if (toCents(parsed.normalized!) > 18_400n) {
    return { error: "Die Arbeitszeit darf höchstens 184 Stunden betragen." };
  }
  return parsed;
}

export function validateHourlyRate(value: string): DecimalValidation {
  const parsed = parseDecimal(value);
  if (parsed.error) return parsed;

  if (toCents(parsed.normalized!) < 1n) {
    return { error: "Der Stundensatz muss mindestens 0,01 € betragen." };
  }
  return parsed;
}

export function validateInvoiceValues(values: InvoiceFormValues): InvoiceValidation {
  const hours = validateHours(values.hours);
  const hourlyRate = validateHourlyRate(values.hourlyRate);
  const errors: InvoiceValidationErrors = {};

  if (hours.error) errors.hours = hours.error;
  if (hourlyRate.error) errors.hourlyRate = hourlyRate.error;

  return {
    errors,
    normalizedHours: hours.normalized,
    normalizedHourlyRate: hourlyRate.normalized,
    isValid: Object.keys(errors).length === 0,
  };
}

function parseDecimal(value: string): DecimalValidation {
  const trimmed = value.trim();
  if (!trimmed) return { error: "Bitte einen Wert eingeben." };
  if (!/^\d+(?:[.,]\d{1,2})?$/.test(trimmed)) {
    return { error: "Bitte eine Zahl mit höchstens zwei Nachkommastellen eingeben." };
  }
  return { normalized: trimmed.replace(",", ".") };
}

function toCents(value: string): bigint {
  const [whole, fractional = ""] = value.split(".");
  return BigInt(whole) * 100n + BigInt(fractional.padEnd(2, "0"));
}
