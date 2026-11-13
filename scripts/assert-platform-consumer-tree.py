#!/usr/bin/env python3
"""Assert admin dependency:tree contains the pom-typed aggregate starter.

Accepts real Maven dependency:tree lines for packaging=pom aggregate
``twinkle-starter`` while still requiring the intended jar modules and
banning retired standalone HTTP starter GAVs.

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
_ARTIFACT_RE = re.compile(
    r"com\.twinkle\.platform:([^:\s]+):(jar|pom):([^:\s]+):"
)

REQUIRED_POM = {"twinkle-starter"}
REQUIRED_JAR = {
    "twinkle-starter-autoconfigure",
    "twinkle-http-client",
}
RETIRED = {
    "twinkle-http-client-spring-boot-starter",
    "twinkle-http-client-spring-boot-autoconfigure",
}


def parse_artifacts(text: str) -> dict[str, set[str]]:
    """Map artifactId -> set of packaging types seen in the tree text."""
    found: dict[str, set[str]] = {}
    for name, packaging, _version in _ARTIFACT_RE.findall(text):
        found.setdefault(name, set()).add(packaging)
    return found


def assert_consumer_tree(text: str) -> list[tuple[str, set[str]]]:
    """Validate a consumer dependency tree; raise SystemExit on failure.

    @return sorted list of (artifactId, packagings) for the verified set
    """
    found = parse_artifacts(text)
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

    verified = sorted(
        (name, found[name])
        for name in (REQUIRED_POM | REQUIRED_JAR)
        if name in found
    )
    return verified


def _self_test() -> None:
    """Focused regression: real starter:pom tree, missing starter, retired GAV."""
    real_pom_tree = """
[INFO] --- dependency:3.7.0:tree (default-cli) @ twinkle-admin ---
[INFO] com.twinkle:twinkle-admin:jar:1.0.0
[INFO] +- com.twinkle.platform:twinkle-starter:pom:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
[INFO] |     \\- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
[INFO] \\- com.twinkle:twinkle-framework:jar:1.0.0:compile
"""
    verified = assert_consumer_tree(real_pom_tree)
    assert any(name == "twinkle-starter" and "pom" in pkgs for name, pkgs in verified), verified
    print("PASS real-format starter:pom tree")

    missing_starter = """
[INFO] +- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
"""
    try:
        assert_consumer_tree(missing_starter)
        raise SystemExit("FAIL expected missing pom-typed starter to error")
    except SystemExit as exc:
        if "Missing pom-typed platform aggregate" not in str(exc):
            raise SystemExit(f"FAIL unexpected missing-starter message: {exc}") from exc
        print("PASS negative missing-starter")

    # Jar-only "starter" must still fail — aggregate is packaging=pom
    jar_only_starter = """
[INFO] +- com.twinkle.platform:twinkle-starter:jar:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
[INFO] |     \\- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
"""
    try:
        assert_consumer_tree(jar_only_starter)
        raise SystemExit("FAIL expected jar-typed starter to error")
    except SystemExit as exc:
        if "Missing pom-typed platform aggregate" not in str(exc):
            raise SystemExit(f"FAIL unexpected jar-starter message: {exc}") from exc
        print("PASS negative jar-typed starter (must be pom)")

    retired_gav = """
[INFO] +- com.twinkle.platform:twinkle-starter:pom:0.0.1-SNAPSHOT:compile
[INFO] |  \\- com.twinkle.platform:twinkle-starter-autoconfigure:jar:0.0.1-SNAPSHOT:compile
[INFO] |     \\- com.twinkle.platform:twinkle-http-client:jar:0.0.1-SNAPSHOT:compile
[INFO] +- com.twinkle.platform:twinkle-http-client-spring-boot-starter:jar:0.0.1-SNAPSHOT:compile
"""
    try:
        assert_consumer_tree(retired_gav)
        raise SystemExit("FAIL expected retired GAV to error")
    except SystemExit as exc:
        if "Retired independent HTTP GAVs" not in str(exc):
            raise SystemExit(f"FAIL unexpected retired message: {exc}") from exc
        print("PASS negative retired-GAV")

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
    print(f"Verified platform HTTP via aggregate starter: {verified}")


if __name__ == "__main__":
    main(sys.argv[1:])
