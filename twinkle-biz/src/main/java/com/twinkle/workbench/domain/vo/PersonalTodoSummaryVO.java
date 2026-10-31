package com.twinkle.workbench.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** Same-snapshot groups and authorized distinct-document total; never sum overlapping actions. */
public record PersonalTodoSummaryVO(
    @Schema(description = "Positive personal business action groups")
        List<PersonalTodoGroupVO> groups,
    @Schema(
            description =
                "Distinct visible current-caller documents across actions, identified by model and ID")
        long total) {}
