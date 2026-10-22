package com.twinkle.system.domain.dto.dingtalk;

import com.dingtalk.api.request.OapiV2UserListRequest;
import com.dingtalk.api.response.OapiV2UserListResponse;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class UserRequest implements DingTalkRequest<OapiV2UserListResponse> {
  /** 部门id */
  private Long deptId;

  private Long cursor;

  private Long size;

  @Override
  public String getUrl() {
    return "https://oapi.dingtalk.com/topapi/v2/user/list";
  }

  @Override
  public OapiV2UserListRequest toTaobaoRequest() {
    OapiV2UserListRequest request = new OapiV2UserListRequest();
    request.setDeptId(deptId);
    request.setCursor(cursor);
    request.setSize(size);
    return request;
  }
}

