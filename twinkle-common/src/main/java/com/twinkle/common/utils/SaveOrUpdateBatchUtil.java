package com.twinkle.common.utils;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 描述: 通用批量新增或修改工具类
 *
 * <p>创建日期: 2025-09-11
 *
 * @author dingsheng
 */
public class SaveOrUpdateBatchUtil {

  /**
   * 通用的批量保存和更新方法
   *
   * <p>基于mybatis-plus
   *
   * @param entities 需要保存或更新的实体集合
   * @param service MyBatis-Plus 的 IService 实现
   * @param idGetter 实体主键的 getter 方法引用 (如 Entity::getId)
   * @param <T> 实体类型
   * @param <ID> 主键类型
   * @return 处理的数量
   */
  public static <T, ID extends Serializable> int saveOrUpdateBatch(
      List<T> entities, IService<T> service, SFunction<T, ID> idGetter) {
    if (CollUtil.isEmpty(entities)) {
      return 0;
    }

    // 1. 提取所有 id
    Set<ID> ids = entities.stream().map(idGetter).collect(Collectors.toSet());

    // 2. 查询数据库已有的 id
    List<T> existList = service.list(new LambdaQueryWrapper<T>().in(idGetter, ids));
    Set<ID> existIds = existList.stream().map(idGetter).collect(Collectors.toSet());

    // 3. 拆分新增和更新
    List<T> toUpdate = entities.stream().filter(e -> existIds.contains(idGetter.apply(e))).toList();

    List<T> toInsert =
        entities.stream().filter(e -> !existIds.contains(idGetter.apply(e))).toList();

    // 4. 批量更新（用 idGetter 定位唯一键）
    if (CollUtil.isNotEmpty(toUpdate)) {
      toUpdate.forEach(
          updateEntity ->
              service.update(
                  updateEntity,
                  new LambdaQueryWrapper<T>().eq(idGetter, idGetter.apply(updateEntity))));
    }

    if (CollUtil.isNotEmpty(toInsert)) {
      service.saveBatch(toInsert);
    }

    return entities.size();
  }
}

