#!/usr/bin/env bash
# Install the consumer-side BOM fallback fixture into an isolated m2.
# Use only when askairo/twinkle-platform is unreadable; not a substitute for the real platform install.
# card:feat-platform-foundation-optional-capabilities
# impl:cursor
set -euo pipefail
ISOLATED_M2="${ISOLATED_M2:?ISOLATED_M2 required}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
mkdir -p "$ISOLATED_M2"
attempt=1
until mvn -B -ntp -Dmaven.repo.local="$ISOLATED_M2" \
  -f "$ROOT/scripts/fixtures/twinkle-platform-bom/pom.xml" install; do
  if [[ "$attempt" -ge 4 ]]; then
    echo "ERROR: BOM fixture install failed after ${attempt} attempts" >&2
    exit 1
  fi
  sleep $((4 * attempt))
  attempt=$((attempt + 1))
  echo "WARN: retrying BOM fixture install (attempt ${attempt})" >&2
done
echo "Installed BOM fallback fixture into $ISOLATED_M2"
