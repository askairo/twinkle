#!/usr/bin/env bash
# Degraded CI path when askairo/twinkle-platform is unreadable: install the BOM fixture
# and remap / synthesize 0.0.1-SNAPSHOT foundation GAVs for consumer wiring checks.
# Aggregate starter stand-in depends on plain twinkle-http-client (not the retired
# independent HTTP starter GAV).
#
# Env: ISOLATED_M2 (required)
# card:feat-platform-foundation-migrate-consume
# impl:cursor
set -euo pipefail

ISOLATED_M2="${ISOLATED_M2:?ISOLATED_M2 required}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
STAGE="${RUNNER_TEMP:-/tmp}/twinkle-platform-standins"
mkdir -p "$ISOLATED_M2" "$STAGE"
MVN=(mvn -B -ntp -Dmaven.repo.local="$ISOLATED_M2")

echo "WARN: installing in-repo platform stand-ins into $ISOLATED_M2 (platform repo unreachable)"
bash "$ROOT/scripts/ci-install-platform-bom-fixture.sh"

# Root POM must resolve as parent for -f module builds.
"${MVN[@]}" -f "$ROOT/pom.xml" -N install -DskipTests

# Plain HTTP jar → real in-repo bytes under 0.0.1-SNAPSHOT (OkHttp fork; documents the limit).
"${MVN[@]}" -f "$ROOT/twinkle-http-client/pom.xml" clean package -DskipTests
HTTP_JAR="$ROOT/twinkle-http-client/target/twinkle-http-client-0.0.1-t0trial.2.jar"
"${MVN[@]}" org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
  -Dfile="$HTTP_JAR" \
  -DgroupId=com.twinkle.platform \
  -DartifactId=twinkle-http-client \
  -Dversion=0.0.1-SNAPSHOT \
  -Dpackaging=jar \
  -DgeneratePom=true

empty_jar() {
  local out="$1"
  local dir
  dir="$(mktemp -d)"
  (cd "$dir" && jar cf "$out" .)
  rm -rf "$dir"
}

# Autoconfigure stand-in: GAV only (consumer tree asserts coordinate presence via starter).
AUTO_JAR="$STAGE/twinkle-starter-autoconfigure-0.0.1-SNAPSHOT.jar"
empty_jar "$AUTO_JAR"
"${MVN[@]}" org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
  -Dfile="$AUTO_JAR" \
  -DgroupId=com.twinkle.platform \
  -DartifactId=twinkle-starter-autoconfigure \
  -Dversion=0.0.1-SNAPSHOT \
  -Dpackaging=jar \
  -DgeneratePom=true

# Aggregate starter stand-in: folds plain HTTP, not the retired spring-boot HTTP starter.
cat > "$STAGE/twinkle-starter.pom" <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.twinkle.platform</groupId>
  <artifactId>twinkle-starter</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>jar</packaging>
  <name>twinkle-starter (in-repo CI stand-in)</name>
  <dependencies>
    <dependency>
      <groupId>com.twinkle.platform</groupId>
      <artifactId>twinkle-starter-autoconfigure</artifactId>
      <version>0.0.1-SNAPSHOT</version>
    </dependency>
    <dependency>
      <groupId>com.twinkle.platform</groupId>
      <artifactId>twinkle-http-client</artifactId>
      <version>0.0.1-SNAPSHOT</version>
    </dependency>
  </dependencies>
</project>
XML
STARTER_JAR="$STAGE/twinkle-starter-0.0.1-SNAPSHOT.jar"
empty_jar "$STARTER_JAR"
"${MVN[@]}" org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
  -Dfile="$STARTER_JAR" \
  -DpomFile="$STAGE/twinkle-starter.pom" \
  -DgroupId=com.twinkle.platform \
  -DartifactId=twinkle-starter \
  -Dversion=0.0.1-SNAPSHOT \
  -Dpackaging=jar

echo "In-repo platform stand-ins installed into $ISOLATED_M2"
