# Twinkle HTTP Client Spring Boot Auto-configuration

Artifact: `com.twinkle.platform:twinkle-http-client-spring-boot-autoconfigure`.

This module contributes one conditional `OkHttpClient` bean. It requires the existing integer millisecond properties `http.client.connect-timeout` and `http.client.read-timeout`. If a consumer already provides an `OkHttpClient` bean, the auto-configuration backs off.

It adds no component scan, proxy/TLS/interceptor policy, shutdown hook, database resource, or application initialization. The lower-level client implementation remains in `twinkle-http-client`.
