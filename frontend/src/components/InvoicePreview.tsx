import type { InvoicePreview as InvoicePreviewData } from "../api/types";
import { formatGermanAmount, formatGermanDate, formatGermanPercent, formatGermanServicePeriod } from "../formatting/germanFormat";

interface InvoicePreviewProps {
  preview?: InvoicePreviewData;
  loading: boolean;
  error?: string;
  showAmounts: boolean;
}

export default function InvoicePreview({ preview, loading, error, showAmounts }: InvoicePreviewProps) {
  const visiblePreview = loading || error ? undefined : preview;
  return (
    <section className="preview" aria-labelledby="preview-title" aria-live="polite">
      <div className="preview-heading">
        <div>
          <p className="eyebrow">Automatische Berechnung</p>
          <h2 id="preview-title">Vorschau</h2>
        </div>
        {loading && <span className="preview-status" role="status">Wird aktualisiert …</span>}
      </div>

      {error && <p className="page-error" role="alert">{error}</p>}
      {!visiblePreview && loading && <p role="status">Vorschau wird geladen …</p>}
      {!visiblePreview && !loading && !error && <p className="field-hint">Die Vorschau erscheint hier.</p>}

      {visiblePreview && (
        <>
          <dl className="invoice-meta">
            <div><dt>Rechnungsnummer</dt><dd>{visiblePreview.invoiceNumber}</dd></div>
            <div><dt>Rechnungsdatum</dt><dd>{formatGermanDate(visiblePreview.invoiceDate)}</dd></div>
            <div><dt>Leistungszeitraum</dt><dd>{formatGermanServicePeriod(visiblePreview.servicePeriod)}</dd></div>
          </dl>

          {showAmounts && (
            <dl className="invoice-totals">
              <div><dt>Projektwerklohn (netto)</dt><dd>{formatGermanAmount(visiblePreview.netAmount, visiblePreview.currency)}</dd></div>
              <div>
                <dt>Umsatzsteuer ({formatGermanPercent(visiblePreview.vatRate)})</dt>
                <dd>{formatGermanAmount(visiblePreview.vatAmount, visiblePreview.currency)}</dd>
              </div>
              <div className="gross-total"><dt>Gesamt (brutto)</dt><dd>{formatGermanAmount(visiblePreview.grossAmount, visiblePreview.currency)}</dd></div>
            </dl>
          )}
        </>
      )}
    </section>
  );
}
