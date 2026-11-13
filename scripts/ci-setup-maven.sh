#!/usr/bin/env bash
# Install Maven 3.9.x from Apache archive (avoids flaky repo.maven.apache.org 404s).
# card:feat-platform-foundation-migrate-consume
# impl:cursor
set -euo pipefail
MAVEN_VERSION="${MAVEN_VERSION:-3.9.9}"
DEST="${MAVEN_HOME_DIR:-${RUNNER_TEMP:-/tmp}/apache-maven-${MAVEN_VERSION}}"
if [[ ! -x "$DEST/bin/mvn" ]]; then
  mkdir -p "$(dirname "$DEST")"
  curl -fsSL \
    "https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz" \
    | tar -xz -C "$(dirname "$DEST")"
fi
echo "$DEST/bin" >> "${GITHUB_PATH:-/dev/null}"
export PATH="$DEST/bin:$PATH"
mvn -v | head -3
