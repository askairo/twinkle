package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.twinkle.system.config.MinioConfig;
import com.twinkle.system.service.impl.MinioServiceImpl;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import java.net.URI;
import org.junit.jupiter.api.Test;

/**
 * Presigned MinIO URLs must embed the public endpoint at sign time (AliOSS endpointPublic
 * equivalent). SDK clients are mocked so tests never hit a live MinIO; never rewrite a signed
 * URL host afterward.
 */
class MinioPresignEndpointTest {

  /** When public differs from internal, signing uses the public client only. */
  @Test
  void presignUrlUsesPublicEndpointAuthority() throws Exception {
    MinioClient internal = mock(MinioClient.class);
    MinioClient publicClient = mock(MinioClient.class);
    when(publicClient.getPresignedObjectUrl(any(GetPresignedObjectUrlArgs.class)))
        .thenReturn(
            "http://127.0.0.1:19000/twinkle/exports/fixture.xlsx?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Signature=fixture");
    String url =
        new MinioServiceImpl(internal, publicClient)
            .getPresignedObjectUrl("twinkle", "exports/fixture.xlsx", 60);
    URI uri = URI.create(url);
    assertEquals("127.0.0.1", uri.getHost());
    assertEquals(19000, uri.getPort());
    assertFalse(url.contains("minio:9000"));
    verify(publicClient).getPresignedObjectUrl(any(GetPresignedObjectUrlArgs.class));
    verify(internal, never()).getPresignedObjectUrl(any());
  }

  /** Identical/single client keeps the existing single-endpoint behavior. */
  @Test
  void presignUrlMatchesInternalWhenPublicUnsetOrSame() throws Exception {
    MinioConfig config = new MinioConfig();
    config.setEndpoint("http://127.0.0.1:19000");
    config.setEndpointPublic("");
    assertEquals("http://127.0.0.1:19000", config.resolvePresignEndpoint());
    config.setEndpointPublic("http://127.0.0.1:19000");
    assertEquals("http://127.0.0.1:19000", config.resolvePresignEndpoint());

    MinioClient client = mock(MinioClient.class);
    when(client.getPresignedObjectUrl(any(GetPresignedObjectUrlArgs.class)))
        .thenReturn(
            "http://127.0.0.1:19000/twinkle/exports/fixture.xlsx?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Signature=fixture");
    String url =
        new MinioServiceImpl(client).getPresignedObjectUrl("twinkle", "exports/fixture.xlsx", 60);
    URI uri = URI.create(url);
    assertEquals("127.0.0.1", uri.getHost());
    assertEquals(19000, uri.getPort());
    verify(client).getPresignedObjectUrl(any(GetPresignedObjectUrlArgs.class));
  }

  /** Config helper selects public when set, otherwise internal. */
  @Test
  void resolvePresignEndpointPrefersPublicWhenPresent() {
    MinioConfig config = new MinioConfig();
    config.setEndpoint("http://minio:9000");
    config.setEndpointPublic(" http://127.0.0.1:19000 ");
    assertEquals("http://127.0.0.1:19000", config.resolvePresignEndpoint());
  }

  /** Presign bean reuses the internal client when public is blank or equal. */
  @Test
  void presignClientBeanReusesInternalWhenPublicBlankOrSame() {
    MinioConfig config = new MinioConfig();
    config.setEndpoint("http://127.0.0.1:19000");
    config.setAccessKey("ak");
    config.setSecretKey("sk");
    MinioClient internal = mock(MinioClient.class);
    okhttp3.OkHttpClient http = new okhttp3.OkHttpClient();
    config.setEndpointPublic("");
    assertSame(internal, config.minioPresignClient(internal, http));
    config.setEndpointPublic("http://127.0.0.1:19000");
    assertSame(internal, config.minioPresignClient(internal, http));
  }

