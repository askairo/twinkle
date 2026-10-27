package com.twinkle.demo.domain.assembler;

import com.twinkle.demo.domain.Application;
import com.twinkle.demo.domain.dto.ApplicationDTO;
import com.twinkle.demo.domain.vo.ApplicationVO;

/** 申请表单与业务实体/视图的纯数据转换。 */
public final class ApplicationAssembler {
  /** 禁止实例化。 */
  private ApplicationAssembler() {}

  /** @param rows already-authorized applications @return minimal workbench summaries */
  public static java.util.List<com.twinkle.common.core.domain.model.WorkbenchBusinessSummary> workbenchRows(java.util.List<Application> rows) {
    return rows.stream().map(row -> new com.twinkle.common.core.domain.model.WorkbenchBusinessSummary(
        row.getId(), null, row.getTitle(), row.getCreateName(), row.getStatus())).toList();
  }

  /**
   * 转换可编辑字段。
   * @param dto 经过字段校验的表单
   * @return 新实体，不包含任何客户端身份或状态
   */
  public static Application toEntity(ApplicationDTO dto) {
    Application entity = new Application();
    entity.setTitle(dto.getTitle().trim()); entity.setContent(dto.getContent());
    java.util.List<String> reviewers = accounts(dto.getReviewers(), dto.getReviewer());
    java.util.List<String> approvers = accounts(dto.getApprovers(), dto.getApprover());
    entity.setReviewer(reviewers.stream().findFirst().orElse("")); entity.setApprover(approvers.stream().findFirst().orElse(""));
    entity.setReviewerList(com.alibaba.fastjson2.JSON.toJSONString(reviewers)); entity.setApproverList(com.alibaba.fastjson2.JSON.toJSONString(approvers));
    entity.setReviewMode(dto.getReviewMode() == null ? "single" : dto.getReviewMode());
    entity.setApprovalMode(dto.getApprovalMode() == null ? "single" : dto.getApprovalMode());
    entity.setSkipReview(Boolean.TRUE.equals(dto.getSkipReview()));
    return entity;
  }

  /** @param values supplied accounts @param fallback legacy account @return ordered canonical distinct accounts */
  private static java.util.List<String> accounts(java.util.List<String> values, String fallback) {
    java.util.List<String> input = values == null ? (fallback == null ? java.util.List.of() : java.util.List.of(fallback)) : values;
    return input.stream().filter(java.util.Objects::nonNull).map(String::trim).filter(value -> !value.isEmpty()).distinct().toList();
  }

  /** @param entity business input @param reviewers canonical reviewed accounts @param approvers canonical final accounts */
  public static void canonicalParticipants(Application entity, java.util.List<String> reviewers, java.util.List<String> approvers) {
    entity.setReviewer(reviewers.get(0)); entity.setApprover(approvers.get(0));
    entity.setReviewerList(com.alibaba.fastjson2.JSON.toJSONString(reviewers)); entity.setApproverList(com.alibaba.fastjson2.JSON.toJSONString(approvers));
  }

  /** @param entity business input @return reviewer account snapshot */
  public static java.util.List<String> reviewers(Application entity) { return accounts(entity.getReviewerList() == null ? null : com.alibaba.fastjson2.JSON.parseArray(entity.getReviewerList(), String.class), entity.getReviewer()); }

  /** @param entity business input @return approver account snapshot */
  public static java.util.List<String> approvers(Application entity) { return accounts(entity.getApproverList() == null ? null : com.alibaba.fastjson2.JSON.parseArray(entity.getApproverList(), String.class), entity.getApprover()); }

  /** @param entity validated business input @param applicant server identity @return trusted process variables, not client maps */
  public static java.util.Map<String,Object> engineVariables(Application entity, String applicant) {
    java.util.Map<String,Object> values = new java.util.HashMap<>();
    values.put("applicant", applicant); values.put("reviewer", entity.getReviewer()); values.put("approver", entity.getApprover());
    values.put("reviewers", reviewers(entity)); values.put("approvers", approvers(entity));
    values.put("task_review_mode", entity.getReviewMode() == null ? "single" : entity.getReviewMode());
    values.put("task_approval_mode", entity.getApprovalMode() == null ? "single" : entity.getApprovalMode());
    values.put("skipReview", Boolean.TRUE.equals(entity.getSkipReview())); return values;
  }

  /**
   * 转换集合并保留分页总数，避免流转换丢失 PageHelper 元数据。
   * @param entities 查询结果
   * @return 视图集合，分页结果保持原总数
   */
  public static java.util.List<ApplicationVO> toVOs(java.util.List<Application> entities) {
    java.util.List<ApplicationVO> values = entities.stream().map(ApplicationAssembler::toVO).toList();
    if (entities instanceof com.github.pagehelper.Page<?> source) {
      com.github.pagehelper.Page<ApplicationVO> page = new com.github.pagehelper.Page<>(source.getPageNum(), source.getPageSize());
      page.setTotal(source.getTotal()); page.addAll(values); return page;
    }
    return values;
  }

  /**
   * 转换只读视图。
   * @param entity 申请实体
   * @return 不包含内部缓存或权限对象的视图
   */
  public static ApplicationVO toVO(Application entity) {
    ApplicationVO vo = new ApplicationVO();
    vo.setId(entity.getId()); vo.setTitle(entity.getTitle()); vo.setContent(entity.getContent());
    vo.setStatus(entity.getStatus()); vo.setApplicantId(entity.getApplicantId());
    vo.setReviewer(entity.getReviewer()); vo.setApprover(entity.getApprover()); vo.setSkipReview(entity.getSkipReview());
    vo.setReviewMode(entity.getReviewMode() == null ? "single" : entity.getReviewMode()); vo.setApprovalMode(entity.getApprovalMode() == null ? "single" : entity.getApprovalMode());
    vo.setReviewers(reviewers(entity)); vo.setApprovers(approvers(entity));
    return vo;
  }
}
