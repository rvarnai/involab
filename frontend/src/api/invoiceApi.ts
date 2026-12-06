import {
  InvoiceApiError,
  type ApplicationInfo,
  type InvoiceDefaults,
  type InvoicePreview,
  type InvoicePreviewRequest,
} from "./types";

export async function getApplicationInfo(signal?: AbortSignal): Promise<ApplicationInfo> {
  const response = await fetch("/api/application-info", { signal });
  if (!response.ok) {
    throw await toApiError(response, "Die Anwendungsinformationen konnten nicht geladen werden.");
  }
  return (await response.json()) as ApplicationInfo;
}

export async function getInvoiceDefaults(signal?: AbortSignal): Promise<InvoiceDefaults> {
  const response = await fetch("/api/invoices/defaults", { signal });
  if (!response.ok) {
    throw await toApiError(response, "Die Standardwerte konnten nicht geladen werden.");
  }
  return (await response.json()) as InvoiceDefaults;
}

export async function previewInvoice(
  request: InvoicePreviewRequest,
  signal?: AbortSignal,
): Promise<InvoicePreview> {
  const response = await fetch("/api/invoices/preview", {
    method: "POST",
    headers: { "Content-Type": "application/json", Accept: "application/json" },
    body: serializeInvoiceRequest(request),
    signal,
  });
  if (!response.ok) {
    throw await toApiError(response, "Die Vorschau konnte nicht geladen werden.");
  }
  return (await response.json()) as InvoicePreview;
}

export async function downloadInvoicePdf(
  request: InvoicePreviewRequest,
  signal?: AbortSignal,
): Promise<{ blob: Blob; filename: string }> {
  const response = await fetch("/api/invoices/pdf", {
    method: "POST",
    headers: { "Content-Type": "application/json", Accept: "application/pdf" },
    body: serializeInvoiceRequest(request),
    signal,
  });
  if (!response.ok) {
    throw await toApiError(response, "Das PDF konnte nicht erstellt werden.");
  }
  if (!response.headers.get("Content-Type")?.startsWith("application/pdf")) {
    throw new InvoiceApiError("Der Server hat keine PDF-Datei zurückgegeben.");
  }

  return {
    blob: await response.blob(),
    filename: filenameFromContentDisposition(response.headers.get("Content-Disposition")) ?? "invoice.pdf",
  };
}

export function filenameFromContentDisposition(header: string | null): string | undefined {
  if (!header) return undefined;

  const extendedName = /filename\*\s*=\s*UTF-8''([^;]+)/i.exec(header)?.[1]?.trim();
  if (extendedName) {
    try {
      return decodeURIComponent(extendedName.replace(/^"|"$/g, ""));
    } catch {
      // Fall through to the basic filename parameter if encoding is malformed.
    }
  }

  const basicName = /filename\s*=\s*(?:"([^"]+)"|([^;]+))/i.exec(header);
  return (basicName?.[1] ?? basicName?.[2])?.trim();
}

function serializeInvoiceRequest(request: InvoicePreviewRequest): string {
  if (!Number.isInteger(request.year) || !Number.isInteger(request.month)) {
    throw new TypeError("Year and month must be integers");
  }
  const hours = decimalJsonToken(request.hours);
  const hourlyRate = request.hourlyRate == null ? "null" : decimalJsonToken(request.hourlyRate);
  return `{"year":${request.year},"month":${request.month},"hours":${hours},"hourlyRate":${hourlyRate}}`;
}

function decimalJsonToken(value: string): string {
  if (!/^\d+(?:\.\d{1,2})?$/.test(value)) {
    throw new TypeError("Validated decimal input is required");
  }
  return value;
}

async function toApiError(response: Response, fallback: string): Promise<InvoiceApiError> {
  try {
    const problem = (await response.json()) as { title?: string; detail?: string; errors?: Record<string, string> };
    return new InvoiceApiError(problem.detail || problem.title || fallback, problem.errors);
  } catch {
    return new InvoiceApiError(fallback);
  }
}
