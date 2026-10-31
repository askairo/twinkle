package com.twinkle.memo.domain.assembler;

import com.twinkle.common.utils.PageUtils;
import com.twinkle.memo.domain.Memo;
import com.twinkle.memo.domain.dto.MemoDTO;
import com.twinkle.memo.domain.dto.MemoQueryDTO;
import com.twinkle.memo.domain.vo.MemoVO;
import java.util.List;

/** 备忘 Entity/DTO/VO 纯转换；不含授权或持久化。 */
public final class MemoAssembler {
  /** 禁止实例化。 */
  private MemoAssembler() {}

  /**
   * 由表单创建新实体，不写入身份或审计。
   *
   * @param dto 已通过本地校验的表单
   * @return 仅含业务字段的实体
   */
  public static Memo create(MemoDTO dto) {
    Memo entity = new Memo();
    apply(entity, dto);
    return entity;
  }

  /**
   * 把可编辑字段写到已有实体；调用方负责 id/归属/审计。
   *
   * @param entity 已加载实体
   * @param dto 已通过本地校验的表单
   */
  public static void update(Memo entity, MemoDTO dto) {
    apply(entity, dto);
  }

  /**
   * 把查询 DTO 转成实体筛选条件。
   *
   * @param query 列表查询
   * @return 供 Service 使用的条件载体
   */
  public static Memo criteria(MemoQueryDTO query) {
    Memo criteria = new Memo();
    if (query == null) {
      return criteria;
    }
    if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
      criteria.setSearchValue(query.getKeyword().trim());
    }
    if (query.getCreatedFrom() != null) {
      criteria.getParams().put("createdFrom", query.getCreatedFrom());
    }
    if (query.getCreatedTo() != null) {
      criteria.getParams().put("createdTo", query.getCreatedTo());
    }
    return criteria;
  }

  /**
   * @param entity 已授权实体
   * @return 稳定 VO
   */
  public static MemoVO view(Memo entity) {
    MemoVO vo = new MemoVO();
    vo.setId(String.valueOf(entity.getId()));
    vo.setTitle(entity.getTitle());
    vo.setContent(entity.getContent());
    vo.setRemark(entity.getRemark());
    vo.setOwnerId(entity.getOwnerId() == null ? null : String.valueOf(entity.getOwnerId()));
    vo.setCreateBy(entity.getCreateBy());
    vo.setCreateName(entity.getCreateName());
    vo.setCreateTime(entity.getCreateTime());
    vo.setUpdateTime(entity.getUpdateTime());
    return vo;
  }

  /**
   * 转换集合并保留 PageHelper total。
   *
   * @param rows 查询结果
   * @return VO 列表（分页时保留元数据）
   */
  public static List<MemoVO> views(List<Memo> rows) {
    return PageUtils.toPage(rows, rows.stream().map(MemoAssembler::view).toList());
  }

  private static void apply(Memo entity, MemoDTO dto) {
    entity.setTitle(dto.getTitle().trim());
    entity.setContent(dto.getContent());
    entity.setRemark(dto.getRemark());
  }
}
