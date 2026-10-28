package com.twinkle.system.appservice;

import com.github.pagehelper.PageHelper;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.system.domain.assembler.PersonPickerAssembler;
import com.twinkle.system.domain.dto.PersonPickerQueryDTO;
import com.twinkle.system.domain.vo.PersonCandidateVO;
import com.twinkle.system.service.ISysUserService;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 业务选人编排：登录即可搜启用账号；不授 system:user:list，不走用户管理数据范围。
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PersonPickerAppService {
  public static final int DEFAULT_LIMIT = 20;
  public static final int MAX_LIMIT = 50;
  public static final int MAX_KEYWORD = 64;
  public static final int MAX_RESOLVE = 30;

  private final ISysUserService users;

  /**
   * 关键词搜索启用账号。
   *
   * @param query 关键词与上限
   * @return 白名单候选，至多 limit 条
   */
  public List<PersonCandidateVO> search(PersonPickerQueryDTO query) {
    requireLogin();
    String keyword = normalizeKeyword(query == null ? null : query.getKeyword());
    int limit = normalizeLimit(query == null ? null : query.getLimit());
    PageHelper.startPage(1, limit, false);
    try {
      return PersonPickerAssembler.candidates(users.searchActiveByKeyword(keyword));
    } finally {
      PageHelper.clearPage();
    }
  }

  /**
   * 按账号回显已选人员；返回启用命中。未命中（停用/删除/不存在）由前端标失效。
   *
   * @param userNames 账号列表，最多30
   * @return 仍启用的白名单候选
   */
  public List<PersonCandidateVO> resolve(List<String> userNames) {
    requireLogin();
    List<String> names = normalizeNames(userNames);
    if (names.isEmpty()) {
      return List.of();
    }
    List<SysUser> found = users.findByUserNamesForPicker(names);
    List<SysUser> active = new ArrayList<>();
    for (SysUser user : found) {
      if (user != null && "0".equals(user.getStatus())) {
        active.add(user);
      }
    }
    return PersonPickerAssembler.candidates(active);
  }

  private void requireLogin() {
    SecurityUtils.requireLoginUser();
  }

  /**
   * @param value 原始关键词
   * @return 规范化关键词；空白为 null
   */
  static String normalizeKeyword(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    String trimmed = value.trim();
    if (trimmed.length() > MAX_KEYWORD) {
      throw new ServiceException("选人关键词不得超过" + MAX_KEYWORD + "个字符");
    }
    return trimmed;
  }

  /**
   * @param limit 请求上限
   * @return [1, MAX_LIMIT] 内的有效上限
   */
  static int normalizeLimit(Integer limit) {
    if (limit == null || limit < 1) {
      return DEFAULT_LIMIT;
    }
    return Math.min(limit, MAX_LIMIT);
  }

  /**
   * @param userNames 原始账号
   * @return 去空白、去重、保序，最多 MAX_RESOLVE
   */
  static List<String> normalizeNames(List<String> userNames) {
    if (userNames == null || userNames.isEmpty()) {
      return List.of();
    }
    Set<String> seen = new LinkedHashSet<>();
    for (String raw : userNames) {
      if (raw == null || raw.isBlank()) {
        continue;
      }
      String name = raw.trim();
      if (name.length() > 64) {
        throw new ServiceException("选人账号长度非法");
      }
      seen.add(name);
      if (seen.size() > MAX_RESOLVE) {
        throw new ServiceException("一次最多回显" + MAX_RESOLVE + "个账号");
      }
    }
    return List.copyOf(seen);
  }
}
