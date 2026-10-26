package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.generator.domain.GenTable;
import com.twinkle.generator.domain.GenTableColumn;
import com.twinkle.generator.util.VelocityInitializer;
import com.twinkle.generator.util.VelocityUtils;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;
import org.apache.velocity.app.Velocity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Bounded generated Java compilation, not a full derived-project or whole-generator certification. */
class GeneratorExcelTemplateContractTest {
  @TempDir Path output;

  /** @param name field name @param type Java type @param comment synthetic column metadata @return listed fixture column */
  private GenTableColumn column(String name,String type,String comment) {
    var c=new GenTableColumn();c.setColumnName(name);c.setJavaField(name);c.setJavaType(type);c.setColumnComment(comment);c.setIsList("1");c.setIsRequired("0");c.setIsPk("0");return c;
  }
  /** @return minimal synthetic table with String/Integer dictionaries and date columns */
  private GenTable table() {
    var table=new GenTable();table.setTableName("fixture_record");table.setClassName("FixtureRecord");table.setModuleName("fixture");table.setBusinessName("record");
    table.setPackageName("com.twinkle.fixture");table.setFunctionName("Synthetic fixture");table.setFunctionAuthor("synthetic-old-author");table.setTplCategory("crud");table.setIsWorkflow(0);table.setBizSign("FIXTURE");table.setOptions("{}");
    table.setColumns(List.of(column("code","String","代码 字典：fixture_dictionary"),column("number","Integer","数值 字典：fixture_dictionary"),column("day","LocalDate","日期"),column("time","LocalDateTime","时间")));return table;
  }
  /** @param table synthetic metadata @param resource actual shipped Velocity template @return rendered source */
  private String render(GenTable table,String resource){VelocityInitializer.initVelocity();var writer=new StringWriter();Velocity.getTemplate(resource,"UTF-8").merge(VelocityUtils.prepareContext(table),writer);return writer.toString();}
  /**
   * @param className generated public class name
   * @param source generated Java; only synthetic metadata is used
   * @throws Exception source/compiler I/O failure
   */
  private void compile(String className,String source) throws Exception {
    Path file=output.resolve(className+".java");Files.writeString(file,source);
    var compiler=ToolProvider.getSystemJavaCompiler();assertNotNull(compiler,"Tests must run on the configured JDK, not a JRE");
    var diagnostics=new DiagnosticCollector<JavaFileObject>();
    try(var files=compiler.getStandardFileManager(diagnostics,null,java.nio.charset.StandardCharsets.UTF_8)) {
      String classpath=System.getProperty("surefire.test.class.path",System.getProperty("java.class.path"));
      var options=List.of("--release","25","-encoding","UTF-8","-classpath",classpath,"-processor","lombok.launch.AnnotationProcessorHider$AnnotationProcessor","-d",output.toString());
      assertTrue(compiler.getTask(null,files,diagnostics,options,null,files.getJavaFileObjects(file)).call(),diagnostics.getDiagnostics().toString());
    }
  }

  /** Both import and export models compile with real Lombok and have annotation-only columns. */
  @Test void generatedExcelDtosCompileAndChooseTypedDictionaryConverters() throws Exception {
    for(var item:List.of(new String[]{"vm/java/domain/dto/importDTO.java.vm","FixtureRecordImportDTO"},new String[]{"vm/java/domain/vo/exportVO.java.vm","FixtureRecordExportVO"})) {
      String source=render(table(),item[0]);assertTrue(source.contains("@ExcelIgnoreUnannotated"));assertTrue(source.contains("converter = IntegerDictConverter.class"));assertTrue(source.contains("converter = DictConverter.class"));
      assertTrue(source.contains("@DateTimeFormat(\"yyyy-MM-dd\")"));assertTrue(source.contains("@DateTimeFormat(\"yyyy-MM-dd HH:mm:ss\")"));compile(item[1],source);
    }
  }

  /** The sub-domain Integer mapping must not use a String-only converter. */
  @Test void generatedSubDomainCompilesWithIntegerMapping() throws Exception {
    var parent=table();parent.setTplCategory("sub");var child=table();child.setClassName("FixtureChild");
    child.setColumns(List.of(column("state","Integer","状态（0正常 1停用）"),column("day","Date","日期")));
    parent.setSubTable(child);parent.setSubTableName("fixture_child");parent.setSubTableFkName("record_id");
    String source=render(parent,"vm/java/domain/sub-domain.java.vm");assertTrue(source.contains("converter = IntegerReadConverterExpConverter.class"));assertTrue(source.contains("@ExcelIgnoreUnannotated"));compile("FixtureChild",source);
  }

  /** The migrated helper throws IOException, so templates cannot declare only its narrower subtype. */
  @Test void exportControllersDeclareCorrectCheckedException() throws Exception {
    for(String template:List.of("vm/java/controller/applyController.java.vm","vm/java/controller/processController.java.vm")) {
      try(var stream=getClass().getClassLoader().getResourceAsStream(template)){assertNotNull(stream);String source=new String(stream.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(source.contains("throws IOException"));assertFalse(source.contains("UnsupportedEncodingException"));}
    }
  }
}
