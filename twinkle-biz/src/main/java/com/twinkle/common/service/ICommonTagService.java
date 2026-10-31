package com.twinkle.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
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
public interface ICommonTagService extends IService<CommonTag> {

  /**
   * 根据key和模型获取标签
   *
   * <p>用于sku及供应商等公共数据标签的获取(主要关注bizKey)
   *
   * @param bizKey 业务键
   * @param bizModel 业务模型
   * @return tagList
   */
  List<CommonTag> listByBizKeyAndModel(String bizKey, String bizModel);

  /**
   * 根据key和模型获取标签
   *
   * <p>用于sku及供应商等公共数据标签的获取(主要关注bizKey)
   *
   * @param bizKeys 业务键
   * @param bizModel 业务模型
   * @return tagMap
   */
  List<CommonTag> listByBizKeysAndModel(List<String> bizKeys, String bizModel);

  /**
   * 根据key和模型获取标签
   *
   * <p>用于sku及供应商等公共数据标签的获取(主要关注bizKey)
   *
   * @param bizKeys 业务键
   * @param bizModel 业务模型
   * @return tagMap
   */
  Map<String, List<CommonTag>> getMapByBizKeysAndModel(List<String> bizKeys, String bizModel);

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

  /**
   * 根据业务ID和标签获取标签
   *
   * <p>用于业务数据中某个字段的标签获取（例如订单明细中sku的标签，但是又不是基础数据，是属于当前订单明细的，主要关注bizId）
   *
   * <p>key 为bizId + bizKey
   *
   * @param bizIds 业务ID
   * @param bizModel 业务模型
   * @param bizColumn 业务字段
   * @param tag 标签
   * @return tagMap
   */
  Map<String, List<CommonTag>> getMapByBizAndTag(
      List<Long> bizIds, String bizModel, String bizColumn, String tag);

  int deleteByParam(List<Long> bizIds, String bizModel, String tag);
}
