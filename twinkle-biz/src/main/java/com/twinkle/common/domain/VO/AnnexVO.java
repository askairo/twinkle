package com.twinkle.common.domain.VO;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 附件VO
 *
 * @author dingsheng
 * @date 2024-07-16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "附件")
public class AnnexVO {
    /** 业务ID */
    @Schema(description = "业务ID")
    private Long bizId;

    /** 文件ID */
    @Schema(description = "文件ID")
    private String fileId;

    /** 文件名称 */
    @Schema(description = "文件名称")
    private String fileName;

    /** 文件类型 */
    @Schema(description = "文件类型")
    private String fileScope;


}

