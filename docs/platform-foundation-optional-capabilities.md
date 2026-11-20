# Platform foundation — optional security/exception consume (main site)

card:feat-platform-foundation-optional-capabilities  
impl:cursor

Platform tip (use this SHA, Maven version `0.0.1-SNAPSHOT`):  
`askairo/twinkle-platform` `c7dc7c2e5ea59c679504ff936d2ce347329c37db` (based on master `1d435b4e5953920da8fe527f30db593e37b6cf7f`).  
Platform PR (still OPEN, not merged by this session): https://github.com/askairo/twinkle-platform/pull/3

## Goal

One explicit main-site consume so security-chain/JWT, login permission (`ss`), and
GlobalExceptionHandler/ApiResult come from `com.twinkle.platform` coordinates. Later platform
version bumps carry those capabilities without re-implementing them in `askairo/twinkle`.

Aggregate `twinkle-starter` stays **HTTP-only**. Security is **not** folded into that entry.

## Coordinates consumed

| GAV | Role |
| --- | --- |
| `twinkle-starter` (type=pom) | Aggregate HTTP entry (unchanged) |
| `twinkle-common` | Ordinary types / SPI (`ExceptionApiResults`, `JwtAuthenticationSupport`, MCP SPIs) |
| `twinkle-starter-security` | Explicit optional AutoConfiguration (pulls `twinkle-starter-redis`) |
| `twinkle-security` | Ordinary jar with FQCN `com.twinkle.framework.*` assemblies |
| `twinkle-redis` / `twinkle-starter-redis` | Token session RedisTemplate (transitive via security starter) |

Versions: BOM import `twinkle-platform-bom` / `${twinkle.platform.version}` = `0.0.1-SNAPSHOT`.

## Product copies removed

- `SecurityConfig`, `JwtAuthenticationTokenFilter`, `AuthenticationEntryPointImpl`
- `TokenService`, `PermissionService`, `GlobalExceptionHandler`
- Product `TwinkleSecurityProperties`, `AuthenticationContextHolder`, framework `AsyncDisconnectHandler`
- Residual `ExceptionApiResults`, `JwtAuthenticationSupport` from product `com.twinkle:twinkle-common`

## Kept in product

- `UserDetailsServiceImpl` + user table in `twinkle-system`
- `LogoutSuccessHandlerImpl` in `twinkle-system` (login-log override of platform default)
- MCP business adapters in `twinkle-mcp`
- Product residual email types in `com.twinkle:twinkle-common`

## MCP extensions (product SPI)

Platform defaults do **not** hardcode `/mcp` or `spring.ai.mcp.server.enabled`. Main site registers:

- `SecurityAuthorizationCustomizer` / `SecurityEntryPointCustomizer` in
  `twinkle-mcp` `McpSecurityExtensionConfiguration` (when MCP enabled)
- `AsyncDisconnectHandler` in admin `McpAsyncDisconnectHandler`

## Isolated install

```bash
export ISOLATED_M2=/tmp/twinkle-session-m2
export PLATFORM_REF=c7dc7c2e5ea59c679504ff936d2ce347329c37db
# clone tip → scripts/install-to-isolated-m2.sh, or:
PLATFORM_DIR=/path/to/twinkle-platform ISOLATED_M2=$ISOLATED_M2 \
  bash scripts/ci-install-platform-foundation.sh
mvn -Dmaven.repo.local=$ISOLATED_M2 -pl twinkle-admin -am test
```

Do not change `~/.m2/settings.xml`. Do not publish or overwrite a shared cache the user relies on.

## Hard bans

- Do not merge platform #3; do not push to twinkle-platform; do not edit WMS/SRM/FE
- Do not fold security into aggregate `twinkle-starter` / its `AutoConfiguration.imports`
- Do not invent default-off switches; do not restore Activiti into WMS; do not touch paused #11
- framework/common must not reverse-depend on starter/autoconfigure
