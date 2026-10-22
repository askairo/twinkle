package com.twinkle.common.domain;

import com.twinkle.common.enums.BusinessType;
import java.util.List;

/**
 * 描述:
 *
 * <p>创建日期: 2025/3/11
 *
 * @author dingsheng
 */
public interface SyncRecordBaseRequest {

  String getBizModel();

  String getTargetSystem();

  String getApiPath();

  List<BusinessType> getOperateType();
}

