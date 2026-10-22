#!/usr/bin/env sh
# Twinkle entry. No system installation or global configuration changes.
set -eu
if ! command -v node >/dev/null 2>&1; then
  printf '%s\n' 'Twinkle requires Node.js 22.12+ or Node.js 24 LTS.' >&2
  exit 1
fi
SCRIPT_DIR=$(CDPATH='' cd -- "$(dirname -- "$0")" && pwd)
ROOT=$(CDPATH='' cd -- "$SCRIPT_DIR/.." && pwd)
case "${1:-help}" in
  init|start|up)
    if [ ! -d "$ROOT/node_modules/mysql2" ]; then
      command -v npm >/dev/null 2>&1 || { printf '%s\n' 'npm is required.' >&2; exit 1; }
      printf '%s\n' '[Twinkle] Installing locked project dependencies; no system software is installed.'
      npm ci --prefix "$ROOT" --no-audit --no-fund
    fi
    ;;
esac
exec node "$SCRIPT_DIR/twinkle.mjs" "$@"
