#!/usr/bin/env bash
# Degraded CI path when askairo/twinkle-platform is unreadable: install the BOM fixture
# and remap / synthesize 0.0.1-SNAPSHOT foundation GAVs for consumer wiring checks.
# Aggregate starter stand-in depends on plain twinkle-http-client (not the retired
# independent HTTP starter GAV). Optional security/redis/datasource/mybatis coordinates
# get empty jars so main-site consume trees can still resolve GAVs — not a substitute
# for a real tip install.
#
# Env: ISOLATED_M2 (required)
# card:feat-platform-foundation-optional-capabilities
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

empty_jar() {
  local out="$1"
  local dir
  dir="$(mktemp -d)"
  (cd "$dir" && jar cf "$out" .)
  rm -rf "$dir"
}

install_empty_jar() {
  local artifact="$1"
  local jar="$STAGE/${artifact}-0.0.1-SNAPSHOT.jar"
  empty_jar "$jar"
  "${MVN[@]}" org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
    -Dfile="$jar" \
    -DgroupId=com.twinkle.platform \
    -DartifactId="$artifact" \
    -Dversion=0.0.1-SNAPSHOT \
    -Dpackaging=jar \
    -DgeneratePom=true
}

# Ordinary + optional coordinates as empty jars when the real platform tip is unreachable.
install_empty_jar twinkle-common
install_empty_jar twinkle-redis
install_empty_jar twinkle-security
install_empty_jar twinkle-datasource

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

# Autoconfigure: remap in-repo assembly jar + flattened POM to SNAPSHOT (keep deps).
if "${MVN[@]}" -f "$ROOT/twinkle-starter-autoconfigure/pom.xml" clean package -DskipTests; then
  AUTO_JAR="$ROOT/twinkle-starter-autoconfigure/target/twinkle-starter-autoconfigure-0.0.1-t0trial.1.jar"
  AUTO_POM_SRC="$ROOT/twinkle-starter-autoconfigure/.flattened-pom.xml"
  if [[ ! -f "$AUTO_POM_SRC" ]]; then
    AUTO_POM_SRC="$ROOT/twinkle-starter-autoconfigure/pom.xml"
  fi
  AUTO_POM="$STAGE/twinkle-starter-autoconfigure-0.0.1-SNAPSHOT.pom"
  # Rewrite GAV version to SNAPSHOT without inventing new dependencies.
  python3 - "$AUTO_POM_SRC" "$AUTO_POM" <<'PY'
import pathlib, re, sys
src, dst = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
text = src.read_text()
text = re.sub(
    r"(<artifactId>twinkle-starter-autoconfigure</artifactId>\s*<version>)[^<]+(</version>)",
    r"\g<1>0.0.1-SNAPSHOT\g<2>",
    text,
    count=1,
)
dst.write_text(text)
PY
  "${MVN[@]}" org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
    -Dfile="$AUTO_JAR" \
    -DpomFile="$AUTO_POM" \
    -DgroupId=com.twinkle.platform \
    -DartifactId=twinkle-starter-autoconfigure \
    -Dversion=0.0.1-SNAPSHOT \
    -Dpackaging=jar
else
  AUTO_JAR="$STAGE/twinkle-starter-autoconfigure-0.0.1-SNAPSHOT.jar"
  empty_jar "$AUTO_JAR"
  "${MVN[@]}" org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
    -Dfile="$AUTO_JAR" \
    -DgroupId=com.twinkle.platform \
    -DartifactId=twinkle-starter-autoconfigure \
    -Dversion=0.0.1-SNAPSHOT \
    -Dpackaging=jar \
    -DgeneratePom=true
fi

# Optional redis/security starters: empty jars with POMs that mirror real tip edges.
cat > "$STAGE/twinkle-starter-redis.pom" <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.twinkle.platform</groupId>
  <artifactId>twinkle-starter-redis</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>jar</packaging>
  <name>twinkle-starter-redis (in-repo CI stand-in)</name>
  <dependencies>
    <dependency>
      <groupId>com.twinkle.platform</groupId>
      <artifactId>twinkle-redis</artifactId>
      <version>0.0.1-SNAPSHOT</version>
    </dependency>
  </dependencies>
</project>
XML
REDIS_STARTER_JAR="$STAGE/twinkle-starter-redis-0.0.1-SNAPSHOT.jar"
empty_jar "$REDIS_STARTER_JAR"
"${MVN[@]}" org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
  -Dfile="$REDIS_STARTER_JAR" \
  -DpomFile="$STAGE/twinkle-starter-redis.pom" \
  -DgroupId=com.twinkle.platform \
  -DartifactId=twinkle-starter-redis \
  -Dversion=0.0.1-SNAPSHOT \
  -Dpackaging=jar

