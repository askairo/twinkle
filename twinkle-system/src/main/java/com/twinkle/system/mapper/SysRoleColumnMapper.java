package com.twinkle.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.system.domain.SysRoleColumn;

import java.util.List;
import java.util.Set;

/**
 * 描述: 角色字段权限Mapper接口
 *
 * <p>创建日期: 2025-05-19
 *
 * @author dingsheng
 */
public interface SysRoleColumnMapper extends BaseMapper<SysRoleColumn> {

  List<String> selectColumnByRoleId(Long roleId);

  Set<String> selectColumnByUserId(Long userId);
}

