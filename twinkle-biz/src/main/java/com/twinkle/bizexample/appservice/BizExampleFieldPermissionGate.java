package com.twinkle.bizexample.appservice;

import com.twinkle.bizexample.domain.vo.BizExampleExportRow;
import com.twinkle.common.annotation.field.EnableFieldPermission;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * 注解路径入口：导出行经 {@link EnableFieldPermission} 切面按 {@code @FieldPermission} 掩码。 独立 Bean，避免同类自调用绕过
 * Spring AOP。
 */
@Component
public class BizExampleFieldPermissionGate {
  /**
   * @param rows 已组装的导出白名单行 @return 按当前用户字段权限掩码后的同一列表
   */
  @EnableFieldPermission
  public List<BizExampleExportRow> maskExportRows(List<BizExampleExportRow> rows) {
    return rows;
  }
}
