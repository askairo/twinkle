# Twinkle HTTP Client Spring Boot Starter

Artifact: `com.twinkle.platform:twinkle-http-client-spring-boot-starter`.

Add this single-capability starter to bring in the HTTP client auto-configuration and its plain `twinkle-http-client` implementation. Configure the existing required integer millisecond properties `http.client.connect-timeout` and `http.client.read-timeout`; consumer-provided `OkHttpClient` beans take precedence.

The starter does not enable unrelated Twinkle capabilities.
