package com.twinkle.activiti.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.activiti.domain.Workflow;
import com.twinkle.activiti.domain.dto.QueryWorkflowDTO;
import com.twinkle.activiti.domain.vo.WorkflowCommentVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 业务流程Mapper接口
 *
 * @author twinkle
 * @date 2026-10-26
 */
public interface WorkflowMapper extends BaseMapper<Workflow> {
  /**
   * @param model 业务模型 @param username 当前认证账号 @return 当前或历史任务参与的业务ID
   */
  @org.apache.ibatis.annotations.Select(
      "SELECT DISTINCT w.biz_id FROM biz_workflow w WHERE w.biz_model=#{model} AND w.is_del=0 AND EXISTS (SELECT 1 FROM ACT_HI_TASKINST t WHERE t.PROC_INST_ID_=w.proc_inst_id AND t.ASSIGNEE_=#{username})")
  List<Long> participantBusinessIds(
      @Param("model") String model, @Param("username") String username);

  /**
   * @param model business model @param id business id @return locked workflow id, or null
   */
  @org.apache.ibatis.annotations.Select(
      "SELECT id FROM biz_workflow WHERE biz_model=#{model} AND biz_id=#{id} AND is_del=0 FOR UPDATE")
  Long lockApproval(@Param("model") String model, @Param("id") Long id);

  /**
   * 查询业务流程列表
   *
   * @param queryWorkflowDTO 入参
   * @return 业务流程集合
   */
  public List<Workflow> selectWorkflowList(QueryWorkflowDTO queryWorkflowDTO);

  /**
   * 根据参数查询代办数量
   *
   * @param flowStatusList 状态List
   * @param approverId 待审批人
   * @param dataType 数据类型 0-自己 1-他人
   * @param bizModel 业务模块
   * @return 数量
   */
  public int selectCountByParam(
      @Param("flowStatusList") List<Integer> flowStatusList,
      @Param("approverId") long approverId,
      @Param("dataType") int dataType,
      @Param("bizModel") String bizModel);

  /**
   * 查询指定用户流程交接数据
   *
   * @param userId 用户id(对应workflow的applicantId和approverId)
   * @param bizModel 业务模块
   * @return 列表
   */
  public List<Workflow> selectNeedingHandover(
      @Param("userId") long userId, @Param("bizModel") String bizModel);

  public List<WorkflowCommentVO> getLastComment(
      @Param("bizIds") List<Long> bizIds, @Param("bizModel") String bizModel);
}
