package com.twinkle.common.filter;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.apache.commons.io.IOUtils;

/**
 * 构建可重复读取inputStream的request。
 *
 * <p>产品 ordinary common Jar 持有，供 framework 编译期解析；不引入 framework/common → starter 依赖。
 *
 * @author twinkle
 */
public class RepeatedlyRequestWrapper extends HttpServletRequestWrapper {
  private final byte[] body;

  /**
   * @param request 原始请求
   * @param response 响应用于统一字符集
   * @throws IOException 读取请求体失败
   */
  public RepeatedlyRequestWrapper(HttpServletRequest request, ServletResponse response)
      throws IOException {
    super(request);
    request.setCharacterEncoding(StandardCharsets.UTF_8.name());
    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    body = IOUtils.toByteArray(request.getInputStream());
  }

  @Override
  public BufferedReader getReader() throws IOException {
    return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
  }

  @Override
  public ServletInputStream getInputStream() throws IOException {
    final ByteArrayInputStream bais = new ByteArrayInputStream(body);
    return new ServletInputStream() {
      @Override
      public int read() throws IOException {
        return bais.read();
      }

      @Override
      public int available() throws IOException {
        return body.length;
      }

      @Override
      public boolean isFinished() {
        return bais.available() == 0;
      }

      @Override
      public boolean isReady() {
        return true;
      }

      @Override
      public void setReadListener(ReadListener readListener) {}
    };
  }
}
