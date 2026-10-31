package com.twinkle.framework.aspectj;

import com.alibaba.fastjson2.JSON;
import com.twinkle.common.annotation.InterfaceCache;
import com.twinkle.common.core.redis.RedisCache;
import com.twinkle.common.utils.SecurityUtils;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/** 接口层缓存切面 */
@Slf4j
@Aspect
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 10)
public class InterfaceCacheAspect {

  @Autowired private RedisCache redisCache;

  @Around("@annotation(interfaceCache)")
  public Object around(ProceedingJoinPoint joinPoint, InterfaceCache interfaceCache)
      throws Throwable {
    String cacheKey = buildCacheKey(joinPoint, interfaceCache);
    Object cachedResult = getCachedResult(cacheKey);
    if (cachedResult != null) {
      return cachedResult;
    }
    return proceedAndCache(joinPoint, interfaceCache, cacheKey);
  }

  private Object proceedAndCache(
      ProceedingJoinPoint joinPoint, InterfaceCache interfaceCache, String cacheKey)
      throws Throwable {
    Object result = joinPoint.proceed();
    if (result != null) {
      cacheResult(cacheKey, result, interfaceCache.ttlSeconds());
    }
    return result;
  }

  private Object getCachedResult(String cacheKey) {
    return redisCache.getCacheObject(cacheKey);
  }

  private void cacheResult(String cacheKey, Object result, int ttlSeconds) {
    redisCache.setCacheObject(cacheKey, result, ttlSeconds, TimeUnit.SECONDS);
  }

  private String buildCacheKey(ProceedingJoinPoint joinPoint, InterfaceCache interfaceCache) {
    String keyPrefix = resolveKeyPrefix(joinPoint, interfaceCache);
    StringBuilder keyBuilder = new StringBuilder(keyPrefix);
    appendUsernameKeyPart(keyBuilder, interfaceCache);
    appendArgsKeyPart(keyBuilder, interfaceCache, joinPoint.getArgs());
    return keyBuilder.toString();
  }

  private String resolveKeyPrefix(ProceedingJoinPoint joinPoint, InterfaceCache interfaceCache) {
    String keyPrefix = interfaceCache.keyPrefix();
    if (keyPrefix != null && !keyPrefix.isBlank()) {
      return keyPrefix;
    }
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    String className = signature.getDeclaringType().getSimpleName();
    String methodName = signature.getMethod().getName();
    return "ic:" + className + "." + methodName;
  }

  private void appendUsernameKeyPart(StringBuilder keyBuilder, InterfaceCache interfaceCache) {
    if (!interfaceCache.includeUsername()) {
      return;
    }
    keyBuilder.append(":u:").append(resolveUsername());
  }

  private void appendArgsKeyPart(
      StringBuilder keyBuilder, InterfaceCache interfaceCache, Object[] args) {
    if (!interfaceCache.includeArgs()) {
      return;
    }
    keyBuilder.append(":a:").append(digestArgs(args));
  }

  private String resolveUsername() {
    try {
      return SecurityUtils.getUsername();
    } catch (Exception e) {
      log.debug("build cache key without login user");
      return "anonymous";
    }
  }

  private String digestArgs(Object[] args) {
    try {
      List<Object> filtered = new ArrayList<>();
      for (Object arg : args) {
        if (arg == null) {
          filtered.add(null);
          continue;
        }
        String className = arg.getClass().getName();
        if (className.contains("HttpServletRequest")
            || className.contains("HttpServletResponse")
            || arg instanceof MultipartFile) {
          continue;
        }
        filtered.add(arg);
      }
      String payload = JSON.toJSONString(filtered);
      MessageDigest md = MessageDigest.getInstance("MD5");
      byte[] digest = md.digest(payload.getBytes(StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder();
      for (byte b : digest) {
        sb.append(String.format("%02x", b));
      }
      return sb.toString();
    } catch (Exception e) {
      return Integer.toHexString(Objects.hash((Object[]) args));
    }
  }
}
