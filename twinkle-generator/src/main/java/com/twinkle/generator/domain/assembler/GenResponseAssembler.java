package com.twinkle.generator.domain.assembler;

import com.twinkle.generator.domain.GenTable;
import com.twinkle.generator.domain.GenTableColumn;
import com.twinkle.generator.domain.vo.GenTableInfoVO;
import java.util.List;

/** 生成器响应的纯映射，不生成文件或执行SQL。 */
public final class GenResponseAssembler {
  /** 不允许实例化。 */
  private GenResponseAssembler() {}
  /** @param table 当前表配置 @param columns 字段配置 @param tables 关联表选项 @return 配置详情 */
  public static GenTableInfoVO info(GenTable table, List<GenTableColumn> columns, List<GenTable> tables) {
    return new GenTableInfoVO(table, columns, tables);
  }
}
