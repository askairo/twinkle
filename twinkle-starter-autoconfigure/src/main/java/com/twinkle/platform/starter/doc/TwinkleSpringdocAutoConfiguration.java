package com.twinkle.platform.starter.doc;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

/**
 * Springdoc infrastructure only. Product API groups are not registered here; each application
 * supplies its own {@link GroupedOpenApi} beans.
 */
@AutoConfiguration
@ConditionalOnClass(GroupedOpenApi.class)
@ConditionalOnProperty(prefix = "twinkle.springdoc", name = "enabled", havingValue = "true")
public class TwinkleSpringdocAutoConfiguration {

  /**
   * @return document info without package groups
   */
  @Bean
  public OpenAPI twinkleOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Twinkle API")
                .version("1.0.0")
                .description("Twinkle 后端基座接口文档")
                .contact(new Contact().name("Twinkle Team").email("dev@example.com")));
  }

  /**
   * @return customizer that assigns a display order extension to each tag
   */
  @Bean
  public GlobalOpenApiCustomizer twinkleOpenApiOrderCustomizer() {
    return openApi -> {
      if (openApi.getTags() == null) {
        return;
      }
      openApi
          .getTags()
          .forEach(
              tag -> {
                Map<String, Object> extensions = new HashMap<>();
                extensions.put("x-order", ThreadLocalRandom.current().nextInt(0, 100));
                tag.setExtensions(extensions);
              });
    };
  }
}
