#!/usr/bin/env bash
set -euo pipefail

APP_ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
APP_JAR="$APP_ROOT/target/invoice-generator-0.1.0-SNAPSHOT.jar"
PID_FILE="$HOME/.local/state/invoice-generator/application.pid"

if [[ ! -f "$PID_FILE" ]]; then
    echo "No Invoice Generator process launched by this script was found."
    exit 0
fi

read -r APP_PID < "$PID_FILE" || true
if [[ ! "${APP_PID:-}" =~ ^[0-9]+$ ]] || ! kill -0 "$APP_PID" 2>/dev/null; then
    rm -f "$PID_FILE"
    echo "Removed a stale Invoice Generator process file."
    exit 0
fi

if [[ ! -r "/proc/$APP_PID/cmdline" ]] || ! tr '\0' ' ' < "/proc/$APP_PID/cmdline" | grep -Fq -- "$APP_JAR"; then
    echo "The recorded process does not match this application; leaving it untouched." >&2
    exit 1
fi

kill "$APP_PID"
for _ in {1..20}; do
    if ! kill -0 "$APP_PID" 2>/dev/null; then
        rm -f "$PID_FILE"
        echo "Invoice Generator stopped."
        exit 0
    fi
    sleep 1
done

echo "Invoice Generator is still stopping; check its process before retrying." >&2
exit 1
