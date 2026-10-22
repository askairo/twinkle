package com.twinkle.common.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class PriceUtils {

    //设置未税价
    public static <T> void setNoTaxUnitPrice(T item, Function<T, String> taxRateGetter,Function<T, BigDecimal> taxUnitPriceGetter,
                                    Function<T, BigDecimal> noContainTransportPriceGetter,
                                    BiConsumer<T, BigDecimal> noTaxUnitPriceSetter) {
        String taxRate = taxRateGetter.apply(item);
        BigDecimal taxUnitPrice = taxUnitPriceGetter.apply(item);
        BigDecimal noContainTransportPrice = noContainTransportPriceGetter.apply(item);

        if (StringUtils.isNotEmpty(taxRate) && !taxRate.equals("0")) {
            BigDecimal rate = new BigDecimal(taxRate);
            if (rate.compareTo(BigDecimal.ZERO) > 0) { // 确保大于0
                BigDecimal divisor = rate.divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP).add(BigDecimal.ONE);
                if (taxUnitPrice != null) {
                    BigDecimal noTaxUnitPrice = taxUnitPrice.divide(divisor, 2, java.math.RoundingMode.HALF_UP);
                    noTaxUnitPriceSetter.accept(item, noTaxUnitPrice);
                    return;
                } else if (noContainTransportPrice != null) {
                    BigDecimal noTaxUnitPrice = noContainTransportPrice.divide(divisor, 2, java.math.RoundingMode.HALF_UP);
                    noTaxUnitPriceSetter.accept(item, noTaxUnitPrice);
                    return;
                }
            }
        }
        // 兜底逻辑：直接赋值不含税单价
        if (taxUnitPrice != null) {
            noTaxUnitPriceSetter.accept(item, taxUnitPrice);
        } else if (noContainTransportPrice != null) {
            noTaxUnitPriceSetter.accept(item, noContainTransportPrice);
        }
    }


    /**
     * 计算未税单价
     *
     * <p>未税单价 = 含税单价 / (1 + 税率)
     *
     * <ul>
     *   <li>含税单价为null，返回null
     *   <li>税率为null或0，返回null
     *   <li>税率如果转换数字失败，返回null
     *   <li>税率需要转换为百分比对应的小数，保留两位小数
     *   <li>最终结果保留两位小数
     * </ul>
     *
     * @param taxUnitPrice 含税单价
     * @param taxRate 税率
     * @return 不含税单价
     */
    public static BigDecimal calcNoTaxUnitPrice(BigDecimal taxUnitPrice, String taxRate) {
        if (taxUnitPrice == null || taxRate == null || taxRate.isEmpty()) {
            return null;
        }
        try {
            BigDecimal taxRateDecimal =
                    new BigDecimal(taxRate).divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
            if (taxRateDecimal.compareTo(BigDecimal.ZERO) == 0) {
                return null;
            }
            BigDecimal divisor = BigDecimal.ONE.add(taxRateDecimal);
            return taxUnitPrice.divide(divisor, 3, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

