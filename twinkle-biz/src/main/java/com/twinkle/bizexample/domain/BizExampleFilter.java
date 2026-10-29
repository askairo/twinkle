package com.twinkle.bizexample.domain;

import java.util.Date;
import lombok.Data;

/** 服务层查询条件，访问上下文仅由应用层生成。 */
@Data
public class BizExampleFilter {
  private Long id;
  private java.util.List<Long> ids;
  private String keyword;
  private String status;
  private Date createdFrom;
  private Date createdTo;
  private Long userId;
  private String username;
  private boolean manager;
  private boolean sharedReader;
  private java.util.List<Long> participatedIds = java.util.List.of();
}
