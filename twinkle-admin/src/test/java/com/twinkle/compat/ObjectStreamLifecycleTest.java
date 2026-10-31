package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.OSSObject;
import com.twinkle.common.config.AliOSSConfig;
import com.twinkle.common.server.OSSService;
import com.twinkle.system.service.impl.AliOSSServiceImpl;
import com.twinkle.system.service.impl.FileManagerImpl;
import com.twinkle.system.service.impl.MinioServiceImpl;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MinioClient;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Real stream semantics with mocked SDK clients, never external buckets or credentials. */
class ObjectStreamLifecycleTest {
  /**
   * @param client fixture-only SDK client @return provider using that client
   */
  private AliOSSServiceImpl ali(OSS client) {
    return new AliOSSServiceImpl() {
      /**
       * @return fixture client instead of constructing a network client
       */
      @Override
      public OSS getOSSClient() {
        return client;
      }
    };
  }

  /**
   * @param client fixture SDK @param content owned stream to return
   */
  private void returns(OSS client, InputStream content) {
    var object = new OSSObject();
    object.setObjectContent(content);
    when(client.getObject("fixture-bucket", "fixture-object")).thenReturn(object);
  }

  /** The client must remain live during reading, and close after the stream exactly once. */
  @Test
  void aliClientLivesUntilStreamClose() throws Exception {
    var client = mock(OSS.class);
    var content = spy(new ByteArrayInputStream("synthetic bytes".getBytes(StandardCharsets.UTF_8)));
    returns(client, content);
    InputStream input = ali(client).openObjectStream("fixture-bucket", "fixture-object");
    verify(client, never()).shutdown();
    assertEquals("synthetic bytes", new String(input.readAllBytes(), StandardCharsets.UTF_8));
    verify(client, never()).shutdown();
    input.close();
    input.close();
    var order = inOrder(content, client);
    order.verify(content).close();
    order.verify(client).shutdown();
    verify(client, times(1)).shutdown();
    verify(content, times(1)).close();
  }

  /** Failed opening still releases the client and preserves the original SDK failure. */
  @Test
  void aliOpenFailureReleasesClient() {
    var client = mock(OSS.class);
    var expected = new IllegalStateException("synthetic open failure");
    when(client.getObject("fixture-bucket", "fixture-object")).thenThrow(expected);
    assertSame(
        expected,
        assertThrows(
            IllegalStateException.class,
            () -> ali(client).openObjectStream("fixture-bucket", "fixture-object")));
    verify(client).shutdown();
  }

  /** Closing failure must still release the SDK client without masking the stream error. */
  @Test
  void aliCloseFailureReleasesClientAndPreservesSuppressedFailure() throws Exception {
    var client = mock(OSS.class);
    var content = mock(InputStream.class);
    var closeFailure = new IOException("synthetic close failure");
    doThrow(closeFailure).when(content).close();
    doThrow(new IllegalStateException("synthetic shutdown failure")).when(client).shutdown();
    returns(client, content);
    InputStream input = ali(client).openObjectStream("fixture-bucket", "fixture-object");
    assertSame(closeFailure, assertThrows(IOException.class, input::close));
    assertEquals(1, closeFailure.getSuppressed().length);
    input.close();
    verify(client, times(1)).shutdown();
  }

  /** No stream must be returned as null or after its client has already been closed. */
  @Test
  void aliRejectsEmptyObjectStream() {
    var client = mock(OSS.class);
    returns(client, null);
    assertThrows(
        IllegalStateException.class,
        () -> ali(client).openObjectStream("fixture-bucket", "fixture-object"));
    verify(client).shutdown();
  }

  /** The MinIO provider returns its closeable response through the same preferred SPI. */
  @Test
  void minioUsesNewStreamContractAndClosesPreview() throws Exception {
    var client = mock(MinioClient.class);
    var response = mock(GetObjectResponse.class);
    when(client.getObject(any(GetObjectArgs.class))).thenReturn(response);
    when(response.readNBytes(20 * 1024 * 1024 + 1)).thenReturn(new byte[] {1, 2, 3});
    var provider = new MinioServiceImpl(client);
    assertSame(response, provider.openObjectStream("fixture-bucket", "fixture-object"));
    assertEquals("AQID", provider.getFileBase64NoTop("fixture-bucket", "fixture-object"));
    verify(response).close();
  }

  /** Byte-array consumers must use the new SPI and close its stream after reading. */
  @Test
  void fileUtilsReadsAndClosesPreferredStream() throws Exception {
    var storage = mock(OSSService.class);
    var config = new AliOSSConfig();
    config.setBucketName("fixture-bucket");
    var bytes = new byte[] {1, 2, 3};
    var content = spy(new ByteArrayInputStream(bytes));
    when(storage.openObjectStream("fixture-bucket", "fixture-object")).thenReturn(content);
    try (var spring = mockStatic(com.twinkle.common.utils.spring.SpringUtils.class)) {
      spring
          .when(() -> com.twinkle.common.utils.spring.SpringUtils.getBean(AliOSSConfig.class))
          .thenReturn(config);
      spring
          .when(() -> com.twinkle.common.utils.spring.SpringUtils.getBean(OSSService.class))
          .thenReturn(storage);
      assertArrayEquals(
          bytes, com.twinkle.common.utils.file.FileUtils.getFromOss("fixture-object"));
    }
    verify(storage).openObjectStream("fixture-bucket", "fixture-object");
    verify(content).close();
  }

  /** A missing MinIO object remains an actionable read failure, not a null/success response. */
  @Test
  void minioReadFailureIsNotFakeSuccess() throws Exception {
    var client = mock(MinioClient.class);
    when(client.getObject(any(GetObjectArgs.class)))
        .thenThrow(new IOException("synthetic missing object"));
    assertThrows(
        IllegalStateException.class,
        () -> new MinioServiceImpl(client).openObjectStream("fixture-bucket", "fixture-object"));
  }

  /** Current file consumers delegate to the new SPI without closing the caller-owned stream. */
  @Test
  void fileManagerMigratesToPreferredStorageContract() throws Exception {
    var storage = mock(OSSService.class);
    var config = new AliOSSConfig();
    config.setBucketName("fixture-bucket");
    var content = spy(new ByteArrayInputStream(new byte[] {1, 2, 3}));
    when(storage.openObjectStream("fixture-bucket", "fixture-object")).thenReturn(content);
    var manager = new FileManagerImpl();
    ReflectionTestUtils.setField(manager, "ossService", storage);
    ReflectionTestUtils.setField(manager, "ossConfig", config);
    assertSame(content, manager.getObject("fixture-object"));
    verify(content, never()).close();
    content.close();
    verify(storage).openObjectStream("fixture-bucket", "fixture-object");
  }
}
