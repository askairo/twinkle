package com.twinkle.common.domain.DTO;

import com.twinkle.common.domain.CommonAttachment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

/**
 * 描述: 业务通用附件 DTO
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
public class CommonAttachmentDTO {

  /** 主键ID */
//  @Schema(description = "主键ID")
//  private Long id;

  /** 业务ID关联业务主键 */
  @NotNull(message = "业务ID关联业务主键 必填")
  @Schema(description = "业务ID关联业务主键", required = true)
  private Long bizId;

  /** 业务模块跟实体表名一样 */
//  @NotBlank(message = "业务模块跟实体表名一样 必填")
//  @Schema(description = "业务模块跟实体表名一样", required = true)
//  private String bizModel;

  /** 业务类型product_pic:商品图片
attachment:附件 */
//  @Schema(description = "业务类型product_pic:商品图片 attachment:附件")
//  private String bizType;

  /** 文件ID */
  @NotBlank(message = "文件ID 必填")
  @Schema(description = "文件ID", required = true)
  private String fileId;

  /** 文件名称 */
  @NotBlank(message = "文件名称 必填")
  @Schema(description = "文件名称", required = true)
  private String fileName;

  /** 文件类型 */
//  @Schema(description = "文件类型")
//  private String fileType;

  /** 备注 */
  @Schema(description = "备注")
  private String remark;

  /**
   * DTO TO Entity
   *
   * @return BizCommonAttachment
   */
  public CommonAttachment toEntity() {
    CommonAttachment bizCommonAttachment = new CommonAttachment();
    BeanUtils.copyProperties(this, bizCommonAttachment);
    return bizCommonAttachment;
  }
}

