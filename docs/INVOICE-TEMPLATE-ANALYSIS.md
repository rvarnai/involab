# Invoice Template Analysis

## Document inspected

This document is the retained specification for reproducing the supplied invoice layout. The confidential source PDF has been removed from the project. The analysis records layout, typography, and content structure without issuer or recipient identities, contact data, tax identifiers, bank details, contract identifiers, contract dates, or invoice amounts. Coordinates are approximate PDF points measured from the page's upper-left corner.

## Page and overall layout

- **Page:** A4 portrait, approximately 595.22 × 841.89 pt (210 × 297 mm), with zero page rotation.
- **Content margins:** first text begins about 66–73 pt (23–26 mm) from the top/left. Main content reaches about x=511 pt, leaving roughly 84 pt (30 mm) on the right. Footer text ends around y=814 pt, leaving about 28 pt (10 mm) at the bottom. These are measured content bounds, not necessarily configured page margins.
- **Composition:** black text on white, with no boxes, table borders, colored panels, rules, or background. Issuer and recipient appear at upper left; date and invoice identifiers at upper right; a large title is below. Description and service period are left aligned. The borderless amount block sits near the horizontal center with amounts in a right-aligned column. Payment and thank-you text follow. Contact/tax details sit near the bottom, leaving substantial whitespace above the footer.

## Content and placement

### Header, issuer, and recipient

At upper left, the issuer name is followed after a blank-line gap by a street address and postal-code/city line. Below is bold `Rechnungsempfänger:` and a four-line recipient block: recipient name, street, postal code/city, and attention line. Those values are omitted here because final requirements keep them in external local configuration.

At upper right, around y=206–302 pt, are the location/date line (`Wien, am [date]`), `Rechnungsnummer` and its value, then `Kunden UID Nummer` and the configured recipient VAT number. The large `Rechnung` title is below and to the left, around x=105 pt, y=239 pt.

### Description and service period

After the label `Für`, the bold description begins with the selected-month sequence, followed by configurable contract description text. A separate contract-date line follows. The sequence is unpadded: January–September `1`–`9`, October–December `10`–`12`. Render the description as `[sequence]. {configured contract description}` and retain the configured contract-date line. The service-period line is labeled `Leistungszeitraum:` and displays `MM/yyyy`.

### Line item, VAT, and totals

The reference has one borderless amount block, not a ruled table. It includes a separate fixed item index `1.`, `Teilzahlung`, and `Projektwerklohn` on a following line. The amount column displays a net amount, a VAT line with percentage and amount, and a bold `Gesamt:` with gross amount. Invoice-specific amounts and the configured VAT rate are omitted from this report.

No hours, hourly rate, quantity, or per-hour calculation is visible. Hours and rate are inputs used in backend calculation, but neither is printed. The PDF displays net as `Projektwerklohn`, VAT percentage and amount, and gross as `Gesamt`. Use German number and currency formatting.

### Payment, footer, and legal/tax details

The payment area begins with `Zahlbar gem. Vereinbarung auf unser Konto bei der`. Two centered rows show configured bank name and account holder, then configured IBAN and BIC. A thank-you sentence follows. The lower-left footer repeats the configured issuer name and has issuer phone and VAT number; issuer email appears farther right on the same row. The recipient VAT number is separately shown near the header under `Kunden UID Nummer`.

No due date, payment term length, tax exemption text, legal registration details, signature, or signature graphic is visible. Payment wording refers only to an agreement. All issuer, recipient, and payment values come from required YAML configuration in an external local file outside version control; actual values are deliberately not copied into this report.

## Typography and graphics

`pdffonts` identifies embedded, subsetted TrueType **NotoSans-Regular** and **NotoSans-Bold** fonts with Unicode mappings. Text is black (#000000) on white. Approximate sizes inferred from text geometry are 9–10 pt for most body text, 8 pt for small footer contact lines, and 22 pt for the `Rechnung` title. Bold is used for `Rechnungsempfänger:`, the description, `Gesamt:`, and the gross total. Exact source font-size, line-height, paragraph-spacing, and per-run style settings are not fully recoverable from extraction alone.

No logo, raster image, illustration, signature, stamp, icon, decorative line, or other non-text graphic is visible or detected. The page has no decorative colors or shaded regions.

## Content classification for the application

| Content | Classification | Template handling |
|---|---|---|
| Issuer name, structured address, phone, email, and VAT number | Static configuration | Required YAML-backed values in the external local file; render in the same header/footer positions. Keep country in configuration but do not display a country line. |
| Recipient name, structured address, attention line, and VAT number | Static configuration | Required YAML-backed values in the external local file; render in recipient/header positions. Keep country in configuration but do not display a country line. |
| Bank name, account holder, IBAN, BIC | Static configuration | Required YAML-backed payment values in the external local file. |
| Contract description and date | Static configuration | Required, configurable YAML values stored only in the external local configuration; confidential values are omitted from this repository. |
| Labels, `Rechnung`, payment sentence, thank-you text, and amount labels | Static template text | German fixed text matching the reference. Retain amount-block item index `1`. |
| Year and month | Dynamic user inputs | Defaults are current year/month; used to derive the invoice fields below. |
| Invoice number | Dynamic, backend-derived | `YYYY00MM`; for September 2026 it is `20260009`. Centralize in `InvoiceCalculationService` and pass through `InvoiceData`. |
| Sequence in description | Dynamic, backend-derived | Selected month as `1`–`12`, no leading zero; insert before configured description. |
| Invoice date | Dynamic, backend-calculated | Last day of month via `YearMonth`, held as `LocalDate` and formatted with `dd.MM.yyyy` for presentation. |
| Service period | Dynamic, derived from selected year/month | Display using `MM/yyyy`. |
| Hours worked | Dynamic user input | At most two decimal places and no more than 184 per month; used by backend calculation but not printed. |
| Hourly rate | Dynamic user input | Initialized from EUR 80.00 configuration; minimum EUR 0.01 and at most two decimal places; used by backend calculation but not printed. |
| Net, VAT percentage/amount, and gross | Dynamic, backend-calculated | Calculate net, round to two decimals HALF_UP; calculate VAT from rounded net and round HALF_UP; gross is the sum of rounded net and VAT. Format amounts in German style. |
| PDF filename | Dynamic, backend-generated | `{recipient.short-name}_YYYY_MM.pdf`, e.g. `ExampleCo_2026_11.pdf`. The explicit recipient short name is restricted to Unicode letters and digits; it is separate from the legal name and is not derived or sanitized. Year/month come from the calculated invoice data. |

## Limits of extraction

- Exact source font metrics, configured page margins, line heights, and spacing values cannot be reconstructed with certainty from the rendered PDF alone; measurements above are visual-matching approximations.
- Address data is structured in configuration, but the output omits country lines to match the source.
- Hours and rate are intentionally absent from the source and final rendered template; the PDF cannot independently verify the calculation inputs.
