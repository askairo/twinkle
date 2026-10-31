package com.twinkle.bootstrap;

import com.twinkle.system.appservice.BootstrapAppService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.RepositoryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** 完成 Flyway 后执行有界、可重复的账号和流程初始化。 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "twinkle.bootstrap.enabled", havingValue = "true")
public class BootstrapRunner implements ApplicationRunner {
  private final BootstrapAppService bootstrap;
  private final RepositoryService repository;

  @Value("${twinkle.bootstrap.username}")
  private String username;

  @Value("${twinkle.bootstrap.password}")
  private String password;

  /**
   * 只创建缺失的管理员与首版通用流程，已有数据保持不变。
   *
   * @param args 启动参数，不读取或打印其中的秘密
   */
  @Override
  public void run(ApplicationArguments args) {
    boolean created = bootstrap.initializeAdministrator(username, password);
    if (repository.createProcessDefinitionQuery().processDefinitionKey("twinkleApplication").count()
        == 0) {
      repository
          .createDeployment()
          .name("Twinkle application baseline")
          .addClasspathResource("processes/twinkle-application.bpmn20.xml")
          .deploy();
    }
    if (repository
            .createProcessDefinitionQuery()
            .processDefinitionKey("twinkleApplicationMulti")
            .count()
        == 0) {
      repository
          .createDeployment()
          .name("Twinkle multi-approver baseline")
          .addClasspathResource("processes/twinkle-application-multi.bpmn20.xml")
          .deploy();
    }
    if (repository
            .createProcessDefinitionQuery()
            .processDefinitionKey("twinkleBizExampleOnboarding")
            .count()
        == 0) {
      repository
          .createDeployment()
          .name("Twinkle biz-example onboarding baseline")
          .addClasspathResource("processes/twinkle-biz-example-onboarding.bpmn20.xml")
          .deploy();
    }
    log.info("[Twinkle initialization] administratorCreated={}, workflowReady=true", created);
  }
}
