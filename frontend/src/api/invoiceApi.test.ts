import { afterEach, describe, expect, it, vi } from "vitest";
import { downloadInvoicePdf, filenameFromContentDisposition } from "./invoiceApi";

afterEach(() => vi.unstubAllGlobals());

describe("PDF API download", () => {
  it("returns a PDF blob and decodes the filename supplied by the backend", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(new Response("%PDF-test", {
      status: 200,
      headers: {
        "Content-Type": "application/pdf",
        "Content-Disposition": "attachment; filename*=UTF-8''ExampleCo_2026_11.pdf",
      },
    })));

    const file = await downloadInvoicePdf({ year: 2026, month: 11, hours: "152.50", hourlyRate: "80.00" });

    expect(file.filename).toBe("ExampleCo_2026_11.pdf");
    expect(file.blob.type).toBe("application/pdf");
    const [, init] = vi.mocked(fetch).mock.calls[0];
    expect(init?.headers).toMatchObject({ Accept: "application/pdf" });
    expect(JSON.parse(String(init?.body))).toEqual({ year: 2026, month: 11, hours: 152.5, hourlyRate: 80 });
  });

  it("supports both RFC 5987 and basic Content-Disposition filenames", () => {
    expect(filenameFromContentDisposition("attachment; filename*=UTF-8''Invoice%20One.pdf"))
      .toBe("Invoice One.pdf");
    expect(filenameFromContentDisposition('attachment; filename="Invoice.pdf"')).toBe("Invoice.pdf");
  });

  it("surfaces a safe API problem response", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(new Response(JSON.stringify({
      title: "Invalid invoice request",
      detail: "Bitte Stunden korrigieren.",
      errors: { hours: "Ungültige Stunden" },
    }), { status: 400, headers: { "Content-Type": "application/problem+json" } })));

    await expect(downloadInvoicePdf({ year: 2026, month: 11, hours: "1", hourlyRate: "80" }))
      .rejects.toMatchObject({ message: "Bitte Stunden korrigieren.", fieldErrors: { hours: "Ungültige Stunden" } });
  });
});
