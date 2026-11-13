package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.common.enums.BusinessType;
import com.twinkle.config.TwinkleOpenApiGroups;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 退役能力在全新编译classpath上必须真正缺失，不启动Spring或数据库。
 *
 * <p>Regression rationale (Phase 2 lean platform consume): real {@code twinkle-starter}
 * packaging=pom only folds HTTP auto-configuration. It does <strong>not</strong> ship {@code
 * com.twinkle.platform.starter.doc.TwinkleSpringdocAutoConfiguration}. The retired empty generator
 * Swagger group must therefore be asserted against the product-owned OpenAPI group registrar
 * ({@link TwinkleOpenApiGroups}), not a compile-time import of a platform doc type that lean
 * platform never publishes. If a fat in-repo assembly copy of the starter doc class happens to be
 * present (stand-in only), it must still lack {@code generatorGroup}.
 */
class CodeGenerationRetirementTest {
  /** 生成API、元数据、Velocity及只供旧模板使用的可空流程查询不留运行壳。 */
  @Test
  void retiredClassesAreNotLoadable() {
    for (String name :
        List.of(
            "com.twinkle.generator.controller.GenController",
            "com.twinkle.generator.domain.GenTable",
            "com.twinkle.common.constant.GenConstants",
            "org.apache.velocity.app.Velocity",
            "com.twinkle.activiti.appservice.WorkflowLookupAppService")) {
      assertThrows(
          ClassNotFoundException.class,
          () -> Class.forName(name, false, getClass().getClassLoader()),
          name);
    }
  }

  /** 模板和生成配置不再随admin资源打包，Swagger不再注册空分组。 */
  @Test
  void retiredResourcesAndDocumentationGroupAreAbsent() {
    for (String name :
        List.of(
            "generator.yml",
            "vm/java/domain/domain.java.vm",
            "vm/java/controller/controller.java.vm",
            "vm/vue/v3/index.vue.vm",
            "mapper/generator/GenTableMapper.xml")) {
      assertNull(getClass().getClassLoader().getResource(name), name);
    }
    assertThrows(
        ClassNotFoundException.class,
        () ->
            Class.forName(
                "com.twinkle.common.config.SwaggerConfig", false, getClass().getClassLoader()));
    // Product-owned OpenAPI groups: no retired empty generator group method.
    assertThrows(
        NoSuchMethodException.class,
        () -> TwinkleOpenApiGroups.class.getDeclaredMethod("generatorGroup"));
    // Lean platform has no starter.doc package. Fat stand-in may still load the class; either way
    // generatorGroup must stay retired (absent type, or present type without that method).
    assertStarterDocHasNoGeneratorGroup();
  }

  /**
   * Asserts retired {@code generatorGroup} against optional fat starter.doc assembly without a
   * compile-time dependency on lean-platform-absent types.
   */
  private static void assertStarterDocHasNoGeneratorGroup() {
    final String starterDoc = "com.twinkle.platform.starter.doc.TwinkleSpringdocAutoConfiguration";
    try {
      Class<?> springdoc =
          Class.forName(starterDoc, false, CodeGenerationRetirementTest.class.getClassLoader());
      assertThrows(
          NoSuchMethodException.class,
          () -> springdoc.getDeclaredMethod("generatorGroup"),
          starterDoc);
    } catch (ClassNotFoundException leanPlatformOk) {
      // Expected against real platform tip: aggregate starter does not ship starter.doc.
    }
  }

  /** 删除能力不应让清空/审批等现存操作日志的数字类型发生位移。 */
  @Test
  void auditOperationNumbersDoNotShift() {
    assertEquals(8, BusinessType.RESERVED_8.ordinal());
    assertEquals(9, BusinessType.CLEAN.ordinal());
    assertEquals(11, BusinessType.APPROVE.ordinal());
    assertEquals("历史操作", BusinessType.getInfoByOrdinal(8));
    assertEquals("清空数据", BusinessType.getInfoByOrdinal(9));
    assertThrows(IllegalArgumentException.class, () -> BusinessType.valueOf("GENCODE"));
  }
}
