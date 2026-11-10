# Twinkle HTTP Client Spring Boot Starter

Artifact: `com.twinkle.platform:twinkle-http-client-spring-boot-starter`.

If the consumer has not supplied an `OkHttpClient` bean, auto-configuration creates one using the required integer millisecond properties `http.client.connect-timeout` and `http.client.read-timeout`. A consumer-provided `OkHttpClient` takes precedence, so those properties are not needed for that override.

The starter does not enable unrelated Twinkle capabilities.
