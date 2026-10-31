package com.twinkle.bizexample.domain.assembler;

import com.github.pagehelper.Page;
import com.twinkle.bizexample.domain.*;
import com.twinkle.bizexample.domain.dto.*;
import com.twinkle.bizexample.domain.vo.BizExampleVO;
import java.util.*;

/** 供应商纯数据映射；权限和生命周期规则留在应用层。 */
public final class BizExampleAssembler {
  /** 禁止实例化。 */
  private BizExampleAssembler() {}

  /**
   * @param dto 资料输入 @return 不含服务器身份/状态的实体
   */
  public static BizExample entity(BizExampleDTO dto) {
    BizExample entity = new BizExample();
    entity.setBizExampleName(clean(dto.getBizExampleName()));
    entity.setShortName(clean(dto.getShortName()));
    String credit = clean(dto.getCreditCode());
    entity.setCreditCode(credit == null ? null : credit.toUpperCase(Locale.ROOT));
    entity.setAddress(clean(dto.getAddress()));
    entity.setRemark(clean(dto.getRemark()));
    return entity;
  }

  /**
   * @param dto 联系人输入 @param bizExampleId 已确认供应商 @return 顺序稳定的联系人
   */
  public static List<BizExampleContact> contacts(BizExampleDTO dto, Long bizExampleId) {
    List<BizExampleContact> rows = new ArrayList<>();
    for (var input : dto.getContacts()) {
      BizExampleContact row = new BizExampleContact();
      row.setId(input.getId());
      row.setBizExampleId(bizExampleId);
      row.setName(clean(input.getName()));
      row.setPhone(clean(input.getPhone()));
      row.setEmail(clean(input.getEmail()));
      row.setPosition(clean(input.getPosition()));
      row.setPrimaryContact(input.isPrimaryContact());
      row.setOrderNum(rows.size());
      rows.add(row);
    }
    return rows;
  }

  /**
   * @param row 主记录 @param contacts 已授权联系人 @return 精确ID的视图
   */
  public static BizExampleVO view(BizExample row, List<BizExampleContact> contacts) {
    return view(row, contacts, List.of());
  }

  /**
   * @param row 主记录 @param contacts 已授权联系人 @param qualifications 已授权资质 @return 完整资料
   */
  public static BizExampleVO view(
      BizExample row,
      List<BizExampleContact> contacts,
      List<com.twinkle.bizexample.domain.vo.BizExampleAttachmentVO> qualifications) {
    return new BizExampleVO(
        String.valueOf(row.getId()),
        row.getBizExampleCode(),
        row.getBizExampleName(),
        row.getShortName(),
        row.getCreditCode(),
        row.getAddress(),
        row.getApprovalStatus(),
        String.valueOf(row.getApplicantId()),
        row.getApplicantName(),
        row.getRemark(),
        row.getRevision(),
        row.getCreateTime(),
        row.getUpdateTime(),
        contacts.stream()
            .map(
                c ->
                    new BizExampleVO.ContactVO(
                        String.valueOf(c.getId()),
                        c.getName(),
                        c.getPhone(),
                        c.getEmail(),
                        c.getPosition(),
                        Boolean.TRUE.equals(c.getPrimaryContact())))
            .toList(),
        qualifications);
  }

  /**
   * @param rows 分页或普通实体集合 @return 保留数据库total的视图，不以页内数量替代total
   */
  public static List<BizExampleVO> views(List<BizExample> rows) {
    List<BizExampleVO> mapped = rows.stream().map(row -> view(row, List.of())).toList();
    if (rows instanceof Page<?> source) {
      Page<BizExampleVO> page = new Page<>(source.getPageNum(), source.getPageSize());
      page.setTotal(source.getTotal());
      page.addAll(mapped);
      return page;
    }
    return mapped;
  }

  /**
   * @param rows authorized main records @return minimal public workbench summaries
   */
  public static List<com.twinkle.common.core.domain.model.WorkbenchBusinessSummary> workbenchRows(
      List<BizExample> rows) {
    return rows.stream()
        .map(
            row ->
                new com.twinkle.common.core.domain.model.WorkbenchBusinessSummary(
                    row.getId(),
                    row.getBizExampleCode(),
                    row.getBizExampleName(),
                    row.getApplicantName(),
                    row.getApprovalStatus()))
        .toList();
  }

  /**
   * @param dto 查询边界 @return 不含授权上下文的持久化过滤条件
   */
  public static BizExampleFilter filter(BizExampleQueryDTO dto) {
    BizExampleFilter filter = new BizExampleFilter();
    filter.setKeyword(clean(dto.getKeyword()));
    filter.setStatus(clean(dto.getStatus()));
    filter.setCreatedFrom(dto.getCreatedFrom());
    filter.setCreatedTo(dto.getCreatedTo());
    return filter;
  }

