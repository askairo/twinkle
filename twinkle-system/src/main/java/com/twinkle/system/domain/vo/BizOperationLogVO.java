package com.twinkle.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 业务操作日志对象 biz_operate_log
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@Schema(title = "操作日志VO")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BizOperationLogVO {

  @Schema(description = "操作人账号")
  private String operator;

  @Schema(description = "操作类型", hidden = true)
  private Integer operateType;

  @Schema(description = "操作人ID")
  private Long operatorId;

  @Schema(description = "操作人姓名")
  private String operatorName;

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Schema(description = "操作时间")
  private Date operateTime;

  @Schema(description = "操作内容")
  private String content;

  public static List<BizOperationLogVO> getList() {
    List<BizOperationLogVO> list = new ArrayList<BizOperationLogVO>();
    list.add(
        BizOperationLogVO.builder()
            .operator("admin")
            .operatorName("管理员")
            .operatorId(1L)
            .content("商品名称：华为手机改为华为mate60；人民币单价：12改成13；")
            .build());
    list.add(
        BizOperationLogVO.builder()
            .operator("song")
            .operatorName("松")
            .operatorId(105L)
            .content("商品名称：华为手机改为华为mate60；人民币单价：12改成13；")
            .build());
    return list;
  }

  public static List<BizOperationLogVO> getSupplierOperatLogs() {
    List<BizOperationLogVO> list = new ArrayList<BizOperationLogVO>();
    list.add(
        BizOperationLogVO.builder()
            .operator("admin")
            .operatorName("管理员")
            .operatorId(1L)
            .content("公司简称：苹果美国公司->苹果中国公司；经营地址：深圳宝安->深圳南山；")
            .build());
    list.add(
        BizOperationLogVO.builder()
            .operator("admin")
            .operatorName("管理员")
            .operatorId(1L)
            .content("公司简称：华为Mate公司->荣耀公司；经营地址：深圳宝安->深圳南山；")
            .build());
    return list;
  }
}
