package com.twinkle.common.domain.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * KeyValue
 * 用于接受查询结果 方便转换为map
 *
 * @author dingsheng
 * @date 2024/8/5
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KeyValueDTO {

    private String title;

    private String value;

}

