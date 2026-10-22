package com.twinkle.common.config;

import cn.hutool.core.util.RandomUtil;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import java.util.HashMap;
import java.util.Map;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info =
        @Info(
            title = "Twinkle API",
            version = "1.0.0",
            description = "Twinkle 后端基座接口文档",
            contact = @Contact(name = "Twinkle Team", email = "dev@example.com")))
public class SwaggerConfig {
  @Bean
  public GlobalOpenApiCustomizer orderGlobalOpenApiCustomizer() {
    return openApi -> {
      if (openApi.getTags() != null) {
        openApi
            .getTags()
            .forEach(
                tag -> {
                  Map<String, Object> map = new HashMap<>();
                  map.put("x-order", RandomUtil.randomInt(0, 100));
                  tag.setExtensions(map);
                });
      }
    };
  }

  @Bean
  public GroupedOpenApi allGroup() {
    return GroupedOpenApi.builder().group("全部").pathsToMatch("/**").build();
  }

  @Bean
  public GroupedOpenApi systemGroup() {
    return GroupedOpenApi.builder()
        .group("系统管理")
        .packagesToScan("com.twinkle.web.controller", "com.twinkle.system.controller")
        .pathsToMatch("/**")
        .build();
  }

  @Bean
  public GroupedOpenApi workflowGroup() {
    return GroupedOpenApi.builder()
        .group("工作流")
        .packagesToScan("com.twinkle.activiti.controller")
        .pathsToMatch("/**")
        .build();
  }

  @Bean
  public GroupedOpenApi businessGroup() {
    return GroupedOpenApi.builder()
        .group("业务示例")
        .packagesToScan("com.twinkle.srm.controller", "com.twinkle.workbench.controller")
        .pathsToMatch("/**")
        .build();
  }

  @Bean
  public GroupedOpenApi quartzGroup() {
    return GroupedOpenApi.builder()
        .group("定时任务")
        .packagesToScan("com.twinkle.quartz.controller")
        .pathsToMatch("/**")
        .build();
  }

  @Bean
  public GroupedOpenApi generatorGroup() {
    return GroupedOpenApi.builder()
        .group("代码生成")
        .packagesToScan("com.twinkle.generator.controller")
        .pathsToMatch("/**")
        .build();
  }
}
