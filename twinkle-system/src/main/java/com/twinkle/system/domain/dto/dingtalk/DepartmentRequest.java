package com.twinkle.system.domain.dto.dingtalk;

import com.dingtalk.api.request.OapiV2DepartmentListsubRequest;
import com.dingtalk.api.response.OapiV2DepartmentListsubResponse;
import lombok.Builder;
import lombok.Data;
@Builder
@Data
public class DepartmentRequest implements DingTalkRequest<OapiV2DepartmentListsubResponse>{
    /**
     * 父部门id（如果不传，默认部门为根部门，根部门ID为1）,只支持查询下一级子部门，不支持查询多级子部门
     */
    private Long deptId;

    @Override
    public String getUrl() {
        return "https://oapi.dingtalk.com/topapi/v2/department/listsub";
    }

    @Override
    public OapiV2DepartmentListsubRequest toTaobaoRequest() {
        OapiV2DepartmentListsubRequest request= new OapiV2DepartmentListsubRequest();
        request.setDeptId(deptId);
        return request;
    }

}

