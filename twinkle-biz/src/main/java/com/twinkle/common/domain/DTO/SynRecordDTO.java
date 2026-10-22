package com.twinkle.common.domain.DTO;

import cn.hutool.core.lang.Assert;
import com.twinkle.common.domain.SynRecord;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.AutoFillUtil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 描述: 同步记录 DTO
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
public class SynRecordDTO {

  /** 业务ID关联业务主键 */
  @NotNull(message = "业务ID关联业务主键 必填")
  @Schema(description = "业务ID关联业务主键", required = true)
  private Long bizId;

  /** 业务模块跟实体表名一样 */
  @NotBlank(message = "业务模块跟实体表名一样 必填")
  @Schema(description = "业务模块跟实体表名一样", required = true)
  private String bizModel;

  /** 序列化业务对象 */
  @NotNull(message = "序列化业务对象")
  @Schema(description = "序列化业务对象")
  private String serializedBizObject;

  /** 目标系统 */
  @NotBlank(message = "目标系统 必填")
  @Schema(description = "目标系统", required = true)
  private String targetSystem;

  /** API路径 */
  private String apiPath;

  /** 操作类型add：新增，update：修改 */
  @NotBlank(message = "操作类型add：新增，update：修改 必填")
  @Schema(description = "操作类型add：新增，update：修改", required = true)
  private BusinessType operateType;

  public void validate() {
    Assert.notNull(bizId, "bizId must not be null");
    Assert.notBlank(bizModel, "bizModel must not be empty");
    Assert.notBlank(targetSystem, "targetSystem must not be empty");
    Assert.notBlank(apiPath, "apiPath must not be empty");
    Assert.notNull(operateType, "operateType must not be null");
  }


  /**
   * DTO TO Entity
   *
   * @return SynRecord
   */
  public SynRecord toEntity() {
    SynRecord synRecord = new SynRecord();
    synRecord.setBizId(bizId);
    synRecord.setBizModel(bizModel);
    synRecord.setSerializedBizObject(serializedBizObject);
    synRecord.setTargetSystem(targetSystem);
    synRecord.setApiPath(apiPath);
    synRecord.setOperateType(operateType.ordinal());
    AutoFillUtil.autoFill(synRecord, BusinessType.INSERT);
    return synRecord;
  }
}

