package com.twinkle.common.util;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.twinkle.common.enums.Currency;
import com.twinkle.common.service.IExchangeRateService;
import com.twinkle.common.utils.spring.SpringUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class BizPriceUtils {

  /**
   * 计算USD价格
   *
   * <p>前提是：汇率都是基于CNY的汇率
   *
   * <ul>
   *   <li>如果币种为USD，则直接返回当前价格
   *   <li>如果币种为CNY，则除以USD汇率
   *   <li>其他的，先根据当前汇率置换成CNY价格，然后再根据exchangeRateUsd置换成USD价格
   * </ul>
   *
   * @param price 当前价格
   * @param currency 币种
   * @return USD价格
   */
  public static BigDecimal calcUsdPrice(BigDecimal price, String currency) {
    if (ObjectUtil.isNull(price) || StrUtil.isBlank(currency)) {
      return null;
    }
    if ("USD".equals(currency)) {
      return price;
    }

    IExchangeRateService exchangeRateService = SpringUtils.getBean(IExchangeRateService.class);
    Double exchangeRateUsd =
        exchangeRateService.selectLatestExchangeRateByCurrency(Currency.USD.getCode());
    Assert.notNull(exchangeRateUsd, "美元汇率为空，请配置汇率。");

    if ("CNY".equals(currency)) {
      return price.divide(new BigDecimal(exchangeRateUsd), 3, RoundingMode.HALF_UP);
    }

    Double exchangeRateOther = exchangeRateService.selectLatestExchangeRateByCurrency(currency);
    Assert.notNull(exchangeRateOther, String.format("币种%s汇率为空，请配置汇率。", currency));
    return price
        .multiply(new BigDecimal(exchangeRateOther))
        .divide(new BigDecimal(exchangeRateUsd), 3, RoundingMode.HALF_UP);
  }
}

