#!/usr/bin/env bash
# Install askairo/twinkle-platform into an isolated Maven local repo for consumer CI.
# Prefer the platform repo's scripts/install-to-isolated-m2.sh when present.
# When the platform repo is unreadable, fall back to in-repo SNAPSHOT stand-ins.
#
# Env:
#   PLATFORM_REF   git ref (default: c7dc7c2e5ea59c679504ff936d2ce347329c37db optional-capabilities tip)
#   ISOLATED_M2    maven.repo.local path (required)
#   PLATFORM_DIR   existing checkout (optional; otherwise clones into $RUNNER_TEMP or /tmp)
#   GITHUB_TOKEN / TWINKLE_PLATFORM_READ_TOKEN  optional clone credentials
#   ALLOW_INREPO_STANDINS  default 1; set 0 to hard-fail when platform is unreachable
#
# card:feat-platform-foundation-optional-capabilities
# impl:cursor
set -euo pipefail

PLATFORM_REF="${PLATFORM_REF:-c7dc7c2e5ea59c679504ff936d2ce347329c37db}"
ALLOW_INREPO_STANDINS="${ALLOW_INREPO_STANDINS:-1}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
if [[ -z "${ISOLATED_M2:-}" ]]; then
  echo "ISOLATED_M2 is required (isolated maven.repo.local path)" >&2
  exit 1
fi
mkdir -p "$ISOLATED_M2"

clone_url() {
  local token="${TWINKLE_PLATFORM_READ_TOKEN:-${GITHUB_TOKEN:-}}"
  if [[ -n "$token" ]]; then
    echo "https://x-access-token:${token}@github.com/askairo/twinkle-platform.git"
  else
    echo "https://github.com/askairo/twinkle-platform.git"
  fi
}

install_from_checkout() {
  local workdir="$1"
  cd "$workdir"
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
}

WORKDIR="${PLATFORM_DIR:-}"
cleanup=
if [[ -z "$WORKDIR" ]]; then
  BASE="${RUNNER_TEMP:-/tmp}"
  WORKDIR="$BASE/twinkle-platform-$PLATFORM_REF"
  cleanup=1
  rm -rf "$WORKDIR"
  URL="$(clone_url)"
  echo "Cloning askairo/twinkle-platform@$PLATFORM_REF into $WORKDIR"
  if git clone --depth 1 --branch "$PLATFORM_REF" "$URL" "$WORKDIR" 2>/dev/null; then
    :
  elif git clone --depth 1 "$URL" "$WORKDIR" 2>/dev/null; then
    git -C "$WORKDIR" fetch --depth 1 origin "$PLATFORM_REF"
    git -C "$WORKDIR" checkout "$PLATFORM_REF"
  else
    echo "WARN: askairo/twinkle-platform is not readable (404 or auth)." >&2
    echo "See docs/platform-foundation-consume.md" >&2
    if [[ "$ALLOW_INREPO_STANDINS" == "1" ]]; then
      bash "$ROOT/scripts/ci-install-inrepo-platform-standins.sh"
      exit 0
    fi
    echo "ERROR: platform required (ALLOW_INREPO_STANDINS=0)." >&2
    exit 2
  fi
fi

install_from_checkout "$WORKDIR"
echo "Platform foundation installed into $ISOLATED_M2"
if [[ -n "$cleanup" && "${KEEP_PLATFORM_CHECKOUT:-}" != "1" ]]; then
  rm -rf "$WORKDIR"
fi
