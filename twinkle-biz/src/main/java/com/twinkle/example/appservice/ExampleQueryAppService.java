package com.twinkle.example.appservice;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.twinkle.activiti.appservice.WorkItemFactAppService;
import com.twinkle.activiti.appservice.WorkflowParticipationAppService;
import com.twinkle.common.BizTabFetcher;
import com.twinkle.common.annotation.field.EnableFieldPermission;
import com.twinkle.common.appservice.CommonAttachmentReferenceAppService;
import com.twinkle.common.appservice.ReportTaskAppService;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.domain.VO.TabVO;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.example.domain.*;
import com.twinkle.example.domain.assembler.ExampleAssembler;
import com.twinkle.example.domain.assembler.ExampleExportAssembler;
import com.twinkle.example.domain.dto.*;
import com.twinkle.example.domain.vo.*;
import com.twinkle.example.service.ExampleService;
import com.twinkle.system.appservice.BusinessFileReadPolicy;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 业务功能示例查询编排：列表、页签、详情、导出、资质读取与工作台可见行。 */
@Service
@RequiredArgsConstructor
public class ExampleQueryAppService implements BusinessFileReadPolicy {
  public static final String BIZ_MODEL = Example.BIZ_MODEL;
  private final ExampleService examples;
  private final WorkflowParticipationAppService participation;
  private final WorkItemFactAppService personalFacts;
  private final CommonAttachmentReferenceAppService relations;
  private final ReportTaskAppService reports;
  private final ObjectProvider<ExampleQueryAppService> self;

  @org.springframework.beans.factory.annotation.Value("${twinkle.report.page-size:1000}")
  private int pageSize = 1000;

  /**
   * 列表的范围查询不能消耗Controller设置的分页。
   *
   * @param query 客户端过滤 @return 保留真实total的可见供应商视图
   */
  @Transactional(readOnly = true)
  public List<ExampleVO> list(ExampleQueryDTO query) {
    Page<?> page = PageHelper.getLocalPage();
    PageHelper.clearPage();
    try {
      ExampleFilter filter = filter(query);
      if (page != null) PageHelper.setLocalPage(page);
      return ExampleAssembler.views(examples.visible(filter));
    } finally {
      PageHelper.clearPage();
    }
  }

  /**
   * @param ids engine-selected document IDs @param keyword applied search
   * @return minimal summaries under the existing business visibility policy
   */
  @Transactional(readOnly = true)
  public List<com.twinkle.common.core.domain.model.WorkbenchBusinessSummary> workbenchRows(
      List<Long> ids, String keyword) {
    if (!SecurityUtils.hasPermi("example:list")
        || !SecurityUtils.hasPermi("example:query")
        || ids.isEmpty()) return List.of();
    if (ids.size() > 500)
      throw new IllegalArgumentException("Workbench business batch is too large");
    ExampleQueryDTO query = new ExampleQueryDTO();
    query.setKeyword(keyword);
    ExampleFilter filter = filter(query);
    filter.setIds(List.copyOf(ids));
    return ExampleAssembler.workbenchRows(examples.visible(filter));
  }

  /**
   * @param query 同列表过滤（计数忽略当前状态） @return 同数据范围的全部状态计数
   */
  @Transactional(readOnly = true)
  public List<ExampleCountVO> counts(ExampleQueryDTO query) {
    ExampleQueryDTO tabQuery = new ExampleQueryDTO();
    tabQuery.setKeyword(query.getKeyword());
    tabQuery.setCreatedFrom(query.getCreatedFrom());
    tabQuery.setCreatedTo(query.getCreatedTo());
    tabQuery.setTodo(query.getTodo());
    tabQuery.setPersonParam(query.getPersonParam());
    ExampleFilter base = filter(tabQuery);
    List<TabVO<String>> tabs =
        BizTabFetcher.fetchTabsWithStatusEnum(
            ExampleFilter.class,
            q -> {
              q.setKeyword(base.getKeyword());
              q.setCreatedFrom(base.getCreatedFrom());
              q.setCreatedTo(base.getCreatedTo());
              q.setIds(base.getIds());
              q.setUserId(base.getUserId());
              q.setUsername(base.getUsername());
              q.setManager(base.isManager());
              q.setSharedReader(base.isSharedReader());
              q.setParticipatedIds(base.getParticipatedIds());
              return examples.visible(q);
            },
            ExampleApprovalStatus.class);
    List<ExampleCountVO> out = new ArrayList<>();
    for (TabVO<String> tab : tabs) {
      ExampleCountVO vo = new ExampleCountVO();
      vo.setStatus(String.valueOf(tab.getKey()));
      vo.setCount(tab.getCount());
      out.add(vo);
    }
    return out;
  }

  /**
   * @param id 供应商ID @return 有权读取的完整主从资料
   */
  @Transactional(readOnly = true)
  public ExampleVO detail(Long id) {
    return ExampleAssembler.view(
        requireReadable(id), examples.contacts(id), listQualifications(id));
  }

  /**
   * @param id 已授权供应商 @return 资质附件元数据
   */
  @Transactional(readOnly = true)
  public List<ExampleAttachmentVO> listQualifications(Long id) {
    return ExampleAssembler.attachments(
        relations.list(BIZ_MODEL, id, ExampleAppService.QUALIFICATION_TYPE));
  }

  /**
   * @param fileId 已存在文件 @return 本模型的关联，交给调用方逐个验证业务读范围
   */
  @Transactional(readOnly = true)
  public List<CommonAttachment> qualificationReferences(String fileId) {
    return relations.references(BIZ_MODEL, fileId, ExampleAppService.QUALIFICATION_TYPE);
  }

