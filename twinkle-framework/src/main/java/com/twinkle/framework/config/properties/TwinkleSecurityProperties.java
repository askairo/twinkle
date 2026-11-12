package com.twinkle.framework.config.properties;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** 安全链可配置公开路径。JWT/MCP 认证实现仍在主站；此处只外置 permit-all 列表，避免把应用路径写死进可迁移层。 */
@ConfigurationProperties(prefix = "twinkle.security")
public class TwinkleSecurityProperties {
  /** 匿名可访问路径；空则使用内置默认登录/文档/健康检查入口。 */
  private List<String> permitAll = new ArrayList<>();

  /**
   * @return 公开路径
   */
  public List<String> getPermitAll() {
    return permitAll;
  }

  /**
   * @param permitAll 公开路径
   */
  public void setPermitAll(List<String> permitAll) {
    this.permitAll = permitAll;
  }
}
