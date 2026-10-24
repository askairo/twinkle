package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.twinkle.common.annotation.Sensitive;
import com.twinkle.common.annotation.field.JsonFieldPermission;
import com.twinkle.common.annotation.field.OwnerUser;
import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.core.redis.RedisCache;
import com.twinkle.common.enums.DesensitizedType;
import com.twinkle.demo.appservice.ApplicationAppService;
import com.twinkle.demo.domain.dto.ApplicationDTO;
import com.twinkle.system.service.ISysUserService;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RuntimeService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.json.JsonMapper;

/** Explicit opt-in real-MySQL integration tests. Never run against the main workspace schema. */
@SpringBootTest(properties = {"spring.profiles.active=scaffold", "twinkle.bootstrap.enabled=true"})
@AutoConfigureMockMvc
@ContextConfiguration(initializers = Boot4CompatibilityIT.IsolationGuard.class)
@Import(Boot4CompatibilityIT.ProbeConfiguration.class)
class Boot4CompatibilityIT {
  @Autowired MockMvc mvc;
  @Autowired JsonMapper json;
  @Autowired JdbcTemplate jdbc;
  @Autowired PlatformTransactionManager transactions;
  @Autowired ApplicationAppService applications;
  @Autowired com.twinkle.activiti.appservice.IProcessAppService processes;
  @Autowired RuntimeService runtime;
  @Autowired HistoryService history;
  @Autowired ISysUserService users;
  @Autowired RedisCache redis;
  @Autowired org.springframework.cache.CacheManager caches;
  @Value("${TWINKLE_MYSQL_DATABASE}") String schema;
  @Value("${twinkle.bootstrap.username}") String administrator;

  /** Do not allow a manually invoked test to touch the user's normal schema. */
  private void requireIsolation() {
    assertTrue(schema.startsWith("twinkle_boot4_verify_"), "Integration test requires its dedicated schema");
  }

  /** Clear thread-local authentication and only this fixture's cache entry. */
  @AfterEach
  void cleanup() {
    SecurityContextHolder.clearContext();
    if (schema.startsWith("twinkle_boot4_verify_")) {
      redis.deleteObject(CacheConstants.SYS_CONFIG_KEY + CacheConstants.MASK);
      var engineCache = caches.getCache("processExtensionsById");
      if (engineCache != null) engineCache.evict("spike-null-fixture");
      caches.getCache("deploymentResourcesById::reader:spike-text-fixture").evict("shared-fixture");
      caches.getCache("deploymentResourcesById::reader:spike-model-fixture").evict("shared-fixture");
      caches.getCache("spike-denied-type-fixture").evict("fixture");
    }
  }

