package com.twinkle.platform.http;

import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;

/**
 * Builds the shared OkHttp client from explicit timeouts.
 *
 * <p>Ships inside {@code twinkle-starter-autoconfigure} as part of the aggregate {@code
 * twinkle-starter}. The method copies the historical {@code OkHttpConfig} builder and nothing else:
 * no property lookup, proxy, TLS, interceptor, pool, or dispatcher policy, and no shutdown hook.
 */
public final class OkHttpClients {

  private OkHttpClients() {}

  /**
   * Creates one client.
   *
   * @param connectTimeoutMillis connect timeout in milliseconds; OkHttp 4.9.1 accepts {@code 0} and
   *     rejects negatives
   * @param readTimeoutMillis read timeout in milliseconds, with the same contract
   * @return a new client; the caller owns its shared pool and dispatcher
   */
  public static OkHttpClient create(int connectTimeoutMillis, int readTimeoutMillis) {
    return new OkHttpClient.Builder()
        .connectTimeout(connectTimeoutMillis, TimeUnit.MILLISECONDS)
        .readTimeout(readTimeoutMillis, TimeUnit.MILLISECONDS)
        .build();
  }
}
