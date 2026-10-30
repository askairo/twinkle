package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** 显式真实MySQL安装契约测试，不启动Spring；仅允许本任务自建临时mysqld。 */
class InstallSnapshotIT {
    private static final String SNAPSHOT_B13 = "db/install/B13__twinkle_install.sql";
    private static final String SNAPSHOT_B14 = "db/install/B14__twinkle_install.sql";
    private static final String CURRENT_SNAPSHOT = "db/install/B24__twinkle_install.sql";
    private static final String PREFIX = "twinkle_install_verify_" + Long.toUnsignedString(System.nanoTime()) + "_";
    private static String baseUrl;
    private static String username;
    private static String password;
    @TempDir Path temporary;

    /** 在任何建库前核对显式授权、回环端点、实际版本及独占datadir，拒绝共享开发库。 */
    @BeforeAll static void requireOwnedMysql() throws Exception {
        assertEquals("owned-mysql97", System.getenv("TWINKLE_INSTALL_SNAPSHOT_OPT_IN"), "Explicit owned MySQL fixture required");
        baseUrl = required("TWINKLE_INSTALL_SNAPSHOT_JDBC");
        username = required("TWINKLE_INSTALL_SNAPSHOT_USER");
        password = System.getenv("TWINKLE_INSTALL_SNAPSHOT_PASSWORD");
        assertNotNull(password, "Fixture password must be explicitly provided, even when empty");
        var uri = URI.create(baseUrl.substring("jdbc:".length()));
        assertEquals("mysql", uri.getScheme()); assertEquals("127.0.0.1", uri.getHost());
        assertTrue(uri.getPort() > 0); assertFalse(List.of(3306, 13306, 13384).contains(uri.getPort()));
        assertNull(uri.getUserInfo()); assertNull(uri.getRawQuery()); assertNull(uri.getFragment());
        assertTrue(uri.getPath().isEmpty());
        var expected = Path.of(required("TWINKLE_INSTALL_SNAPSHOT_DATADIR")).toRealPath();
        assertTrue(expected.toString().replace('\\', '/').contains("/.twinkle/install-snapshot-verify/mysql-"));
        try (var connection = connection(""); var statement = connection.createStatement();
                var row = statement.executeQuery("SELECT VERSION(), @@datadir, @@port")) {
            assertTrue(row.next()); assertTrue(row.getString(1).startsWith("9.7."));
            assertEquals(expected, Path.of(row.getString(2)).toRealPath()); assertEquals(uri.getPort(), row.getInt(3));
        }
    }

    /** @param name 显式验证环境变量名 @return 非空值，不在错误中输出配置内容 */
    private static String required(String name) {
        var value = System.getenv(name); assertNotNull(value, name + " is required"); assertFalse(value.isBlank()); return value;
    }

    /** @param schema 本测试生成的schema或服务器连接用空串 @return 调用者关闭的连接 */
    private static Connection connection(String schema) throws Exception {
        return DriverManager.getConnection(baseUrl + "/" + schema + "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC", username, password);
    }

