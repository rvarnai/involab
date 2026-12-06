export interface InvoiceDefaults {
  hourlyRate: string;
  vatRate: string;
  currency: string;
}

export interface ApplicationInfo {
  backendVersion: string;
  description: string;
}

export interface InvoicePreviewRequest {
  year: number;
  month: number;
  hours: string;
  hourlyRate?: string;
}

export interface InvoicePreview {
  invoiceNumber: string;
  sequenceNumber: number;
  invoiceDate: string;
  servicePeriod: string;
  netAmount: string;
  vatRate: string;
  vatAmount: string;
  grossAmount: string;
  currency: string;
}

export interface ApiProblem {
  title?: string;
  detail?: string;
  errors?: Record<string, string>;
}

export class InvoiceApiError extends Error {
  readonly fieldErrors?: Record<string, string>;

  constructor(message: string, fieldErrors?: Record<string, string>) {
    super(message);
    this.name = "InvoiceApiError";
    this.fieldErrors = fieldErrors;
  }
}

export interface InvoiceFormValues {
  year: number;
  month: number;
  hours: string;
  hourlyRate: string;
}

export type InvoiceField = "hours" | "hourlyRate";

export type InvoiceValidationErrors = Partial<Record<InvoiceField, string>>;
