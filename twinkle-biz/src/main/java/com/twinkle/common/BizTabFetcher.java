package com.twinkle.common;

import com.github.pagehelper.PageHelper;
import com.twinkle.common.core.ListQueryService;
import com.twinkle.common.domain.VO.TabVO;
import com.twinkle.common.enums.StatusEnum;
import com.twinkle.common.utils.AutoFillUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

/**
 * 按状态枚举拉取列表 Tab 计数（基于 PageHelper.count + 列表查询）。
 *
 * @author twinkle
 */
@Slf4j
public class BizTabFetcher {

  private static final String STATUS_FIELD_NAME = "status";

  /**
   * 获取关于状态枚举的标签列表。
   *
   * <p>状态枚举需实现 StatusEnum；带 {@link SkipCount} 的枚举值不计入结果。
   *
   * @param clazz 业务查询对象类（须有 public 无参构造）
   * @param fetcher 列表查询服务
   * @param statusEnumClass 状态枚举类
   * @return 各状态 TabVO 列表
   */
  @SneakyThrows
  public static <T, V, K, S extends Enum<S> & StatusEnum<K>> List<TabVO<K>> fetchTabsWithStatusEnum(
      Class<T> clazz, ListQueryService<T, V> fetcher, Class<S> statusEnumClass) {
    List<TabVO<K>> list = new ArrayList<>();
    for (S status : statusEnumClass.getEnumConstants()) {
      if (shouldSkipCount(status)) {
        continue;
      }
      T query = getQueryInstance(clazz);
      populateQueryParams(status, query);
      list.add(getTabVO(fetcher, query, status.getCode(), status.getDesc()));
    }
    return list;
  }

  private static <S extends Enum<S>> boolean shouldSkipCount(S status) {
    try {
      java.lang.reflect.Field field = status.getDeclaringClass().getField(status.name());
      return field.isAnnotationPresent(SkipCount.class);
    } catch (NoSuchFieldException e) {
      log.warn("无法获取枚举字段: {}", status.name());
      return false;
    }
  }

  private static <T> T getQueryInstance(Class<T> clazz) {
    try {
      return clazz.getDeclaredConstructor().newInstance();
    } catch (NoSuchMethodException e) {
      throw new IllegalArgumentException(clazz.getName() + " 必须有 public 无参构造器", e);
    } catch (ReflectiveOperationException e) {
      throw new RuntimeException("实例化失败: " + clazz.getName(), e);
    }
  }

  private static <T, K, S extends Enum<S> & StatusEnum<K>> void populateQueryParams(
      S status, T query) {
    AutoFillUtil.setField(query, getStatusFieldName(query.getClass()), status.getCode());
    AutoFillUtil.setField(query, "params", new HashMap<>());
  }

  private static <T> String getStatusFieldName(Class<T> clazz) {
    for (java.lang.reflect.Field field : clazz.getDeclaredFields()) {
      if (field.isAnnotationPresent(StatusField.class)) {
        return field.getName();
      }
    }
    return STATUS_FIELD_NAME;
  }

  private static <T, V, K> TabVO<K> getTabVO(
      ListQueryService<T, V> fetcher, T query, K key, String info) {
    long total = executeCountQuery(fetcher, query);
    return buildTabVO(key, info, total);
  }

  private static <T, V> long executeCountQuery(ListQueryService<T, V> fetcher, T query) {
    try {
      return PageHelper.count(() -> fetcher.list(query));
    } catch (Exception e) {
      log.error("Error occurred while fetching count: ", e);
      return 0;
    }
  }

  private static <K> TabVO<K> buildTabVO(K key, String title, long total) {
    return TabVO.<K>builder().key(key).title(title).count(Math.toIntExact(total)).build();
  }
}
