package com.twinkle.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.system.domain.SysUserSupplier;

import java.util.List;

/**
 * 描述: 用户账号与供应商映射Mapper接口
 *
 * <p>创建日期: 2025-01-22
 *
 * @author dingsheng
 */
public interface SysUserSupplierMapper extends BaseMapper<SysUserSupplier> {

  public List<SysUserSupplier> list(SysUserSupplier sysUserSupplier);

  public int batchUpdate(List<SysUserSupplier> sysUserSuppliers);
}
