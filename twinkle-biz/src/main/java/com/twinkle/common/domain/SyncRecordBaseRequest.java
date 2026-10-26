package com.twinkle.common.domain;

import com.twinkle.common.enums.BusinessType;
import java.util.List;

/**
 * 描述:
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public interface SyncRecordBaseRequest {

  String getBizModel();

  String getTargetSystem();

  String getApiPath();

  List<BusinessType> getOperateType();
}

