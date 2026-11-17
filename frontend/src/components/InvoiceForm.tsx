import { useEffect, useState } from "react";
import type { InvoiceDefaults, InvoiceFormValues, InvoicePreviewRequest, InvoiceValidationErrors } from "../api/types";
import { formatGermanPercent } from "../formatting/germanFormat";
import { validateInvoiceValues } from "../validation/invoiceValidation";

const MONTHS = [
  "Januar", "Februar", "März", "April", "Mai", "Juni",
  "Juli", "August", "September", "Oktober", "November", "Dezember",
];

interface InvoiceFormProps {
  defaults: InvoiceDefaults;
  generating: boolean;
  onGenerate: (request: InvoicePreviewRequest) => Promise<void>;
  onValuesChange: (values: InvoiceFormValues, isValid: boolean) => void;
}

export default function InvoiceForm({ defaults, generating, onGenerate, onValuesChange }: InvoiceFormProps) {
  const currentDate = new Date();
  const [values, setValues] = useState<InvoiceFormValues>({
    year: currentDate.getFullYear(),
    month: currentDate.getMonth() + 1,
    hours: "",
    hourlyRate: defaults.hourlyRate,
  });
  const [touched, setTouched] = useState<Partial<Record<keyof InvoiceValidationErrors, boolean>>>({});
  const validation = validateInvoiceValues(values);

  useEffect(() => {
    setValues((previous) => ({ ...previous, hourlyRate: defaults.hourlyRate }));
  }, [defaults.hourlyRate]);

  useEffect(() => {
    onValuesChange(values, validation.isValid);
  }, [onValuesChange, values, validation.isValid]);

  function update<K extends keyof InvoiceFormValues>(key: K, value: InvoiceFormValues[K]) {
    setValues((previous) => ({ ...previous, [key]: value }));
  }

  function markTouched(field: keyof InvoiceValidationErrors) {
    setTouched((previous) => ({ ...previous, [field]: true }));
  }

  function fieldError(field: keyof InvoiceValidationErrors): string | undefined {
    return touched[field] ? validation.errors[field] : undefined;
  }

  return (
    <form
      className="invoice-form"
      onSubmit={(event) => {
        event.preventDefault();
        setTouched({ hours: true, hourlyRate: true });
        if (!validation.isValid || !validation.normalizedHours || !validation.normalizedHourlyRate) return;
        void onGenerate({
          year: values.year,
          month: values.month,
          hours: validation.normalizedHours,
          hourlyRate: validation.normalizedHourlyRate,
        });
      }}
      noValidate
    >
      <div className="form-grid form-grid-period">
        <div className="field">
          <label htmlFor="year">Jahr</label>
          <select id="year" value={values.year} onChange={(event) => update("year", Number(event.target.value))}>
            {Array.from({ length: 26 }, (_, index) => 2025 + index).map((year) => (
              <option key={year} value={year}>{year}</option>
            ))}
          </select>
        </div>
        <div className="field">
          <label htmlFor="month">Monat</label>
          <select id="month" value={values.month} onChange={(event) => update("month", Number(event.target.value))}>
            {MONTHS.map((month, index) => (
              <option key={month} value={index + 1}>{month}</option>
            ))}
          </select>
        </div>
      </div>

      <div className="form-grid">
        <div className="field">
          <label htmlFor="hours">Geleistete Stunden</label>
          <input
            id="hours"
            type="text"
            inputMode="decimal"
            autoComplete="off"
            placeholder="z. B. 152,50"
            value={values.hours}
            aria-invalid={Boolean(fieldError("hours"))}
            aria-describedby={fieldError("hours") ? "hours-error hours-hint" : "hours-hint"}
            onChange={(event) => update("hours", event.target.value)}
            onBlur={() => markTouched("hours")}
          />
          <span id="hours-hint" className="field-hint">0 bis 184 Stunden, höchstens zwei Nachkommastellen</span>
          {fieldError("hours") && <span id="hours-error" className="field-error">{fieldError("hours")}</span>}
        </div>
        <div className="field">
          <label htmlFor="hourly-rate">Stundensatz ({defaults.currency})</label>
          <input
            id="hourly-rate"
            type="text"
            inputMode="decimal"
            autoComplete="off"
            value={values.hourlyRate}
            aria-invalid={Boolean(fieldError("hourlyRate"))}
            aria-describedby={fieldError("hourlyRate") ? "hourly-rate-error hourly-rate-hint" : "hourly-rate-hint"}
            onChange={(event) => update("hourlyRate", event.target.value)}
            onBlur={() => markTouched("hourlyRate")}
          />
          <span id="hourly-rate-hint" className="field-hint">
            Mindestens 0,01 {defaults.currency}, höchstens zwei Nachkommastellen
          </span>
          {fieldError("hourlyRate") && (
            <span id="hourly-rate-error" className="field-error">{fieldError("hourlyRate")}</span>
          )}
        </div>
      </div>

      <p className="tax-hint">Umsatzsteuer: {formatGermanPercent(defaults.vatRate)} · Währung: {defaults.currency}</p>
      <button className="primary-button" type="submit" disabled={!validation.isValid || generating}>
        {generating ? "PDF wird erstellt …" : "PDF herunterladen"}
      </button>
    </form>
  );
}
