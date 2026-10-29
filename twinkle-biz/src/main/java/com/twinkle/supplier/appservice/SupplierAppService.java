package com.twinkle.supplier.appservice;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.twinkle.activiti.appservice.WorkflowAccessAppService;
import com.twinkle.activiti.appservice.IProcessAppService;
import com.twinkle.activiti.appservice.WorkflowRoleAppService;
import com.twinkle.activiti.domain.dto.ApprovalInfo2DTO;
import com.twinkle.activiti.domain.dto.StartWorkflowDTO;
import com.twinkle.activiti.utils.ProcessHelper;
import com.twinkle.activiti.appservice.WorkflowParticipationAppService;
import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.common.BizTabFetcher;
import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.core.domain.BaseEntity;
import com.twinkle.common.domain.VO.TabVO;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.TrimFieldNormalizer;
import com.twinkle.supplier.domain.*;
import com.twinkle.supplier.domain.assembler.SupplierAssembler;
import com.twinkle.supplier.domain.dto.*;
import com.twinkle.supplier.domain.vo.*;
import com.twinkle.supplier.service.SupplierService;
import com.twinkle.system.appservice.CodeReferenceAppService;
import com.twinkle.todoremind.appservice.TodoRemindAppService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 供应商主从事务、权限和资料生命周期编排。 */
@Service
@RequiredArgsConstructor
public class SupplierAppService {
  public static final String BIZ_MODEL = Supplier.BIZ_MODEL;
  private final SupplierService suppliers;
  private final CodeReferenceAppService codes;
  private final WorkflowParticipationAppService participation;
  private final com.twinkle.activiti.appservice.WorkItemFactAppService personalFacts;
  private final WorkflowAccessAppService workflowAccess;
  private final IProcessAppService processes;
  private final WorkflowRoleAppService roles;
  private final SupplierAttachmentAppService attachments;
  private final TodoRemindAppService todoRemind;
  public static final String REVIEW_ROLE = "supplier_review_role";
  public static final String APPROVAL_ROLE = "supplier_approve_role";

  /** 列表的范围查询不能消耗Controller设置的分页。
   * @param query 客户端过滤 @return 保留真实total的可见供应商视图 */
  @Transactional(readOnly = true)
  public List<SupplierVO> list(SupplierQueryDTO query) {
    Page<?> page = PageHelper.getLocalPage(); PageHelper.clearPage();
    try {
      SupplierFilter filter = filter(query);
      if (page != null) PageHelper.setLocalPage(page);
      return SupplierAssembler.views(suppliers.visible(filter));
    } finally { PageHelper.clearPage(); }
  }

  /** @param ids engine-selected document IDs @param keyword applied search
   * @return minimal summaries under the existing business visibility policy */
  @Transactional(readOnly = true)
  public List<com.twinkle.common.core.domain.model.WorkbenchBusinessSummary> workbenchRows(List<Long> ids, String keyword) {
    if (!SecurityUtils.hasPermi("supplier:list") || !SecurityUtils.hasPermi("supplier:query") || ids.isEmpty()) return List.of();
    if (ids.size() > 500) throw new IllegalArgumentException("Workbench business batch is too large");
    SupplierQueryDTO query = new SupplierQueryDTO(); query.setKeyword(keyword);
    SupplierFilter filter = filter(query); filter.setIds(List.copyOf(ids));
    return SupplierAssembler.workbenchRows(suppliers.visible(filter));
  }

  /** @param query 同列表过滤（计数忽略当前状态） @return 同数据范围的全部状态计数 */
  @Transactional(readOnly = true)
  public List<SupplierCountVO> counts(SupplierQueryDTO query) {
    SupplierQueryDTO tabQuery = new SupplierQueryDTO();
    tabQuery.setKeyword(query.getKeyword());
    tabQuery.setCreatedFrom(query.getCreatedFrom());
    tabQuery.setCreatedTo(query.getCreatedTo());
    tabQuery.setTodo(query.getTodo());
    tabQuery.setPersonParam(query.getPersonParam());
    SupplierFilter base = filter(tabQuery);
    List<TabVO> tabs = BizTabFetcher.fetchTabsWithStatusEnumQuery(base, suppliers::visible, SupplierApprovalStatus.class);
    List<SupplierCountVO> out = new ArrayList<>();
    for (TabVO tab : tabs) {
      SupplierCountVO vo = new SupplierCountVO();
      vo.setStatus(String.valueOf(tab.getKey()));
      vo.setCount(tab.getCount());
      out.add(vo);
    }
    return out;
  }

  /** @param id 供应商ID @return 有权读取的完整主从资料 */
  @Transactional(readOnly = true)
  public SupplierVO detail(Long id) { return SupplierAssembler.view(requireReadable(id), suppliers.contacts(id),attachments.list(id)); }

