package com.twinkle.workbench.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** Nonempty personal business action group, shared by homepage and header. */
public record PersonalTodoGroupVO(
    @Schema(description = "Registered bizExample type") String businessType,
    @Schema(description = "Business display name") String businessName,
    @Schema(description = "Only positive current-caller actions") List<Action> actions) {
  /** Count is distinct actionable documents, not task votes or unread messages. */
  public record Action(
      @Schema(description = "approve/resubmit") String action,
      @Schema(description = "Action label") String label,
      @Schema(description = "Positive exact document count") long count) {}
}
