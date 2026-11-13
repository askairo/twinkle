#!/usr/bin/env bash
# Install the consumer-side BOM fallback fixture into an isolated m2.
# Use only when askairo/twinkle-platform is unreadable; not a substitute for the real platform install.
set -euo pipefail
ISOLATED_M2="${ISOLATED_M2:?ISOLATED_M2 required}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
mkdir -p "$ISOLATED_M2"
mvn -B -ntp -Dmaven.repo.local="$ISOLATED_M2" \
  -f "$ROOT/scripts/fixtures/twinkle-platform-bom/pom.xml" install
echo "Installed BOM fallback fixture into $ISOLATED_M2"
