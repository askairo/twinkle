package com.twinkle.common;

import com.github.pagehelper.PageHelper;
import com.twinkle.common.core.CountQueryService;
import com.twinkle.common.core.ListQueryService;
import com.twinkle.common.domain.VO.TabVO;
import com.twinkle.common.enums.StatusEnum;
import com.twinkle.common.enums.TabEnum;
import com.twinkle.common.utils.concurrent.ContextAwareAsyncExecutor;
import com.twinkle.common.utils.AutoFillUtil;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import com.twinkle.common.utils.bean.BeanUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/**
 * 描述: TabFetcher类
 *
 * <p>根据给定的参数类型和查询服务，结合PageHelper查询标签列表
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Slf4j
public class BizTabFetcher {

  private static final String STATUS_FIELD_NAME = "status";

  /**
   * 获取关于状态枚举的标签列表
   *
   * <p>需要传状态枚举类，状态枚举需要继承StatusEnum接口
   *
   * <p>基于业务的列表查询，结合PageHelper.count的功能实现count统计
   *
   * @param clazz 业务对象类，用于创建查询对象
   * @param fetcher 查询服务，用于执行列表查询
   * @param statusEnumClass 状态枚举类，用于获取状态列表
   * @return 返回一个TabVO对象列表，每个TabVO对象代表一个业务状态标签
   */
  @SneakyThrows
  public static <T, V, K, S extends Enum<S> & StatusEnum<K>> List<TabVO> fetchTabsWithStatusEnum(
      Class<T> clazz, ListQueryService<T, V> fetcher, Class<S> statusEnumClass) {
    List<TabVO> list = new ArrayList<>();
    for (S status : statusEnumClass.getEnumConstants()) {
      if (shouldSkipCount(status)) {
        list.add(buildTabVO(status.getCode(), status.getDesc(), 0));
        continue;
      }
      T query = getQueryInstance(clazz);
      populateQueryParams(status, query);
      list.add(getTabVO(fetcher, query, status.getCode(), status.getDesc()));
    }
    return list;
  }

  @SneakyThrows
  public static <T, V, K, S extends Enum<S> & StatusEnum<K>> List<TabVO<K>> fetchTabsWithStatusEnumNew(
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

  /**
   * 支持传入自定义查询条件的分页查询方法
   *
    * @param baseQuery 基础查询条件（会在此基础上添加状态相关条件）
   * @param fetcher 查询服务
   * @param statusEnumClass 状态枚举类
   * @return TabVO 列表
   */
  @SneakyThrows
  public static <T, V, K, S extends Enum<S> & StatusEnum<K>> List<TabVO> fetchTabsWithStatusEnumQuery(
          T baseQuery, ListQueryService<T, V> fetcher, Class<S> statusEnumClass) {
    List<TabVO> list = new ArrayList<>();
    for (S status : statusEnumClass.getEnumConstants()) {
      // 使用 BeanUtils 或反射复制 baseQuery 属性到新实例
      T query = (T) getQueryInstance(baseQuery.getClass());
      BeanUtils.copyProperties(baseQuery, query);
      populateQueryParams(status, query);
      list.add(getTabVO(fetcher, query, status.getCode(), status.getDesc()));
    }
    return list;
  }

  /**
   * 获取关于状态枚举的标签列表
   *
   * <p>需要传状态枚举类，状态枚举需要继承StatusEnum接口
   *
   * <p>需要自定义实现count查询方法，返回long类型的数量
   *
   * <p>适用于列表查询引入过多噪音的时候，单独实现count查询从而优化性能
   *
   * <p>但是默认建议使用fetchTabsWithStatusEnum，因为基于PageHelper.count的实现能保持列表和count查询逻辑的一致
   *
   * @param clazz 业务对象类，用于创建查询对象
   * @param fetcher 查询服务，用于执行Count查询
   * @param statusEnumClass 状态枚举类，用于获取状态列表
   * @return 返回一个TabVO对象列表，每个TabVO对象代表一个业务状态标签
   */
  public static <T, K, S extends Enum<S> & StatusEnum<K>>
      List<TabVO<K>> fetchStatusTabsByCountQuery(
          Class<T> clazz, CountQueryService<T, Long> fetcher, Class<S> statusEnumClass) {
    List<CompletableFuture<TabVO<K>>> futures = new ArrayList<>();
    for (S status : statusEnumClass.getEnumConstants()) {
      futures.add(
          CompletableFuture.supplyAsync(
              () -> {
                T query = getQueryInstance(clazz);
                populateQueryParams(status, query);
                return getTabVO(fetcher, query, status.getCode(), status.getDesc());
              },
              ContextAwareAsyncExecutor.getExecutor()));
    }
    return futures.stream().map(CompletableFuture::join).collect(Collectors.toList());
  }

  /**
   * 对List<TabVO>标签列表进行排序，依据是对应Tab枚举的sn
   *
   * @param tabs 标签列表
   * @param enumClass 枚举类
   */
  public static <K, S extends Enum<S> & TabEnum & StatusEnum<K>> void sortTabsByEnumOrder(
      List<TabVO<K>> tabs, Class<S> enumClass) {
    Map<K, Integer> codeToSnMap =
        Arrays.stream(enumClass.getEnumConstants())
            .collect(Collectors.toMap(StatusEnum::getCode, TabEnum::getSn));

    tabs.sort(
        Comparator.comparingInt(tab -> codeToSnMap.getOrDefault(tab.getKey(), Integer.MAX_VALUE)));
  }

  /**
   * 检查枚举值是否应该跳过计数查询
   *
   * @param status 枚举值
   * @return true 如果该枚举值有 @SkipCount 注解
   */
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

  private static <T, K> TabVO<K> getTabVO(
      CountQueryService<T, Long> fetcher, T query, K key, String info) {
    long total = fetcher.count(query);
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

