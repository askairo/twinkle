package com.twinkle.bizexample;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.bizexample.domain.BizExampleFilter;
import java.io.InputStream;
import java.util.List;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

/** 离线解析真实MyBatis XML；不替代MySQL迁移/查询验收。 */
class BizExampleSqlTest {
  /**
   * @return 包含真实Mapper资源的配置
   */
  private Configuration configuration() throws Exception {
    Configuration config = new Configuration();
    String resource = "mapper/bizexample/BizExampleMapper.xml";
    try (InputStream stream = getClass().getClassLoader().getResourceAsStream(resource)) {
      assertNotNull(stream);
      new XMLMapperBuilder(stream, config, resource, config.getSqlFragments()).parse();
    }
    return config;
  }

  /**
   * @param config 解析配置 @param statement 语句 @param filter 过滤 @return 展平空白后的参数化SQL
   */
  private String sql(Configuration config, String statement, BizExampleFilter filter) {
    return config
        .getMappedStatement("com.twinkle.bizexample.mapper.BizExampleMapper." + statement)
        .getBoundSql(filter)
        .getSql()
        .replaceAll("\\s+", " ")
        .trim();
  }

  /** 没有共享/参与权限时只看本人，不生成空IN或拼接客户端SQL。 */
  @Test
  void privateScopeAndLiteralSearchAreBound() throws Exception {
    BizExampleFilter filter = new BizExampleFilter();
    filter.setUserId(42L);
    filter.setKeyword("%_literal");
    String sql = sql(configuration(), "visible", filter);
    assertTrue(sql.contains("s.applicant_id = ?"));
    assertFalse(sql.contains("OR s.approval_status = 'approved'"));
    assertFalse(sql.contains("IN ("));
    assertFalse(sql.contains("%_literal"));
    assertTrue(sql.contains("LOCATE(?, s.biz_example_name)"));
  }

  /** 共享已通过与参与ID仅在服务器授权时加入；计数不套当前Tab状态。 */
  @Test
  void countsAndRowsUseSameScopeButCountsIgnoreTab() throws Exception {
    BizExampleFilter filter = new BizExampleFilter();
    filter.setUserId(42L);
    filter.setSharedReader(true);
    filter.setParticipatedIds(List.of(9007199254740993L));
    filter.setStatus("draft");
    filter.setKeyword("Fixture");
    Configuration config = configuration();
    String rows = sql(config, "visible", filter), counts = sql(config, "counts", filter);
    for (String query : List.of(rows, counts)) {
      assertTrue(query.contains("OR s.approval_status = 'approved'"));
      assertTrue(query.contains("s.id IN"));
      assertTrue(query.contains("LOCATE(?, s.biz_example_name)"));
      assertFalse(query.contains("9007199254740993"));
    }
    assertTrue(rows.contains("AND s.approval_status = ?"));
    assertFalse(counts.contains("AND s.approval_status = ?"));
  }

  /** 管理可见不再附加本人范围，但逻辑删除仍过滤。 */
  @Test
  void managerScopeStillExcludesDeleted() throws Exception {
    BizExampleFilter filter = new BizExampleFilter();
    filter.setManager(true);
    String sql = sql(configuration(), "visible", filter);
    assertTrue(sql.contains("s.is_del = 0"));
    assertFalse(sql.contains("s.applicant_id = ?"));
  }
}