  /** resolveRegion: configured value wins (trimmed); offline fallback; omit for probe. */
  @Test
  void resolveRegionCoversConfiguredOfflineAndProbeBranches() {
    MinioConfig config = new MinioConfig();
    config.setRegion(" eu-west-1 ");
    assertEquals("eu-west-1", config.resolveRegion(true));
    assertEquals("eu-west-1", config.resolveRegion(false));

    config.setRegion("");
    assertEquals("us-east-1", config.resolveRegion(true));
    assertNull(config.resolveRegion(false));

    config.setRegion(null);
    assertEquals("us-east-1", config.resolveRegion(true));
    assertNull(config.resolveRegion(false));
  }

  /**
   * Configured non-default region appears in credential scope; public≠internal stays offline.
   */
  @Test
  void configuredRegionAppearsInPresignScopeWithoutPublicHttp() throws Exception {
    java.util.concurrent.atomic.AtomicInteger httpCalls =
        new java.util.concurrent.atomic.AtomicInteger();
    okhttp3.OkHttpClient http =
        new okhttp3.OkHttpClient.Builder()
            .addInterceptor(
                chain -> {
                  httpCalls.incrementAndGet();
                  throw new java.io.IOException("presign must not contact the public endpoint");
                })
            .build();
    MinioConfig config = new MinioConfig();
    config.setEndpoint("http://minio:9000");
    config.setEndpointPublic("http://127.0.0.1:19000");
    config.setRegion("eu-west-1");
    config.setAccessKey("twinkle-ak");
    config.setSecretKey("twinkle-sk-fixture");
    MinioClient internal = mock(MinioClient.class);
    MinioClient presign = config.minioPresignClient(internal, http);
    assertNotSame(internal, presign);
    String url =
        presign.getPresignedObjectUrl(
            GetPresignedObjectUrlArgs.builder()
                .bucket("twinkle")
                .object("exports/fixture.xlsx")
                .method(io.minio.http.Method.GET)
                .expiry(60)
                .build());
    java.net.URI uri = java.net.URI.create(url);
    assertEquals("127.0.0.1", uri.getHost());
    assertEquals(19000, uri.getPort());
    assertTrue(
        url.contains("eu-west-1"),
        "credential scope must embed configured region");
    assertFalse(url.contains("us-east-1"));
    assertEquals(0, httpCalls.get(), "configured region must keep offline sign");
  }

  /**
   * No region config + public≠internal: offline fallback us-east-1, zero HTTP to public.
   */
  @Test
  void presignDoesNotContactPublicEndpointWhenRegionFixed() throws Exception {
    java.util.concurrent.atomic.AtomicInteger httpCalls =
        new java.util.concurrent.atomic.AtomicInteger();
    okhttp3.OkHttpClient http =
        new okhttp3.OkHttpClient.Builder()
            .addInterceptor(
                chain -> {
                  httpCalls.incrementAndGet();
                  throw new java.io.IOException("presign must not contact the public endpoint");
                })
            .build();
    MinioConfig config = new MinioConfig();
    config.setEndpoint("http://minio:9000");
    config.setEndpointPublic("http://127.0.0.1:19000");
    config.setAccessKey("twinkle-ak");
    config.setSecretKey("twinkle-sk-fixture");
    MinioClient internal = mock(MinioClient.class);
    MinioClient presign = config.minioPresignClient(internal, http);
    assertNotSame(internal, presign);
    String url =
        presign.getPresignedObjectUrl(
            GetPresignedObjectUrlArgs.builder()
                .bucket("twinkle")
                .object("exports/fixture.xlsx")
                .method(io.minio.http.Method.GET)
                .expiry(60)
                .build());
    java.net.URI uri = java.net.URI.create(url);
    assertEquals("127.0.0.1", uri.getHost());
    assertEquals(19000, uri.getPort());
    assertTrue(url.contains("us-east-1"), "offline fallback region in credential scope");
    assertEquals(
        0, httpCalls.get(), "getPresignedObjectUrl must stay offline against public endpoint");
  }
}
