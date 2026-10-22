package com.twinkle;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;

/** Twinkle 通用 Spring Boot 脚手架入口。 */
@Slf4j
@EnableAsync
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
public class TwinkleApplication {
    /**
     * 启动 Twinkle，配置由环境与本地配置文件注入。
     * @param args Spring Boot 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(TwinkleApplication.class, args);
        log.info("[Twinkle] Application started. Build something bright.");
    }
}
