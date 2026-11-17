#!/usr/bin/env bash
set -euo pipefail

APP_ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
APP_JAR="$APP_ROOT/target/invoice-generator-0.1.0-SNAPSHOT.jar"
CONFIG_FILE="$HOME/.config/invoice-generator/application-local.yml"
STATE_DIR="$HOME/.local/state/invoice-generator"
PID_FILE="$STATE_DIR/application.pid"
LOG_FILE="$STATE_DIR/application.log"
LOCAL_URL="http://127.0.0.1:8080/"
BROWSER_URL="http://localhost:8080/"

open_browser() {
    xdg-open "$BROWSER_URL" >/dev/null 2>&1 &
}

application_ready() {
    local page
    page="$(curl --silent --fail "$LOCAL_URL")" || return 1
    [[ "$page" == *'id="root"'* ]]
}

if ! command -v xdg-open >/dev/null 2>&1 || ! command -v curl >/dev/null 2>&1; then
    echo "Both xdg-open and curl must be available on PATH." >&2
    exit 1
fi

if application_ready; then
    open_browser
    exit 0
fi

if [[ ! -f "$APP_JAR" ]]; then
    echo "Packaged application not found. Build it first with: mvn package" >&2
    exit 1
fi

if [[ ! -f "$CONFIG_FILE" ]]; then
    echo "Local configuration not found: $CONFIG_FILE" >&2
    echo "Create it using the setup instructions in README.md." >&2
    exit 1
fi

if ! command -v java >/dev/null 2>&1; then
    echo "java must be available on PATH." >&2
    exit 1
fi

mkdir -p "$STATE_DIR"
chmod 700 "$STATE_DIR"

APP_PID=""
if [[ -f "$PID_FILE" ]]; then
    read -r CANDIDATE_PID < "$PID_FILE" || true
    if [[ "${CANDIDATE_PID:-}" =~ ^[0-9]+$ ]] && kill -0 "$CANDIDATE_PID" 2>/dev/null; then
        if [[ -r "/proc/$CANDIDATE_PID/cmdline" ]] && tr '\0' ' ' < "/proc/$CANDIDATE_PID/cmdline" | grep -Fq -- "$APP_JAR"; then
            APP_PID="$CANDIDATE_PID"
        else
            rm -f "$PID_FILE"
        fi
    else
        rm -f "$PID_FILE"
    fi
fi

if [[ -z "$APP_PID" ]]; then
    nohup env \
        SPRING_PROFILES_ACTIVE=local \
        SPRING_CONFIG_ADDITIONAL_LOCATION="file:$HOME/.config/invoice-generator/" \
        java -jar "$APP_JAR" >> "$LOG_FILE" 2>&1 < /dev/null &
    APP_PID=$!
    printf '%s\n' "$APP_PID" > "$PID_FILE"
    chmod 600 "$PID_FILE" "$LOG_FILE"
fi

for _ in {1..45}; do
    if application_ready; then
        open_browser
        exit 0
    fi
    if ! kill -0 "$APP_PID" 2>/dev/null; then
        rm -f "$PID_FILE"
        echo "Invoice Generator stopped before becoming ready. Check its log at $LOG_FILE." >&2
        exit 1
    fi
    sleep 1
done

echo "Invoice Generator did not become ready at $LOCAL_URL within 45 seconds." >&2
echo "Check its log at $LOG_FILE." >&2
exit 1
