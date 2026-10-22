package com.twinkle.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.system.domain.SysRoleColumn;
import com.twinkle.system.domain.dto.SysRoleColumnDTO;

/**
 * 描述: 角色字段权限Service接口
 *
 * <p>创建日期: 2025-05-19
 *
 * @author dingsheng
 */
public interface ISysRoleColumnService extends IService<SysRoleColumn> {

  public Integer updateRoleColumn(SysRoleColumnDTO sysRoleColumnDTO);

}

