package com.twinkle.bootstrap;

import com.twinkle.common.appservice.ReportTaskAppService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** 启动时将上一生命周期残留的报表 WAITING/RUNNING 收成 FAIL；只跑一次，不自动重试。 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
@RequiredArgsConstructor
public class ReportTaskCrashRecoveryRunner implements ApplicationRunner {
  private final ReportTaskAppService reportTasks;

  /**
   * 在上下文就绪后扫描残留活动任务；本进程随后新建的 RUNNING 不受本钩子影响。
   *
   * @param args 启动参数，不读取或打印其中的秘密
   */
  @Override
  public void run(ApplicationArguments args) {
    int closed = reportTasks.failInterruptedOnStartup();
    if (closed > 0) {
      log.info("[report] startup interrupted-close applied, closed={}", closed);
    }
  }
}
