package com.twinkle.system.service;

import cn.hutool.core.util.StrUtil;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiGettokenRequest;
import com.dingtalk.api.response.OapiGettokenResponse;
import com.taobao.api.ApiException;
import com.twinkle.common.config.AliDingTalkConfig;
import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.core.redis.RedisCache;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 描述: 获取钉钉token
 *
 * <p>创建日期: 2025/6/17
 *
 * @author dingsheng
 */
@Slf4j
@Service
public class DingTalkTokenService {
  @Autowired private AliDingTalkConfig aliDingTalkConfig;
  @Autowired private RedisCache redisCache;

  private static final String TOKEN_URL = "https://oapi.dingtalk.com/gettoken";
  private static final String CACHE_KEY = CacheConstants.DING_TALK_TOKEN;

  public String getToken() {
    String token = redisCache.getCacheObject(CACHE_KEY);
    if (StrUtil.isNotBlank(token)) {
      return token;
    }
    return fetchAndCacheToken().orElseThrow(() -> new RuntimeException("获取钉钉token失败"));
  }

  private Optional<String> fetchAndCacheToken() {
    try {
      DingTalkClient client = new DefaultDingTalkClient(TOKEN_URL);
      OapiGettokenRequest req = new OapiGettokenRequest();
      req.setAppkey(aliDingTalkConfig.getAppKey());
      req.setAppsecret(aliDingTalkConfig.getAppSecret());
      req.setHttpMethod("GET");

      OapiGettokenResponse rsp = client.execute(req);
      if (rsp.isSuccess() && StrUtil.isNotBlank(rsp.getAccessToken())) {
        String token = rsp.getAccessToken();
        redisCache.setCacheObject(CACHE_KEY, token, 1, TimeUnit.HOURS);
        return Optional.of(token);
      } else {
        log.error("获取钉钉token失败: code={}, msg={}", rsp.getErrcode(), rsp.getErrmsg());
      }
    } catch (ApiException e) {
      log.error("获取钉钉token异常", e);
    }
    return Optional.empty();
  }
}

