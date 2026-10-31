package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.example.appservice.ExampleAppService;
import com.twinkle.example.appservice.ExampleQueryAppService;
import com.twinkle.example.domain.Example;
import com.twinkle.example.domain.ExampleApprovalStatus;
import com.twinkle.example.domain.dto.ExampleDTO;
import com.twinkle.example.domain.dto.ExampleQueryDTO;
import com.twinkle.example.service.ExampleService;
import com.twinkle.framework.aspectj.OperateLogAspect;
import com.twinkle.memo.appservice.MemoAppService;
import com.twinkle.memo.domain.Memo;
import com.twinkle.memo.domain.dto.MemoDTO;
import com.twinkle.memo.service.MemoService;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * Contract: sample modules mount OperateLog / SysCode / BizTabFetcher shells without rewriting
 * them.
 */
class SampleWiringContractTest {

  /**
   * Shell gap: aspect must return proceed() result so annotated business methods keep real returns.
   */
  @Test
  void operateLogAspectReturnsProceedResult() throws Exception {
    Method around =
        OperateLogAspect.class.getDeclaredMethod(
            "around", org.aspectj.lang.ProceedingJoinPoint.class, EnableOperateLog.class);
    assertEquals(Object.class, around.getReturnType());
  }

  /** Memo / Example write paths mount EnableOperateLog on create/update/delete(/submit). */
  @Test
  void sampleWritePathsMountEnableOperateLog() throws Exception {
    assertMounted(MemoService.class, "create", BusinessType.INSERT, Memo.class);
    assertMounted(MemoAppService.class, "update", BusinessType.UPDATE, Long.class, MemoDTO.class);
    assertMounted(MemoAppService.class, "remove", BusinessType.DELETE, Long.class);

    assertMounted(ExampleService.class, "create", BusinessType.INSERT, Example.class);
    assertMounted(
        ExampleAppService.class, "update", BusinessType.UPDATE, Long.class, ExampleDTO.class);
    assertMounted(ExampleAppService.class, "submit", BusinessType.UPDATE, Long.class);
    assertMounted(ExampleAppService.class, "delete", BusinessType.DELETE, Long.class);
  }

  /** SysCode rule key remains on supplier create; BizTabFetcher status enums exist. */
  @Test
  void sysCodeAndBizTabSurfacesPresent() throws Exception {
    assertEquals("draft", ExampleApprovalStatus.DRAFT.getCode());
    assertEquals("in_review", ExampleApprovalStatus.IN_REVIEW.getCode());

    Method supplierCounts =
        ExampleQueryAppService.class.getDeclaredMethod("counts", ExampleQueryDTO.class);
    assertNotNull(supplierCounts);

    Path repo = resolveRepoRoot();
    String supplierSrc =
        Files.readString(
            repo.resolve(
                "twinkle-biz/src/main/java/com/twinkle/example/appservice/ExampleQueryAppService.java"));
    assertTrue(supplierSrc.contains("BizTabFetcher.fetchTabsWithStatusEnum"));
    String writeSrc =
        Files.readString(
            repo.resolve(
                "twinkle-biz/src/main/java/com/twinkle/example/appservice/ExampleAppService.java"));
    assertTrue(writeSrc.contains("codes.generate(\"example\")"));
  }

  private static Path resolveRepoRoot() {
    Path cwd = Path.of("").toAbsolutePath();
    if (cwd.getFileName() != null && "twinkle-admin".equals(cwd.getFileName().toString())) {
      return cwd.getParent();
    }
    if (Files.isDirectory(cwd.resolve("twinkle-biz"))) {
      return cwd;
    }
    Path parent = cwd.getParent();
    if (parent != null && Files.isDirectory(parent.resolve("twinkle-biz"))) {
      return parent;
    }
    fail("Cannot locate twinkle repo root from " + cwd);
    return cwd;
  }

  private static void assertMounted(
      Class<?> type, String name, BusinessType expected, Class<?>... args) throws Exception {
    Method method = type.getDeclaredMethod(name, args);
    EnableOperateLog ann = method.getAnnotation(EnableOperateLog.class);
    assertNotNull(ann, type.getSimpleName() + "#" + name + " missing @EnableOperateLog");
    assertEquals(expected, ann.operateType());
  }
}
