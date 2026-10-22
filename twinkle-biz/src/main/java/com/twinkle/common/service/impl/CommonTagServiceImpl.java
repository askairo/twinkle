package com.twinkle.common.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.common.core.domain.dto.CommonTagDTO;
import com.twinkle.common.core.domain.entity.CommonTag;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.mapper.CommonTagMapper;
import com.twinkle.common.server.CommonTagService;
import com.twinkle.common.service.ICommonTagService;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.twinkle.common.utils.AutoFillUtil;
import org.springframework.stereotype.Service;

@Service
public class CommonTagServiceImpl extends ServiceImpl<CommonTagMapper, CommonTag>
    implements ICommonTagService,
               CommonTagService {

  @Override
  public List<CommonTag> listByBizKeyAndModel(String bizKey, String bizModel) {
    if (StrUtil.isEmpty(bizKey) || StrUtil.isEmpty(bizModel)) {
      return Collections.emptyList();
    }
    return baseMapper.selectList(
        new LambdaQueryWrapper<CommonTag>()
            .eq(CommonTag::getBizKey, bizKey)
            .eq(CommonTag::getBizModel, bizModel));
  }

  @Override
  public List<CommonTag> listByBizKeysAndModel(List<String> bizKeys, String bizModel) {
    if (CollectionUtil.isEmpty(bizKeys) || StrUtil.isEmpty(bizModel)) {
      return Collections.emptyList();
    }
    return baseMapper.selectList(
        new LambdaQueryWrapper<CommonTag>()
            .in(CommonTag::getBizKey, bizKeys)
            .eq(CommonTag::getBizModel, bizModel));
  }

  @Override
  public Map<String, List<CommonTag>> getMapByBizKeysAndModel(
      List<String> bizKeys, String bizModel) {
    if (CollectionUtil.isEmpty(bizKeys) || StrUtil.isEmpty(bizModel)) {
      return Collections.emptyMap();
    }
    List<CommonTag> tags =
        baseMapper.selectList(
            new LambdaQueryWrapper<CommonTag>()
                .in(CommonTag::getBizKey, bizKeys)
                .eq(CommonTag::getBizModel, bizModel));
    return tags.stream().collect(Collectors.groupingBy(CommonTag::getBizKey));
  }

  @Override
  public Map<String, List<CommonTag>> getMapByBiz(
      List<Long> bizIds, String bizModel, String bizColumn) {
    if (CollectionUtil.isEmpty(bizIds) || StrUtil.isEmpty(bizModel)) {
      return Collections.emptyMap();
    }
    List<CommonTag> tags =
        baseMapper.selectList(
            new LambdaQueryWrapper<CommonTag>()
                .in(CommonTag::getBizId, bizIds)
                .eq(CommonTag::getBizModel, bizModel)
                .eq(StrUtil.isNotEmpty(bizColumn), CommonTag::getBizColumn, bizColumn));
    return tags.stream()
        .collect(Collectors.groupingBy(tag -> tag.getBizId() + StrUtil.DASHED + tag.getBizKey()));
  }

  @Override
  public Map<String, List<CommonTag>> getMapByBizAndTag(
      List<Long> bizIds, String bizModel, String bizColumn, String tag) {
    if (CollectionUtil.isEmpty(bizIds) || StrUtil.isEmpty(bizModel)) {
      return Collections.emptyMap();
    }
    List<CommonTag> tags =
        baseMapper.selectList(
            new LambdaQueryWrapper<CommonTag>()
                .in(CommonTag::getBizId, bizIds)
                .eq(CommonTag::getBizModel, bizModel)
                .eq(StrUtil.isNotEmpty(bizColumn), CommonTag::getBizColumn, bizColumn)
                .eq(StrUtil.isNotEmpty(tag), CommonTag::getTag, tag));
    return tags.stream()
        .collect(Collectors.groupingBy(item -> item.getBizId() + StrUtil.DASHED + item.getBizKey()));
  }

  @Override
  public int deleteByParam(List<Long> bizIds, String bizModel, String tag) {
    return baseMapper.deleteByParam(bizIds, bizModel, tag);
  }

  @Override
  public void save(CommonTagDTO commonTagDTO) {
    CommonTag tag = BeanUtil.copyProperties(commonTagDTO, CommonTag.class);
    AutoFillUtil.autoFill(tag, BusinessType.INSERT);
    baseMapper.insert(tag);
  }
}

