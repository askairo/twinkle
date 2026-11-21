# Platform foundation — structure-first boundary

card:feat-platform-foundation-structure-first  
impl:cursor

Baseline: product `main` merge `3235f65fdd46648b7a1ef3956390681b9318236f`.  
Platform consume pin (superseded for security/GEX by optional-capabilities): historically
`1d435b4e5953920da8fe527f30db593e37b6cf7f`. Current main-site security consume tip is
`3433071b278ad201764abc627f6c18de017d33eb` (security + DataSource/MyBatis) — see
`docs/platform-foundation-optional-capabilities.md`.

## Type ownership choice (open question — not closed)

Follows the compile-types card’s recorded **minimal-clean-boundary** default:

- Shared compile-time types that already exist on platform stay on `com.twinkle.platform:twinkle-common` (FQCN `com.twinkle.common.*`).
- Structure-first contracts introduced by this card that are not yet on platform live on the **product residual ordinary jar** `com.twinkle:twinkle-common` (`ExceptionApiResults`, `JwtAuthenticationSupport`).
- A narrower pure-type module under `com.twinkle.platform` coordinates is **not** created here; that product decision stays open. This session does **not** edit `askairo/twinkle-platform`.

Assembly (Spring `@Configuration` / `@RestControllerAdvice` / filter-chain wiring) stays on product modules — **not** packed into `com.twinkle.platform:twinkle-starter`.

## Landed this card

| Boundary | Ordinary jar (types/contracts) | Assembly (product) |
| --- | --- | --- |
| Security / JWT | `JwtAuthenticationSupport`; platform `LoginUser` / `SecurityUtils` / `PermissionContextHolder` | `SecurityConfig`, `JwtAuthenticationTokenFilter`, `TokenService`, `AuthenticationEntryPointImpl`, `TwinkleSecurityProperties` (enabled by SecurityConfig), system `LogoutSuccessHandlerImpl`, MCP coupling |
| ApiResult ↔ global exception | platform `ApiResult` + residual `ExceptionApiResults` | `GlobalExceptionHandler` (`@RestControllerAdvice`), `AsyncDisconnectHandler` SPI |
| MapperScan | n/a | `twinkle-admin` `TwinkleMapperScanConfiguration` only — **not** on aggregate starter / MyBatis autoconfigure |

## Un-migrated inventory (explicit limits)

Full JWT security filter chain, TokenService Redis/JWT secrets, MCP permit rules inside `SecurityConfig`, logout success handler in `twinkle-system`, and the `@RestControllerAdvice` itself remain product assembly. They are **not** moved into the lean platform aggregate starter (and must not return as starter defaults).

## Same-FQCN (only as required)

| FQCN | Notes |
| --- | --- |
| `com.twinkle.framework.config.KaptchaTextCreator` | Product framework owns captcha (consume card). Out-of-reactor in-repo autoconfigure may still carry a copy for later extract — not a reactor compile boundary; no wholesale cleanup. |

compile-types leftovers (`RepeatedlyRequestWrapper` / `com.twinkle.common.utils.html`) stay closed: already `pass_with_limits` and merged via Phase 3 consume.

## MapperScan

`@MapperScan("com.twinkle.**.mapper")` remains on application-side `TwinkleMapperScanConfiguration`. Do not put it back into the aggregate starter entry.

## Platform gap (document only — no platform edit)

If a future platform card wants these contracts under `com.twinkle.platform` ordinary jars without product residual:

- `com.twinkle.common.core.domain.ExceptionApiResults`
- `com.twinkle.common.security.JwtAuthenticationSupport`

No other ordinary-jar gap blocked this card’s compile boundary. Do not silently change the platform repo from this session.

## Hard bans kept

- framework / product-common must not depend on starter / starter-autoconfigure to compile
- no #10-style feature-flag packing of the security chain into aggregate starter
- paused `askairo/twinkle#11` stays open; HTTP fork preserved
- no FE / WMS / SRM / RAG / optional-capabilities expansion

## Verify (isolated; not official acceptance)

```bash
PLATFORM_M2=/tmp/twinkle-isolated-m2
# platform 1d435b4e → $PLATFORM_M2 via platform scripts/install-to-isolated-m2.sh
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"   # Maven 3.9.x
mvn -Dmaven.repo.local=$PLATFORM_M2 -pl twinkle-framework -am test
```
