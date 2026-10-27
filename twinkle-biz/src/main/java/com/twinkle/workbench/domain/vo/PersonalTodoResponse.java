package com.twinkle.workbench.domain.vo;

import com.twinkle.common.core.domain.AjaxResultNew;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/** 版本2待办协议：data仍为行动组数组，todoTotal仍为同快照单据去重总数。 */
@Getter
@Setter
@Schema(title = "本人待办摘要响应")
public class PersonalTodoResponse extends AjaxResultNew<List<PersonalTodoGroupVO>> {
  private static final long serialVersionUID = 1L;
  @Schema(description = "跨行动按业务模型与单据ID去重的可见单据总数", minimum = "0")
  private long todoTotal;
}
