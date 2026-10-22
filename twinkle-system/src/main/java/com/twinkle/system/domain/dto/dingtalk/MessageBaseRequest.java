package com.twinkle.system.domain.dto.dingtalk;

import com.dingtalk.api.request.OapiMessageCorpconversationAsyncsendV2Request;
import com.twinkle.common.config.AliDingTalkConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public abstract class MessageBaseRequest {

  @Builder.Default
  private String url = "https://oapi.dingtalk.com/topapi/message/corpconversation/asyncsend_v2";

  private String userIds;

  public abstract OapiMessageCorpconversationAsyncsendV2Request toOpenApiRequest(
      AliDingTalkConfig aliDingTalkConfig);
}

