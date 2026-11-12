# DEPRECATED — twinkle-http-client-spring-boot-starter

**Status:** retired as an independently published artifact. The main application (`twinkle-admin`) must depend only on the aggregate `com.twinkle.platform:twinkle-starter` for HTTP client auto-configuration.

## Published trial (frozen)

- GAV: `com.twinkle.platform:twinkle-http-client-spring-boot-starter:0.0.1-t0trial.1`
- Registry: `https://maven.pkg.github.com/askairo/twinkle`
- Already-published packages remain in the registry; **no new versions will be published**.

## Migration

| Before | After |
| --- | --- |
| `com.twinkle.platform:twinkle-http-client-spring-boot-starter:0.0.1-t0trial.1` | `com.twinkle.platform:twinkle-starter:0.0.1-t0trial.1` |

- Keep shared types in `twinkle-common` (`HttpUtils`, `HttpHelper`, `HttpStatus`, `HttpMethod`, …).
- Do **not** depend on `twinkle-starter` / `twinkle-starter-autoconfigure` from `twinkle-common`.
- Do **not** reintroduce the independent HTTP GAV on the main site.

Publish workflows for this coordinate now refuse to deploy. Verification asserts HTTP assembly through the aggregate starter instead.
