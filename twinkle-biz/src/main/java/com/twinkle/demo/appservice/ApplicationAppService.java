package com.twinkle.demo.appservice;

import com.twinkle.activiti.appservice.IProcessAppService;
import com.twinkle.activiti.appservice.WorkflowAccessAppService;
import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.StartWorkflowDTO;
import com.twinkle.activiti.utils.ProcessHelper;
import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.domain.VO.TabVO;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.BizTabFetcher;
import com.twinkle.demo.domain.ApplicationStatus;
import com.twinkle.demo.domain.ApplicationTabQuery;
import com.twinkle.demo.domain.vo.ApplicationCountVO;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.demo.domain.Application;
import com.twinkle.demo.domain.assembler.ApplicationAssembler;
import com.twinkle.demo.domain.dto.ApplicationDTO;
import com.twinkle.demo.domain.vo.ApplicationVO;
import com.twinkle.demo.service.ApplicationService;
import com.twinkle.system.appservice.UserReferenceAppService;
import com.twinkle.todoremind.appservice.TodoRemindAppService;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 通用申请编排；身份、状态和流程变量只能来自服务器。 */
@Service
@RequiredArgsConstructor
public class ApplicationAppService {
  public static final String BIZ_MODEL = "biz_application";
  private final ApplicationService applications;
  private final UserReferenceAppService users;
  private final IProcessAppService processes;
  private final WorkflowAccessAppService access;
  private final com.twinkle.activiti.appservice.WorkItemFactAppService personalFacts;
  private final TodoRemindAppService todoRemind;

  /**
   * 查询当前用户可见申请。
   * @return 稳定视图列表
   */
  @Transactional(readOnly = true)
  public List<ApplicationVO> list() {return list(null,null,null);}

  /** @param people ERP-style caller filter @param todo registered personal action
   * @return original business list under the exact current-caller action intersection */
  @Transactional(readOnly=true)
  public List<ApplicationVO> list(List<Long> people,String todo) { return list(people, todo, null); }

  /**
   * @param people ERP-style caller filter
   * @param todo registered personal action
   * @param status optional business status tab
   * @return original business list under the exact current-caller action intersection
   */
  @Transactional(readOnly=true)
  public List<ApplicationVO> list(List<Long> people,String todo,String status) {
    if (status != null && !status.isBlank() && !ApplicationStatus.codes().contains(status)) {
      throw new ServiceException("请选择有效申请状态。");
    }
    var page=com.github.pagehelper.PageHelper.getLocalPage();com.github.pagehelper.PageHelper.clearPage();
    try {
      var ids=todo==null&&people==null?null:personalFacts.personalTaskIds(BIZ_MODEL,todo,people);
      if(page!=null)com.github.pagehelper.PageHelper.setLocalPage(page);
      return ApplicationAssembler.toVOs(applications.visible(SecurityUtils.getUserId(),SecurityUtils.getUsername(),SecurityUtils.isAdmin(SecurityUtils.getUserId()),ids,null,status));
    } finally {com.github.pagehelper.PageHelper.clearPage();}
  }

  /**
   * 同列表可见范围的状态 Tab 计数（忽略当前 status 筛选）。
   * @param people optional person filter with todo
   * @param todo optional personal action
   * @return 各业务状态数量
   */
  @Transactional(readOnly = true)
  public List<ApplicationCountVO> counts(List<Long> people, String todo) {
    ApplicationTabQuery base = new ApplicationTabQuery();
    base.setUserId(SecurityUtils.getUserId());
    base.setUsername(SecurityUtils.getUsername());
    base.setAdministrator(SecurityUtils.isAdmin(base.getUserId()));
    base.setIds(todo == null && people == null ? null : personalFacts.personalTaskIds(BIZ_MODEL, todo, people));
    List<TabVO> tabs = BizTabFetcher.fetchTabsWithStatusEnumQuery(
        base,
        query -> applications.visible(query.getUserId(), query.getUsername(), query.isAdministrator(), query.getIds(), null, query.getStatus()),
        ApplicationStatus.class);
    return tabs.stream().map(tab -> {
      ApplicationCountVO vo = new ApplicationCountVO();
      vo.setStatus(String.valueOf(tab.getKey()));
      vo.setCount(tab.getCount());
      return vo;
    }).toList();
  }

