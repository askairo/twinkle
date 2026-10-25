package com.twinkle.activiti.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.activiti.domain.Workflow;
import com.twinkle.activiti.domain.dto.QueryWorkflowDTO;
import com.twinkle.activiti.domain.vo.WorkflowCommentVO;
import com.twinkle.activiti.mapper.WorkflowMapper;
import com.twinkle.activiti.service.IWorkflowService;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * 业务流程Service业务层处理
 *
 * @author twinkle
 * @date 2024-08-21
 */
@Service
public class WorkflowServiceImpl extends ServiceImpl<WorkflowMapper, Workflow> implements IWorkflowService {
    /** @param model business model @param id business id @return transaction-locked workflow id */
    @Override
    public Long lockApproval(String model, Long id) { return baseMapper.lockApproval(model, id); }

    /** @param model 业务模型 @param username 当前认证账号 @return 已参与业务ID */
    @Override
    public java.util.List<Long> participantBusinessIds(String model, String username) {
        return baseMapper.participantBusinessIds(model, username);
    }

    /**
     * 查询业务流程列表
     *
     * @param queryWorkflowDTO 查询条件
     * @return 查询列表
     */
    @Override
    public List<Workflow> list(QueryWorkflowDTO queryWorkflowDTO) {
        return this.baseMapper.selectWorkflowList(queryWorkflowDTO);
    }

    @Override
    public Map<String, Workflow> mapByProcessIds(List<String> processIds) {
        List<Workflow> workflows =
            this.list(new LambdaQueryWrapper<Workflow>().in(Workflow::getProcInstId, processIds));
        return workflows.stream().collect(Collectors.toMap(Workflow::getProcInstId, v -> v));
    }

    @Override
    public boolean checkExistedWorkflow(String bizModel, Long bizId) {
        QueryWrapper<Workflow> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_del", 0)
                    .eq("biz_model", bizModel)
                    .eq("biz_id", bizId)
                    .isNotNull("proc_inst_id");
        return this.exists(queryWrapper);
    }

    @Override
    public Workflow getOne(String processInstanceId) {
        QueryWrapper<Workflow> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_del", 0).eq("proc_inst_id", processInstanceId);
        return this.getOne(queryWrapper);
    }

    @Override
    public Workflow getOne(String bizModel, Long bizId) {
        QueryWrapper<Workflow> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_del", 0).eq("biz_model", bizModel).eq("biz_id", bizId);
        return this.getOne(queryWrapper);
    }

    @Override
    public Integer selectCountByParam(List<Integer> flowStatusList, Long approverId, Integer dataType,
        String bizModel) {
        return baseMapper.selectCountByParam(flowStatusList, approverId, dataType, bizModel);
    }

    @Override
    public List<Workflow> selectNeedingHandover(long userId, String bizModel) {
        return baseMapper.selectNeedingHandover(userId, bizModel);
    }

    @Override
    public List<WorkflowCommentVO> getLastComment (List<Long> bizIds, String bizModel){
        return baseMapper.getLastComment(bizIds, bizModel);
    }

}

