package com.twinkle.system.domain.dto.dingtalk;

import com.dingtalk.api.request.OapiMessageCorpconversationAsyncsendV2Request;
import com.dingtalk.api.request.OapiMessageCorpconversationAsyncsendV2Request.Msg;
import com.dingtalk.api.request.OapiMessageCorpconversationAsyncsendV2Request.Text;
import com.twinkle.common.config.AliDingTalkConfig;
import lombok.*;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class TextMessageRequest extends MessageBaseRequest {

  private static final String TEXT_MESSAGE_TYPE = "text";

  private String content;

  public OapiMessageCorpconversationAsyncsendV2Request toOpenApiRequest(
      AliDingTalkConfig aliDingTalkConfig) {

    Msg msg = new Msg();
    msg.setMsgtype(TEXT_MESSAGE_TYPE);
    Text text = new Text();
    text.setContent(content);
    msg.setText(text);

    OapiMessageCorpconversationAsyncsendV2Request req =
        new OapiMessageCorpconversationAsyncsendV2Request();
    req.setAgentId(aliDingTalkConfig.getAgentId());
    req.setMsg(msg);
    req.setUseridList(this.getUserIds());
    return req;
  }
}

