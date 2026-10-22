package com.twinkle.common.utils.email.read;

import lombok.Builder;
import lombok.Data;

/**
 * 描述: 邮件读取 DTO
 *
 * <p>创建日期: 2025/7/18
 *
 * @author dingsheng
 */
@Data
@Builder
public class EmailReadRequest {

  /** 邮箱客户端账号 */
  String username;

  /** 邮箱客户端授权码 */
  String password;

  /** 查询天数 */
  Integer days;
}

