package com.twinkle.system.client;

import com.dingtalk.api.DefaultDingTalkClient;
import com.taobao.api.ApiException;
import com.taobao.api.TaobaoResponse;
import com.twinkle.system.domain.dto.dingtalk.DingTalkRequest;
import com.twinkle.system.service.DingTalkTokenService;
import com.twinkle.system.utils.Logger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DingTalkClient {
  @Autowired private DingTalkTokenService dingTalkTokenService;

  public <T extends TaobaoResponse> T execute(DingTalkRequest<T> request) {
    try {
      com.dingtalk.api.DingTalkClient client = new DefaultDingTalkClient(request.getUrl());
      return client.execute(request.toTaobaoRequest(), dingTalkTokenService.getToken());
    } catch (ApiException e) {
      log.info("调用钉钉接口异常：", e);
      Logger.error(
          "dingtalk_client", "dingtalk_client", request.toString(), Logger.throwableToString(e));
      throw new RuntimeException(e);
    }
  }
}
