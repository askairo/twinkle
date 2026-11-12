#!/usr/bin/env bash
# Install a BOM stub with empty dependencyManagement (parent import only).
set -euo pipefail
ISOLATED_M2="${ISOLATED_M2:?ISOLATED_M2 required}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
mkdir -p "$ISOLATED_M2"
mvn -B -ntp -Dmaven.repo.local="$ISOLATED_M2" \
  -f "$ROOT/scripts/fixtures/twinkle-platform-bom-parent-only/pom.xml" install
echo "Installed parent-only BOM stub into $ISOLATED_M2"