cat > "$STAGE/twinkle-starter-security.pom" <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.twinkle.platform</groupId>
  <artifactId>twinkle-starter-security</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>jar</packaging>
  <name>twinkle-starter-security (in-repo CI stand-in)</name>
  <dependencies>
    <dependency>
      <groupId>com.twinkle.platform</groupId>
      <artifactId>twinkle-security</artifactId>
      <version>0.0.1-SNAPSHOT</version>
    </dependency>
    <dependency>
      <groupId>com.twinkle.platform</groupId>
      <artifactId>twinkle-starter-redis</artifactId>
      <version>0.0.1-SNAPSHOT</version>
    </dependency>
  </dependencies>
</project>
XML
SECURITY_STARTER_JAR="$STAGE/twinkle-starter-security-0.0.1-SNAPSHOT.jar"
empty_jar "$SECURITY_STARTER_JAR"
"${MVN[@]}" org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
  -Dfile="$SECURITY_STARTER_JAR" \
  -DpomFile="$STAGE/twinkle-starter-security.pom" \
  -DgroupId=com.twinkle.platform \
  -DartifactId=twinkle-starter-security \
  -Dversion=0.0.1-SNAPSHOT \
  -Dpackaging=jar

cat > "$STAGE/twinkle-starter-datasource.pom" <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.twinkle.platform</groupId>
  <artifactId>twinkle-starter-datasource</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>jar</packaging>
  <name>twinkle-starter-datasource (in-repo CI stand-in)</name>
  <dependencies>
    <dependency>
      <groupId>com.twinkle.platform</groupId>
      <artifactId>twinkle-datasource</artifactId>
      <version>0.0.1-SNAPSHOT</version>
    </dependency>
  </dependencies>
</project>
XML
DATASOURCE_STARTER_JAR="$STAGE/twinkle-starter-datasource-0.0.1-SNAPSHOT.jar"
empty_jar "$DATASOURCE_STARTER_JAR"
"${MVN[@]}" org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
  -Dfile="$DATASOURCE_STARTER_JAR" \
  -DpomFile="$STAGE/twinkle-starter-datasource.pom" \
  -DgroupId=com.twinkle.platform \
  -DartifactId=twinkle-starter-datasource \
  -Dversion=0.0.1-SNAPSHOT \
  -Dpackaging=jar

cat > "$STAGE/twinkle-starter-mybatis.pom" <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.twinkle.platform</groupId>
  <artifactId>twinkle-starter-mybatis</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>jar</packaging>
  <name>twinkle-starter-mybatis (in-repo CI stand-in)</name>
  <dependencies>
    <dependency>
      <groupId>com.twinkle.platform</groupId>
      <artifactId>twinkle-starter-datasource</artifactId>
      <version>0.0.1-SNAPSHOT</version>
    </dependency>
  </dependencies>
</project>
XML
MYBATIS_STARTER_JAR="$STAGE/twinkle-starter-mybatis-0.0.1-SNAPSHOT.jar"
empty_jar "$MYBATIS_STARTER_JAR"
"${MVN[@]}" org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
  -Dfile="$MYBATIS_STARTER_JAR" \
  -DpomFile="$STAGE/twinkle-starter-mybatis.pom" \
  -DgroupId=com.twinkle.platform \
  -DartifactId=twinkle-starter-mybatis \
  -Dversion=0.0.1-SNAPSHOT \
  -Dpackaging=jar

# Aggregate starter stand-in matches real platform packaging=pom (no jar); HTTP only.
cat > "$STAGE/twinkle-starter.pom" <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.twinkle.platform</groupId>
  <artifactId>twinkle-starter</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>pom</packaging>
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
"${MVN[@]}" org.apache.maven.plugins:maven-install-plugin:3.1.2:install-file \
  -Dfile="$STAGE/twinkle-starter.pom" \
  -DpomFile="$STAGE/twinkle-starter.pom" \
  -DgroupId=com.twinkle.platform \
  -DartifactId=twinkle-starter \
  -Dversion=0.0.1-SNAPSHOT \
  -Dpackaging=pom

echo "In-repo platform stand-ins installed into $ISOLATED_M2"
echo "WARN: stand-ins are not consume proof for platform tip 3433071b; set TWINKLE_PLATFORM_READ_TOKEN for a real install"
