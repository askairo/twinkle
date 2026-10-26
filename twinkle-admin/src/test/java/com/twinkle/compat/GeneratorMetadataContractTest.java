package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.common.utils.DateUtils;
import com.twinkle.generator.config.GenConfig;
import com.twinkle.generator.domain.GenTable;
import com.twinkle.generator.util.VelocityInitializer;
import com.twinkle.generator.util.VelocityUtils;
import java.io.StringWriter;
import java.util.List;
import org.apache.velocity.app.Velocity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Generated maintenance headers use project identity, never workstation or old table identity. */
class GeneratorMetadataContractTest {
  private String previousAuthor;

  /** Isolate the generator's static author configuration without starting Spring or Git. */
  @BeforeEach void configureAuthor() { previousAuthor = GenConfig.author; new GenConfig().setAuthor("twinkle"); }

  /** Restore static project configuration after the fixture. */
  @AfterEach void restoreAuthor() { GenConfig.author = previousAuthor; }

  /** @return minimal in-memory table with deliberately stale metadata, not database data */
  private GenTable table() {
    var table = new GenTable(); table.setTableName("fixture_record"); table.setTableComment("Synthetic fixture");
    table.setClassName("FixtureRecord"); table.setModuleName("fixture"); table.setBusinessName("record");
    table.setPackageName("com.twinkle.fixture"); table.setFunctionName("Synthetic fixture");
    table.setFunctionAuthor("synthetic-old-author"); table.setTplCategory("crud"); table.setIsWorkflow(0);
    table.setBizSign("FIXTURE"); table.setColumns(List.of()); table.setOptions("{}"); return table;
  }

  /** A historical table author cannot replace the configured project maintenance author. */
  @Test
  void contextUsesProjectAuthorAndGenerationDate() {
    var source = table(); var context = VelocityUtils.prepareContext(source);
    assertEquals("twinkle", context.get("author")); assertEquals(DateUtils.getDate(), context.get("datetime"));
    assertEquals("synthetic-old-author", source.getFunctionAuthor(), "Do not rewrite persisted metadata as a side effect");
  }

  /** The template keeps a dynamic date binding rather than freezing the normalization day. */
  @Test
  void renderedHeaderUsesConfiguredAuthorAndSuppliedGenerationDay() {
    var context = VelocityUtils.prepareContext(table()); context.put("datetime", "2031-02-03");
    VelocityInitializer.initVelocity(); var writer = new StringWriter();
    Velocity.getTemplate("vm/java/domain/domain.java.vm", "UTF-8").merge(context, writer);
    String code = writer.toString();
    assertTrue(code.contains("@author twinkle")); assertTrue(code.contains("创建日期: 2031-02-03"));
    assertFalse(code.contains("synthetic-old-author"));
  }

  /** Empty configuration has a stable default; explicit configuration no longer invokes Git. */
  @Test
  void authorConfigurationNeverProbesGitIdentity() {
    var config = new GenConfig(); config.setAuthor("   "); assertEquals("twinkle", GenConfig.getAuthor());
    config.setAuthor(" project-maintainer "); assertEquals("project-maintainer", GenConfig.getAuthor());
    assertThrows(NoSuchMethodException.class, () -> GenConfig.class.getDeclaredMethod("getGitUserName"));
  }
}
