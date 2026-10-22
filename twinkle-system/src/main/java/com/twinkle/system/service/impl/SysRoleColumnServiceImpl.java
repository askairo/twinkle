package com.twinkle.system.service.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.common.core.domain.entity.SysRole;
import com.twinkle.system.domain.SysRoleColumn;
import com.twinkle.system.domain.dto.SysRoleColumnDTO;
import com.twinkle.system.event.RoleUpdatedEvent;
import com.twinkle.system.mapper.SysRoleColumnMapper;
import com.twinkle.system.service.ISysRoleColumnService;
import com.twinkle.system.service.ISysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class SysRoleColumnServiceImpl extends ServiceImpl<SysRoleColumnMapper, SysRoleColumn>
    implements ISysRoleColumnService {

  @Autowired private ISysRoleService roleService;
  @Autowired private ApplicationEventPublisher applicationEventPublisher;

  @Override
  public Integer updateRoleColumn(SysRoleColumnDTO sysRoleColumnDTO) {
    SysRole sysRole = roleService.selectRoleById(sysRoleColumnDTO.getRoleId());
    Assert.notNull(sysRole, "角色不存在");

    this.remove(
        new LambdaQueryWrapper<>(SysRoleColumn.class)
            .eq(SysRoleColumn::getRoleId, sysRoleColumnDTO.getRoleId()));

    this.saveBatch(sysRoleColumnDTO.toEntity());

    applicationEventPublisher.publishEvent(new RoleUpdatedEvent(this, sysRole.getRoleName()));

    return 1;
  }
}

