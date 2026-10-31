package com.twinkle.activiti.appservice;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.activiti.constants.ProcessProgressStatus;
import com.twinkle.activiti.domain.WorkflowApprovalRecord;
import com.twinkle.activiti.domain.vo.*;
import com.twinkle.activiti.mapper.ActRuTaskMapper;
import com.twinkle.activiti.utils.ProcessHelper;
import com.twinkle.common.core.domain.assembler.BizCommonTagAssembler;
import com.twinkle.common.core.domain.entity.CommonTag;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.server.CommonTagService;
import com.twinkle.system.service.ISysUserService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.activiti.bpmn.model.UserTask;
import org.activiti.engine.history.HistoricVariableInstance;
import org.activiti.engine.task.Task;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** 工作流任务统计、任务查询 */
@Slf4j
@Service
public class ProcessQueryAppServiceImpl implements IProcessQueryAppService {
  @Autowired ActRuTaskMapper taskMapper;
  @Autowired private ISysUserService sysUserService;
  @Autowired private CommonTagService commonTagService;
  @Autowired private ActRuTaskMapper actRuTaskMapper;

  /**
   * 查询已审批的任务
   *
   * @param processInstanceId 流程实例ID
   * @return
   */
  @Override
  public List<ApprovalRecordVO> selectApprovedTaskList(String processInstanceId) {
    return taskMapper.selectApprovedTaskSimpleList(processInstanceId);
  }

  /** 批量获取流程实例最新审批记录，用于列表类场景判断上一轮审批结果。 */
  @Override
  public List<ApprovalRecordVO> selectLatestApprovedTaskList(List<String> processInstanceIds) {
    if (CollectionUtil.isEmpty(processInstanceIds)) {
      return Collections.emptyList();
    }
    List<String> validProcessInstanceIds =
        processInstanceIds.stream().filter(StrUtil::isNotBlank).distinct().toList();
    if (CollectionUtil.isEmpty(validProcessInstanceIds)) {
      return Collections.emptyList();
    }
    Map<String, ApprovalRecordVO> latestRecordMap = new LinkedHashMap<>();
    taskMapper.selectLatestApprovedTaskSimpleList(validProcessInstanceIds).stream()
        .filter(record -> StrUtil.isNotBlank(record.getProcessInstanceId()))
        .forEach(record -> latestRecordMap.putIfAbsent(record.getProcessInstanceId(), record));
    return new ArrayList<>(latestRecordMap.values());
  }

  /**
   * 查询已审批的任务，带附件
   *
   * @param processInstanceId 流程实例ID
   * @return
   */
  @Override
  public List<ApprovalRecordVO> selectApprovedTaskListWithAttachment(String processInstanceId) {
    List<AttachmentVO> attachments = taskMapper.selectAttachmentList(processInstanceId);
    List<ApprovalRecordVO> records = taskMapper.selectApprovedTaskList(processInstanceId);
    Map<String, List<AttachmentVO>> attachmentMap =
        attachments.stream().collect(Collectors.groupingBy(AttachmentVO::getTaskId));

    // 查询审批记录的标签
    List<Long> recordIds = records.stream().map(ApprovalRecordVO::getId).toList();
    Map<String, List<CommonTag>> skuCutoverTagMap =
        commonTagService.getMapByBiz(recordIds, WorkflowApprovalRecord.BIZ_MODEL, null);

    records.forEach(
        record -> {
          List<AttachmentVO> tempAttachments = attachmentMap.get(record.getTaskId());
          if (tempAttachments != null && !tempAttachments.isEmpty()) {
            record.setAttachments(tempAttachments);
          }
          record.setTags(BizCommonTagAssembler.toVOs(record.getId(), null, skuCutoverTagMap));
        });
    return records;
  }

