# Invoice Template Analysis

## Document inspected

This document is the retained specification for reproducing the supplied invoice layout. A later visual comparison of the generated November invoice against the locally supplied August invoice was used to correct the template's spacing and payment/footer structure. No issuer or recipient identities, contact data, tax identifiers, bank details, contract identifiers, contract dates, or invoice amounts are retained here. Coordinates are approximate PDF points measured from the page's upper-left corner.

## Page and overall layout

- **Page:** A4 portrait, approximately 595.22 × 841.89 pt (210 × 297 mm), with zero page rotation.
- **Content margins:** reference text begins around x=73 pt and y=67 pt. The rightmost header content reaches about x=511 pt. Footer text ends around y=803 pt, leaving about 39 pt at the bottom. These are measured content bounds, not necessarily configured page margins.
- **Composition:** black text on white, with no boxes, table borders, colored panels, rules, or background. Issuer and recipient appear at upper left; date and invoice identifiers at upper right; a large title is below. Description and service period are left aligned. The borderless amount block sits right of center, with labels on the left and amounts in a right-aligned column. The payment sentence and thank-you line are left aligned; bank details are arranged in two columns. A three-line contact/tax footer sits near the bottom.
- **Measured vertical anchors:** issuer name y≈67 pt; recipient label y≈135 pt; date line y≈206 pt; invoice-number label/value y≈241/257 pt; recipient-UID label/value y≈273/289 pt; title y≈239 pt; description begins y≈317 pt; amount item begins y≈416 pt; payment sentence y≈482 pt; footer begins y≈772 pt. Treat these as visual targets with a few points of renderer/font tolerance.

## Content and placement

### Header, issuer, and recipient

At upper left, the issuer name is followed after a blank-line gap by a street address and postal-code/city line. Below is bold `Rechnungsempfänger:` and a four-line recipient block: recipient name, street, postal code/city, and attention line. Those values are omitted here because final requirements keep them in external local configuration.

At upper right, the location/date line (`Wien, am [date]`) is around y=206 pt. After a larger gap, `Rechnungsnummer` is around y=241 pt and its value around y=257 pt. `Kunden UID Nummer` and the configured recipient VAT number follow around y=273 pt and y=289 pt. The large `Rechnung` title is below and to the left, around x=105 pt, y=239 pt. Keep the right-hand block independent of the left header's flow so it does not push the title downward.

### Description and service period

After the label `Für`, the bold description begins with the selected-month sequence and the fixed phrase `Teilzahlung für Projektwerkleistungen gemäß`, followed by configured contract description and contract number separated by a space, then `vom` and the configured contract date. The sequence is unpadded: January–September `1`–`9`, October–December `10`–`12`. The service-period line is labeled `Leistungszeitraum:` and displays `MM/yyyy`.

### Line item, VAT, and totals

The reference has one borderless amount block, not a ruled table. It sits at approximately x=200–455 pt. It includes a fixed item index `1.` at about x=219 pt; `Teilzahlung` and `Projektwerklohn` are indented to its right on consecutive lines. The net amount aligns with the `Projektwerklohn` line. VAT and bold `Gesamt:` labels begin at the left edge of the amount block, and amounts align at the right edge. The net, VAT, and gross rows are closely spaced, about 12–13 pt baseline-to-baseline. Invoice-specific amounts and the configured VAT rate are omitted from this report.

No hours, hourly rate, quantity, or per-hour calculation is visible. Hours and rate are inputs used in backend calculation, but neither is printed. The PDF displays net as `Projektwerklohn`, VAT percentage and amount, and gross as `Gesamt`. Use German number and currency formatting.

### Payment, footer, and legal/tax details

The payment area begins at the left content edge with `Zahlbar gem. Vereinbarung auf unser Konto bei der`. Below it, two centered-to-right columns show labeled bank name and account holder, then labeled IBAN and BIC. The thank-you sentence is left aligned beneath those rows. The footer has three lines: issuer name; `Tel.:` and phone at left with `Mail:` and email farther right; then `UID Nr.:` and issuer VAT number at left. The recipient VAT number is separately shown near the header under `Kunden UID Nummer`.

No due date, payment term length, tax exemption text, legal registration details, signature, or signature graphic is visible. Payment wording refers only to an agreement. All issuer, recipient, and payment values come from required YAML configuration in an external local file outside version control; actual values are deliberately not copied into this report.

## Typography and graphics

`pdffonts` identifies embedded, subsetted TrueType **NotoSans-Regular** and **NotoSans-Bold** fonts with Unicode mappings in the reference; the generated PDF also embeds both Noto Sans faces. Text is black (#000000) on white. Approximate sizes inferred from text geometry are 9–10 pt for most body text, about 8–9 pt for footer contact lines, and 22 pt for the `Rechnung` title. Bold is used for `Rechnungsempfänger:`, the description, `Gesamt:`, and the gross total. Exact source font-size, line-height, paragraph-spacing, and per-run style settings are not fully recoverable from extraction alone.

No logo, raster image, illustration, signature, stamp, icon, decorative line, or other non-text graphic is visible or detected. The page has no decorative colors or shaded regions.

## Content classification for the application

| Content | Classification | Template handling |
|---|---|---|
| Issuer name, structured address, phone, email, and VAT number | Static configuration | Required YAML-backed values in the external local file; render in the same header/footer positions. Keep country in configuration but do not display a country line. |
| Recipient name, structured address, attention line, and VAT number | Static configuration | Required YAML-backed values in the external local file; render in recipient/header positions. Keep country in configuration but do not display a country line. |
| Bank name, account holder, IBAN, BIC | Static configuration | Required YAML-backed payment values in the external local file. |
| Contract description, number, and date | Static configuration | Required, configurable YAML values stored only in the external local configuration; confidential values are omitted from this repository. |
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

- Exact source font metrics, configured page margins, line heights, and spacing values cannot be reconstructed with certainty from the rendered PDF alone; measurements above are visual-matching approximations. OpenHTMLtoPDF and LibreOffice may differ by a few points even with matching font files and nominal sizes.
- Address data is structured in configuration, but the output omits country lines to match the source.
- Hours and rate are intentionally absent from the source and final rendered template; the PDF cannot independently verify the calculation inputs.
