package com.twinkle.platform.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import okhttp3.OkHttpClient;
import org.junit.jupiter.api.Test;

class OkHttpClientsTest {

  @Test
  void keepsZeroTimeoutsAndOkHttpDefaults() {
    OkHttpClient client = OkHttpClients.create(0, 1500);

    assertEquals(0, client.connectTimeoutMillis());
    assertEquals(1500, client.readTimeoutMillis());
    assertEquals(10_000, client.writeTimeoutMillis());
    assertEquals(0, client.callTimeoutMillis());
    assertTrue(client.retryOnConnectionFailure());
    assertNull(client.proxy());
    assertTrue(client.interceptors().isEmpty());
    assertTrue(client.networkInterceptors().isEmpty());
  }

  @Test
  void rejectsNegativeTimeouts() {
    assertThrows(IllegalStateException.class, () -> OkHttpClients.create(-1, 0));
    assertThrows(IllegalStateException.class, () -> OkHttpClients.create(0, -1));
  }
}
