package com.twinkle.memo.appservice;

import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.memo.domain.Memo;
import com.twinkle.memo.domain.assembler.MemoAssembler;
import com.twinkle.memo.domain.dto.MemoDTO;
import com.twinkle.memo.domain.dto.MemoQueryDTO;
import com.twinkle.memo.domain.vo.MemoVO;
import com.twinkle.memo.service.MemoService;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 备忘编排：权限、归属、事务与审计；不把 DTO 传给 Service。 */
@Service
@RequiredArgsConstructor
public class MemoAppService {
  private final MemoService memos;

  /**
   * 分页列表；管理员可见全部，其他人仅本人归属。
   *
   * @param query 筛选
   * @return VO 列表（保留 PageHelper total）
   */
  @Transactional(readOnly = true)
  public List<MemoVO> list(MemoQueryDTO query) {
    requirePermi("memo:list");
    Long userId = SecurityUtils.getUserId();
    Long ownerFilter = SecurityUtils.isAdmin(userId) ? null : userId;
    return MemoAssembler.views(memos.list(ownerFilter, MemoAssembler.criteria(query)));
  }

  /**
   * @param id 主键
   * @return 可见详情
   */
  @Transactional(readOnly = true)
  public MemoVO detail(Long id) {
    requirePermi("memo:query");
    return MemoAssembler.view(requireVisible(id));
  }

  /**
   * @param dto 表单
   * @return 新主键字符串
   */
  @Transactional(rollbackFor = Exception.class)
  public String create(MemoDTO dto) {
    requirePermi("memo:add");
    Memo entity = MemoAssembler.create(dto);
    Long userId = SecurityUtils.getUserId();
    entity.setOwnerId(userId);
    entity.setIsDel(0);
    entity.setCreateId(userId);
    entity.setCreateBy(SecurityUtils.getUsername());
    entity.setCreateName(SecurityUtils.getNickName());
    entity.setCreateTime(new Date());
    if (!memos.create(entity) || entity.getId() == null) {
      throw new ServiceException("备忘保存失败，请重试。");
    }
    return String.valueOf(entity.getId());
  }

  /**
   * @param id 主键
   * @param dto 表单
   */
  @EnableOperateLog(
      operateType = BusinessType.UPDATE,
      serviceClass = MemoService.class,
      bizModel = "备忘")
  @Transactional(rollbackFor = Exception.class)
  public void update(Long id, MemoDTO dto) {
    requirePermi("memo:edit");
    Memo entity = requireOwner(id);
    MemoAssembler.update(entity, dto);
    entity.setUpdateId(SecurityUtils.getUserId());
    entity.setUpdateBy(SecurityUtils.getUsername());
    entity.setUpdateName(SecurityUtils.getNickName());
    entity.setUpdateTime(new Date());
    if (memos.updateExisting(entity) != 1) {
      throw new ServiceException("备忘未更新，请刷新后重试。");
    }
  }

  /**
   * @param id 主键
   */
  @EnableOperateLog(
      operateType = BusinessType.DELETE,
      serviceClass = MemoService.class,
      bizModel = "备忘")
  @Transactional(rollbackFor = Exception.class)
  public void remove(Long id) {
    requirePermi("memo:remove");
    requireOwner(id);
    if (!memos.removeExisting(id)) {
      throw new ServiceException("备忘删除失败，请刷新后重试。");
    }
  }

  private Memo requireVisible(Long id) {
    Memo entity = memos.find(id);
    if (entity == null) {
      throw new ServiceException("备忘不存在，请刷新列表。");
    }
    Long userId = SecurityUtils.getUserId();
    if (!SecurityUtils.isAdmin(userId) && !userId.equals(entity.getOwnerId())) {
      throw new ServiceException("当前账号无权访问该备忘。", 403);
    }
    return entity;
  }

  private Memo requireOwner(Long id) {
    Memo entity = requireVisible(id);
    Long userId = SecurityUtils.getUserId();
    if (!userId.equals(entity.getOwnerId()) && !SecurityUtils.isAdmin(userId)) {
      throw new ServiceException("只有归属人可以修改或删除该备忘。", 403);
    }
    return entity;
  }

  private void requirePermi(String permission) {
    if (!SecurityUtils.hasPermi(permission)) {
      throw new ServiceException("缺少权限 " + permission + "，请联系管理员。", 403);
    }
  }
}
