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
 * Structure-first compile/module boundary checks (self-test; not official acceptance).
 *
 * <p>card:feat-platform-foundation-structure-first impl:cursor
 */
class StructureFirstBoundaryTest {

  @Test
  void exceptionAdviceIsAssemblyWhileBuildersAreOrdinaryTypes() {
    assertNotNull(GlobalExceptionHandler.class.getAnnotation(RestControllerAdvice.class));
    assertNull(ExceptionApiResults.class.getAnnotation(RestControllerAdvice.class));
  }

  @Test
  void jwtFilterDependsOnOrdinaryContractImplementedByTokenService() {
    assertTrue(JwtAuthenticationSupport.class.isInterface());
    assertTrue(JwtAuthenticationSupport.class.isAssignableFrom(TokenService.class));
    assertTrue(OncePerRequestFilter.class.isAssignableFrom(JwtAuthenticationTokenFilter.class));
  }

  @Test
  void securityFilterChainConfigIsNotRestControllerAdvice() {
    assertNotNull(SecurityConfig.class);
    assertNull(SecurityConfig.class.getAnnotation(RestControllerAdvice.class));
  }

  @Test
  void frameworkAndProductCommonPomsDoNotDependOnStarterArtifacts() throws Exception {
    Path root = Path.of("").toAbsolutePath();
    // Surefire cwd is the module basedir (twinkle-framework).
    Path frameworkPom = root.resolve("pom.xml");
    Path productCommonPom = root.resolve("../twinkle-common/pom.xml").normalize();
    assertTrue(Files.isRegularFile(frameworkPom), frameworkPom.toString());
    assertTrue(Files.isRegularFile(productCommonPom), productCommonPom.toString());
    String framework = Files.readString(frameworkPom);
    String residual = Files.readString(productCommonPom);
    assertFalse(framework.contains("twinkle-starter-autoconfigure"));
    assertFalse(framework.contains(">twinkle-starter<"));
    assertFalse(residual.contains("twinkle-starter-autoconfigure"));
    assertFalse(residual.contains(">twinkle-starter<"));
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
}