  /**
   * 仅给出同名提示，不暴露其他不可见记录的ID、联系人或数量。
   *
   * @param id 当前供应商，可空 @param name 待核对名称 @return 是否可能同名
   */
  @Transactional(readOnly = true)
  public boolean duplicateName(Long id, String name) {
    if (id != null) requireReadable(id);
    if (name == null || name.isBlank() || name.trim().length() > 200)
      throw new ServiceException("请填写有效供应商名称。");
    return examples.duplicateNames(id, name.trim()) > 0;
  }

  /**
   * 跨附件/审批读取复用同一授权，不依赖前端按钮。
   *
   * @param id 供应商主键 @return 可读业务实体
   */
  @Transactional(readOnly = true)
  public Example requireReadable(Long id) {
    if (!SecurityUtils.hasPermi("example:query"))
      throw new ServiceException("缺少业务功能示例查看权限，请联系管理员。", 403);
    ExampleFilter filter = filter(new ExampleQueryDTO());
    filter.setId(id);
    List<Example> rows = examples.visible(filter);
    if (rows.isEmpty()) throw new ServiceException("供应商不存在或不在您的可见范围，请返回列表核对。", 403);
    return rows.getFirst();
  }

  /**
   * 附件标识不是权限；关联存在且当前用户可读业务才授予下载。
   *
   * @param fileId 文件标识 @return 供应商关系是否授予当前用户读取
   */
  @Override
  @Transactional(readOnly = true)
  public boolean canRead(String fileId) {
    if (!SecurityUtils.hasPermi("example:download")) return false;
    for (var relation : qualificationReferences(fileId)) {
      try {
        requireReadable(relation.getBizId());
        return true;
      } catch (ServiceException denied) {
        /* Another linked business must be independently authorized. */
      }
    }
    return false;
  }

  /**
   * 导出复用同一列表授权与通用报表工具，不受当前页限制；导出行走字段权限注解路径。
   *
   * @param query 提交时的列表筛选，不接收客户端ID范围/页码
   * @return 已提交异步报表任务ID
   */
  public String export(ExampleQueryDTO query) {
    requireExportPermissions();
    var frozen = ExampleExportAssembler.snapshot(query);
    PageHelper.startPage(1, 1);
    try {
      var first = list(frozen);
      if (first instanceof com.github.pagehelper.Page<?> page
          && page.getTotal() > ReportTaskAppService.MAX_ROWS)
        throw new ServiceException("导出最多10万条，请缩小筛选后重试。", 400);
    } finally {
      PageHelper.clearPage();
    }
    return reports
        .export(
            "业务功能示例列表",
            Example.BIZ_MODEL,
            () -> exportPage(frozen),
            pageSize,
            ExampleExportRow.class)
        .toString();
  }

  /**
   * 注解路径入口：导出行经 {@link EnableFieldPermission} 切面按 {@code @FieldPermission} 掩码。经 ObjectProvider
   * 自代理调用，避免同类自调用绕过 Spring AOP。
   *
   * @param rows 已组装的导出白名单行 @return 按当前用户字段权限掩码后的同一列表
   */
  @EnableFieldPermission
  public List<ExampleExportRow> maskExportRows(List<ExampleExportRow> rows) {
    return rows;
  }

  /**
   * @param frozen 不可被HTTP后续修改的查询快照
   * @return 工作线程当前权限下的一批记录（已按字段权限注解路径掩码）
   */
  private List<ExampleExportRow> exportPage(ExampleQueryDTO frozen) {
    requireExportPermissions();
    return self.getObject().maskExportRows(ExampleExportAssembler.rows(list(frozen)));
  }

  /** 同列表/详情权限，不新增或扩大普通角色授权。 */
  private void requireExportPermissions() {
    SecurityUtils.requireLoginUser();
    if (!SecurityUtils.hasPermi("example:list") || !SecurityUtils.hasPermi("example:query"))
      throw new ServiceException("缺少业务功能示例列表或读取权限，不能导出。", 403);
  }

  /**
   * @param query 客户端过滤 @return 绑定认证上下文的服务层过滤
   */
  private ExampleFilter filter(ExampleQueryDTO query) {
    ExampleFilter filter = ExampleAssembler.filter(query);
    if (filter.getStatus() != null && !ExampleRules.STATUSES.contains(filter.getStatus()))
      throw new ServiceException("请选择有效业务单据状态。");
    if (filter.getCreatedFrom() != null
        && filter.getCreatedTo() != null
        && filter.getCreatedFrom().after(filter.getCreatedTo()))
      throw new ServiceException("开始时间不能晚于结束时间，请调整筛选。");
    filter.setUserId(SecurityUtils.getLoginUser().getUserId());
    filter.setUsername(SecurityUtils.getLoginUser().getUsername());
    filter.setManager(
        SecurityUtils.isAdmin(filter.getUserId()) || SecurityUtils.hasPermi("example:manage"));
    filter.setSharedReader(SecurityUtils.hasPermi("example:query"));
    if (!filter.isManager()) filter.setParticipatedIds(participation.currentBusinessIds(BIZ_MODEL));
    if (query.getTodo() != null || query.getPersonParam() != null)
      filter.setIds(
          personalFacts.personalTaskIds(BIZ_MODEL, query.getTodo(), query.getPersonParam()));
    return filter;
  }
}
