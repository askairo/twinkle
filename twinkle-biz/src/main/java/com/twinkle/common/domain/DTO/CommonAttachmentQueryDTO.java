package com.twinkle.common.domain.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 业务通用附件 QueryDTO
 *
 * <p>创建日期: 2025-06-07
 *
 * @author xukangcong
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "业务通用附件")
public class CommonAttachmentQueryDTO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 业务ID关联业务主键 */
  @Schema(description = "业务ID关联业务主键")
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  @Schema(description = "业务模块跟实体表名一样")
  private String bizModel;

  /** 业务类型product_pic:商品图片
attachment:附件 */
  @Schema(description = "业务类型product_pic:商品图片 attachment:附件")
  private String bizType;

  /** 文件ID */
  @Schema(description = "文件ID")
  private String fileId;

  /** 文件名称 */
  @Schema(description = "文件名称")
  private String fileName;

  /** 文件类型 */
  @Schema(description = "文件类型")
  private String fileType;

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