  /** @param ids bounded engine fact IDs @param keyword applied title filter
   * @return minimal summaries using the same read policy as the business list */
  @Transactional(readOnly = true)
  public List<com.twinkle.common.core.domain.model.WorkbenchBusinessSummary> workbenchRows(List<Long> ids, String keyword) {
    SecurityUtils.requireLoginUser();
    if (ids.isEmpty()) return List.of();
    if (ids.size() > 500) throw new IllegalArgumentException("Workbench business batch is too large");
    return ApplicationAssembler.workbenchRows(applications.visible(SecurityUtils.getUserId(), SecurityUtils.getUsername(),
        SecurityUtils.isAdmin(SecurityUtils.getUserId()), List.copyOf(ids), keyword));
  }

  /**
   * 查询可见申请详情。
   * @param id 申请 ID
   * @return 申请视图
   */
  @Transactional(readOnly = true)
  public ApplicationVO detail(Long id) { return ApplicationAssembler.toVO(requireVisible(id)); }

  /**
   * 保存新申请，不能直接创建已审批状态。
   * @param dto 可编辑字段
   * @return 新申请 ID
   */
  @Transactional(rollbackFor = Exception.class)
  public Long create(ApplicationDTO dto) {
    Application entity = ApplicationAssembler.toEntity(dto);
    validateParticipants(entity);
    entity.setApplicantId(SecurityUtils.getUserId()); entity.setStatus("draft"); entity.setIsDel(0);
    entity.setCreateId(SecurityUtils.getUserId()); entity.setCreateBy(SecurityUtils.getUsername());
    entity.setCreateName(SecurityUtils.getNickName()); entity.setCreateTime(new Date());
    if (!applications.create(entity) || entity.getId() == null) {
      throw new ServiceException("申请保存失败，请重试。");
    }
    return entity.getId();
  }

  /**
   * 修改本人未提交或退回申请；已启动流程不允许改写审批人。
   * @param id 申请 ID
   * @param dto 表单
   */
  @EnableOperateLog(operateType = BusinessType.UPDATE, serviceClass = ApplicationService.class, bizModel = "通用申请")
  @Transactional(rollbackFor = Exception.class)
  public void update(Long id, ApplicationDTO dto) {
    Application old = requireOwner(id);
    if (!List.of("draft", "returned").contains(old.getStatus())) throw new ServiceException("当前申请不可编辑，请等待审批或作废。");
    Application entity = ApplicationAssembler.toEntity(dto);
    if ("returned".equals(old.getStatus()) && (!Objects.equals(old.getReviewer(), entity.getReviewer())
        || !Objects.equals(old.getApprover(), entity.getApprover()) || !Objects.equals(old.getSkipReview(), entity.getSkipReview())
        || !Objects.equals(old.getReviewMode(), entity.getReviewMode()) || !Objects.equals(old.getApprovalMode(), entity.getApprovalMode())
        || !ApplicationAssembler.reviewers(old).equals(ApplicationAssembler.reviewers(entity)) || !ApplicationAssembler.approvers(old).equals(ApplicationAssembler.approvers(entity)))) {
      throw new ServiceException("已启动流程不能更换审批人或跳过规则，请保留原设置。");
    }
    validateParticipants(entity);
    entity.setId(id); entity.setUpdateId(SecurityUtils.getUserId()); entity.setUpdateBy(SecurityUtils.getUsername());
    entity.setUpdateTime(new Date()); applications.updateById(entity);
  }

  /**
   * 删除本人草稿；已发起流程不得直接删除。
   * @param id 申请 ID
   */
  @EnableOperateLog(operateType = BusinessType.DELETE, serviceClass = ApplicationService.class, bizModel = "通用申请")
  @Transactional(rollbackFor = Exception.class)
  public void delete(Long id) {
    Application entity = requireOwner(id);
    if (!"draft".equals(entity.getStatus())) throw new ServiceException("只有草稿可删除，已提交申请请使用流程作废。");
    applications.removeById(id);
  }

