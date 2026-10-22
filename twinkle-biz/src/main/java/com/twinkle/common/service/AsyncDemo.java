package com.twinkle.common.service;

import java.util.concurrent.CompletableFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AsyncDemo {

  @Async
  public void async(Integer num) {
    log.info("无返回值异步任务:{}，线程名：{}", num, Thread.currentThread().getName());
  }

  @Async
  public CompletableFuture<String> asyncWithReturn(Integer num) throws InterruptedException {
    log.info("返回值异步任务:{}，线程名：{}", num, Thread.currentThread().getName());
    Thread.sleep(1000);
    return CompletableFuture.completedFuture("任务完成，线程名：" + Thread.currentThread().getName());
  }
}

