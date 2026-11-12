#!/usr/bin/env bash
# Install askairo/twinkle-platform into an isolated Maven local repo for consumer CI.
# Prefer the platform repo's scripts/install-to-isolated-m2.sh when present.
#
# Env:
#   PLATFORM_REF   git ref (default: b8bfcf4dddccc35ad16e220f0c877bf195b65702 Phase 2 tip)
#   ISOLATED_M2    maven.repo.local path (required)
#   PLATFORM_DIR   existing checkout (optional; otherwise clones into $RUNNER_TEMP or /tmp)
#
# card:feat-platform-foundation-migrate-consume
# impl:cursor
set -euo pipefail

PLATFORM_REF="${PLATFORM_REF:-b8bfcf4dddccc35ad16e220f0c877bf195b65702}"
if [[ -z "${ISOLATED_M2:-}" ]]; then
  echo "ISOLATED_M2 is required (isolated maven.repo.local path)" >&2
  exit 1
fi
mkdir -p "$ISOLATED_M2"

WORKDIR="${PLATFORM_DIR:-}"
cleanup=
if [[ -z "$WORKDIR" ]]; then
  BASE="${RUNNER_TEMP:-/tmp}"
  WORKDIR="$BASE/twinkle-platform-$PLATFORM_REF"
  cleanup=1
  rm -rf "$WORKDIR"
  echo "Cloning askairo/twinkle-platform@$PLATFORM_REF into $WORKDIR"
  if ! git clone --depth 1 --branch "$PLATFORM_REF" \
      "https://github.com/askairo/twinkle-platform.git" "$WORKDIR" 2>/dev/null; then
    # tip may be a SHA; clone default then fetch the commit
    git clone --depth 1 "https://github.com/askairo/twinkle-platform.git" "$WORKDIR" \
      || {
        echo "ERROR: askairo/twinkle-platform is not readable (404 or auth)." >&2
        echo "Grant this workflow read access to askairo/twinkle-platform, then re-run." >&2
        echo "See docs/platform-foundation-consume.md" >&2
        exit 2
      }
    git -C "$WORKDIR" fetch --depth 1 origin "$PLATFORM_REF"
    git -C "$WORKDIR" checkout "$PLATFORM_REF"
  fi
fi

cd "$WORKDIR"
if [[ -x scripts/install-to-isolated-m2.sh ]]; then
  echo "Using platform scripts/install-to-isolated-m2.sh"
  ISOLATED_M2="$ISOLATED_M2" ./scripts/install-to-isolated-m2.sh
elif [[ -f scripts/install-to-isolated-m2.sh ]]; then
  echo "Using platform scripts/install-to-isolated-m2.sh (bash)"
  ISOLATED_M2="$ISOLATED_M2" bash scripts/install-to-isolated-m2.sh
else
  echo "Platform install script missing; falling back to mvn clean install"
  mvn -B -ntp -Dmaven.repo.local="$ISOLATED_M2" clean install -DskipTests
fi

echo "Platform foundation installed into $ISOLATED_M2"
if [[ -n "$cleanup" && "${KEEP_PLATFORM_CHECKOUT:-}" != "1" ]]; then
  rm -rf "$WORKDIR"
fi