  /**
   * 发起流程或重新提交退回申请，不创建重复流程实例。
   * @param id 申请 ID
   */
  @EnableOperateLog(operateType = BusinessType.UPDATE, serviceClass = ApplicationService.class, bizModel = "通用申请")
  @Transactional(rollbackFor = Exception.class)
  public void submit(Long id) {
    access.lockWorkflow(BIZ_MODEL, id);
    Application entity = requireOwner(id);
    validateParticipants(entity);
    if ("draft".equals(entity.getStatus())) {
      boolean multi = !"single".equals(entity.getReviewMode()) || !"single".equals(entity.getApprovalMode());
      processes.submit(StartWorkflowDTO.builder().bizModel(BIZ_MODEL).bizId(id)
          .processDefinitionKey(multi ? "twinkleApplicationMulti" : "twinkleApplication")
          .variables(ApplicationAssembler.engineVariables(entity, SecurityUtils.getUsername())).build());
    } else if ("returned".equals(entity.getStatus())) {
      var current = access.requireTask(BIZ_MODEL, id);
      ApprovalInfo2DTO approval = new ApprovalInfo2DTO();
      approval.setTaskId(current.getId());
      approval.setBizModel(BIZ_MODEL); approval.setBizId(id); approval.setState(1);
      processes.approval(approval);
    } else throw new ServiceException("当前申请已提交或结束，请勿重复发起流程。", 409);
    changeStatus(id, "in_review");
    todoRemind.syncAfterWorkflow(BIZ_MODEL, id);
  }

  /**
   * 审批业务钩子同步状态，流程推进仍由通用引擎执行。
   * @param dto 审批请求
   * @param rejected 是否驳回
   */
  @Transactional(rollbackFor = Exception.class)
  public void approvalResult(ApprovalInfo2DTO dto, boolean rejected) {
    String status;
    if (rejected) {
      String target = dto.getToTaskDefinitionKey();
      if (target == null || target.isBlank()) {
        var task = access.requireTask(BIZ_MODEL, dto.getBizId());
        target = com.twinkle.activiti.utils.RollbackTargets.find(task.getProcessInstanceId(), task).stream().findFirst().orElse("");
      }
      status = ProcessConstants.TASK_APPLY_NODE.equals(target) ? "returned" : "in_review";
    } else {
      var workflow = access.requireReadable(BIZ_MODEL, dto.getBizId());
      status = ProcessHelper.isProcessInstanceEnded(workflow.getProcInstId()) ? "approved" : "in_review";
    }
    changeStatus(dto.getBizId(), status);
  }

  /**
   * 作废钩子更新业务生命周期。
   * @param id 申请 ID
   */
  @Transactional(rollbackFor = Exception.class)
  public void invalidate(Long id) { changeStatus(id, "invalid"); }

  /** Validate modes and every selected account before starting a round.
   * @param entity normalized business inputs */
  private void validateParticipants(Application entity) {
    var reviewers = validatePanel(entity.getReviewMode(), ApplicationAssembler.reviewers(entity));
    var approvers = validatePanel(entity.getApprovalMode(), ApplicationAssembler.approvers(entity));
    ApplicationAssembler.canonicalParticipants(entity, reviewers, approvers);
  }

  /** @param mode single/all/any @param accounts normalized frozen participants @return canonical active distinct accounts */
  private List<String> validatePanel(String mode, List<String> accounts) {
    if (!List.of("single", "all", "any").contains(mode) || accounts.isEmpty() || accounts.size() > 30) throw new ServiceException("请选择有效审批方式和1至30名审批人。");
    List<String> canonical = accounts.stream().map(users::requireActive).map(user -> user.getUserName()).distinct().toList();
    if ("single".equals(mode) && canonical.size() != 1) throw new ServiceException("单人审批只能选择一人，请切换为会审或或审。");
    return canonical;
  }

  /**
   * 读取并校验可见范围。
   * @param id 申请 ID
   * @return 当前用户可见实体
   */
  private Application requireVisible(Long id) {
    Application entity = applications.getById(id);
    if (entity == null) throw new ServiceException("申请不存在，请刷新列表。");
    boolean visible = SecurityUtils.isAdmin(SecurityUtils.getUserId()) || SecurityUtils.getUserId().equals(entity.getApplicantId())
        || ApplicationAssembler.reviewers(entity).contains(SecurityUtils.getUsername()) || ApplicationAssembler.approvers(entity).contains(SecurityUtils.getUsername());
    if (!visible) throw new ServiceException("当前账号无权访问该申请。");
    return entity;
  }

  /**
   * 只允许申请人修改、提交和删除其单据。
   * @param id 申请 ID
   * @return 本人申请
   */
  private Application requireOwner(Long id) {
    Application entity = requireVisible(id);
    if (!SecurityUtils.getUserId().equals(entity.getApplicantId())) throw new ServiceException("只有申请人可以修改或提交该申请。");
    return entity;
  }

  /**
   * 更新业务状态，不修改引擎历史。
   * @param id 申请 ID
   * @param status 语义化状态
   */
  private void changeStatus(Long id, String status) {
    applications.lambdaUpdate().eq(Application::getId, id).set(Application::getStatus, status).update();
  }
}
