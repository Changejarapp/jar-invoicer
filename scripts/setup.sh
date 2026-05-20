#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
VENDOR_DIR="$ROOT_DIR/vendor/jar-pdf-generator"
REPO_URL="https://github.com/Changejarapp/jar-pdf-generator"

cd "$ROOT_DIR"

if [ ! -d "$VENDOR_DIR/.git" ]; then
    echo ">>> Cloning $REPO_URL ..."
    git clone "$REPO_URL" "$VENDOR_DIR"
else
    echo ">>> jar-pdf-generator already present, skipping clone"
fi

echo ">>> Starting services (pass -d to run in background) ..."
docker compose up --build "$@"
