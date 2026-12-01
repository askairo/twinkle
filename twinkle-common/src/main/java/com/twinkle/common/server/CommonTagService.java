package com.twinkle.common.server;

import com.twinkle.common.core.domain.dto.CommonTagDTO;
import com.twinkle.common.core.domain.entity.CommonTag;
import java.util.List;
import java.util.Map;

/**
 * 描述: 标签Service接口
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public interface CommonTagService {

  void save(CommonTagDTO commonTagDTO);

  /**
   * 根据业务ID获取标签
   *
   * <p>用于业务数据中某个字段的标签获取（例如订单明细中sku的标签，但是又不是基础数据，是属于当前订单明细的，主要关注bizId）
   *
   * <p>key 为bizId + bizKey
   *
   * @param bizIds 业务ID
   * @param bizModel 业务模型
   * @param bizColumn 业务字段
   * @return tagMap
   */
  Map<String, List<CommonTag>> getMapByBiz(List<Long> bizIds, String bizModel, String bizColumn);
}
