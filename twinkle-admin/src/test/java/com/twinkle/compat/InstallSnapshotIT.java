package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** 显式真实MySQL安装契约测试，不启动Spring；仅允许本任务自建临时mysqld。历史 B/V 升级链已收口；只验 tip 空库一次安装与人工 baseline。 */
class InstallSnapshotIT {
  private static final String CURRENT_SNAPSHOT = "db/install/B29__twinkle_install.sql";
  private static final String PREFIX =
      "twinkle_install_verify_" + Long.toUnsignedString(System.nanoTime()) + "_";
  private static String baseUrl;
  private static String username;
  private static String password;
  @TempDir Path temporary;

  /** 在任何建库前核对显式授权、回环端点、实际版本及独占datadir，拒绝共享开发库。 */
  @BeforeAll
  static void requireOwnedMysql() throws Exception {
    assertEquals(
        "owned-mysql97",
        System.getenv("TWINKLE_INSTALL_SNAPSHOT_OPT_IN"),
        "Explicit owned MySQL fixture required");
    baseUrl = required("TWINKLE_INSTALL_SNAPSHOT_JDBC");
    username = required("TWINKLE_INSTALL_SNAPSHOT_USER");
    password = System.getenv("TWINKLE_INSTALL_SNAPSHOT_PASSWORD");
    assertNotNull(password, "Fixture password must be explicitly provided, even when empty");
    var uri = URI.create(baseUrl.substring("jdbc:".length()));
    assertEquals("mysql", uri.getScheme());
    assertEquals("127.0.0.1", uri.getHost());
    assertTrue(uri.getPort() > 0);
    assertFalse(List.of(3306, 13306, 13384).contains(uri.getPort()));
    assertNull(uri.getUserInfo());
    assertNull(uri.getRawQuery());
    assertNull(uri.getFragment());
    assertTrue(uri.getPath().isEmpty());
    var expected = Path.of(required("TWINKLE_INSTALL_SNAPSHOT_DATADIR")).toRealPath();
    assertTrue(
        expected
            .toString()
            .replace('\\', '/')
            .contains("/.twinkle/install-snapshot-verify/mysql-"));
    try (var connection = connection("");
        var statement = connection.createStatement();
        var row = statement.executeQuery("SELECT VERSION(), @@datadir, @@port")) {
      assertTrue(row.next());
      assertTrue(row.getString(1).startsWith("9.7."));
      assertEquals(expected, Path.of(row.getString(2)).toRealPath());
      assertEquals(uri.getPort(), row.getInt(3));
    }
  }

  /**
   * @param name 显式验证环境变量名 @return 非空值，不在错误中输出配置内容
   */
  private static String required(String name) {
    var value = System.getenv(name);
    assertNotNull(value, name + " is required");
    assertFalse(value.isBlank());
    return value;
  }

  /**
   * @param schema 本测试生成的schema或服务器连接用空串 @return 调用者关闭的连接
   */
  private static Connection connection(String schema) throws Exception {
    return DriverManager.getConnection(
        baseUrl + "/" + schema + "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC",
        username,
        password);
  }