  /**
   * 查询已审批任务（带附件）并补充发起节点提交记录。
   *
   * <p>该方法仅用于需要完整展示发起/重申轨迹的场景，避免发起节点因默认过滤条件被排除。
   *
   * @param processInstanceId 流程实例ID
   * @return 审批记录（含附件、标签、发起节点）
   */
  @Override
  public List<ApprovalRecordVO> selectApprovedTaskListWithAttachmentIncludeApplyNode(
      String processInstanceId) {
    List<AttachmentVO> attachments = taskMapper.selectAttachmentList(processInstanceId);
    List<ApprovalRecordVO> records =
        taskMapper.selectApprovedTaskListIncludeApplyNode(processInstanceId);
    Map<String, List<AttachmentVO>> attachmentMap =
        attachments.stream().collect(Collectors.groupingBy(AttachmentVO::getTaskId));

    List<Long> recordIds = records.stream().map(ApprovalRecordVO::getId).toList();
    Map<String, List<CommonTag>> skuCutoverTagMap =
        commonTagService.getMapByBiz(recordIds, WorkflowApprovalRecord.BIZ_MODEL, null);

    records.forEach(
        record -> {
          List<AttachmentVO> tempAttachments = attachmentMap.get(record.getTaskId());
          if (tempAttachments != null && !tempAttachments.isEmpty()) {
            record.setAttachments(tempAttachments);
          }
          record.setTags(BizCommonTagAssembler.toVOs(record.getId(), null, skuCutoverTagMap));
        });
    return records;
  }

  /**
   * 审批进度
   *
   * @param processInstanceId 流程实例ID
   * @return 根据实际已办理记录和当前节点计算的进度，不重复执行 BPMN 表达式
   */
  @Override
  public List<ApprovalProgressVO> selectApprovalProgressList(String processInstanceId) {
    List<ApprovalProgressVO> progressList = new ArrayList<>();
    /*获取任务节点信息*/
    List<UserTask> userTasks = ProcessHelper.getUserTasksByProcessInstanceId(processInstanceId);
    /*查找流程审批信息*/
    List<ApprovalRecordVO> records = this.selectApprovedTaskList(processInstanceId);
    Map<String, List<ApprovalRecordVO>> recordMap =
        records.stream()
            .collect(Collectors.groupingBy(ApprovalRecordVO::getTaskDefKey, Collectors.toList()));
    Task currentTask = ProcessHelper.getCurrentTaskByProcessInstanceId(processInstanceId);
    Map<String, List<SysUser>> assigneeUsers =
        this.selectAssigneeUsersFromProcessVariables(processInstanceId);
    /*当前任务节点的序号，默认99,*/
    int currentSn = 99;
    if (currentTask != null) {
      currentSn =
          ProcessHelper.getTaskSn(
              currentTask.getProcessDefinitionId(),
              currentTask.getTaskDefinitionKey(),
              currentTask.getFormKey());
    }
    String approveName;
    for (UserTask userTask : userTasks) {
      // 已越过但没有办理记录的节点标记为跳过；查询不重新执行任意流程表达式。
      List<ApprovalRecordVO> tempRecords = recordMap.get(userTask.getId());
      ApprovalProgressVO approvalProgressVO = new ApprovalProgressVO();
      int tempSn = ProcessHelper.getTaskSn(userTask.getExtensionElements(), userTask.getFormKey());
      approvalProgressVO.setTaskDefKey(userTask.getId());
      approvalProgressVO.setTaskDefName(userTask.getName());
      approvalProgressVO.setSn(tempSn);
      /*审批记录小于当前节点*/
      if (tempSn < currentSn && CollectionUtil.isNotEmpty(tempRecords)) {
        approveName =
            tempRecords.stream()
                .map(ApprovalRecordVO::getApprovedName)
                .distinct()
                .collect(Collectors.joining(", "));
        approvalProgressVO.setFlowStatus(ProcessProgressStatus.APPROVED.getCode()); // 已审批
        approvalProgressVO.setApproveName(approveName);
        approvalProgressVO.setApprovedTime(
            tempRecords.get(tempRecords.size() - 1).getApprovedTime());
        approvalProgressVO.setRemark(tempRecords.get(tempRecords.size() - 1).getRemark());
        progressList.add(approvalProgressVO);
      } else {
        approvalProgressVO.setFlowStatus(
            ProcessProgressStatus.computeStatus(tempSn, currentSn, false).getCode()); // 未审批
        String assignee;
        if (userTask.hasMultiInstanceLoopCharacteristics()) {
          assignee =
              Objects.toString(userTask.getLoopCharacteristics().getInputDataItem(), "")
                  .replace("$", "")
                  .replace("{", "")
                  .replace("}", "");
        } else {
          assignee =
              Objects.toString(userTask.getAssignee(), "")
                  .replace("$", "")
                  .replace("{", "")
                  .replace("}", "");
        }
        List<SysUser> tempUsers = assigneeUsers.get(assignee);
        if (CollectionUtil.isNotEmpty(tempUsers)) {
          String nickNames =
              tempUsers.stream()
                  .map(SysUser::getNickName)
                  .distinct()
                  .collect(Collectors.joining(","));
          approvalProgressVO.setApproveName(nickNames);
        } else {
          approvalProgressVO.setApproveName("待分配");
        }
        progressList.add(approvalProgressVO);
      }
    }
    progressList.sort(
        Comparator.comparing(
            ApprovalProgressVO::getSn, Comparator.nullsFirst(Comparator.naturalOrder())));
    return progressList;
  }

