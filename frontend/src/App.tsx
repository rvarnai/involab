import { useCallback, useEffect, useState } from "react";
import { downloadInvoicePdf, getApplicationInfo, getInvoiceDefaults, previewInvoice } from "./api/invoiceApi";
import { savePdf } from "./api/savePdf";
import { InvoiceApiError } from "./api/types";
import type {
  ApplicationInfo,
  InvoiceDefaults,
  InvoiceFormValues,
  InvoicePreview as InvoicePreviewData,
  InvoicePreviewRequest,
} from "./api/types";
import packageJson from "../package.json";
import InvoiceForm from "./components/InvoiceForm";
import InvoicePreview from "./components/InvoicePreview";
import { validateInvoiceValues } from "./validation/invoiceValidation";

export default function App() {
  const [applicationInfo, setApplicationInfo] = useState<ApplicationInfo>();
  const [applicationInfoError, setApplicationInfoError] = useState<string>();
  const [defaults, setDefaults] = useState<InvoiceDefaults>();
  const [loadError, setLoadError] = useState<string>();
  const [formState, setFormState] = useState<{ values: InvoiceFormValues; valid: boolean }>();
  const [preview, setPreview] = useState<InvoicePreviewData>();
  const [previewError, setPreviewError] = useState<string>();
  const [previewLoading, setPreviewLoading] = useState(false);
  const [generating, setGenerating] = useState(false);
  const [downloadError, setDownloadError] = useState<string>();

  useEffect(() => {
    const controller = new AbortController();
    getApplicationInfo(controller.signal)
      .then(setApplicationInfo)
      .catch((error: unknown) => {
        if (!controller.signal.aborted) {
          setApplicationInfoError(error instanceof Error
            ? error.message
            : "Die Anwendungsinformationen konnten nicht geladen werden.");
        }
      });
    getInvoiceDefaults(controller.signal)
      .then(setDefaults)
      .catch((error: unknown) => {
        if (!controller.signal.aborted) {
          setLoadError(error instanceof Error ? error.message : "Die Standardwerte konnten nicht geladen werden.");
        }
      });
    return () => controller.abort();
  }, []);

  const handleValuesChange = useCallback((values: InvoiceFormValues, valid: boolean) => {
    setFormState({ values, valid });
    setPreviewLoading(true);
    setPreviewError(undefined);
  }, []);

  const handleGenerate = useCallback(async (request: InvoicePreviewRequest) => {
    setGenerating(true);
    setDownloadError(undefined);
    try {
      const file = await downloadInvoicePdf(request);
      savePdf(file.blob, file.filename);
    } catch (error: unknown) {
      setDownloadError(formatApiError(error, "Das PDF konnte nicht erstellt werden."));
    } finally {
      setGenerating(false);
    }
  }, []);

  useEffect(() => {
    if (!defaults || !formState) return;

    const validation = validateInvoiceValues(formState.values);
    const hours = validation.normalizedHours ?? "0";
    const hourlyRate = validation.normalizedHourlyRate;
    const controller = new AbortController();
    const timeout = window.setTimeout(() => {
      previewInvoice({
        year: formState.values.year,
        month: formState.values.month,
        hours,
        hourlyRate,
      }, controller.signal)
        .then((result) => {
          setPreview(result);
          setPreviewError(undefined);
        })
        .catch((error: unknown) => {
          if (!controller.signal.aborted) {
            setPreviewError(formatApiError(error, "Die Vorschau konnte nicht geladen werden."));
          }
        })
        .finally(() => {
          if (!controller.signal.aborted) setPreviewLoading(false);
        });
    }, 180);

    return () => {
      window.clearTimeout(timeout);
      controller.abort();
    };
  }, [defaults, formState]);

  return (
    <>
      <main className="app-shell">
        <section className="panel" aria-labelledby="page-title">
          <p className="eyebrow">Lokale Rechnungsstellung</p>
          <h1 id="page-title">Rechnung erstellen</h1>
          <p className="intro">Rechnungsdaten werden lokal verarbeitet.</p>
          {loadError && <p className="page-error" role="alert">{loadError}</p>}
          {!defaults && !loadError && <p role="status">Lade Einstellungen …</p>}
          {defaults && (
            <>
              <InvoiceForm
                defaults={defaults}
                generating={generating}
                onGenerate={handleGenerate}
                onValuesChange={handleValuesChange}
              />
              {downloadError && <p className="page-error" role="alert">{downloadError}</p>}
              <InvoicePreview
                preview={preview}
                loading={previewLoading}
                error={previewError}
                showAmounts={Boolean(formState?.valid)}
              />
            </>
          )}
        </section>
      </main>
      <footer className="app-footer">
        <div className="footer-content">
          <div className="footer-brand">
            <strong>InvoLab</strong>
            {applicationInfo && <span>{applicationInfo.description}</span>}
          </div>
          <div className="footer-links">
            <a href="https://github.com/rvarnai/involab" target="_blank" rel="noopener noreferrer">
              GitHub Repository
            </a>
          </div>
          <div className="footer-copyright">
            &copy; {new Date().getFullYear()} Robert Varnai | InvoLab | Frontend {packageJson.version}
            {applicationInfo && ` | Backend ${applicationInfo.backendVersion}`}
          </div>
          {applicationInfoError && <p className="page-error" role="alert">{applicationInfoError}</p>}
        </div>
      </footer>
    </>
  );
}

function formatApiError(error: unknown, fallback: string): string {
  if (error instanceof InvoiceApiError) {
    const fieldMessages = Object.entries(error.fieldErrors ?? {})
      .map(([field, message]) => `${field}: ${message}`)
      .join("; ");
    return fieldMessages ? `${error.message} ${fieldMessages}` : error.message;
  }
  return error instanceof Error ? error.message : fallback;
}
