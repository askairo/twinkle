package com.twinkle.platform.starter.excel;

import com.alibaba.excel.EasyExcel;
import com.twinkle.common.utils.easyexcel.EasyExcelUtil;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

/**
 * Marks the pure EasyExcel utility as an opt-in starter capability. The util is static; this
 * configuration only gates documentation/discovery when {@code twinkle.easyexcel.enabled=true}.
 */
@AutoConfiguration
@ConditionalOnClass({EasyExcel.class, EasyExcelUtil.class})
@ConditionalOnProperty(prefix = "twinkle.easyexcel", name = "enabled", havingValue = "true")
public class TwinkleEasyExcelAutoConfiguration {}
