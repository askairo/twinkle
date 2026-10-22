package com.twinkle.system.service;

import com.twinkle.system.domain.SysUserDingtalk;

import java.util.List;

/**
 * 描述: 用户账号与钉钉用户映射关系 Service接口
 *
 * <p>创建日期: 2025/06/18
 *
 * @author dingsheng
 */
@Deprecated
public interface ISysUserDingtalkService {


  /**
   * 查询用户与钉钉关联列表
   *
   * @return 结果
   */
  public List<SysUserDingtalk> selectAll();

  public SysUserDingtalk selectByUserId(Long userId);

}

