# Evidence: feat-platform-twinkle-starter-http-absorb

card:feat-platform-twinkle-starter-http-absorb
impl:cursor

Baseline: `a420971efe45f62610e29fcec9b61e27b922234a` (origin/main)

## Commands run (JDK 25.0.5 / Maven 3.9.9, isolated `RUNNER_TEMP/m2-clean`)

1. `mvn -pl twinkle-starter-autoconfigure,twinkle-starter -am clean install` — SUCCESS  
   - HTTP tests: `OkHttpClientsTest` 2, `OkHttpClientAutoConfigurationTest` 3
2. `mvn -pl twinkle-starter-autoconfigure,twinkle-starter spotless:check` — SUCCESS
3. Starter dependency assertions (no independent HTTP GAV; okhttp on autoconfigure; imports contain `OkHttpClientAutoConfiguration`) — SUCCESS
4. `mvn -pl twinkle-common -am test` — SUCCESS (26 tests); tree has no `twinkle-http-client*` / `twinkle-starter*`
5. `mvn -pl twinkle-admin -am dependency:tree -Dincludes=...twinkle-starter...` — SUCCESS; admin resolves aggregate starter only

## Artifact hashes (local install)

- `twinkle-starter-autoconfigure-0.0.1-t0trial.1.jar` sha256 `407dc5e3addb4dba3bd620e6501023924f9f3ee24db1fc775d6cc4a0b9a418c7`
- `twinkle-starter-0.0.1-t0trial.1.jar` sha256 `10e513399c0d5976f759abe4e83bce020ec50ffde67ebeab458c0ab7b05cbe36`

## CI fix tip-up

`verify-http-client-autoconfigure` initially failed because the job ran `clean test` / `package` and then asserted JARs under the fresh local Maven repo (nothing was installed). Rewrote the job to `clean install` first, then tree/JAR asserts. Local replay of the fixed workflow passed.

Not a formal release. Do not merge from this agent. Not marked verified.
