package com.twinkle.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.example.domain.ExampleContact;
import org.apache.ibatis.annotations.Mapper;

/** 联系人实体持久化；所属供应商校验在AppService。 */
@Mapper
public interface ExampleContactMapper extends BaseMapper<ExampleContact> {
  /**
   * @param row 已验证归属的完整联系人 @return 修改行数，支持清空可选字段
   */
  @org.apache.ibatis.annotations.Update(
      "UPDATE biz_example_contact SET name=#{name}, phone=#{phone}, email=#{email}, position=#{position}, order_num=#{orderNum}, primary_contact=#{primaryContact}, update_id=#{updateId}, update_by=#{updateBy}, update_name=#{updateName}, update_time=#{updateTime} WHERE id=#{id} AND biz_example_id=#{bizExampleId} AND is_del=0")
  int updateContact(ExampleContact row);
}
