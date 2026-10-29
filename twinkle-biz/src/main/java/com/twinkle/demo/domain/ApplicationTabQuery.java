package com.twinkle.demo.domain;

import java.util.List;
import lombok.Data;

/**
 * 申请状态 Tab / 列表计数查询载体；status 由 BizTabFetcher 按枚举填充。
 * 须有 public 无参构造，供 fetcher 复制基础条件。
 */
@Data
public class ApplicationTabQuery {
  private String status;
  private Long userId;
  private String username;
  private boolean administrator;
  private List<Long> ids;
}
