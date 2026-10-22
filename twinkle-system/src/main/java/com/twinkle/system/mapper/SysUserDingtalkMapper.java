package com.twinkle.system.mapper;

import com.twinkle.system.domain.SysUserDingtalk;
import java.util.List;

/**
 * 描述:用户与钉钉账号关联Mapper接口
 *
 * <p>创建日期: 2025/06/18
 *
 * @author dingsheng
 */
public interface SysUserDingtalkMapper {

  /**
   * 查询用户与钉钉关联列表
   *
   * @return 结果
   */
  public List<SysUserDingtalk> selectAll();

  /**
   * 根据用户ID查询用户与钉钉关联列表
   *
   * @param userId 用户ID
   * @return 结果
   */
  public SysUserDingtalk selectByUserId(Long userId);
}

