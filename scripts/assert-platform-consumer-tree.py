#!/usr/bin/env python3
"""Assert admin dependency:tree contains platform starter closure and common jar.

Accepts real Maven dependency:tree lines for packaging=pom aggregate
``twinkle-starter`` while still requiring the intended jar modules,
``com.twinkle.platform:twinkle-common`` jar, and banning retired standalone
HTTP starter GAVs. Also rejects product ``com.twinkle:twinkle-common`` as a
source of migrated types when the tree incorrectly lists it as a jar that
would shadow platform common for those FQCNs — residual product common may
still appear for EmailUtil only; this script requires the platform common jar
to be present and does not treat product common as the migrated-type provider.

Usage:
  python3 scripts/assert-platform-consumer-tree.py <dependency-tree.log>
  python3 scripts/assert-platform-consumer-tree.py --self-test
"""

from __future__ import annotations

import re
import sys
from typing import Iterable

# Maven tree lines look like:
#   +- com.twinkle.platform:twinkle-starter:pom:0.0.1-SNAPSHOT:compile
#   |  \- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
#   |     \- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
#   +- com.twinkle.platform:twinkle-common:jar:0.0.1-SNAPSHOT:compile
_PLATFORM_ARTIFACT_RE = re.compile(
    r"com\.twinkle\.platform:([^:\s]+):(jar|pom):([^:\s]+):"
)
_PRODUCT_COMMON_RE = re.compile(
    r"com\.twinkle:twinkle-common:(jar|pom):([^:\s]+):"
)

REQUIRED_POM = {"twinkle-starter"}
REQUIRED_JAR = {
    "twinkle-starter-autoconfigure",
    "twinkle-http-client",
    "twinkle-common",
    "twinkle-security",
    "twinkle-starter-security",
    "twinkle-starter-mybatis",
    "twinkle-starter-datasource",
    "twinkle-datasource",
}
RETIRED = {
    "twinkle-http-client-spring-boot-starter",
    "twinkle-http-client-spring-boot-autoconfigure",
}


def parse_platform_artifacts(text: str) -> dict[str, set[str]]:
    """Map platform artifactId -> set of packaging types seen in the tree text."""
    found: dict[str, set[str]] = {}
    for name, packaging, _version in _PLATFORM_ARTIFACT_RE.findall(text):
        found.setdefault(name, set()).add(packaging)
    return found


def assert_consumer_tree(text: str) -> list[tuple[str, set[str]]]:
    """Validate a consumer dependency tree; raise SystemExit on failure.

    @return sorted list of (artifactId, packagings) for the verified set
    """
    found = parse_platform_artifacts(text)
    names = set(found)

    missing_pom = {
        name for name in REQUIRED_POM if "pom" not in found.get(name, set())
    }
    if missing_pom:
        raise SystemExit(
            f"Missing pom-typed platform aggregate {missing_pom}; found {sorted(found.items())}"
        )

    missing_jar = {
        name for name in REQUIRED_JAR if "jar" not in found.get(name, set())
    }
    if missing_jar:
        raise SystemExit(
            f"Missing jar platform modules {missing_jar}; found {sorted(found.items())}"
        )

    retired = RETIRED & names
    if retired:
        raise SystemExit(f"Retired independent HTTP GAVs must not resolve: {retired}")

    # Platform common must be jar (ordinary jar), never pom-only.
    if "pom" in found.get("twinkle-common", set()) and "jar" not in found.get(
        "twinkle-common", set()
    ):
        raise SystemExit(
            "com.twinkle.platform:twinkle-common must resolve as jar, not pom-only"
        )

    verified = sorted(
        (name, found[name])
        for name in (REQUIRED_POM | REQUIRED_JAR)
        if name in found
    )
    return verified


