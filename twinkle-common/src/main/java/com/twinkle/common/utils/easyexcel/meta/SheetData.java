package com.twinkle.common.utils.easyexcel.meta;

import java.util.List;

/**
 * 多 Sheet 导出数据载体。
 *
 * @param <T> Sheet 行数据类型
 */
public record SheetData<T>(String sheetName, Class<T> headClass, List<T> dataList) {}

