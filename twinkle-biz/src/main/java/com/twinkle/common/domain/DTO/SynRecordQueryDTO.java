package com.twinkle.common.domain.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 同步记录 QueryDTO
 *
 * <p>创建日期: 2025-03-07
 *
 * @author dingsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "同步记录")
public class SynRecordQueryDTO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 业务ID关联业务主键 */
  @Schema(description = "业务ID关联业务主键")
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  @Schema(description = "业务模块字典：biz_model")
  private String bizModel;

  /** 目标系统 */
  @Schema(description = "目标系统字典：biz_target_system")
  private String targetSystem;

  /** 操作类型add：新增，update：修改 */
  @Schema(description = "操作类型字典：sys_oper_type")
  private String operateType;

  /** 状态0：待同步 1：同步成功 3：同步中 9：同步失败 */
  @Schema(description = "数据同步状态状态字典：biz_syn_record_status")
  private Integer status;

  /** 同步数据 */
  @Schema(description = "同步数据")
  private String data;

  /** 返回结果 */
  @Schema(description = "返回结果")
  private String result;

  /** 同步次数默认值：0 */
  @Schema(description = "同步次数默认值：0")
  private Long synTimes;

  /** 当前记录起始索引 */
  @Schema(description = "当前记录起始索引")
  public String pageNum;

  /** 每页显示记录数 */
  @Schema(description = "每页显示记录数")
  public String pageSize;

  /** 排序列 */
  @Schema(description = "排序字段")
  public String orderByColumn;

  /** 排序的方向 "desc" 或者 "asc" */
  @Schema(description = "排序的方向(asc-顺序 desc-倒序 默认asc)")
  public String isAsc;
}