def _self_test() -> None:
    """Focused regression: real tree with platform common, missing common, retired GAV."""
    mybatis_edge = """
[INFO] +- com.twinkle.platform:twinkle-starter-mybatis:jar:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-starter-datasource:jar:0.0.1-SNAPSHOT:compile
[INFO] |     \\- com.twinkle.platform:twinkle-datasource:jar:0.0.1-SNAPSHOT:compile
"""
    real_pom_tree = f"""
[INFO] --- dependency:3.7.0:tree (default-cli) @ twinkle-admin ---
[INFO] com.twinkle:twinkle-admin:jar:1.0.0
[INFO] +- com.twinkle.platform:twinkle-starter:pom:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
[INFO] |     \\- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-starter-security:jar:0.0.1-SNAPSHOT:compile
[INFO] |  +- com.twinkle.platform:twinkle-security:jar:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-starter-redis:jar:0.0.1-SNAPSHOT:compile
{mybatis_edge}[INFO] +- com.twinkle:twinkle-framework:jar:1.0.0:compile
[INFO] |  \\- com.twinkle.platform:twinkle-common:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle:twinkle-system:jar:1.0.0:compile
[INFO] |  \\- com.twinkle:twinkle-common:jar:1.0.0:compile
"""
    verified = assert_consumer_tree(real_pom_tree)
    assert any(name == "twinkle-starter" and "pom" in pkgs for name, pkgs in verified), verified
    assert any(name == "twinkle-common" and "jar" in pkgs for name, pkgs in verified), verified
    assert any(name == "twinkle-security" and "jar" in pkgs for name, pkgs in verified), verified
    assert any(
        name == "twinkle-starter-security" and "jar" in pkgs for name, pkgs in verified
    ), verified
    assert any(
        name == "twinkle-starter-mybatis" and "jar" in pkgs for name, pkgs in verified
    ), verified
    assert any(
        name == "twinkle-starter-datasource" and "jar" in pkgs for name, pkgs in verified
    ), verified
    assert any(name == "twinkle-datasource" and "jar" in pkgs for name, pkgs in verified), verified
    print("PASS real-format starter:pom + security + mybatis + platform common:jar tree")

    missing_starter = f"""
[INFO] +- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-common:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-security:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-starter-security:jar:0.0.1-SNAPSHOT:compile
{mybatis_edge}"""
    try:
        assert_consumer_tree(missing_starter)
        raise SystemExit("FAIL expected missing pom-typed starter to error")
    except SystemExit as exc:
        if "Missing pom-typed platform aggregate" not in str(exc):
            raise SystemExit(f"FAIL unexpected missing-starter message: {exc}") from exc
        print("PASS negative missing-starter")

    missing_common = f"""
[INFO] +- com.twinkle.platform:twinkle-starter:pom:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
[INFO] |     \\- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-security:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-starter-security:jar:0.0.1-SNAPSHOT:compile
{mybatis_edge}"""
    try:
        assert_consumer_tree(missing_common)
        raise SystemExit("FAIL expected missing platform common jar to error")
    except SystemExit as exc:
        if "Missing jar platform modules" not in str(exc) or "twinkle-common" not in str(exc):
            raise SystemExit(f"FAIL unexpected missing-common message: {exc}") from exc
        print("PASS negative missing-platform-common")

    missing_security = f"""
[INFO] +- com.twinkle.platform:twinkle-starter:pom:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
[INFO] |     \\- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-common:jar:0.0.1-SNAPSHOT:compile
{mybatis_edge}"""
    try:
        assert_consumer_tree(missing_security)
        raise SystemExit("FAIL expected missing security jars to error")
    except SystemExit as exc:
        if "Missing jar platform modules" not in str(exc) or "twinkle-security" not in str(exc):
            raise SystemExit(f"FAIL unexpected missing-security message: {exc}") from exc
        print("PASS negative missing-security")

    missing_mybatis = """
[INFO] +- com.twinkle.platform:twinkle-starter:pom:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
[INFO] |     \\- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-common:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-security:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-starter-security:jar:0.0.1-SNAPSHOT:compile
"""
    try:
        assert_consumer_tree(missing_mybatis)
        raise SystemExit("FAIL expected missing mybatis jars to error")
    except SystemExit as exc:
        if "Missing jar platform modules" not in str(exc) or "twinkle-starter-mybatis" not in str(
            exc
        ):
            raise SystemExit(f"FAIL unexpected missing-mybatis message: {exc}") from exc
        print("PASS negative missing-mybatis")

    # Jar-only "starter" must still fail — aggregate is packaging=pom
    jar_only_starter = f"""
[INFO] +- com.twinkle.platform:twinkle-starter:jar:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
[INFO] |     \\- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-common:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-security:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-starter-security:jar:0.0.1-SNAPSHOT:compile
{mybatis_edge}"""
    try:
        assert_consumer_tree(jar_only_starter)
        raise SystemExit("FAIL expected jar-typed starter to error")
    except SystemExit as exc:
        if "Missing pom-typed platform aggregate" not in str(exc):
            raise SystemExit(f"FAIL unexpected jar-starter message: {exc}") from exc
        print("PASS negative jar-typed starter (must be pom)")

    retired_gav = f"""
[INFO] +- com.twinkle.platform:twinkle-starter:pom:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
[INFO] |     \\- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-common:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-security:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-starter-security:jar:0.0.1-SNAPSHOT:compile
{mybatis_edge}[INFO] +- com.twinkle.platform:twinkle-http-client-spring-boot-starter:jar:0.0.1-SNAPSHOT:compile
"""
    try:
        assert_consumer_tree(retired_gav)
        raise SystemExit("FAIL expected retired GAV to error")
    except SystemExit as exc:
        if "Retired independent HTTP GAVs" not in str(exc):
            raise SystemExit(f"FAIL unexpected retired message: {exc}") from exc
        print("PASS negative retired-GAV")

    # Product residual common alone must not satisfy the platform common jar requirement
    product_only = f"""
[INFO] +- com.twinkle.platform:twinkle-starter:pom:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
[INFO] |     \\- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-security:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-starter-security:jar:0.0.1-SNAPSHOT:compile
{mybatis_edge}[INFO] +- com.twinkle:twinkle-common:jar:1.0.0:compile
"""
    try:
        assert_consumer_tree(product_only)
        raise SystemExit("FAIL expected product-only common to fail platform common assert")
    except SystemExit as exc:
        if "twinkle-common" not in str(exc):
            raise SystemExit(f"FAIL unexpected product-only message: {exc}") from exc
        print("PASS negative product-common-without-platform-common")

    print("All assert-platform-consumer-tree self-tests passed")


def main(argv: Iterable[str]) -> None:
    args = list(argv)
    if args == ["--self-test"]:
        _self_test()
        return
    if len(args) != 1:
        raise SystemExit(__doc__)
    path = args[0]
    with open(path, encoding="utf-8") as handle:
        text = handle.read()
    verified = assert_consumer_tree(text)
    product_common = bool(_PRODUCT_COMMON_RE.search(text))
    print(f"Verified platform starter + common jar: {verified}")
    if product_common:
        print(
            "Note: com.twinkle:twinkle-common appears (product residual email only); "
            "migrated FQCNs must come from com.twinkle.platform:twinkle-common:jar"
        )


if __name__ == "__main__":
    main(sys.argv[1:])
