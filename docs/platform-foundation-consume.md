# Platform foundation consume (Phase 2)

card:feat-platform-foundation-migrate-consume  
impl:cursor

## What this app consumes

| Coordinate | Role |
| --- | --- |
| `com.twinkle.platform:twinkle-platform-bom:0.0.1-SNAPSHOT` | BOM import in the root POM |
| `com.twinkle.platform:twinkle-starter` | Aggregate starter on `twinkle-admin` as **`type=pom`** (explicit root DM version + type; packaging=pom, no jar) |
| `com.twinkle.platform:twinkle-starter-autoconfigure` | Transitive jar via the aggregate starter pom |
| `com.twinkle.platform:twinkle-http-client` | Plain HTTP jar folded into the aggregate starter |

Expected tree: `twinkle-starter:pom` → `twinkle-starter-autoconfigure:jar` → `twinkle-http-client:jar`.

Do **not** wire the retired independent GAV `com.twinkle.platform:twinkle-http-client-spring-boot-starter` for this app. Already-published `0.0.1-t0trial.1` / `0.0.1-t0trial.2` packages stay in GitHub Packages; this card does not delete or republish them. There is no official Release.

In-repo `twinkle-starter*`, `twinkle-http-client*` trees remain on disk for Phase 3 extract. They are **not** reactor modules for the app build; the reactor resolves platform-installed coordinates instead.

Optional capabilities (Activiti, Quartz, MCP, cloud vendors) stay **explicit** `twinkle-admin` dependencies. They must not be pulled unconditionally through the aggregate starter entry.

Product web runtime types that the lean platform aggregate does **not** ship — `com.twinkle.framework.config.ServerConfig`, captcha `Producer` beans (`CaptchaConfig` / `KaptchaTextCreator`), and the `kaptcha` dependency — stay on ordinary product `twinkle-framework`. Do not push captcha/ServerConfig into the platform HTTP aggregate.

OpenAPI **groups** stay product-owned (`twinkle-admin` `TwinkleOpenApiGroups`). Lean platform does not ship `com.twinkle.platform.starter.doc`; consumer tests must not compile against that package. `CodeGenerationRetirementTest` asserts the retired empty generator Swagger group against `TwinkleOpenApiGroups` (and, if a fat assembly copy is present, that it also lacks `generatorGroup`).

## Isolated Maven install path (CI / local)

Do not change `~/.m2/settings.xml` for this workflow. Prefer an isolated `maven.repo.local`.

1. Checkout `askairo/twinkle-platform` at Phase 2 tip `b8bfcf4dddccc35ad16e220f0c877bf195b65702` (or `master` / `6771600946dea7b336822bbcf744c32af98199cc` if that is all the runner can read).
2. Install into an isolated local repo, preferably via that repo’s `scripts/install-to-isolated-m2.sh` / `docs/consumer-local-install.md`. Fallback:

```bash
mvn -B -ntp -Dmaven.repo.local="$ISOLATED_M2" clean install -DskipTests
```

3. Build this app with the same `-Dmaven.repo.local=...` so the BOM and aggregate starter resolve.

`verify-twinkle-starter.yml` and `verify-http-client-consumer.yml` follow this checkout+install path before asserting consumer coordinates. Consumer tree asserts use `scripts/assert-platform-consumer-tree.py` (requires `twinkle-starter:pom` plus autoconfigure/http-client jars; bans retired HTTP starter GAVs; `--self-test` covers starter:pom / missing-starter / retired-GAV).

### Platform repo access (this agent session)

`askairo/twinkle-platform` returned **404** for this consumer session (clone + GitHub API). POM wiring and CI steps are still in place. `scripts/ci-install-platform-foundation.sh` authenticates clones with `TWINKLE_PLATFORM_READ_TOKEN` or `GITHUB_TOKEN` when set. If the platform repo remains unreadable, CI falls back to `scripts/ci-install-inrepo-platform-standins.sh` (BOM fixture + SNAPSHOT GAVs for wiring asserts; HTTP jar bytes remain the in-repo OkHttp fork). Prefer a real platform checkout when access exists.

## HTTP fork limit

- Historical / published trial artifacts (`0.0.1-t0trial.*`) and this repo’s in-repo plain jar are **OkHttp** (`OkHttpClients` / `OkHttpClient` bean).
- Platform foundation HTTP under the **same** plain-jar GAV `twinkle-http-client` is **RestClient / TwinkleHttpClient**.
- MinIO’s Java SDK still requires `okhttp3.OkHttpClient`. This app therefore keeps an explicit MinIO-only compatibility bean in `twinkle-system` (`MinioOkHttpCompatibilityConfiguration`) using existing `http.client.*` millisecond properties. That is an app extension point, not a revival of the retired HTTP Spring Boot starter.
- Without readable platform RestClient APIs in this session, a shared bridge adapter was **not** invented. Product lines that need RestClient should use the platform client; MinIO stays on OkHttp until a coordinated extension exists. WMS/SRM differences must go through configuration or extension points — never a silent overwrite of their HTTP choices.

## BOM fallback fixture

`scripts/fixtures/twinkle-platform-bom/` + `scripts/ci-install-platform-bom-fixture.sh` install only a **dependencyManagement POM** listing the three known Phase 2 artifacts. Use it for local consumer unit tests when the platform repo 404s. It does **not** ship starter/HTTP jars and is **not** a substitute for CI’s real `ci-install-platform-foundation.sh` checkout.

In-repo HTTP `0.0.1-t0trial.*` module workflows (`verify-http-client-autoconfigure`) use `scripts/fixtures/twinkle-platform-bom-parent-only/` instead — empty `dependencyManagement` so the parent import resolves without rewriting trial HTTP coordinates to `0.0.1-SNAPSHOT`.

## Out of scope / intentional non-fixes

- FE (`twinkle-vue`), WMS/SRM business, RAG.
- Migrating new module source into `twinkle-platform` from this session (extract stays with the platform session).
- Deleting in-repo foundation module trees (Phase 3).
- `#10` default-off switch pattern as a template for new wiring.
- Paused PR askairo/twinkle#11 (HTTP absorb into the main-site starter) — superseded; do not reopen.
- Directly consuming `com.twinkle.platform:twinkle-common`.

## Structure compile types (prerequisite)

`card:feat-platform-foundation-structure-compile-types` restores the smallest ordinary product-common surface for reactor compile (`RepeatedlyRequestWrapper`, `EscapeUtil`/`HTMLFilter`, email send DTOs/`EmailUtil`, `EasyExcelUtil`/`SheetData`/handlers/`ExcelFormula`) so framework and `admin -am` do not fail on missing `com.twinkle.common.*` types without framework/common → starter/autoconfigure. In-repo autoconfigure keeps assembly copies for Phase 3 (out of reactor). Does not directly consume platform common.

## Small compile hygiene for #9

- Restored `ReadConverterExpUtils` / `SheetMeta` into `twinkle-common` so common compiles without starter.
- Moved `ExcelMigrationContractTest` to `twinkle-admin` (needs `EasyExcelUtil` from the aggregate starter classpath).
- Removed `twinkle-common`’s retired HTTP starter dependency and `OkHttpStarterConsumerTest`.