    /** @param suffix 固定用例后缀 @return 新建的唯一隔离schema，不接管或清空已有库 */
    private String schema(String suffix) throws Exception {
        String name = PREFIX + suffix; assertTrue(name.matches("twinkle_install_verify_[a-z0-9_]+"));
        try (var connection = connection(""); var statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE `" + name + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
        return name;
    }

    /** @param schema 本测试schema @param locations 明确资源目录 @return 禁止clean/隐式baseline的Flyway实例 */
    private Flyway flyway(String schema, String... locations) {
        return Flyway.configure().dataSource(baseUrl + "/" + schema + "?allowPublicKeyRetrieval=true&useSSL=false", username, password)
                .locations(locations).baselineOnMigrate(false).cleanDisabled(true).load();
    }

    /** @param resource classpath资源 @return 原始UTF-8脚本文本 */
    private String resource(String resource) throws Exception {
        try (var stream = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(stream, resource); return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /** @param name 临时目录名 @param fileName 快照文件名 @param sql 待复现快照文本 @return 仅含该快照的文件资源位置；不修改仓库快照 */
    private String snapshotLocation(String name, String fileName, String sql) throws Exception {
        var folder = Files.createDirectory(temporary.resolve(name));
        Files.writeString(folder.resolve(fileName), sql, StandardCharsets.UTF_8);
        return "filesystem:" + folder.toAbsolutePath().toString().replace('\\', '/');
    }

    /** B13若包含终态再保留V14，真实新库必然重放CREATE TABLE；文本一致性不能证明安装成功。 */
    @Test void overwrittenB13ReproducesDuplicateMemoCreation() throws Exception {
        var schema = schema("bad_replay");
        var wrong = snapshotLocation("wrong", "B13__twinkle_install.sql", resource(CURRENT_SNAPSHOT));
        var error = assertThrows(FlywayException.class, () -> flyway(schema, wrong, "classpath:db/migration").migrate());
        String failure = error.toString();
        for (Throwable cause = error.getCause(); cause != null; cause = cause.getCause()) failure += " " + cause.getMessage();
        assertTrue(failure.contains("biz_memo"), failure);
        assertTrue(failure.contains("1050") || failure.toLowerCase().contains("already exists"), failure);
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM flyway_schema_history WHERE version='13' AND success=1"));
    }

    /** 当前Flyway不会靠baseline校验阻止B13改写，必须另以原文件hash保护，不冒称checksum报错。 */
    @Test void baselineValidationDoesNotProtectAgainstOverwritingAnAppliedSnapshot() throws Exception {
        var schema = schema("baseline_validation");
        assertEquals(1, flyway(schema, snapshotLocation("old", "B13__twinkle_install.sql", resource(SNAPSHOT_B13))).migrate().migrationsExecuted);
        var registered = rows(schema, "SELECT checksum FROM flyway_schema_history WHERE version='13'");
        var changed = flyway(schema, snapshotLocation("changed", "B13__twinkle_install.sql", resource(CURRENT_SNAPSHOT)));
        changed.validate(); assertEquals(0, changed.migrate().migrationsExecuted);
        assertEquals(registered, rows(schema, "SELECT checksum FROM flyway_schema_history WHERE version='13'"));
        assertEquals(0, scalar(schema, "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='biz_memo'"));
    }

    /** 新库只执行B24一次，包含biz_example/todo_remind/菜单终态且无 sys_user_supplier/sys_notice/biz_exchange_rate/biz_syn_record；监控菜单109/111–114/1046–1048已省略；重复运行不重放任何V脚本。 */
    @Test void freshDatabaseExecutesOnlyLatestSnapshot() throws Exception {
        var schema = schema("fresh");
        var installer = flyway(schema, "classpath:db/install", "classpath:db/migration");
        assertEquals(1, installer.migrate().migrationsExecuted); installer.validate();
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM flyway_schema_history WHERE version='24' AND type='SQL_BASELINE' AND success=1"));
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM flyway_schema_history WHERE success=1"));
        assertFinalState(schema); assertEquals(0, installer.migrate().migrationsExecuted);
    }

    /** 旧B14安装库只新增V15—V24，原配置和B14校验保持；新B24不会替换已有schema。 */
    @Test void previousSnapshotUpgradesThroughAdditiveMigrationsWithoutChangingItsChecksum() throws Exception {
        var schema = schema("old_snapshot");
        assertEquals(1, flyway(schema, snapshotLocation("previous", "B14__twinkle_install.sql", resource(SNAPSHOT_B14))).migrate().migrationsExecuted);
        var before = rows(schema, "SELECT checksum FROM flyway_schema_history WHERE version='14'");
        preserveMarker(schema);
        var upgrade = flyway(schema, "classpath:db/install", "classpath:db/migration");
        assertEquals(10, upgrade.migrate().migrationsExecuted); upgrade.validate();
        assertEquals(before, rows(schema, "SELECT checksum FROM flyway_schema_history WHERE version='14'"));
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM flyway_schema_history WHERE version='24' AND type='SQL' AND success=1"));
        assertFinalState(schema); assertMarker(schema); assertEquals(0, upgrade.migrate().migrationsExecuted);
    }

    /** 传统V1—V13库执行V14—V24，已应用历史和业务配置不被完整安装覆盖。 */
    @Test void legacyVersion13UpgradesOnce() throws Exception {
        var schema = schema("legacy13");
        var old = Flyway.configure().dataSource(baseUrl + "/" + schema + "?allowPublicKeyRetrieval=true&useSSL=false", username, password)
                .locations("classpath:db/migration").target("13").cleanDisabled(true).load();
        assertEquals(13, old.migrate().migrationsExecuted);
        var before = rows(schema, "SELECT version,checksum FROM flyway_schema_history ORDER BY installed_rank"); preserveMarker(schema);
        var upgrade = flyway(schema, "classpath:db/install", "classpath:db/migration");
        assertEquals(11, upgrade.migrate().migrationsExecuted); upgrade.validate();
        assertEquals(before, rows(schema, "SELECT version,checksum FROM flyway_schema_history WHERE CAST(version AS DECIMAL) <= 13 ORDER BY installed_rank"));
        assertFinalState(schema); assertMarker(schema); assertEquals(0, upgrade.migrate().migrationsExecuted);
    }

    /** 全V链与新快照最终结构/种子等价；已完成V24的库接入完整快照仍是空操作。 */
    @Test void completedLegacyChainAndFreshSnapshotHaveEquivalentCatalogsAndSeeds() throws Exception {
        var legacy = schema("legacy24");
        assertEquals(24, flyway(legacy, "classpath:db/migration").migrate().migrationsExecuted);
        var before = rows(legacy, "SELECT version,checksum FROM flyway_schema_history ORDER BY installed_rank");
        var adopted = flyway(legacy, "classpath:db/install", "classpath:db/migration");
        adopted.validate(); assertEquals(0, adopted.migrate().migrationsExecuted);
        assertEquals(before, rows(legacy, "SELECT version,checksum FROM flyway_schema_history ORDER BY installed_rank"));
        var fresh = schema("compare"); assertEquals(1, flyway(fresh, "classpath:db/install", "classpath:db/migration").migrate().migrationsExecuted);
        assertFinalState(legacy); assertFinalState(fresh);
        for (String query : List.of(
                "SELECT TABLE_NAME,ENGINE,TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME <> 'flyway_schema_history'",
                "SELECT TABLE_NAME,COLUMN_NAME,ORDINAL_POSITION,COLUMN_TYPE,IS_NULLABLE,COLUMN_DEFAULT,EXTRA,CHARACTER_SET_NAME,COLLATION_NAME,GENERATION_EXPRESSION FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME <> 'flyway_schema_history'",
                "SELECT TABLE_NAME,INDEX_NAME,NON_UNIQUE,SEQ_IN_INDEX,COLUMN_NAME,COLLATION,SUB_PART,INDEX_TYPE,IS_VISIBLE,EXPRESSION FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME <> 'flyway_schema_history'",
                "SELECT TABLE_NAME,CONSTRAINT_NAME,REFERENCED_TABLE_NAME,UPDATE_RULE,DELETE_RULE FROM information_schema.REFERENTIAL_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE()",
                "SELECT TABLE_NAME,CONSTRAINT_NAME,COLUMN_NAME,ORDINAL_POSITION,POSITION_IN_UNIQUE_CONSTRAINT,REFERENCED_TABLE_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME <> 'flyway_schema_history'",
                "SELECT CONSTRAINT_NAME,CHECK_CLAUSE FROM information_schema.CHECK_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE()")) {
            assertEquals(rows(legacy, query), rows(fresh, query), query);
        }
        for (var row : rows(fresh, "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME <> 'flyway_schema_history'")) {
            var name = row.get("TABLE_NAME"); assertTrue(name.matches("[a-zA-Z0-9_]+"));
            assertEquals(seedRows(legacy, name), seedRows(fresh, name), name);
        }
    }

    /** 人工导入当前完整SQL后官方baseline24可接管，不能再跑V24或写手工历史行。 */
    @Test void manualInstallationUsesOfficialBaseline24WithoutReplay() throws Exception {
        var manual = schema("manual_sql");
        // Multi-statement execution is allowed only for this fixed installation SQL in the owned fixture.
        try (var connection = DriverManager.getConnection(baseUrl + "/" + manual + "?allowPublicKeyRetrieval=true&useSSL=false&allowMultiQueries=true", username, password);
                var statement = connection.createStatement()) {
            statement.execute(resource(CURRENT_SNAPSHOT));
            while (statement.getMoreResults() || statement.getUpdateCount() != -1) { /* Drain the bounded installation statements. */ }
        }
        var config = Flyway.configure().dataSource(baseUrl + "/" + manual + "?allowPublicKeyRetrieval=true&useSSL=false", username, password)
                .locations("classpath:db/install", "classpath:db/migration").baselineVersion("24").cleanDisabled(true).load();
        config.baseline(); config.validate(); assertEquals(0, config.migrate().migrationsExecuted); assertFinalState(manual);
        assertEquals(1, scalar(manual, "SELECT COUNT(*) FROM flyway_schema_history WHERE version='24' AND type='BASELINE' AND success=1"));
    }

    /** @param schema 本测试schema @param sql 只读SQL @return 单行数值 */
    private long scalar(String schema, String sql) throws Exception {
        try (var connection = connection(schema); var statement = connection.createStatement(); var row = statement.executeQuery(sql)) {
            assertTrue(row.next()); return row.getLong(1);
        }
    }

    /** @param schema 本测试schema @param sql 只读SQL @return 按稳定字典内容排序的行 */
    private List<Map<String, String>> rows(String schema, String sql) throws Exception {
        var rows = new ArrayList<Map<String, String>>();
        try (var connection = connection(schema); var statement = connection.createStatement(); var result = statement.executeQuery(sql)) {
            var metadata = result.getMetaData();
            while (result.next()) {
                Map<String, String> row = new TreeMap<>();
                for (int index = 1; index <= metadata.getColumnCount(); index++) row.put(metadata.getColumnLabel(index), result.getString(index));
                rows.add(row);
            }
        }
        rows.sort(Comparator.comparing(Object::toString)); return rows;
    }

    /** @param schema 本测试schema @param table 校验过名称的表 @return 排除动态审计时间与明确引擎历史标记差异的种子 */
    private List<Map<String, String>> seedRows(String schema, String table) throws Exception {
        var result = rows(schema, "SELECT * FROM `" + table + "`");
        result.removeIf(row -> table.equalsIgnoreCase("act_ge_property") && "schema.history".equals(row.get("NAME_")));
        result.forEach(row -> { row.remove("create_time"); row.remove("update_time"); });
        result.sort(Comparator.comparing(Object::toString)); return result;
    }

    /** @param schema 本测试schema，插入一条合成配置以证明升级不覆盖已有数据 */
    private void preserveMarker(String schema) throws Exception {
        try (var connection = connection(schema); var statement = connection.createStatement()) {
            statement.executeUpdate("INSERT INTO sys_config(config_name,config_key,config_value) VALUES ('isolation fixture','twinkle.fixture.preserve','keep-existing')");
        }
    }

    /** @param schema 本测试schema，原配置必须仍存在且值不变 */
    private void assertMarker(String schema) throws Exception {
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM sys_config WHERE config_key='twinkle.fixture.preserve' AND config_value='keep-existing'"));
    }

    /** @param schema 本测试schema，最终表/菜单/引擎版本不得重复或包含生成器 */
    private void assertFinalState(String schema) throws Exception {
        assertEquals(67, scalar(schema, "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()"));
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='biz_example'"));
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='biz_memo'"));
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='todo_remind_rule'"));
        assertEquals(0, scalar(schema, "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME IN ('biz_supplier','gen_table','gen_table_column','sys_user_supplier','sys_notice','biz_exchange_rate','biz_syn_record')"));
        assertEquals(5, scalar(schema, "SELECT COUNT(*) FROM sys_menu WHERE menu_id BETWEEN 3200 AND 3204"));
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM sys_menu WHERE menu_id=3100 AND menu_name='业务功能示例' AND path='biz-examples' AND perms='bizExample:list'"));
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM sys_menu WHERE menu_id=3303 AND menu_name='配置中心'"));
        assertEquals(0, scalar(schema, "SELECT COUNT(*) FROM sys_menu WHERE menu_id IN (107,1035,1036,1037,1038)"));
        assertEquals(0, scalar(schema, "SELECT COUNT(*) FROM sys_menu WHERE menu_id IN (109,111,112,113,114,1046,1047,1048)"));
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM sys_menu WHERE menu_id=2 AND menu_name='系统监控'"));
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM sys_menu WHERE menu_id=110 AND menu_name='定时任务'"));
        assertEquals(0, scalar(schema, "SELECT COUNT(*) FROM sys_dict_type WHERE dict_type IN ('sys_notice_type','sys_notice_status')"));
        assertEquals(1, scalar(schema, "SELECT COUNT(*) FROM ACT_GE_PROPERTY WHERE NAME_='schema.version' AND VALUE_='9.1.1'"));
    }
}
