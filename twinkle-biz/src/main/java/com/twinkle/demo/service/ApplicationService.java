package com.twinkle.demo.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.demo.domain.Application;
import com.twinkle.demo.mapper.ApplicationMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 申请实体持久化与查询，不接收表单 DTO。 */
@Service
public class ApplicationService extends ServiceImpl<ApplicationMapper, Application> {
  /**
   * 查询当前用户可见的申请，管理员可见全部。
   * @param userId 当前用户 ID
   * @param username 当前账号
   * @param administrator 是否管理员
   * @return 最新申请优先的可见实体
   */
  @Transactional(readOnly = true)
  public List<Application> visible(Long userId, String username, boolean administrator) {
    return visible(userId, username, administrator, null, null, null);
  }

  /** @param userId current user @param username trusted account @param administrator existing read privilege
   * @param ids optional engine fact window @param keyword optional applied title search @return authorized matching entities */
  @Transactional(readOnly = true)
  public List<Application> visible(Long userId, String username, boolean administrator, List<Long> ids, String keyword) {
    return visible(userId, username, administrator, ids, keyword, null);
  }

  /**
   * @param userId current user
   * @param username trusted account
   * @param administrator existing read privilege
   * @param ids optional engine fact window
   * @param keyword optional applied title search
   * @param status optional business status filter
   * @return authorized matching entities
   */
  @Transactional(readOnly = true)
  public List<Application> visible(Long userId, String username, boolean administrator, List<Long> ids, String keyword, String status) {
    if (ids != null && ids.isEmpty()) return List.of();
    return lambdaQuery().in(ids != null, Application::getId, ids)
        .eq(status != null && !status.isBlank(), Application::getStatus, status)
        .apply(keyword != null && !keyword.isBlank(), "LOCATE({0}, title) > 0", keyword)
        .and(!administrator, query -> query.eq(Application::getApplicantId, userId)
        .or().eq(Application::getReviewer, username).or().eq(Application::getApprover, username)
        .or().apply("JSON_CONTAINS(COALESCE(reviewer_list, '[]'), JSON_QUOTE({0}))", username)
        .or().apply("JSON_CONTAINS(COALESCE(approver_list, '[]'), JSON_QUOTE({0}))", username))
        .orderByDesc(Application::getId).list();
  }

  /**
   * 持久化新申请；挂操作日志以便创建后按主键回读快照。
   * @param entity 已填审计与草稿状态的实体
   * @return 是否插入成功
   */
  @EnableOperateLog(operateType = BusinessType.INSERT, serviceClass = ApplicationService.class, bizModel = "通用申请")
  @Transactional(rollbackFor = Exception.class)
  public boolean create(Application entity) {
    return save(entity);
  }
}
