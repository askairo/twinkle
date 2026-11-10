package com.twinkle.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Main-site API groups. These scans belong to this application, not to the starter default. */
@Configuration
@ConditionalOnProperty(prefix = "twinkle.springdoc", name = "enabled", havingValue = "true")
public class TwinkleOpenApiGroups {

  /**
   * @return group covering every mapped path
   */
  @Bean
  public GroupedOpenApi allGroup() {
    return GroupedOpenApi.builder().group("全部").pathsToMatch("/**").build();
  }

  /**
   * @return system-management controllers
   */
  @Bean
  public GroupedOpenApi systemGroup() {
    return GroupedOpenApi.builder()
        .group("系统管理")
        .packagesToScan("com.twinkle.web.controller", "com.twinkle.system.controller")
        .pathsToMatch("/**")
        .build();
  }

  /**
   * @return workflow controllers
   */
  @Bean
  public GroupedOpenApi workflowGroup() {
    return GroupedOpenApi.builder()
        .group("工作流")
        .packagesToScan("com.twinkle.activiti.controller")
        .pathsToMatch("/**")
        .build();
  }

  /**
   * @return sample business controllers kept by this scaffold
   */
  @Bean
  public GroupedOpenApi businessGroup() {
    return GroupedOpenApi.builder()
        .group("业务示例")
        .packagesToScan("com.twinkle.srm.controller", "com.twinkle.workbench.controller")
        .pathsToMatch("/**")
        .build();
  }

  /**
   * @return scheduled-job controllers
   */
  @Bean
  public GroupedOpenApi quartzGroup() {
    return GroupedOpenApi.builder()
        .group("定时任务")
        .packagesToScan("com.twinkle.quartz.controller")
        .pathsToMatch("/**")
        .build();
  }
}
