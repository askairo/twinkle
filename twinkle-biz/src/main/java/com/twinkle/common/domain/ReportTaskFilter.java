package com.twinkle.common.domain;

import java.util.Date;
import java.util.List;
import lombok.Data;

/** 服务端报表过滤；用户范围由AppService赋值，不直接绑定HTTP。 */
@Data
public class ReportTaskFilter {
  private Long ownerId;
  private String fileName;
  private List<String> statuses;
  private Date beginTime;
  private Date endTime;
}