  /**
   * 查找已审批记录
   *
   * @param processInstanceId 流程实例ID
   * @return
   */
  @Override
  public List<ApprovalRecordGroupVO> selectApprovedRecords(String processInstanceId) {
    List<ApprovalRecordGroupVO> list = new ArrayList<>();
    /*获取任务节点信息*/
    List<UserTask> userTasks = ProcessHelper.getUserTasksByProcessInstanceId(processInstanceId);
    // 追加作废UserTask
    addInvalidUserTask(userTasks);
    /*查找流程审批信息*/
    List<ApprovalRecordVO> records = this.selectApprovedTaskListWithAttachment(processInstanceId);
    Map<String, List<ApprovalRecordVO>> recordMap =
        records.stream()
            .collect(Collectors.groupingBy(ApprovalRecordVO::getTaskDefKey, Collectors.toList()));

    userTasks.forEach(
        userTask -> {
          List<ApprovalRecordVO> tempRecords = recordMap.get(userTask.getId());
          /*排除掉申请人发起节点*/
          if (tempRecords != null
              && !tempRecords.isEmpty()
              && !ProcessConstants.TASK_APPLY_NODE.equals(userTask.getId())) {
            ApprovalRecordGroupVO recordGroupVO = new ApprovalRecordGroupVO();
            int tempSn =
                ProcessHelper.getTaskSn(userTask.getExtensionElements(), userTask.getFormKey());
            recordGroupVO.setTaskDefKey(userTask.getId());
            recordGroupVO.setTaskDefName(userTask.getName());
            recordGroupVO.setSn(String.valueOf(tempSn));
            recordGroupVO.setRecords(tempRecords);
            list.add(recordGroupVO);
          }
        });
    list.sort(
        Comparator.comparing(
            ApprovalRecordGroupVO::getSn, Comparator.nullsFirst(Comparator.naturalOrder())));
    return list;
  }

  private static void addInvalidUserTask(List<UserTask> userTasks) {
    // 追加作废节点（默认放在最后面
    UserTask invalidTask = new UserTask();
    invalidTask.setId(ProcessConstants.TASK_INVALID_NODE);
    invalidTask.setName(ProcessConstants.TASK_INVALID_NAME);
    invalidTask.setFormKey(ProcessConstants.TASK_INVALID_FORM_KEY);
    userTasks.add(invalidTask);
  }

  /**
   * 通过流程实例ID 查询流程变量对应的用户信息
   *
   * @param processInstanceId 程实例ID
   * @return
   */
  public Map<String, List<SysUser>> selectAssigneeUsersFromProcessVariables(
      String processInstanceId) {
    Map<String, List<SysUser>> sysUserMap = new HashMap<>();

    // 获取流程变量
    Map<String, HistoricVariableInstance> variables =
        ProcessHelper.getProcessVariables(processInstanceId);
    if (variables.isEmpty()) {
      return sysUserMap;
    }
    Map<String, List<String>> values = ProcessHelper.convertHistoricVariableInstances(variables);
    List<SysUser> userList =
        sysUserService.selectUserByUserNames(
            values.values().stream().flatMap(List::stream).distinct().toArray(String[]::new));
    Map<String, SysUser> userMap =
        userList.stream().collect(Collectors.toMap(SysUser::getUserName, user -> user));
    values.forEach(
        (key, value) -> {
          List<SysUser> users = Lists.newArrayList();
          for (String userName : value) {
            SysUser user = userMap.get(userName);
            if (user != null) users.add(user);
          }
          sysUserMap.put(key, users);
        });
    return sysUserMap;
  }
}