  /** Exercise actual application services and engine history in one real database transaction. */
  @Test
  void applicationAndEngineRollbackTogetherOnRealMysql() {
    requireIsolation();
    SysUser admin = users.selectUserById(1L);
    LoginUser login = new LoginUser(1L, admin.getDeptId(), admin, Set.of("*:*:*"), List.of());
    SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(login, null, List.of()));
    long processCount = runtime.createProcessInstanceQuery().count();
    long historicCount = jdbc.queryForObject("SELECT COUNT(*) FROM ACT_HI_PROCINST", Long.class);
    AtomicReference<Long> created = new AtomicReference<>();
    RuntimeException failure = assertThrows(RuntimeException.class, () -> new TransactionTemplate(transactions).execute(status -> {
      ApplicationDTO dto = new ApplicationDTO();
      dto.setTitle("spike-rollback-fixture"); dto.setContent("synthetic transaction fixture");
      dto.setReviewer(administrator); dto.setApprover(administrator); dto.setSkipReview(false);
      Long id = applications.create(dto); created.set(id);
      applications.submit(id);
      assertEquals(processCount + 1, runtime.createProcessInstanceQuery().count());
      assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM biz_application WHERE id=?", Integer.class, id));
      throw new IllegalStateException("forced fixture rollback");
    }));
    assertEquals("forced fixture rollback", failure.getMessage(), () -> {
      java.io.StringWriter trace = new java.io.StringWriter();
      failure.printStackTrace(new java.io.PrintWriter(trace));
      return trace.toString();
    });
    assertNotNull(created.get());
    assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM biz_application WHERE id=?", Integer.class, created.get()));
    assertEquals(processCount, runtime.createProcessInstanceQuery().count());
    assertEquals(historicCount, jdbc.queryForObject("SELECT COUNT(*) FROM ACT_HI_PROCINST", Long.class));
  }

  /** Preserve dictionary-driven role assignment at start and refresh it before entering the next node; rollback every fixture row. */
  @Test
  void dictionaryRoleVariablesAssignTasksAndRefreshAtTransition() {
    requireIsolation();
    SysUser admin = users.selectUserById(1L);
    LoginUser login = new LoginUser(1L, admin.getDeptId(), admin, Set.of("*:*:*"), List.of());
    SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(login, null, List.of()));
    String dictType = com.twinkle.activiti.constants.ProcessConstants.DICT_TYPE_WORKFLOW_ROLE;
    String cacheKey = CacheConstants.SYS_DICT_KEY + dictType;
    Object previous = redis.getCacheObject(cacheKey);
    try {
      new TransactionTemplate(transactions).execute(status -> {
        var first = new com.twinkle.common.core.domain.entity.SysDictData(); first.setDictLabel("probeReviewRole"); first.setDictValue(administrator);
        var last = new com.twinkle.common.core.domain.entity.SysDictData(); last.setDictLabel("probeFinalRole"); last.setDictValue("not-active-yet");
        com.twinkle.common.utils.DictUtils.setDictCache(dictType, List.of(first, last));
        String key = "twinkleRoleProbe" + System.nanoTime();
        String applicantNode = com.twinkle.activiti.constants.ProcessConstants.TASK_APPLY_NODE;
        String xml = "<definitions xmlns=\"http://www.omg.org/spec/BPMN/20100524/MODEL\" xmlns:activiti=\"http://activiti.org/bpmn\" targetNamespace=\"urn:twinkle:role-probe\"><process id=\"" + key + "\" isExecutable=\"true\"><startEvent id=\"start\"/><userTask id=\"" + applicantNode + "\" name=\"Translated display name\" activiti:assignee=\"${applicant}\" activiti:formKey=\"1\"/><userTask id=\"task_review\" activiti:assignee=\"${probeReviewRole}\" activiti:formKey=\"2\"/><userTask id=\"task_approval\" activiti:assignee=\"${probeFinalRole}\" activiti:formKey=\"3\"/><endEvent id=\"end\"/><sequenceFlow id=\"a\" sourceRef=\"start\" targetRef=\"" + applicantNode + "\"/><sequenceFlow id=\"b\" sourceRef=\"" + applicantNode + "\" targetRef=\"task_review\"/><sequenceFlow id=\"c\" sourceRef=\"task_review\" targetRef=\"task_approval\"/><sequenceFlow id=\"d\" sourceRef=\"task_approval\" targetRef=\"end\"/></process></definitions>";
        var engine = org.activiti.engine.ProcessEngines.getDefaultProcessEngine();
        engine.getRepositoryService().createDeployment().addString(key + ".bpmn20.xml", xml).deploy();
        ApplicationDTO dto = new ApplicationDTO(); dto.setTitle("dictionary-role-fixture"); dto.setReviewer(administrator); dto.setApprover(administrator);
        Long id = applications.create(dto);
        String instance = processes.submit(com.twinkle.activiti.domain.dto.StartWorkflowDTO.builder()
            .bizModel("biz_application").bizId(id).processDefinitionKey(key)
            .variables(java.util.Map.of("applicant", administrator, "task_review_mode", "single", "task_approval_mode", "single")).build());
        var current = engine.getTaskService().createTaskQuery().processInstanceId(instance).singleResult();
        assertEquals("task_review", current.getTaskDefinitionKey());
        assertEquals(administrator, current.getAssignee());
        last.setDictValue(administrator);
        com.twinkle.common.utils.DictUtils.setDictCache(dictType, List.of(first, last));
        var vote = new com.twinkle.activiti.domain.dto.ApprovalInfo2DTO(); vote.setBizModel("biz_application"); vote.setBizId(id); vote.setState(1); vote.setTaskId(current.getId());
        processes.approval(vote);
        current = engine.getTaskService().createTaskQuery().processInstanceId(instance).singleResult();
        assertEquals("task_approval", current.getTaskDefinitionKey());
        assertEquals(administrator, current.getAssignee());
        assertEquals(administrator, runtime.getVariable(instance, "probeFinalRole"));
        vote.setTaskId(current.getId()); processes.approval(vote);
        assertNull(runtime.createProcessInstanceQuery().processInstanceId(instance).singleResult());
        status.setRollbackOnly(); return null;
      });
    } finally {
      if (previous == null) redis.deleteObject(cacheKey); else redis.setCacheObject(cacheKey, previous);
    }
  }

  /** Only the engine's Optional.empty cache may accept null; business caches must still reject it. */
  @Test
  void engineNullableCacheDoesNotRelaxBusinessCachePolicy() {
    requireIsolation();
    var engineCache = caches.getCache("processExtensionsById");
    assertNotNull(engineCache);
    engineCache.put("spike-null-fixture", null);
    assertNotNull(engineCache.get("spike-null-fixture"));
    assertNull(engineCache.get("spike-null-fixture").get());
    var businessCache = caches.getCache("spike-business-null-fixture");
    assertNotNull(businessCache);
    assertThrows(IllegalArgumentException.class, () -> businessCache.put("fixture", null));
  }

  /** Typed model and XML text must retain their types after actual Redis/Jackson3 serialization. */
  @Test
  void typedResourceValuesRoundTripThroughRealRedisWithoutCollision() {
    requireIsolation();
    var textCache = caches.getCache("deploymentResourcesById::reader:spike-text-fixture");
    var modelCache = caches.getCache("deploymentResourcesById::reader:spike-model-fixture");
    var model = new org.activiti.spring.process.model.ProcessExtensionModel(); model.setId("fixture-model");
    textCache.put("shared-fixture", List.of("synthetic XML"));
    modelCache.put("shared-fixture", List.of(model));
    assertEquals("synthetic XML", ((List<?>) textCache.get("shared-fixture").get()).getFirst());
    var decoded = assertInstanceOf(org.activiti.spring.process.model.ProcessExtensionModel.class,
        ((List<?>) modelCache.get("shared-fixture").get()).getFirst());
    assertEquals("fixture-model", decoded.getId());
  }

  /** Cache type restoration must not enable arbitrary class deserialization. */
  @Test
  void untrustedCacheTypesAreRejected() {
    requireIsolation();
    var cache = caches.getCache("spike-denied-type-fixture");
    cache.put("fixture", new java.io.File("synthetic-nonexistent-file"));
    assertThrows(org.springframework.data.redis.serializer.SerializationException.class,
        () -> cache.get("fixture"));
  }

  /** Real V7 SQL must change only legacy JSON class metadata, never payloads or other types. */
  @Test
  void historicJsonMetadataMigrationIsScopedAndRepeatable() throws Exception {
    requireIsolation();
    // Connection-local temporary tables shadow only this fixture's names, never real engine history.
    try (var connection = jdbc.getDataSource().getConnection(); var statements = connection.createStatement()) {
      try {
        for (String table : List.of("ACT_HI_VARINST", "ACT_HI_DETAIL")) {
          statements.execute("CREATE TEMPORARY TABLE " + table
              + " (ID_ INT PRIMARY KEY, VAR_TYPE_ VARCHAR(100), TEXT2_ VARCHAR(4000), TEXT_ LONGTEXT, BYTEARRAY_ID_ VARCHAR(64))");
          try (var insert = connection.prepareStatement("INSERT INTO " + table + " VALUES (?,?,?,?,?)")) {
            String[][] rows = {
                {"json", "com.fasterxml.jackson.databind.node.ObjectNode", "{\"message\":\"com.fasterxml.jackson.literal\"}"},
                {"longJson", "com.fasterxml.jackson.databind.node.ArrayNode", "[1,2]"},
                {"json", "tools.jackson.databind.node.ObjectNode", "{\"already\":true}"},
                {"string", "com.fasterxml.jackson.notMetadata", "com.fasterxml.jackson.literal"},
                {"json", "example.CustomType", "{\"unchanged\":true}"},
                {"json", null, "null"}
            };
            for (int index = 0; index < rows.length; index++) {
              insert.setInt(1, index + 1); insert.setString(2, rows[index][0]);
              insert.setString(3, rows[index][1]); insert.setString(4, rows[index][2]);
              insert.setString(5, "fixture-blob-reference"); insert.executeUpdate();
            }
          }
        }
        var fixtureJdbc = new org.springframework.jdbc.core.JdbcTemplate(
            new org.springframework.jdbc.datasource.SingleConnectionDataSource(connection, true));
        var migration = new org.springframework.core.io.ClassPathResource(
            "db/migration/V7__isolated_activiti_historic_json_metadata.sql");
        var original = fixtureJdbc.queryForList("SELECT ID_,TEXT_,BYTEARRAY_ID_ FROM ACT_HI_VARINST ORDER BY ID_");
        org.springframework.jdbc.datasource.init.ScriptUtils.executeSqlScript(connection, migration);
        for (String table : List.of("ACT_HI_VARINST", "ACT_HI_DETAIL")) {
          var values = fixtureJdbc.queryForList("SELECT TEXT2_ FROM " + table + " ORDER BY ID_");
          assertEquals("tools.jackson.databind.node.ObjectNode", values.get(0).get("TEXT2_"));
          assertEquals("tools.jackson.databind.node.ArrayNode", values.get(1).get("TEXT2_"));
          assertEquals("tools.jackson.databind.node.ObjectNode", values.get(2).get("TEXT2_"));
          assertEquals("com.fasterxml.jackson.notMetadata", values.get(3).get("TEXT2_"));
          assertEquals("example.CustomType", values.get(4).get("TEXT2_"));
          assertNull(values.get(5).get("TEXT2_"));
          assertEquals(original, fixtureJdbc.queryForList("SELECT ID_,TEXT_,BYTEARRAY_ID_ FROM " + table + " ORDER BY ID_"));
          org.springframework.jdbc.datasource.init.ScriptUtils.executeSqlScript(connection, migration);
          assertEquals(values, fixtureJdbc.queryForList("SELECT TEXT2_ FROM " + table + " ORDER BY ID_"));
        }
      } finally {
        statements.execute("DROP TEMPORARY TABLE IF EXISTS ACT_HI_DETAIL");
        statements.execute("DROP TEMPORARY TABLE IF EXISTS ACT_HI_VARINST");
      }
    }
  }

  /** Keep the engine's real historic-query compatibility gate independent; never replace its SQL. */
  @Test
  void historicProcessQuerySupportsActualDatabaseDialect() {
    requireIsolation();
    assertDoesNotThrow(() -> history.createHistoricProcessInstanceQuery().count());
  }

  /** Real MVC/security/Jackson3 chain must deny unauthenticated/unprivileged callers and mask other-owner values. */
  @Test
  void actualMvcUsesJackson3AndPreservesNegativePermissionBoundaries() throws Exception {
    requireIsolation();
    redis.setCacheObject(CacheConstants.SYS_CONFIG_KEY + CacheConstants.MASK, "***");
    var anonymous = mvc.perform(get("/__spike__/json")).andReturn().getResponse();
    assertTrue(anonymous.getStatus() == 401 || json.readTree(anonymous.getContentAsString()).path("code").asInt() == 401);
    var denied = mvc.perform(get("/__spike__/json").with(authentication(auth(false)))).andReturn().getResponse();
    assertTrue(denied.getStatus() == 403 || json.readTree(denied.getContentAsString()).path("code").asInt() == 403);
    assertFalse(denied.getContentAsString().contains("fixture-amount"));
    var allowed = mvc.perform(get("/__spike__/json").with(authentication(auth(true)))).andReturn().getResponse();
    assertEquals(200, allowed.getStatus());
    var body = json.readTree(allowed.getContentAsString());
    assertEquals("138****8000", body.path("phone").asString());
    assertEquals("***", body.path("amount").asString());
    assertFalse(allowed.getContentAsString().contains("password"));
    assertFalse(allowed.getContentAsString().contains("fixture-amount"));
  }

  /** Create a synthetic non-admin principal, never another real user's session. */
  private UsernamePasswordAuthenticationToken auth(boolean canRead) {
    SysUser user = new SysUser(); user.setUserId(2L); user.setUserName("spike-user");
    user.setNickName("spike-user"); user.setColumnPermissions(Set.of());
    var authorities = canRead ? List.of(new SimpleGrantedAuthority("spike:read")) : List.<SimpleGrantedAuthority>of();
    LoginUser login = new LoginUser(2L, 1L, user, Set.of(), authorities);
    return new UsernamePasswordAuthenticationToken(login, null, authorities);
  }

  /** Refuse unsafe targets before refresh, Flyway or any application runner can write. */
  public static class IsolationGuard implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    /** @param context unrefreshed test context whose environment must target only the spike */
    @Override public void initialize(ConfigurableApplicationContext context) {
      var env = context.getEnvironment();
      String db = env.getProperty("TWINKLE_MYSQL_DATABASE", "");
      String mysqlPort = env.getProperty("TWINKLE_MYSQL_PORT", "");
      String redisPort = env.getProperty("TWINKLE_REDIS_PORT", "");
      String storage = env.getProperty("TWINKLE_MINIO_ENDPOINT", "");
      if (!Set.of("127.0.0.1", "localhost").contains(env.getProperty("TWINKLE_MYSQL_HOST", ""))
          || !Set.of("127.0.0.1", "localhost").contains(env.getProperty("TWINKLE_REDIS_HOST", ""))
          || !db.startsWith("twinkle_boot4_verify_") || !"13384".equals(mysqlPort) || !"17379".equals(redisPort)
          || !"http://127.0.0.1:19100".equals(storage)) {
        throw new IllegalStateException("Refusing non-isolated targets before application initialization");
      }
    }
  }

  @TestConfiguration(proxyBeanMethods = false)
  @Import(ProbeController.class)
  static class ProbeConfiguration {}

  /** Imported only by this integration test; not packaged into the runtime application. */
  @TestComponent
  @RestController
  static class ProbeController {
    /** @return synthetic response exercising real migrated serializers */
    @GetMapping("/__spike__/json")
    @PreAuthorize("hasAuthority('spike:read')")
    public Fixture fixture() { return new Fixture(); }
  }

  static class Fixture {
    @OwnerUser public Long owner = 3L;
    @Sensitive(desensitizedType = DesensitizedType.PHONE) public String phone = "13800138000";
    @JsonFieldPermission("spike:amount") public String amount = "fixture-amount";
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) public String password = "synthetic-not-a-password";
  }
}
