package com.twinkle.activiti.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;


/**
 * 发起业务流程参数
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StartWorkflowDTO {
    /**
     * 流程编号key
     */
    private String processDefinitionKey;

    /**
     * 业务ID
     */
    private Long bizId;

    /**
     * 业务模块
     */
    private String bizModel;

    /**
     * 流程变量
     */
    private Map<String, Object> variables = new HashMap<>();

    /** @return 业务模型与主键组成的流程关联键，申请身份由服务端当前会话确定。 */
    public String getBusinessKey() {
        return this.bizModel + ":" + this.bizId;
    }


}