  /**
   * @param dto 创建白名单 @param submit 保存/提交意图 @return 规范化请求SHA256，不含账号、审计或原始正文存储
   */
  public static String creationHash(BizExampleDTO dto, boolean submit) {
    BizExample row = entity(dto);
    var people =
        contacts(dto, null).stream()
            .map(
                c ->
                    Arrays.asList(
                        c.getId(),
                        c.getName(),
                        c.getPhone(),
                        c.getEmail(),
                        c.getPosition(),
                        c.getPrimaryContact()))
            .toList();
    var payload =
        Arrays.asList(
            row.getBizExampleName(),
            row.getShortName(),
            row.getCreditCode(),
            row.getAddress(),
            row.getRemark(),
            people,
            dto.getQualificationFileIds() == null ? List.of() : dto.getQualificationFileIds(),
            submit);
    try {
      byte[] bytes =
          com.alibaba
              .fastjson2
              .JSON
              .toJSONString(payload)
              .getBytes(java.nio.charset.StandardCharsets.UTF_8);
      return java.util.HexFormat.of()
          .formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
    } catch (java.security.NoSuchAlgorithmException impossible) {
      throw new IllegalStateException("Required SHA-256 is unavailable.", impossible);
    }
  }

  /**
   * @param rows 关系实体 @return 精确ID与文件元数据
   */
  public static List<com.twinkle.bizexample.domain.vo.BizExampleAttachmentVO> attachments(
      List<com.twinkle.common.domain.CommonAttachment> rows) {
    return rows.stream()
        .map(
            row ->
                new com.twinkle.bizexample.domain.vo.BizExampleAttachmentVO(
                    row.getId().toString(), row.getFileId(), row.getFileName(), row.getFileType()))
        .toList();
  }

  /**
   * @param id 供应商ID @param file 服务端文件记录 @param type 业务类型 @param now 服务端审计时间 @return 新关联
   */
  public static com.twinkle.common.domain.CommonAttachment attachment(
      Long id, com.twinkle.system.domain.FileUploadRecord file, String type, Date now) {
    var row = new com.twinkle.common.domain.CommonAttachment();
    row.setBizModel(BizExample.BIZ_MODEL);
    row.setBizId(id);
    row.setBizType(type);
    row.setFileId(file.getFileId());
    row.setFileName(file.getFileName());
    row.setFileType(file.getContentType());
    row.setCreateTime(now);
    row.setUpdateTime(now);
    return row;
  }

  /**
   * @return 未发起草稿的空流程视图
   */
  public static com.twinkle.bizexample.domain.vo.BizExampleApprovalVO emptyApproval() {
    return new com.twinkle.bizexample.domain.vo.BizExampleApprovalVO(
        List.of(), List.of(), List.of(), null, false);
  }

  /**
   * @param steps 引擎进度 @param records 引擎历史 @param tasks 实际任务 @param taskId 已确定的本人有效任务 @return 流程视图
   */
  public static com.twinkle.bizexample.domain.vo.BizExampleApprovalVO approval(
      List<com.twinkle.activiti.domain.vo.ApprovalProgressVO> steps,
      List<com.twinkle.activiti.domain.vo.ApprovalRecordGroupVO> records,
      List<com.twinkle.activiti.domain.vo.ApprovalTaskVO> tasks,
      String taskId) {
    return new com.twinkle.bizexample.domain.vo.BizExampleApprovalVO(
        steps, records, tasks, taskId, taskId != null);
  }

  /**
   * @param id 路由业务ID @param dto 审批白名单 @return 固定模型和退回目标的统一请求
   */
  public static com.twinkle.activiti.domain.dto.ApprovalInfo2DTO approvalRequest(
      Long id, BizExampleApprovalDTO dto) {
    var request = new com.twinkle.activiti.domain.dto.ApprovalInfo2DTO();
    request.setBizId(id);
    request.setBizModel(BizExample.BIZ_MODEL);
    request.setTaskId(dto.getTaskId());
    request.setState(dto.getState());
    request.setRemark(clean(dto.getRemark()));
    if (Integer.valueOf(0).equals(dto.getState()))
      request.setToTaskDefinitionKey(
          com.twinkle.activiti.constants.ProcessConstants.TASK_APPLY_NODE);
    return request;
  }

  /**
   * @param value 可空文本 @return trim后文本或null
   */
  private static String clean(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }
}
