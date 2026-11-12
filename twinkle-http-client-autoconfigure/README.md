# DEPRECATED — twinkle-http-client-spring-boot-autoconfigure

**Status:** retired as an independently published artifact. Canonical auto-configuration is `com.twinkle.platform.http.autoconfigure.OkHttpClientAutoConfiguration` inside `twinkle-starter-autoconfigure`, registered from the aggregate `twinkle-starter` `AutoConfiguration.imports`.

## Published trial (frozen)

- GAV: `com.twinkle.platform:twinkle-http-client-spring-boot-autoconfigure:0.0.1-t0trial.1`
- Already-published packages remain in the registry; **no new versions will be published**.

## Migration

Depend on `com.twinkle.platform:twinkle-starter` only. Required properties remain `http.client.connect-timeout` and `http.client.read-timeout` (integer milliseconds). A consumer-provided `OkHttpClient` bean still takes precedence.

This directory retains only historical POM metadata. Source and tests were moved into `twinkle-starter-autoconfigure`.
