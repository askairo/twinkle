package com.twinkle.compat;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.system.domain.FileUploadRecord;
import java.util.Date;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

/** 离线验证真实元数据Mapper，不启动Spring或连接服务。 */
class FileMetadataContractTest {
  /** 上传元数据已在Java设置的类型/创建时间不能在INSERT丢失。 */
  @Test
  void uploadInsertPersistsMimeAndTimestamp() throws Exception {
    Configuration config = new Configuration();
    config.getTypeAliasRegistry().registerAlias(FileUploadRecord.class);
    String resource = "mapper/system/FileUploadRecordMapper.xml";
    try (var stream = getClass().getClassLoader().getResourceAsStream(resource)) {
      assertNotNull(stream);
      new XMLMapperBuilder(stream, config, resource, config.getSqlFragments()).parse();
    }
    FileUploadRecord row = new FileUploadRecord();
    row.setFileId("synthetic.png");
    row.setContentType("image/png");
    row.setCreateTime(new Date());
    var bound =
        config
            .getMappedStatement(
                "com.twinkle.system.mapper.FileUploadRecordMapper.insertFileUploadRecord")
            .getBoundSql(row);
    assertTrue(bound.getSql().contains("content_type"));
    assertTrue(bound.getSql().contains("create_time"));
    var names =
        bound.getParameterMappings().stream().map(mapping -> mapping.getProperty()).toList();
    assertTrue(names.contains("contentType"));
    assertTrue(names.contains("createTime"));
  }
}
