package com.twinkle.common.domain.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * KeyValue
 * 用于接受查询结果 方便转换为map
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KeyValueDTO {

    private String title;

    private String value;

}

