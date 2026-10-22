package com.twinkle.system.domain;

import lombok.Data;

/**
 * 用户和钉钉ID关联 sys_user_dingtalk
 *
 * @author twinkle
 */
@Data
public class SysUserDingtalk {
  /** 用户ID */
  private Long userId;

  /** 钉钉用户id */
  private String dingtalkUserId;
}

