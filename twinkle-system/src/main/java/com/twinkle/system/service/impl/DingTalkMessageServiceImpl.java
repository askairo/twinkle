package com.twinkle.system.service.impl;

import cn.hutool.json.JSONUtil;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiMessageCorpconversationAsyncsendV2Request;
import com.dingtalk.api.request.OapiRobotSendRequest;
import com.dingtalk.api.response.OapiMessageCorpconversationAsyncsendV2Response;
import com.taobao.api.ApiException;
import com.twinkle.common.config.AliDingTalkConfig;
import com.twinkle.common.enums.BusinessStatus;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.enums.OperatorType;
import com.twinkle.common.utils.DictUtils;
import com.twinkle.common.utils.concurrent.DelayedAsyncExecutor;
import com.twinkle.system.async.AsyncFactory;
import com.twinkle.system.domain.SysOperLog;
import com.twinkle.system.domain.dto.dingtalk.MessageBaseRequest;
import com.twinkle.system.domain.dto.dingtalk.RobotMessage;
import com.twinkle.system.domain.dto.dingtalk.RobotToken;
import com.twinkle.system.service.DingTalkTokenService;
import com.twinkle.system.service.IDingTalkMessageService;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DingTalkMessageServiceImpl implements IDingTalkMessageService {
  private static final String dictType = "dingtalk_robot_token";

  @Autowired private AliDingTalkConfig aliDingTalkConfig;
  @Autowired private DingTalkTokenService dingTalkTokenService;

  @Override
  public void sendRobotMessage(RobotMessage message) {
    OapiRobotSendRequest req = new OapiRobotSendRequest();
    OapiRobotSendRequest.Text text = new OapiRobotSendRequest.Text();
    text.setContent(message.getText());
    OapiRobotSendRequest.At at = new OapiRobotSendRequest.At();
    at.setAtUserIds(message.getAts());
    req.setMsgtype("text");
    req.setText(text);
    req.setAt(at);
    doSendRobot(req, message.getDictLabel());
  }

  @Override
  public void sendRobotMarkdown(RobotMessage message) {
    OapiRobotSendRequest req = new OapiRobotSendRequest();
    OapiRobotSendRequest.Markdown markdown = new OapiRobotSendRequest.Markdown();
    markdown.setText(message.getText());
    markdown.setTitle(message.getTitle());
    OapiRobotSendRequest.At at = new OapiRobotSendRequest.At();
    at.setAtUserIds(message.getAts());
    req.setMsgtype("markdown");
    req.setMarkdown(markdown);
    req.setAt(at);
    doSendRobot(req, message.getDictLabel());
  }

  @Override
  public void sendMessage(MessageBaseRequest request) {
    try {
      OapiMessageCorpconversationAsyncsendV2Request req =
          request.toOpenApiRequest(aliDingTalkConfig);
      log.info("发送钉钉消息 入参：{}", JSONUtil.toJsonStr(req));
      DingTalkClient client = new DefaultDingTalkClient(request.getUrl());
      OapiMessageCorpconversationAsyncsendV2Response rsp =
          client.execute(req, dingTalkTokenService.getToken());
      log.info("发送钉钉消息 返参：{}", JSONUtil.toJsonStr(rsp));
      recordOperationLog(req, rsp);
    } catch (ApiException e) {
      log.error("发送钉钉消息失败：", e);
    }
  }

  private void doSendRobot(OapiRobotSendRequest req, String dictLabel) {
    Long timestamp = System.currentTimeMillis();
    List<RobotToken> tokens = findToken(dictLabel);
    for (RobotToken token : tokens) {
      String sign = sign(timestamp, token.getSecret());
      DingTalkClient client =
          new DefaultDingTalkClient(
              "https://oapi.dingtalk.com/robot/send?sign=" + sign + "&timestamp=" + timestamp);
      try {
        client.execute(req, token.getAccessToken());
      } catch (ApiException e) {
        log.error("发送钉钉群消息失败：", e);
      }
    }
  }

  /**
   * 加签
   *
   * @param timestamp 时间戳
   * @param secret 秘钥
   * @return 签名值
   */
  private String sign(Long timestamp, String secret) {
    try {
      String algorithm = "HmacSHA256";
      String stringToSign = timestamp + "\n" + secret;
      Mac mac = Mac.getInstance(algorithm);
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algorithm));
      byte[] signData = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));
      return URLEncoder.encode(new String(Base64.encodeBase64(signData)), "UTF-8");
    } catch (NoSuchAlgorithmException | InvalidKeyException | UnsupportedEncodingException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * 字典键值格式：A群的accessToken::A群的secret##B群的accessToken::B群的secret
   *
   * @param dictLabel 字典标签
   * @return 机器人Token集合
   */
  private List<RobotToken> findToken(String dictLabel) {
    List<RobotToken> tokens = Lists.newArrayList();
    String dictValue = DictUtils.getDictValue(dictType, dictLabel);
    String[] splitDictValues = dictValue.split("##");
    for (String splitValue : splitDictValues) {
      if (dictValue.contains("::")) {
        String[] splitValues = splitValue.split("::");
        tokens.add(RobotToken.builder().accessToken(splitValues[0]).secret(splitValues[1]).build());
      }
    }
    if (tokens.isEmpty()) {
      log.error("找不到钉钉机器人Token：dictType：{}，dictLabel:{}", dictType, dictLabel);
      throw new RuntimeException(
          String.format("找不到钉钉机器人Token：dictType：%s，dictLabel:%s", dictType, dictLabel));
    }
    return tokens;
  }

  /**
   * 延迟保存消息操作日志。
   *
   * @param request 消息请求
   * @param response 消息响应
   */
  private void recordOperationLog(
      OapiMessageCorpconversationAsyncsendV2Request request,
      OapiMessageCorpconversationAsyncsendV2Response response) {
    SysOperLog operLog = new SysOperLog();
    operLog.setStatus(BusinessStatus.SUCCESS.ordinal());
    operLog.setOperParam(JSONUtil.toJsonStr(request));
    operLog.setJsonResult(JSONUtil.toJsonStr(response));
    operLog.setOperUrl(request.getUseridList());
    operLog.setTitle("钉钉消息");
    operLog.setOperName(request.getUseridList());
    operLog.setOperIp("127.0.0.1");
    operLog.setMethod(IDingTalkMessageService.class.getName());
    operLog.setRequestMethod("POST");
    operLog.setOperatorType(OperatorType.MANAGE.ordinal());
    operLog.setBusinessType(BusinessType.DINGTALK.ordinal());
    DelayedAsyncExecutor.me().execute(AsyncFactory.recordOper(operLog));
  }
}
