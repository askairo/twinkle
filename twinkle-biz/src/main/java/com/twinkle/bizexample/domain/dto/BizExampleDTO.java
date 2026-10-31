package com.twinkle.bizexample.domain.dto;

import com.twinkle.common.annotation.TrimField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/** 供应商资料白名单，不接收申请人、编号或业务/引擎状态。 */
@Data
public class BizExampleDTO {
  @TrimField
  @Pattern(regexp = "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")
  @Schema(description = "创建请求UUID，同一表单重试保留；修改资料忽略")
  private String createRequestKey;

  @NotBlank
  @Size(max = 200)
  @Schema(description = "名称，草稿也必填")
  private String bizExampleName;

  @Size(max = 100)
  @Schema(description = "简称")
  private String shortName;

  @TrimField
  @Size(max = 18)
  @Schema(description = "统一社会信用代码，可空")
  private String creditCode;

  @Size(max = 500)
  @Schema(description = "地址")
  private String address;

  @Size(max = 1000)
  @Schema(description = "备注")
  private String remark;

  @PositiveOrZero
  @Schema(description = "修改时必须提交当前资料版本")
  private Long revision;

  @NotNull
  @Size(max = 30)
  @Valid
  @Schema(description = "联系人列表，提交时至少一位有效联系人")
  private List<ContactDTO> contacts = new ArrayList<>();

  @Size(max = 10)
  @Schema(description = "完整资质文件ID列表，null保留原关联，空集合解绑")
  private List<@NotBlank @Size(max = 255) String> qualificationFileIds;

  /** 联系人输入白名单。 */
  @Data
  public static class ContactDTO {
    @Positive
    @Schema(description = "既有联系人ID，新建可空")
    private Long id;

    @Size(max = 100)
    @Schema(description = "姓名")
    private String name;

    @Size(max = 40)
    @Schema(description = "电话")
    private String phone;

    @Size(max = 254)
    @Email
    @Schema(description = "邮箱")
    private String email;

    @Size(max = 100)
    @Schema(description = "职务")
    private String position;

    @Schema(description = "是否主联系人")
    private boolean primaryContact;
  }
}
