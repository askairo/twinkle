package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.demo.appservice.ApplicationAppService;
import com.twinkle.demo.controller.ApplicationController;
import com.twinkle.demo.domain.ApplicationStatus;
import com.twinkle.demo.service.ApplicationService;
import com.twinkle.framework.aspectj.OperateLogAspect;
import com.twinkle.memo.appservice.MemoAppService;
import com.twinkle.memo.domain.Memo;
import com.twinkle.memo.domain.dto.MemoDTO;
import com.twinkle.memo.service.MemoService;
import com.twinkle.supplier.appservice.SupplierAppService;
import com.twinkle.supplier.domain.Supplier;
import com.twinkle.supplier.domain.SupplierApprovalStatus;
import com.twinkle.supplier.domain.dto.SupplierDTO;
import com.twinkle.supplier.domain.dto.SupplierQueryDTO;
import com.twinkle.supplier.service.SupplierService;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * Contract: sample modules mount OperateLog / SysCode / BizTabFetcher shells without rewriting them.
 */
class SampleWiringContractTest {

  /** Shell gap: aspect must return proceed() result so annotated business methods keep real returns. */
  @Test
  void operateLogAspectReturnsProceedResult() throws Exception {
    Method around =
        OperateLogAspect.class.getDeclaredMethod(
            "around",
            org.aspectj.lang.ProceedingJoinPoint.class,
            EnableOperateLog.class);
    assertEquals(Object.class, around.getReturnType());
  }

  /** Memo / Application / Supplier write paths mount EnableOperateLog on create/update/delete(/submit). */
  @Test
  void sampleWritePathsMountEnableOperateLog() throws Exception {
    assertMounted(MemoService.class, "create", BusinessType.INSERT, Memo.class);
    assertMounted(MemoAppService.class, "update", BusinessType.UPDATE, Long.class, MemoDTO.class);
    assertMounted(MemoAppService.class, "remove", BusinessType.DELETE, Long.class);

    assertMounted(ApplicationService.class, "create", BusinessType.INSERT, com.twinkle.demo.domain.Application.class);
    assertMounted(ApplicationAppService.class, "update", BusinessType.UPDATE, Long.class, com.twinkle.demo.domain.dto.ApplicationDTO.class);
    assertMounted(ApplicationAppService.class, "delete", BusinessType.DELETE, Long.class);
    assertMounted(ApplicationAppService.class, "submit", BusinessType.UPDATE, Long.class);

    assertMounted(SupplierService.class, "create", BusinessType.INSERT, Supplier.class);
    assertMounted(SupplierAppService.class, "update", BusinessType.UPDATE, Long.class, SupplierDTO.class);
    assertMounted(SupplierAppService.class, "submit", BusinessType.UPDATE, Long.class);
    assertMounted(SupplierAppService.class, "delete", BusinessType.DELETE, Long.class);
  }

  /** SysCode rule key remains on supplier create; BizTabFetcher status enums + Application /tabs exist. */
  @Test
  void sysCodeAndBizTabSurfacesPresent() throws Exception {
    assertEquals("draft", SupplierApprovalStatus.DRAFT.getCode());
    assertEquals("draft", ApplicationStatus.DRAFT.getCode());
    assertTrue(ApplicationStatus.codes().contains("invalid"));

    Method tabs = ApplicationController.class.getDeclaredMethod("tabs", java.util.List.class, String.class);
    assertNotNull(tabs);
    Method appCounts = ApplicationAppService.class.getDeclaredMethod("counts", java.util.List.class, String.class);
    assertNotNull(appCounts);
    Method supplierCounts = SupplierAppService.class.getDeclaredMethod("counts", SupplierQueryDTO.class);
    assertNotNull(supplierCounts);

    Path repo = resolveRepoRoot();
    String supplierSrc =
        Files.readString(repo.resolve("twinkle-biz/src/main/java/com/twinkle/supplier/appservice/SupplierAppService.java"));
    assertTrue(supplierSrc.contains("BizTabFetcher.fetchTabsWithStatusEnumQuery"));
    assertTrue(supplierSrc.contains("codes.generate(\"supplier\")"));
    String applicationSrc =
        Files.readString(repo.resolve("twinkle-biz/src/main/java/com/twinkle/demo/appservice/ApplicationAppService.java"));
    assertTrue(applicationSrc.contains("BizTabFetcher.fetchTabsWithStatusEnumQuery"));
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

  private static void assertMounted(Class<?> type, String name, BusinessType expected, Class<?>... args)
      throws Exception {
    Method method = type.getDeclaredMethod(name, args);
    EnableOperateLog ann = method.getAnnotation(EnableOperateLog.class);
    assertNotNull(ann, type.getSimpleName() + "#" + name + " missing @EnableOperateLog");
    assertEquals(expected, ann.operateType());
  }
}
