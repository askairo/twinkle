# Platform foundation consume (Phase 3)

card:feat-platform-foundation-delete-copies  
impl:cursor

## What this app consumes

| Coordinate | Role |
| --- | --- |
| `com.twinkle.platform:twinkle-platform-bom:0.0.1-SNAPSHOT` | BOM import in the root POM |
| `com.twinkle.platform:twinkle-common` | **Ordinary jar** for migrated `com.twinkle.common.*` (BOM-managed; **not** folded into the aggregate starter) |
| `com.twinkle.platform:twinkle-starter` | Aggregate starter on `twinkle-admin` as **`type=pom`** (explicit root DM version + type; packaging=pom, no jar) |
| `com.twinkle.platform:twinkle-starter-autoconfigure` | Transitive jar via the aggregate starter pom |
| `com.twinkle.platform:twinkle-http-client` | Plain HTTP jar folded into the aggregate starter |
| `com.twinkle:twinkle-common` | **Product residual only**: `EmailUtil` / `EmailSendRequest` / `EmailSendResult` |

Expected tree markers: `twinkle-starter:pom` → `twinkle-starter-autoconfigure:jar` → `twinkle-http-client:jar`, plus `twinkle-common:jar` under `com.twinkle.platform`.

Do **not** wire the retired independent GAV `com.twinkle.platform:twinkle-http-client-spring-boot-starter` for this app. Already-published `0.0.1-t0trial.1` / `0.0.1-t0trial.2` packages stay in GitHub Packages; this card does not delete or republish them. There is no official Release.

In-repo `twinkle-starter*` / `twinkle-http-client*` trees remain on disk for later extract and are **not** reactor modules. Phase 3 removed conflicting in-tree `com.twinkle.common.*` copies from the out-of-reactor autoconfigure tree (filters and other duplicated FQCNs); that tree now compiles against platform ordinary common + product residual email when built with `-f`.

Optional capabilities (Activiti, Quartz, MCP, cloud vendors) stay **explicit** `twinkle-admin` dependencies. They must not be pulled unconditionally through the aggregate starter entry.

Product web runtime types that the lean platform aggregate does **not** ship — `com.twinkle.framework.config.ServerConfig`, captcha `Producer` beans (`CaptchaConfig` / `KaptchaTextCreator`), and the `kaptcha` dependency — stay on ordinary product `twinkle-framework`. Do not push captcha/ServerConfig into the platform HTTP aggregate.

OpenAPI **groups** stay product-owned (`twinkle-admin` `TwinkleOpenApiGroups`). Lean platform does not ship `com.twinkle.platform.starter.doc`; consumer tests must not compile against that package.

## Inventory (Phase 3) — product vs platform ordinary common

Baseline platform (Phase 3 common consume): master `1d435b4e5953920da8fe527f30db593e37b6cf7f`.
Optional capabilities consume tip (security/exception + DataSource/MyBatis):
`3433071b278ad201764abc627f6c18de017d33eb` (see
`docs/platform-foundation-optional-capabilities.md`).

| Decision | Items |
| --- | --- |
| Consume from platform jar | All shared `com.twinkle.common.*` present on platform (≈188 main sources). Content diffs on `RepeatedlyRequestWrapper` / `EscapeUtil` / `EasyExcelUtil` / `ReadConverterExpUtils` accepted as platform versions; product call sites do not require the product-only `exportTemplateMultiSheet(..., WriteHandler...)` overload. |
| Keep on product residual `com.twinkle:twinkle-common` | `EmailUtil`, `EmailSendRequest`, `EmailSendResult` (not on platform; used by `twinkle-system`). Bean registration: `TwinkleMailConfiguration` in system. Also keep `src/main/resources/fonts/*.ttc` (platform pack only ships `fonts/README.txt`). |
| Platform-only (gain) | `RepeatableFilter`, `XssFilter`, `XssHttpServletRequestWrapper` (and platform tests). |
| Do **not** | framework/common → starter/autoconfigure; fold common into aggregate starter; change platform in this session; reopen #11; silent HTTP overwrite. |

No platform ordinary-common gap required a platform PR for this switch.

## Isolated Maven install path (CI / local)

Do not change `~/.m2/settings.xml` for this workflow. Prefer an isolated `maven.repo.local`.

1. Checkout `askairo/twinkle-platform` at tip `3433071b278ad201764abc627f6c18de017d33eb` (optional-capabilities; based on master `1d435b4e…`).
2. Install into an isolated local repo via that repo’s `scripts/install-to-isolated-m2.sh` / `docs/consumer-local-install.md`. Fallback:

```bash
mvn -B -ntp -Dmaven.repo.local="$ISOLATED_M2" clean install
```

3. Build this app with the same `-Dmaven.repo.local=...` so the BOM, platform common jar, and aggregate starter resolve.

`verify-twinkle-starter.yml` and `verify-http-client-consumer.yml` follow this checkout+install path before asserting consumer coordinates. Consumer tree asserts use `scripts/assert-platform-consumer-tree.py` (requires `twinkle-starter:pom`, autoconfigure/http-client jars, **and** `com.twinkle.platform:twinkle-common:jar`; bans retired HTTP starter GAVs; `--self-test` covers starter:pom / missing-common / retired-GAV / product-only common).

### Platform repo access

Prefer a real platform checkout. `scripts/ci-install-platform-foundation.sh` authenticates clones with `TWINKLE_PLATFORM_READ_TOKEN` or `GITHUB_TOKEN` when set. Default pin is `3433071b278ad201764abc627f6c18de017d33eb`. In-repo stand-ins remain a degraded CI fallback only — **not** consume proof for platform common/security/datasource/mybatis.

## HTTP fork limit

- Historical / published trial artifacts (`0.0.1-t0trial.*`) and this repo’s in-repo plain jar are **OkHttp** (`OkHttpClients` / `OkHttpClient` bean).
- Platform foundation HTTP under the **same** plain-jar GAV `twinkle-http-client` is **RestClient / TwinkleHttpClient**.
- MinIO’s Java SDK still requires `okhttp3.OkHttpClient`. This app therefore keeps an explicit MinIO-only compatibility bean in `twinkle-system` (`MinioOkHttpCompatibilityConfiguration`) using existing `http.client.*` millisecond properties. That is an app extension point, not a revival of the retired HTTP Spring Boot starter.
- Product MinIO / local OkHttp paths are **not** silently replaced by platform RestClient. Trial packages on GitHub Packages are retained.

## BOM fallback fixture

`scripts/fixtures/twinkle-platform-bom/` + `scripts/ci-install-platform-bom-fixture.sh` install only a **dependencyManagement POM**. Use it for local consumer unit tests when the platform repo is unreachable. It does **not** ship starter/HTTP/common jars and is **not** a substitute for a real `1d435b4e` install when proving Phase 3 common consume.

## Out of scope / intentional non-fixes

- FE (`twinkle-vue`), WMS/SRM business, RAG.
- Structure-first leftovers are tracked on card `feat-platform-foundation-structure-first` — see `docs/platform-foundation-structure-first.md` (security assembly inventory, ApiResult/`ExceptionApiResults` split, MapperScan on app side). Do not redo compile-types conclusions.
- Deleting framework / system / quartz / activiti / mcp modules.
- Paused PR askairo/twinkle#11 — do not reopen or rewrite via this card.
- `#10` default-off switch pattern as a template for new wiring.