  /** @param dto 资料输入 @return 创建的本人草稿ID；不启动审批或接受客户端状态 */
  @Transactional(rollbackFor = Exception.class)
  public String create(SupplierDTO dto) { return create(dto,false); }

  /** @param dto 创建资料 @param submitIntent 是否保存并提交，参与幂等摘要 @return 新草稿ID */
  @Transactional(rollbackFor=Exception.class)
  public String create(SupplierDTO dto,boolean submitIntent) {
    TrimFieldNormalizer.normalizeObject(dto);
    Supplier entity = SupplierAssembler.entity(dto);
    List<SupplierContact> contacts = SupplierAssembler.contacts(dto, null);
    SupplierRules.validate(entity, contacts, false); SupplierRules.requireContactOwnership(List.of(), contacts);
    requireCreditAvailable(null, entity.getCreditCode());
    var actor = SecurityUtils.getLoginUser();
    entity.setSupplierCode(codes.generate("supplier")); entity.setApprovalStatus("draft");
    entity.setApplicantId(actor.getUserId()); entity.setApplicantName(actor.getUser().getNickName()); entity.setRevision(0L);
    if(dto.getCreateRequestKey()!=null) {
      entity.setCreateRequestKey(dto.getCreateRequestKey().toLowerCase(Locale.ROOT));
      entity.setCreateRequestHash(SupplierAssembler.creationHash(dto,submitIntent));
    }
    stamp(entity, true);
    try { if (!suppliers.create(entity)) throw new ServiceException("供应商草稿未能保存，请重试。"); }
    catch (DuplicateKeyException error) { throw duplicate(); }
    for (SupplierContact row : contacts) { row.setSupplierId(entity.getId()); stamp(row, true); }
    suppliers.saveContacts(entity.getId(), contacts);
    attachments.replace(entity.getId(),dto.getQualificationFileIds());
    return entity.getId().toString();
  }

  /** 必须在创建事务之外查询结果，以便并发冲突回滚后读取已提交赢家。
   * @param dto 原创建意图 @param submitIntent 原提交意图 @return 同一请求已提交的ID或null */
  @Transactional(readOnly=true)
  public String createdRequest(SupplierDTO dto,boolean submitIntent) {
    TrimFieldNormalizer.normalizeObject(dto);
    if(dto.getCreateRequestKey()==null)return null;
    Supplier row=suppliers.creation(SecurityUtils.getLoginUser().getUserId(),dto.getCreateRequestKey().toLowerCase(Locale.ROOT));
    if(row==null)return null;
    if(!Objects.equals(row.getCreateRequestHash(),SupplierAssembler.creationHash(dto,submitIntent)))
      throw new ServiceException("该保存请求已创建资料，但当前输入已改变，请从列表核对原记录后编辑。",409);
    if(Integer.valueOf(1).equals(row.getIsDel()))throw new ServiceException("此请求的草稿已删除，请重新打开新增表单。",409);
    return row.getId().toString();
  }

  /** 完整更新资料；明细归属、并发版本和状态均在行锁后校验。
   * @param id 当前供应商 @param dto 完整编辑资料及旧版本 */
  @EnableOperateLog(operateType = BusinessType.UPDATE, serviceClass = SupplierService.class, bizModel = "业务功能示例")
  @Transactional(rollbackFor = Exception.class)
  public void update(Long id, SupplierDTO dto) {
    TrimFieldNormalizer.normalizeObject(dto);
    Supplier old = requireEditable(id);
    if (dto.getRevision() == null || !Objects.equals(dto.getRevision(), old.getRevision()))
      throw new ServiceException("供应商资料已被修改，请刷新核对后再保存。", 409);
    Supplier entity = SupplierAssembler.entity(dto);
    List<SupplierContact> contacts = SupplierAssembler.contacts(dto, id);
    SupplierRules.validate(entity, contacts, false);
    SupplierRules.requireContactOwnership(suppliers.contacts(id), contacts);
    requireCreditAvailable(id, entity.getCreditCode());
    entity.setId(id); entity.setRevision(old.getRevision()); stamp(entity, false);
    try {
      if (suppliers.updateDraft(entity) != 1) throw new ServiceException("供应商状态或版本已变化，请刷新后重试。", 409);
    } catch (DuplicateKeyException error) { throw duplicate(); }
    for (SupplierContact row : contacts) stamp(row, row.getId() == null);
    suppliers.saveContacts(id, contacts);
    attachments.replace(id,dto.getQualificationFileIds());
  }

