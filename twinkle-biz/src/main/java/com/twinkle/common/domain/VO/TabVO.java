package com.twinkle.common.domain.VO;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;
import lombok.Data;

/**
 * 列表tab 数据VO
 *
 * @author dingsheng
 * @date 2024-06-17
 */
@Data
@Builder
@Schema(title = "tab标签")
public class TabVO<T> {
  /** key(可能作为入参使用) */
  private T key;

  /** 标题 */
  private String title;

  /** 数量 */
  private int count;

  public static TabVO<Object> getAll(List<TabVO> list) {
    return TabVO.builder()
        .key("")
        .title("全部")
        .count(list.stream().mapToInt(TabVO::getCount).sum())
        .build();
  }

  public static TabVO<String> getAllWithString(List<TabVO<String>> list) {
    return TabVO.<String>builder()
        .key("")
        .title("全部")
        .count(list.stream().mapToInt(TabVO::getCount).sum())
        .build();
  }

  public static <T> TabVO<T> getAllNew(List<TabVO<T>> list) {
    return TabVO.<T>builder()
        .key(null)
        .title("全部")
        .count(list.stream().mapToInt(TabVO::getCount).sum())
        .build();
  }
}

