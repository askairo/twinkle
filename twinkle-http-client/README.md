# DEPRECATED — twinkle-http-client

**Status:** retired as an independently published artifact. Canonical HTTP client construction now lives in `twinkle-starter-autoconfigure` (`com.twinkle.platform.http.OkHttpClients`) and is consumed via the aggregate `com.twinkle.platform:twinkle-starter`.

## Published trial (frozen)

- GAV: `com.twinkle.platform:twinkle-http-client:0.0.1-t0trial.2`
- Registry: `https://maven.pkg.github.com/askairo/twinkle`
- Already-published packages remain in the registry; **no new versions will be published**.

## Migration

Replace any direct dependency on `com.twinkle.platform:twinkle-http-client` (or the Boot starter that wrapped it) with:

```xml
<dependency>
  <groupId>com.twinkle.platform</groupId>
  <artifactId>twinkle-starter</artifactId>
  <version>0.0.1-t0trial.1</version>
</dependency>
```

Shared HTTP utility types such as `com.twinkle.common.utils.http.*` stay in `twinkle-common` and are unchanged. Do not add a dependency from `twinkle-common` onto `twinkle-starter`.

This directory retains only historical POM metadata for the retired trial coordinate. Source and tests were moved into `twinkle-starter-autoconfigure`.
