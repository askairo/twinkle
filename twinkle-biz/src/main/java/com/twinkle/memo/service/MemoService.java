package com.twinkle.memo.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.memo.domain.Memo;
import com.twinkle.memo.mapper.MemoMapper;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 备忘实体规则与本模块 Mapper 访问；不接收 DTO/VO。 */
@Service
public class MemoService extends ServiceImpl<MemoMapper, Memo> {
  /**
   * 按归属与筛选查询，最新优先。
   *
   * @param ownerId 非管理员时的归属过滤；管理员传 null 表示不过滤归属
   * @param criteria Assembler 产出的条件载体
   * @return 实体列表（可能带 PageHelper 元数据）
   */
  @Transactional(readOnly = true)
  public List<Memo> list(Long ownerId, Memo criteria) {
    String keyword = criteria == null ? null : criteria.getSearchValue();
    Date from = criteria == null ? null : (Date) criteria.getParams().get("createdFrom");
    Date to = criteria == null ? null : (Date) criteria.getParams().get("createdTo");
    return lambdaQuery()
        .eq(ownerId != null, Memo::getOwnerId, ownerId)
        .apply(keyword != null && !keyword.isBlank(), "LOCATE({0}, title) > 0", keyword)
        .ge(from != null, Memo::getCreateTime, from)
        .le(to != null, Memo::getCreateTime, to)
        .orderByDesc(Memo::getId)
        .list();
  }

  /**
   * @param id 主键
   * @return 实体或 null
   */
  @Transactional(readOnly = true)
  public Memo find(Long id) {
    return getById(id);
  }

  /**
   * @param entity 已填审计与归属的新实体
   * @return 是否插入成功
   */
  @EnableOperateLog(
      operateType = BusinessType.INSERT,
      serviceClass = MemoService.class,
      bizModel = "备忘")
  @Transactional(rollbackFor = Exception.class)
  public boolean create(Memo entity) {
    return save(entity);
  }

  /**
   * @param entity 已合并可编辑字段与审计的实体
   * @return 影响行数
   */
  @Transactional(rollbackFor = Exception.class)
  public int updateExisting(Memo entity) {
    return getBaseMapper().updateById(entity);
  }

  /**
   * 逻辑删除。
   *
   * @param id 主键
   * @return 是否删除成功
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean removeExisting(Long id) {
    return removeById(id);
  }
}