  /**
   * @param suffix 固定用例后缀 @return 新建的唯一隔离schema，不接管或清空已有库
   */
  private String schema(String suffix) throws Exception {
    String name = PREFIX + suffix;
    assertTrue(name.matches("twinkle_install_verify_[a-z0-9_]+"));
    try (var connection = connection("");
        var statement = connection.createStatement()) {
      statement.execute(
          "CREATE DATABASE `" + name + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
    }
    return name;
  }

  /**
   * @param schema 本测试schema @param locations 明确资源目录 @return 禁止clean/隐式baseline的Flyway实例
   */
  private Flyway flyway(String schema, String... locations) {
    return Flyway.configure()
        .dataSource(
            baseUrl + "/" + schema + "?allowPublicKeyRetrieval=true&useSSL=false",
            username,
            password)
        .locations(locations)
        .baselineOnMigrate(false)
        .cleanDisabled(true)
        .load();
  }

  /**
   * @param resource classpath资源 @return 原始UTF-8脚本文本
   */
  private String resource(String resource) throws Exception {
    try (var stream = getClass().getClassLoader().getResourceAsStream(resource)) {
      assertNotNull(stream, resource);
      return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  /** 新库只执行 tip B29 一次；重复运行不重放任何 V 脚本。旧链升级用例已删除（受管库须 wipe 再装）。 */
  @Test
  void freshDatabaseExecutesOnlyLatestSnapshot() throws Exception {
    var schema = schema("fresh");
    var installer = flyway(schema, "classpath:db/install", "classpath:db/migration");
    assertEquals(1, installer.migrate().migrationsExecuted);
    installer.validate();
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM flyway_schema_history WHERE version='29' AND type='SQL_BASELINE' AND success=1"));
    assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM flyway_schema_history WHERE success=1"));
    assertFinalState(schema);
    assertEquals(0, installer.migrate().migrationsExecuted);
  }

  /** 人工导入 tip 完整 SQL 后官方 baseline29 可接管，不能再跑 V29 或写手工历史行。 */
  @Test
  void manualInstallationUsesOfficialBaseline29WithoutReplay() throws Exception {
    var manual = schema("manual_sql");
    // Multi-statement execution is allowed only for this fixed installation SQL in the owned
    // fixture.
    try (var connection =
            DriverManager.getConnection(
                baseUrl
                    + "/"
                    + manual
                    + "?allowPublicKeyRetrieval=true&useSSL=false&allowMultiQueries=true",
                username,
                password);
        var statement = connection.createStatement()) {
      statement.execute(resource(CURRENT_SNAPSHOT));
      while (statement.getMoreResults() || statement.getUpdateCount() != -1) {
        /* Drain the bounded installation statements. */
      }
    }
    var config =
        Flyway.configure()
            .dataSource(
                baseUrl + "/" + manual + "?allowPublicKeyRetrieval=true&useSSL=false",
                username,
                password)
            .locations("classpath:db/install", "classpath:db/migration")
            .baselineVersion("29")
            .cleanDisabled(true)
            .load();
    config.baseline();
    config.validate();
    assertEquals(0, config.migrate().migrationsExecuted);
    assertFinalState(manual);
    assertEquals(
        1,
        scalar(
            manual,
            "SELECT COUNT(*) FROM flyway_schema_history WHERE version='29' AND type='BASELINE' AND success=1"));
  }

  /** classpath 仅保留 tip 完整快照；旧 B13/B14/B20–B23 不得再出现。 */
  @Test
  void classpathKeepsOnlyTipCompleteSnapshot() {
    assertNotNull(getClass().getClassLoader().getResource(CURRENT_SNAPSHOT));
    for (String gone :
        List.of(
            "db/install/B13__twinkle_install.sql",
            "db/install/B14__twinkle_install.sql",
            "db/install/B20__twinkle_install.sql",
            "db/install/B21__twinkle_install.sql",
            "db/install/B22__twinkle_install.sql",
            "db/install/B23__twinkle_install.sql",
            "db/install/B24__twinkle_install.sql",
            "db/install/B25__twinkle_install.sql",
            "db/install/B26__twinkle_install.sql",
            "db/install/B27__twinkle_install.sql",
            "db/install/B28__twinkle_install.sql")) {
      assertNull(getClass().getClassLoader().getResource(gone), gone);
    }
    assertNotNull(
        getClass()
            .getClassLoader()
            .getResource("db/migration/V29__tip_schema_delivered_by_install.sql"));
    assertNull(getClass().getClassLoader().getResource("db/migration/V1__twinkle_foundation.sql"));
    assertNull(
        getClass()
            .getClassLoader()
            .getResource("db/migration/V23__drop_biz_exchange_rate_and_syn_record.sql"));
    assertNull(
        getClass()
            .getClassLoader()
            .getResource("db/migration/V24__tip_schema_delivered_by_install.sql"));
    assertNull(
        getClass()
            .getClassLoader()
            .getResource("db/migration/V25__tip_schema_delivered_by_install.sql"));
    assertNull(
        getClass()
            .getClassLoader()
            .getResource("db/migration/V26__tip_schema_delivered_by_install.sql"));
    assertNull(
        getClass()
            .getClassLoader()
            .getResource("db/migration/V27__tip_schema_delivered_by_install.sql"));
    assertNull(
        getClass()
            .getClassLoader()
            .getResource("db/migration/V28__tip_schema_delivered_by_install.sql"));
  }

  /**
   * @param schema 本测试schema @param sql 只读SQL @return 单行数值
   */
  private long scalar(String schema, String sql) throws Exception {
    try (var connection = connection(schema);
        var statement = connection.createStatement();
        var row = statement.executeQuery(sql)) {
      assertTrue(row.next());
      return row.getLong(1);
    }
  }

  /**
   * @param schema 本测试schema @param sql 只读SQL @return 按稳定字典内容排序的行
   */
  private List<Map<String, String>> rows(String schema, String sql) throws Exception {
    var rows = new ArrayList<Map<String, String>>();
    try (var connection = connection(schema);
        var statement = connection.createStatement();
        var result = statement.executeQuery(sql)) {
      var metadata = result.getMetaData();
      while (result.next()) {
        Map<String, String> row = new TreeMap<>();
        for (int index = 1; index <= metadata.getColumnCount(); index++)
          row.put(metadata.getColumnLabel(index), result.getString(index));
        rows.add(row);
      }
    }
    rows.sort(Comparator.comparing(Object::toString));
    return rows;
  }

  /**
   * @param schema 本测试schema，最终表/菜单/引擎版本不得重复或包含生成器
   */
  private void assertFinalState(String schema) throws Exception {
    assertEquals(
        67,
        scalar(
            schema,
            "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='biz_example'"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='biz_memo'"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='todo_remind_rule'"));
    assertEquals(
        0,
        scalar(
            schema,
            "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME IN ('biz_supplier','gen_table','gen_table_column','sys_user_supplier','sys_notice','biz_exchange_rate','biz_syn_record')"));
    assertEquals(
        5, scalar(schema, "SELECT COUNT(*) FROM sys_menu WHERE menu_id BETWEEN 3200 AND 3204"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM sys_menu WHERE menu_id=3100 AND menu_name='业务功能示例' AND short_name='流程' AND path='examples' AND parent_id=3301 AND perms='example:list'"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM sys_menu WHERE menu_id=3301 AND menu_name='示例' AND short_name='示例' AND path='examples-group' AND parent_id=0 AND menu_type='M'"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM sys_menu WHERE menu_id=3200 AND menu_name='备忘' AND path='memos' AND parent_id=3301 AND perms='memo:list'"));
    assertEquals(
        0,
        scalar(
            schema, "SELECT COUNT(*) FROM sys_menu WHERE path='collab-group' OR menu_name='协作'"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM sys_menu WHERE menu_id=3302 AND menu_name='文件' AND short_name='文件'"));
    assertEquals(
        1, scalar(schema, "SELECT COUNT(*) FROM sys_menu WHERE menu_id=3303 AND menu_name='配置中心'"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM sys_menu WHERE menu_id=3304 AND menu_name='组织' AND short_name='组织' AND path='org-group'"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM sys_menu WHERE menu_id=3305 AND menu_name='运维' AND short_name='运维' AND path='ops-group'"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM sys_menu WHERE menu_id=3004 AND menu_name='导出中心' AND path='exports' AND parent_id=3302"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='sys_menu' AND COLUMN_NAME='short_name'"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='sys_job_log' AND COLUMN_NAME='start_time'"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='sys_job_log' AND COLUMN_NAME='stop_time'"));
    assertEquals(
        0,
        scalar(schema, "SELECT COUNT(*) FROM sys_menu WHERE menu_id IN (107,1035,1036,1037,1038)"));
    assertEquals(
        0,
        scalar(
            schema,
            "SELECT COUNT(*) FROM sys_menu WHERE menu_id IN (109,111,112,113,114,1046,1047,1048)"));
    assertEquals(
        1, scalar(schema, "SELECT COUNT(*) FROM sys_menu WHERE menu_id=2 AND menu_name='系统监控'"));
    assertEquals(
        1, scalar(schema, "SELECT COUNT(*) FROM sys_menu WHERE menu_id=110 AND menu_name='定时任务'"));
    assertEquals(
        0,
        scalar(
            schema,
            "SELECT COUNT(*) FROM sys_dict_type WHERE dict_type IN ('sys_notice_type','sys_notice_status')"));
    assertEquals(
        1,
        scalar(
            schema,
            "SELECT COUNT(*) FROM ACT_GE_PROPERTY WHERE NAME_='schema.version' AND VALUE_='9.1.1'"));
  }
}
