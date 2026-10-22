package com.twinkle.common.utils.easyexcel.meta;

/**
 * 多 Sheet 模板定义（仅包含 sheet 名称与表头类型）。
 */
public record SheetMeta(String sheetName, Class<?> headClass) {}

