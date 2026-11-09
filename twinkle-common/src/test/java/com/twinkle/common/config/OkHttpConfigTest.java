package com.twinkle.common.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import okhttp3.OkHttpClient;
import org.junit.jupiter.api.Test;

class OkHttpConfigTest {

  /** Verifies configured timeout values are wired to the produced client. */
  @Test
  void okHttpClientUsesConfiguredTimeouts() throws ReflectiveOperationException {
    int connectTimeoutMillis = 1234;
    int readTimeoutMillis = 5678;
    OkHttpConfig config = new OkHttpConfig();
    setTimeout(config, "connectTimeout", connectTimeoutMillis);
    setTimeout(config, "readTimeout", readTimeoutMillis);

    OkHttpClient client = config.okHttpClient();

    assertEquals(connectTimeoutMillis, client.connectTimeoutMillis());
    assertEquals(readTimeoutMillis, client.readTimeoutMillis());
  }

  /** Sets one timeout field as Spring would inject it. */
  private void setTimeout(OkHttpConfig config, String fieldName, int timeoutMillis)
      throws ReflectiveOperationException {
    Field field = OkHttpConfig.class.getDeclaredField(fieldName);
    field.setAccessible(true);
    field.setInt(config, timeoutMillis);
  }
}
