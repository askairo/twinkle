package com.twinkle.bizexample.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.bizexample.domain.*;
import com.twinkle.bizexample.domain.vo.BizExampleCountVO;
import java.util.List;
import org.apache.ibatis.annotations.*;

/** 供应商持久化，仅接收服务端构造的实体过滤条件。 */
@Mapper
public interface BizExampleMapper extends BaseMapper<BizExample> {
  /**
   * @param filter 已授权过滤 @return 稳定倒序的可见供应商
   */
  List<BizExample> visible(BizExampleFilter filter);

  /**
   * @param filter 同列表过滤，忽略当前状态 @return 全部状态计数
   */
  List<BizExampleCountVO> counts(BizExampleFilter filter);

  /**
   * @param id 主键 @return 行锁保护的现有供应商，或null
   */
  @Select("SELECT * FROM biz_example WHERE id=#{id} AND is_del=0 FOR UPDATE")
  BizExample lock(Long id);

  /**
   * @param row 已校验的完整资料，包含预期旧revision @return 成功修改行数
   */
  @Update(
      "UPDATE biz_example SET biz_example_name=#{bizExampleName}, short_name=#{shortName}, credit_code=#{creditCode}, address=#{address}, remark=#{remark}, revision=revision+1, update_id=#{updateId}, update_by=#{updateBy}, update_name=#{updateName}, update_time=#{updateTime} WHERE id=#{id} AND is_del=0 AND revision=#{revision} AND approval_status IN ('draft','returned')")
  int updateDraft(BizExample row);

  /**
   * @param row 新状态及预期版本 @return 修改行数
   */
  @Update(
      "UPDATE biz_example SET approval_status=#{approvalStatus}, revision=revision+1, update_id=#{updateId}, update_by=#{updateBy}, update_name=#{updateName}, update_time=#{updateTime} WHERE id=#{id} AND is_del=0 AND revision=#{revision}")
  int changeStatus(BizExample row);

  /**
   * @param applicantId 认证申请人 @param key 创建意图键 @return 已提交的创建结果，含逻辑删除墓碑
   */
  @Select(
      "SELECT * FROM biz_example WHERE applicant_id=#{applicantId} AND create_request_key=#{key}")
  BizExample creation(@Param("applicantId") Long applicantId, @Param("key") String key);
}
