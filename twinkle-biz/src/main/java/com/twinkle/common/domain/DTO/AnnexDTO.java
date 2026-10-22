package com.twinkle.common.domain.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 附件DTO
 *
 * @author dingsheng
 * @date 2024-07-16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "附件")
public class AnnexDTO {


    /** 文件ID */
    @Schema(description = "文件ID")
    private String fileId;

    /** 文件名称 */
    @Schema(description = "文件名称")
    private String fileName;

    /** 文件类型 */
    @Schema(description = "文件类型(不同业务模块各自定义)")
    private String fileScope;

}

