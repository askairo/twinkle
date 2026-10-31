package com.twinkle.common.utils;

import cn.hutool.core.collection.CollectionUtil;
import com.github.pagehelper.PageHelper;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;

/**
 * 分页工具类：用于执行计数查询和分页任务
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Slf4j
public class PageHelperUtils {

  /**
   * 使用PageHelper分页查询并累加处理结果
   *
   * @param select PageHelper查询接口 (例如: () -> mapper.selectList(wrapper))
   * @param pageSize 每页记录数
   * @param handler 每页数据处理函数 (list -> processedCount)
   * @return 总处理数量
   */
  public static <E> int paginate(
      Supplier<List<E>> select, int pageSize, Function<List<E>, Integer> handler) {
    long total = PageHelper.count(select::get);
    if (total <= 0) {
      return 0;
    }

    int sum = 0;
    int pages = (int) Math.ceil((double) total / pageSize);

    for (int i = 1; i <= pages; i++) {
      PageHelper.startPage(i, pageSize, false);
      try {
        StopWatch stopWatch =
            new StopWatch("com.twinkle.common.utils.PageHelperUtils.paginate stopwatch " + i);
        stopWatch.start("开始分页查询并处理数据");
        List<E> page = select.get();
        stopWatch.stop();
        stopWatch.start("处理数据");
        if (CollectionUtil.isNotEmpty(page)) {
          Integer res = handler.apply(page);
          if (res != null) {
            sum += res;
          }
        }
        stopWatch.stop();
        log.info(stopWatch.prettyPrint(TimeUnit.SECONDS));
      } finally {
        PageHelper.clearPage();
      }
    }
    return sum;
  }
}
