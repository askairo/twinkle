package com.twinkle.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * Application-owned mapper scan. The package pattern stays with this scaffold and is not a starter
 * default (structure-first: do not put {@code @MapperScan} back into the aggregate starter entry).
 */
@Configuration
@MapperScan("com.twinkle.**.mapper")
public class TwinkleMapperScanConfiguration {}
