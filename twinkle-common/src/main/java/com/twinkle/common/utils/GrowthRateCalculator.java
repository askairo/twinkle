package com.twinkle.common.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 描述: 增长率工具类
 *
 * <p>创建日期: 2025/3/28
 *
 * @author dingsheng
 */
public class GrowthRateCalculator {

  /**
   * 计算同比增长率，兼容 String, long, int, double, float, BigDecimal 类型
   *
   * @param summ 当前值
   * @param oldSumm 上一年同期值或上个周期同期值
   * @return 同比增长率，保留两位小数
   */
  public static double calcGrowthRate(Object summ, Object oldSumm) {
    try {
      BigDecimal summValue = convertToBigDecimal(summ);
      BigDecimal oldSummValue = convertToBigDecimal(oldSumm);

      if (oldSummValue.compareTo(BigDecimal.ZERO) == 0) {
        if (summValue.compareTo(BigDecimal.ZERO) == 0) return 0.00; // 上一年值为 0，今年也是0，返回 0%
        return 100.00; // 上一年值为 0，返回 100%
      }

      BigDecimal result =
          summValue
              .subtract(oldSummValue)
              .divide(oldSummValue, 4, RoundingMode.HALF_UP) // 先保留 4 位小数，减少精度损失
              .multiply(BigDecimal.valueOf(100))
              .setScale(2, RoundingMode.HALF_UP); // 最终保留 2 位小数
      return result.doubleValue();
    } catch (Exception e) {
      return 0.00; // 出现异常，返回 0
    }
  }

  /**
   * 计算同比增长率，兼容 String, long, int, double, float, BigDecimal 类型
   *
   * @param summ 当前值
   * @param oldSumm 上一年同期值或上个周期同期值
   * @return 同比增长率，保留两位小数 字符串类型
   */
  public static String calcGrowthRateStr(Object summ, Object oldSumm) {
    double result = calcGrowthRate(summ, oldSumm);
    return String.format("%.2f", result);
  }

  /** 将输入转换为 BigDecimal，兼容 String, long, int, double, float, BigDecimal */
  private static BigDecimal convertToBigDecimal(Object value) {
    if (value instanceof BigDecimal) {
      return (BigDecimal) value;
    } else if (value instanceof Number) {
      return BigDecimal.valueOf(((Number) value).doubleValue());
    } else if (value instanceof String) {
      return new BigDecimal((String) value);
    } else {
      throw new IllegalArgumentException("Unsupported data type: " + value);
    }
  }
}

