package com.twinkle.system.appservice;

import cn.hutool.core.collection.CollUtil;
import com.twinkle.common.core.domain.entity.SysUser;
import com.twinkle.system.service.ISysUserService;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 描述: 用户 queryAppService
 *
 * <p>创建日期: 2026/1/15
 *
 * @author dingsheng
 */
@Service
public class SysUserQueryAppService {
  @Autowired private ISysUserService sysUserService;

  public Map<Long, String> getIdNameMappingByIds(List<Long> userIds) {
    if (CollUtil.isEmpty(userIds)) {
      return Collections.emptyMap();
    }
    List<SysUser> users = sysUserService.selectUserByIds(userIds);
    if (CollUtil.isEmpty(users)) {
      return Collections.emptyMap();
    }
    return users.stream().collect(Collectors.toMap(SysUser::getUserId, SysUser::getNickName));
  }
}

