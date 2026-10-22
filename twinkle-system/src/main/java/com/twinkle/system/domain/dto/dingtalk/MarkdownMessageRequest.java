package com.twinkle.system.domain.dto.dingtalk;

import com.dingtalk.api.request.OapiMessageCorpconversationAsyncsendV2Request;
import com.dingtalk.api.request.OapiMessageCorpconversationAsyncsendV2Request.Markdown;
import com.dingtalk.api.request.OapiMessageCorpconversationAsyncsendV2Request.Msg;
import com.twinkle.common.config.AliDingTalkConfig;
import lombok.*;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class MarkdownMessageRequest extends MessageBaseRequest {

  private static final String MARKDOWN_MESSAGE_TYPE = "markdown";

  private String text;
  private String title;

  public OapiMessageCorpconversationAsyncsendV2Request toOpenApiRequest(
      AliDingTalkConfig aliDingTalkConfig) {

    Msg msg = new Msg();
    msg.setMsgtype(MARKDOWN_MESSAGE_TYPE);
    Markdown markdown = new Markdown();
    markdown.setText(text);
    markdown.setTitle(title);
    msg.setMarkdown(markdown);

    OapiMessageCorpconversationAsyncsendV2Request req =
        new OapiMessageCorpconversationAsyncsendV2Request();
    req.setAgentId(aliDingTalkConfig.getAgentId());
    req.setMsg(msg);
    req.setUseridList(this.getUserIds());
    return req;
  }
}

