package com.twinkle.system.appservice;

/** 已绑定业务的私有文件读取授权；不代表允许将文件绑定到另一业务。 */
public interface BusinessFileReadPolicy {
  /** @param fileId 存在的文件标识 @return 当前认证用户是否可凭有效业务关系读取 */
  boolean canRead(String fileId);
}
