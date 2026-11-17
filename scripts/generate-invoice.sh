#!/usr/bin/env bash
set -euo pipefail

BASE_URL="http://localhost:8080"

YEAR="${1:-$(date +%Y)}"
MONTH="${2:-$(date +%-m)}"
HOURS="${3:?Usage: $0 YEAR MONTH HOURS [HOURLY_RATE]}"
RATE="${4:-}"

if [[ -n "$RATE" ]]; then
    JSON=$(printf '{"year":%s,"month":%s,"hours":%s,"hourlyRate":%s}' "$YEAR" "$MONTH" "$HOURS" "$RATE")
else
    JSON=$(printf '{"year":%s,"month":%s,"hours":%s}' "$YEAR" "$MONTH" "$HOURS")
fi

echo "Generating invoice for $YEAR/$MONTH..."

curl --fail-with-body -sS \
    -X POST "$BASE_URL/api/invoices/pdf" \
    -H "Content-Type: application/json" \
    -H "Accept: application/pdf" \
    -d "$JSON" \
    -OJ

echo "Invoice generated successfully."
