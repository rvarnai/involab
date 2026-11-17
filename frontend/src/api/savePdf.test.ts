import { afterEach, describe, expect, it, vi } from "vitest";
import { savePdf } from "./savePdf";

afterEach(() => {
  vi.useRealTimers();
  vi.unstubAllGlobals();
});

describe("savePdf", () => {
  it("creates a download link with the server filename and releases the object URL", () => {
    vi.useFakeTimers();
    const createObjectURL = vi.fn(() => "blob:invoice-test");
    const revokeObjectURL = vi.fn();
    vi.stubGlobal("URL", { createObjectURL, revokeObjectURL } as unknown as typeof URL);
    const click = vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => {});
    const blob = new Blob(["pdf"], { type: "application/pdf" });

    savePdf(blob, "ExampleCo_2026_11.pdf");

    const link = click.mock.contexts[0] as HTMLAnchorElement;
    expect(createObjectURL).toHaveBeenCalledWith(blob);
    expect(link.download).toBe("ExampleCo_2026_11.pdf");
    expect(link.href).toBe("blob:invoice-test");
    expect(link.isConnected).toBe(false);
    vi.advanceTimersByTime(1000);
    expect(revokeObjectURL).toHaveBeenCalledWith("blob:invoice-test");
  });
});
