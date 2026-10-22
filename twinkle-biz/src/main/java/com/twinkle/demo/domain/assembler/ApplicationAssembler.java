package com.twinkle.demo.domain.assembler;

import com.twinkle.demo.domain.Application;
import com.twinkle.demo.domain.dto.ApplicationDTO;
import com.twinkle.demo.domain.vo.ApplicationVO;

/** 申请表单与业务实体/视图的纯数据转换。 */
public final class ApplicationAssembler {
  /** 禁止实例化。 */
  private ApplicationAssembler() {}

  /**
   * 转换可编辑字段。
   * @param dto 经过字段校验的表单
   * @return 新实体，不包含任何客户端身份或状态
   */
  public static Application toEntity(ApplicationDTO dto) {
    Application entity = new Application();
    entity.setTitle(dto.getTitle().trim()); entity.setContent(dto.getContent());
    entity.setReviewer(dto.getReviewer().trim()); entity.setApprover(dto.getApprover().trim());
    entity.setSkipReview(Boolean.TRUE.equals(dto.getSkipReview()));
    return entity;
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
    return vo;
  }
}
