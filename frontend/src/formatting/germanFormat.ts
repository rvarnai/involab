export function formatGermanAmount(value: string, currency: string): string {
  const match = /^(-?)(\d+)(?:\.(\d+))?$/.exec(value);
  if (!match) return `${value} ${currency}`;

  const [, sign, whole, fraction = ""] = match;
  const groupedWhole = BigInt(whole).toLocaleString("de-DE");
  const exactFraction = fraction.padEnd(2, "0");
  const symbol = currency === "EUR" ? "€" : currency;
  return `${sign}${groupedWhole},${exactFraction} ${symbol}`;
}

export function formatGermanPercent(value: string): string {
  const match = /^(\d+)(?:\.(\d+))?$/.exec(value);
  if (!match) return `${value} %`;

  const [, whole, fraction = ""] = match;
  const digits = `${whole}${fraction}`;
  const decimalPosition = whole.length + 2;
  const extendedDigits = digits.padEnd(decimalPosition, "0");
  const percentWhole = (extendedDigits.slice(0, decimalPosition) || "0").replace(/^0+(?=\d)/, "") || "0";
  const percentFraction = extendedDigits.slice(decimalPosition).replace(/0+$/, "");
  const groupedWhole = BigInt(percentWhole).toLocaleString("de-DE");
  return `${groupedWhole}${percentFraction ? `,${percentFraction}` : ""} %`;
}

export function formatGermanDate(isoDate: string): string {
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(isoDate);
  return match ? `${match[3]}.${match[2]}.${match[1]}` : isoDate;
}

export function formatGermanServicePeriod(isoPeriod: string): string {
  const match = /^(\d{4})-(\d{2})$/.exec(isoPeriod);
  return match ? `${match[2]}/${match[1]}` : isoPeriod;
}