  /** 发起或重提；沿用统一引擎，角色与资料只能由服务器验证。
   * @param id 本人供应商草稿或退回记录 */
  @EnableOperateLog(operateType = BusinessType.UPDATE, serviceClass = SupplierService.class, bizModel = "业务功能示例")
  @Transactional(rollbackFor = Exception.class)
  public void submit(Long id) {
    if (!SecurityUtils.hasPermi("supplier:submit")) throw new ServiceException("缺少供应商提交权限。", 403);
    Supplier entity = requireEditable(id);
    SupplierRules.validate(entity, suppliers.contacts(id), true);
    Map<String,Object> variables = roles.requireRoles(REVIEW_ROLE, APPROVAL_ROLE);
    variables.put(ProcessConstants.APPLICANT_ASSIGNEE_VARIABLE, SecurityUtils.getLoginUser().getUsername());
    if ("draft".equals(entity.getApprovalStatus())) {
      processes.submit(StartWorkflowDTO.builder().bizModel(BIZ_MODEL).bizId(id)
          .processDefinitionKey("twinkleSupplierOnboarding").variables(variables).build());
    } else {
      var task = workflowAccess.requireTask(BIZ_MODEL, id);
      ApprovalInfo2DTO request = new ApprovalInfo2DTO(); request.setBizId(id); request.setBizModel(BIZ_MODEL);
      request.setTaskId(task.getId()); request.setState(1); request.setVariables(variables);
      processes.approval(request);
    }
    changeStatus(entity, "in_review");
    todoRemind.syncAfterWorkflow(BIZ_MODEL, id);
  }

  /** 通用入口调用前校验真实任务、业务状态、权限及下一角色。
   * @param dto 已经统一入口验证的办理请求 */
  @Transactional(rollbackFor = Exception.class)
  public void requireApprovable(ApprovalInfo2DTO dto) {
    if (!SecurityUtils.hasPermi("supplier:approve")) throw new ServiceException("缺少供应商审批权限。", 403);
    if (dto.getTaskId() == null || dto.getTaskId().isBlank()) throw new ServiceException("请刷新当前任务，供应商审批必须指定taskId。", 409);
    var task = workflowAccess.requireTask(BIZ_MODEL, dto.getBizId(), dto.getTaskId());
    if (!Set.of("task_supplier_review", "task_supplier_approve").contains(task.getTaskDefinitionKey()))
      throw new ServiceException("当前是申请人节点，请通过供应商资料页修改并重新提交。", 409);
    Supplier entity = suppliers.lock(dto.getBizId());
    if (entity == null || !"in_review".equals(entity.getApprovalStatus())) throw new ServiceException("供应商不是审批中，请刷新后重试。", 409);
    if (dto.getRemark() != null && dto.getRemark().length() > 1000) throw new ServiceException("审批备注最多1000字。");
    if (dto.getState() == 1 && "task_supplier_review".equals(task.getTaskDefinitionKey())) roles.requireRoles(APPROVAL_ROLE);
    if (dto.getState() == 0) {
      if (!ProcessConstants.TASK_APPLY_NODE.equals(dto.getToTaskDefinitionKey())) throw new ServiceException("供应商首版只能退回申请人修改。");
      if (dto.getRemark() == null || dto.getRemark().isBlank()) throw new ServiceException("请填写驳回原因，方便申请人修改。");
    }
  }

  /** @param dto 有效审批请求 @param rejected 是否驳回；历史仍归统一引擎 */
  @Transactional(rollbackFor = Exception.class)
  public void approvalResult(ApprovalInfo2DTO dto, boolean rejected) {
    Supplier entity = suppliers.lock(dto.getBizId());
    String status = rejected ? "returned" : ProcessHelper.isProcessInstanceEnded(
        workflowAccess.requireReadable(BIZ_MODEL,dto.getBizId()).getProcInstId()) ? "approved" : "in_review";
    changeStatus(entity,status);
  }

  /** @param entity 持有行锁的旧版本 @param status 新业务状态 */
  private void changeStatus(Supplier entity, String status) {
    entity.setApprovalStatus(status); stamp(entity,false);
    if (suppliers.changeStatus(entity) != 1) throw new ServiceException("供应商状态已变化，请刷新重试。",409);
  }

  /** @param id 本人从未提交的草稿 */
  @EnableOperateLog(operateType = BusinessType.DELETE, serviceClass = SupplierService.class, bizModel = "业务功能示例")
  @Transactional(rollbackFor = Exception.class)
  public void delete(Long id) {
    Supplier entity = requireEditable(id);
    if (!"draft".equals(entity.getApprovalStatus())) throw new ServiceException("只有从未提交的草稿可删除，已提交记录须保留。");
    attachments.replace(id,List.of());
    suppliers.deleteDraft(id);
  }

