package com.twinkle.common.core.domain.assembler;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.twinkle.common.core.domain.entity.CommonTag;
import com.twinkle.common.core.domain.vo.CommonTagVO;

import java.util.*;
import java.util.stream.Stream;

/**
 * 描述: 通用标签 Assembler
 *
 * <p>创建日期: 2025/06/25
 *
 * @author dingsheng
 */
public class BizCommonTagAssembler {

  public static CommonTagVO toVO(CommonTag commonTag) {
    if (commonTag == null) {
      return null;
    }

    return BeanUtil.copyProperties(commonTag, CommonTagVO.class);
  }

  public static List<CommonTagVO> toVOs(List<CommonTag> commonTags) {
    if (CollectionUtil.isEmpty(commonTags)) {
      return Collections.emptyList();
    }
    return commonTags.stream().map(BizCommonTagAssembler::toVO).toList();
  }

  /**
   * 合并标签
   *
   * <p>key相同时，合并 list
   *
   * @param oldTagsMap 旧标签
   * @param newTagMap 新标签
   * @return 合并后的标签
   */
  public static Map<String, List<CommonTag>> mergeTags(
          Map<String, List<CommonTag>> oldTagsMap, Map<String, List<CommonTag>> newTagMap) {
    Map<String, List<CommonTag>> mergedSkuTagMap = new HashMap<>(oldTagsMap);
    newTagMap.forEach(
            (item, tags) ->
                    mergedSkuTagMap.merge(
                            item,
                            tags,
                            (oldList, newList) -> {
                              List<CommonTag> merged = new ArrayList<>(oldList);
                              merged.addAll(newList);
                              return merged;
                            }));
    return mergedSkuTagMap;
  }

  /**
   * 获取业务数据标签
   *
   * <p>获取业务数据标签，map中包含业务数据标签和基数数据标签，业务数据标签key为bizId—bizKey，基数数据标签key为bizKey
   *
   * @param bizId 业务ID
   * @param bizKey 业务数据
   * @param skuTagMap sku标签(包含sku标签和业务数据sku标签)
   */
  private static List<CommonTag> getBizSkuTag(
      Long bizId, String bizKey, Map<String, List<CommonTag>> skuTagMap) {
    return Stream.of(skuTagMap.get(bizKey), skuTagMap.get(bizId + StrUtil.DASHED + bizKey))
        .filter(Objects::nonNull)
        .flatMap(List::stream)
        .toList();
  }

  public static List<CommonTagVO> toVOs(
      Long bizId, String bizKey, Map<String, List<CommonTag>> skuTagMap) {
    if (CollectionUtil.isEmpty(skuTagMap)) {
      return Collections.emptyList();
    }
    List<CommonTag> list = getBizSkuTag(bizId, bizKey, skuTagMap);
    return toVOs(list);
  }
}

