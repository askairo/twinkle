package com.twinkle.framework.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 程序注解配置。Jackson 时区与 Mapper 扫描已分别交给 starter 和应用入口。
 *
 * @author twinkle
 */
@Configuration
@EnableAspectJAutoProxy(exposeProxy = true)
public class ApplicationConfig {}