  /** 仅给出同名提示，不暴露其他不可见记录的ID、联系人或数量。
   * @param id 当前供应商，可空 @param name 待核对名称 @return 是否可能同名 */
  @Transactional(readOnly = true)
  public boolean duplicateName(Long id, String name) {
    if (id != null) requireReadable(id);
    if (name == null || name.isBlank() || name.trim().length() > 200) throw new ServiceException("请填写有效供应商名称。");
    return suppliers.duplicateNames(id, name.trim()) > 0;
  }

  /** 跨附件/审批读取复用同一授权，不依赖前端按钮。
   * @param id 供应商主键 @return 可读业务实体 */
  @Transactional(readOnly = true)
  public Supplier requireReadable(Long id) {
    if (!SecurityUtils.hasPermi("supplier:query")) throw new ServiceException("缺少供应商查看权限，请联系管理员。", 403);
    SupplierFilter filter = filter(new SupplierQueryDTO()); filter.setId(id);
    List<Supplier> rows = suppliers.visible(filter);
    if (rows.isEmpty()) throw new ServiceException("供应商不存在或不在您的可见范围，请返回列表核对。", 403);
    return rows.getFirst();
  }

  /** 必须先持工作流锁，再持资料行锁，避免审批和资料修改交错。
   * @param id 供应商ID @return 本人可编辑资料 */
  private Supplier requireEditable(Long id) {
    workflowAccess.lockWorkflow(BIZ_MODEL, id);
    Supplier entity = suppliers.lock(id);
    if (entity == null || !Objects.equals(entity.getApplicantId(), SecurityUtils.getLoginUser().getUserId()))
      throw new ServiceException("供应商不存在或非本人申请，不能修改或提交。", 403);
    if (!Set.of("draft", "returned").contains(entity.getApprovalStatus()))
      throw new ServiceException("供应商当前为审批中或已通过，资料只读，请刷新状态。", 409);
    if ("returned".equals(entity.getApprovalStatus()) && !ProcessConstants.TASK_APPLY_NODE.equals(
        workflowAccess.requireTask(BIZ_MODEL, id).getTaskDefinitionKey()))
      throw new ServiceException("当前不在申请人修改节点，不能编辑资料。", 409);
    return entity;
  }

  /** @param query 客户端过滤 @return 绑定认证上下文的服务层过滤 */
  private SupplierFilter filter(SupplierQueryDTO query) {
    SupplierFilter filter = SupplierAssembler.filter(query);
    if (filter.getStatus() != null && !SupplierRules.STATUSES.contains(filter.getStatus())) throw new ServiceException("请选择有效供应商状态。");
    if (filter.getCreatedFrom() != null && filter.getCreatedTo() != null && filter.getCreatedFrom().after(filter.getCreatedTo()))
      throw new ServiceException("开始时间不能晚于结束时间，请调整筛选。");
    filter.setUserId(SecurityUtils.getLoginUser().getUserId());
    filter.setUsername(SecurityUtils.getLoginUser().getUsername());
    filter.setManager(SecurityUtils.isAdmin(filter.getUserId()) || SecurityUtils.hasPermi("supplier:manage"));
    filter.setSharedReader(SecurityUtils.hasPermi("supplier:query"));
    if (!filter.isManager()) filter.setParticipatedIds(participation.currentBusinessIds(BIZ_MODEL));
    if(query.getTodo()!=null||query.getPersonParam()!=null)filter.setIds(personalFacts.personalTaskIds(BIZ_MODEL,query.getTodo(),query.getPersonParam()));
    return filter;
  }

  /** @param id 当前记录或null @param credit 规范化可空信用代码 */
  private void requireCreditAvailable(Long id, String credit) {
    if (suppliers.creditExists(id, credit)) throw duplicate();
  }

  /** @return 不泄露冲突记录身份的可行动错误 */
  private ServiceException duplicate() { return new ServiceException("供应商编号或信用代码已占用，请核对资料后重试；不可见记录请联系管理者核查。", 409); }

  /** @param entity 待保存实体 @param creating 是否新建；更新不覆盖创建审计 */
  private void stamp(BaseEntity entity, boolean creating) {
    var actor = SecurityUtils.getLoginUser(); Date now = new Date();
    if (creating) {
      entity.setIsDel(0); entity.setCreateId(actor.getUserId()); entity.setCreateBy(actor.getUsername());
      entity.setCreateName(actor.getUser().getNickName()); entity.setCreateTime(now);
    }
    entity.setUpdateId(actor.getUserId()); entity.setUpdateBy(actor.getUsername());
    entity.setUpdateName(actor.getUser().getNickName()); entity.setUpdateTime(now);
  }
}
