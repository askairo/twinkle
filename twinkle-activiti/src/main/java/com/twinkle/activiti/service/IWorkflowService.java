package com.twinkle.activiti.service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.activiti.domain.Workflow;
import com.twinkle.activiti.domain.dto.QueryWorkflowDTO;
import com.twinkle.activiti.domain.vo.WorkflowCommentVO;
import com.twinkle.activiti.domain.vo.WorkflowVO;

/**
 * 业务流程Service接口
 *
 * @author twinkle
 * @date 2026-10-26
 */
public interface IWorkflowService extends IService<Workflow> {
    /** @param model business model @param id business id @return locked workflow id */
    Long lockApproval(String model, Long id);

    /** @param model 业务模型 @param username 当前认证账号 @return 已参与流程的业务ID */
    java.util.List<Long> participantBusinessIds(String model, String username);


    /**
     * 查询业务流程列表
     *
     * @param queryWorkflowDTO
     * @return 业务流程
     */
    public List<Workflow> list(QueryWorkflowDTO queryWorkflowDTO);

    public Map<String,Workflow> mapByProcessIds(List<String> processIds);

    /**
     * 检查是否已存在流程
     *
     * @param bizModel 业务模块
     * @param bizId   业务ID
     * @return true存在 false不存在
     */
    public boolean checkExistedWorkflow(String bizModel, Long bizId);

    public Workflow getOne(String processInstanceId);

    public Workflow getOne(String bizModel, Long bizId);

    /**
     * 根据参数查询代办数量
     *
     * @param flowStatusList 状态List
     * @param approverId 待审批人
     * @param dataType 数据类型 0-自己 1-他人
     * @param bizModel 业务模块                
     * @return 数量
     */
    public Integer selectCountByParam(List<Integer> flowStatusList, Long approverId, Integer dataType, String bizModel);

    /**
     * 查询指定用户流程交接数据
     *
     * @param userId 用户id(对应workflow的applicantId和approverId)
     * @param bizModel 业务模块
     * @return 列表
     */
    public List<Workflow> selectNeedingHandover(long userId, String bizModel);

    public List<WorkflowCommentVO> getLastComment (List<Long> bizIds, String bizModel);

}

