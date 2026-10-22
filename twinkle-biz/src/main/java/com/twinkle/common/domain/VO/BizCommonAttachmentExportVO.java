package com.twinkle.common.domain.VO;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.twinkle.common.annotation.Excel;

/**
 * 描述: 业务通用附件 ExportVO
 *
 * <p>创建日期: 2025-06-07
 *
 * @author xukangcong
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "业务通用附件导出")
public class BizCommonAttachmentExportVO {

  /** 主键ID */
  @Schema(description = "主键ID")
  private Long id;

  /** 业务ID关联业务主键 */
  @Excel(name = "业务ID关联业务主键*")
  @Schema(description = "业务ID关联业务主键")
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  @Excel(name = "业务模块跟实体表名一样*")
  @Schema(description = "业务模块跟实体表名一样")
  private String bizModel;

  /** 业务类型product_pic:商品图片
attachment:附件 */
  @Excel(name = "业务类型product_pic:商品图片 attachment:附件")
  @Schema(description = "业务类型product_pic:商品图片 attachment:附件")
  private String bizType;

  /** 文件ID */
  @Excel(name = "文件ID*")
  @Schema(description = "文件ID")
  private String fileId;

  /** 文件名称 */
  @Excel(name = "文件名称*")
  @Schema(description = "文件名称")
  private String fileName;

  /** 文件类型 */
  @Excel(name = "文件类型")
  @Schema(description = "文件类型")
  private String fileType;

}

