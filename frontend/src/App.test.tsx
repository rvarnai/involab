import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, vi } from "vitest";
import packageJson from "../package.json";
import App from "./App";

const defaults = { hourlyRate: "80.00", vatRate: "0.20", currency: "EUR" };
const applicationInfo = {
  backendVersion: "0.1.0-SNAPSHOT",
  description: "AI-assisted full-stack engineering showcase exploring invoice generation, document rendering, and automated software delivery",
};
const preview = {
  invoiceNumber: "20260011",
  sequenceNumber: 11,
  invoiceDate: "2026-11-30",
  servicePeriod: "2026-11",
  netAmount: "12200.00",
  vatRate: "0.20",
  vatAmount: "2440.00",
  grossAmount: "14640.00",
  currency: "EUR",
};

afterEach(() => {
  vi.unstubAllGlobals();
});

function successfulApiFetch(): typeof fetch {
  return vi.fn((input: RequestInfo | URL) => {
    const url = String(input);
    const body = url.endsWith("/application-info")
      ? applicationInfo
      : url.endsWith("/defaults")
        ? defaults
        : preview;
    return Promise.resolve(new Response(JSON.stringify(body), {
      status: 200,
      headers: { "Content-Type": "application/json" },
    }));
  }) as typeof fetch;
}

describe("frontend shell", () => {
  it("renders the invoice page heading", async () => {
    vi.stubGlobal("fetch", successfulApiFetch());
    render(<App />);
    expect(screen.getByRole("heading", { name: "Rechnung erstellen" })).toBeInTheDocument();
    await Promise.all([
      screen.findByText(applicationInfo.description),
      screen.findByLabelText("Jahr"),
    ]);
  });

  it("renders the application footer with repository and build version", async () => {
    vi.stubGlobal("fetch", successfulApiFetch());
    render(<App />);

    expect(screen.getByText("InvoLab", { selector: "strong" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "GitHub Repository" })).toHaveAttribute(
      "href",
      "https://github.com/rvarnai/involab",
    );
    await Promise.all([
      screen.findByText(applicationInfo.description),
      screen.findByLabelText("Jahr"),
    ]);
    expect(screen.getByText(
      `© ${new Date().getFullYear()} Robert Varnai | InvoLab | Frontend ${packageJson.version} | Backend ${applicationInfo.backendVersion}`,
    )).toBeInTheDocument();
  });

  it("loads defaults and selects the current local year and month", async () => {
    vi.stubGlobal("fetch", successfulApiFetch());

    render(<App />);

    const year = await screen.findByLabelText("Jahr") as HTMLSelectElement;
    const month = screen.getByLabelText("Monat") as HTMLSelectElement;
    expect(year.value).toBe(String(new Date().getFullYear()));
    expect(month.value).toBe(String(new Date().getMonth() + 1));
    expect(screen.getByLabelText("Stundensatz (EUR)")).toHaveValue("80.00");
    expect(screen.getByText("Umsatzsteuer: 20 % · Währung: EUR")).toBeInTheDocument();
  });

  it("shows input validation after a field is touched", async () => {
    vi.stubGlobal("fetch", successfulApiFetch());

    render(<App />);

    const hours = await screen.findByLabelText("Geleistete Stunden");
    fireEvent.blur(hours);
    expect(await screen.findByText("Bitte einen Wert eingeben.")).toBeInTheDocument();
    expect(hours).toHaveAttribute("aria-invalid", "true");
  });

  it("shows backend invoice metadata and reveals totals after valid hours are entered", async () => {
    const user = userEvent.setup();
    vi.stubGlobal("fetch", successfulApiFetch());
    render(<App />);

    const hours = await screen.findByLabelText("Geleistete Stunden");
    expect(await screen.findByText("20260011")).toBeInTheDocument();
    expect(screen.getByText("30.11.2026")).toBeInTheDocument();
    expect(screen.queryByText("12.200,00 €")).not.toBeInTheDocument();

    await user.type(hours, "152,50");
    expect(await screen.findByText("12.200,00 €")).toBeInTheDocument();
    expect(screen.getByText("2.440,00 €")).toBeInTheDocument();
    expect(screen.getByText("14.640,00 €")).toBeInTheDocument();
  });

  it("shows a concise API preview error", async () => {
    vi.stubGlobal("fetch", vi.fn((input: RequestInfo | URL) => {
      const url = String(input);
      if (url.endsWith("/application-info")) {
        return Promise.resolve(new Response(JSON.stringify(applicationInfo), { status: 200 }));
      }
      if (url.endsWith("/defaults")) {
        return Promise.resolve(new Response(JSON.stringify(defaults), { status: 200 }));
      }
      return Promise.resolve(new Response(JSON.stringify({
        title: "Invalid request",
        detail: "Die Vorschau konnte nicht geladen werden.",
        errors: { hours: "Ungültige Stunden" },
      }), { status: 400, headers: { "Content-Type": "application/problem+json" } }));
    }) as typeof fetch);
    render(<App />);

    expect(await screen.findByRole("alert")).toHaveTextContent("Die Vorschau konnte nicht geladen werden.");
    expect(screen.getByRole("alert")).toHaveTextContent("hours: Ungültige Stunden");
  });

  it("downloads the PDF using the filename supplied by the backend", async () => {
    const user = userEvent.setup();
    const mockFetch = vi.fn((input: RequestInfo | URL) => {
      const url = String(input);
      if (url.endsWith("/application-info")) {
        return Promise.resolve(new Response(JSON.stringify(applicationInfo), { status: 200 }));
      }
      if (url.endsWith("/defaults")) {
        return Promise.resolve(new Response(JSON.stringify(defaults), { status: 200 }));
      }
      if (url.endsWith("/pdf")) {
        return Promise.resolve(new Response("%PDF-test", {
          status: 200,
          headers: {
            "Content-Type": "application/pdf",
            "Content-Disposition": "attachment; filename*=UTF-8''ExampleCo_2026_11.pdf",
          },
        }));
      }
      return Promise.resolve(new Response(JSON.stringify(preview), { status: 200 }));
    });
    vi.stubGlobal("fetch", mockFetch as typeof fetch);
    vi.stubGlobal("URL", {
      createObjectURL: vi.fn(() => "blob:invoice-test"),
      revokeObjectURL: vi.fn(),
    } as unknown as typeof URL);
    const click = vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => {});

    render(<App />);
    const hours = await screen.findByLabelText("Geleistete Stunden");
    await user.type(hours, "1,00");
    const button = await screen.findByRole("button", { name: "PDF herunterladen" });
    await user.click(button);

    await waitFor(() => expect(mockFetch.mock.calls.some(([input]) => String(input).endsWith("/pdf"))).toBe(true));
    const downloadedAnchor = click.mock.contexts[0] as HTMLAnchorElement;
    expect(downloadedAnchor.download).toBe("ExampleCo_2026_11.pdf");
    expect(downloadedAnchor.href).toBe("blob:invoice-test");
  });
});
