package com.twinkle.framework.structure;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.twinkle.common.core.domain.ExceptionApiResults;
import com.twinkle.common.security.JwtAuthenticationSupport;
import com.twinkle.framework.config.SecurityConfig;
import com.twinkle.framework.security.filter.JwtAuthenticationTokenFilter;
import com.twinkle.framework.web.exception.GlobalExceptionHandler;
import com.twinkle.framework.web.service.TokenService;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Optional-capabilities consume boundary: assemblies resolve from platform security coordinates;
 * product framework no longer owns local copies.
 *
 * <p>card:feat-platform-foundation-optional-capabilities impl:cursor
 */
class StructureFirstBoundaryTest {

  @Test
  void exceptionAdviceIsAssemblyWhileBuildersAreOrdinaryTypes() {
    assertNotNull(GlobalExceptionHandler.class.getAnnotation(RestControllerAdvice.class));
    assertNull(ExceptionApiResults.class.getAnnotation(RestControllerAdvice.class));
    assertEqualsPlatformJar(GlobalExceptionHandler.class, "twinkle-security");
    assertEqualsPlatformJar(ExceptionApiResults.class, "twinkle-common");
  }

  @Test
  void jwtFilterDependsOnOrdinaryContractImplementedByTokenService() {
    assertTrue(JwtAuthenticationSupport.class.isInterface());
    assertTrue(JwtAuthenticationSupport.class.isAssignableFrom(TokenService.class));
    assertTrue(OncePerRequestFilter.class.isAssignableFrom(JwtAuthenticationTokenFilter.class));
    assertEqualsPlatformJar(TokenService.class, "twinkle-security");
    assertEqualsPlatformJar(JwtAuthenticationSupport.class, "twinkle-common");
  }

  @Test
  void securityFilterChainConfigIsNotRestControllerAdvice() {
    assertNotNull(SecurityConfig.class);
    assertNull(SecurityConfig.class.getAnnotation(RestControllerAdvice.class));
    assertEqualsPlatformJar(SecurityConfig.class, "twinkle-security");
  }

  @Test
  void frameworkAndProductCommonPomsDoNotDependOnStarterArtifacts() throws Exception {
    Path root = Path.of("").toAbsolutePath();
    Path frameworkPom = root.resolve("pom.xml");
    Path productCommonPom = root.resolve("../twinkle-common/pom.xml").normalize();
    assertTrue(Files.isRegularFile(frameworkPom), frameworkPom.toString());
    assertTrue(Files.isRegularFile(productCommonPom), productCommonPom.toString());
    String framework = Files.readString(frameworkPom);
    String residual = Files.readString(productCommonPom);
    assertFalse(framework.contains("<artifactId>twinkle-starter-autoconfigure</artifactId>"));
    assertFalse(framework.contains("<artifactId>twinkle-starter</artifactId>"));
    assertFalse(framework.contains("<artifactId>twinkle-starter-security</artifactId>"));
    assertFalse(framework.contains("<artifactId>twinkle-starter-mybatis</artifactId>"));
    assertFalse(framework.contains("<artifactId>twinkle-starter-datasource</artifactId>"));
    assertTrue(framework.contains("<artifactId>twinkle-security</artifactId>"));
    assertFalse(residual.contains("<artifactId>twinkle-starter-autoconfigure</artifactId>"));
    assertFalse(residual.contains("<artifactId>twinkle-starter</artifactId>"));
  }

  @Test
  void adminDeclaresExplicitMybatisStarterDependency() throws Exception {
    Path adminPom = Path.of("").toAbsolutePath().resolve("../twinkle-admin/pom.xml").normalize();
    assertTrue(Files.isRegularFile(adminPom), adminPom.toString());
    String admin = Files.readString(adminPom);
    assertTrue(admin.contains("<artifactId>twinkle-starter-mybatis</artifactId>"));
    assertTrue(admin.contains("<type>pom</type>"));
    assertTrue(admin.contains("<artifactId>twinkle-starter</artifactId>"));
    assertTrue(admin.contains("<artifactId>twinkle-starter-security</artifactId>"));
  }

  @Test
  void mapperScanStaysOnApplicationSideSource() throws Exception {
    Path mapperScan =
        Path.of("")
            .toAbsolutePath()
            .resolve(
                "../twinkle-admin/src/main/java/com/twinkle/config/TwinkleMapperScanConfiguration.java")
            .normalize();
    assertTrue(Files.isRegularFile(mapperScan), mapperScan.toString());
    String source =
        Files.readString(mapperScan).replaceAll("(?m)^\\s*\\*\\s?", " ").replaceAll("\\s+", " ");
    assertTrue(source.contains("@MapperScan(\"com.twinkle.**.mapper\")"));
    assertTrue(source.contains("not a starter default"));
    assertFalse(source.contains("twinkle-starter-autoconfigure"));
  }

  @Test
  void productNoLongerShipsLocalSecurityAssemblySources() throws Exception {
    Path root = Path.of("").toAbsolutePath();
    assertFalse(
        Files.isRegularFile(
            root.resolve("src/main/java/com/twinkle/framework/config/SecurityConfig.java")));
    assertFalse(
        Files.isRegularFile(
            root.resolve("src/main/java/com/twinkle/framework/web/service/TokenService.java")));
    assertFalse(
        Files.isRegularFile(
            root.resolve(
                "src/main/java/com/twinkle/framework/web/exception/GlobalExceptionHandler.java")));
    assertFalse(
        Files.isRegularFile(
            root.resolve(
                    "../twinkle-common/src/main/java/com/twinkle/common/core/domain/ExceptionApiResults.java")
                .normalize()));
    assertFalse(
        Files.isRegularFile(
            root.resolve(
                    "../twinkle-common/src/main/java/com/twinkle/common/security/JwtAuthenticationSupport.java")
                .normalize()));
  }

  private static void assertEqualsPlatformJar(Class<?> type, String artifactId) {
    String location = type.getProtectionDomain().getCodeSource().getLocation().toString();
    assertTrue(
        location.contains(artifactId),
        () -> type.getName() + " expected from " + artifactId + " but was " + location);
  }
}
