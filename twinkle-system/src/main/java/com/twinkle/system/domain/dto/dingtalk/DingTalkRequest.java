package com.twinkle.system.domain.dto.dingtalk;

import com.taobao.api.BaseTaobaoRequest;
import com.taobao.api.TaobaoResponse;

public interface DingTalkRequest<T extends TaobaoResponse> {
    public String getUrl();
    public BaseTaobaoRequest<T> toTaobaoRequest();
}

