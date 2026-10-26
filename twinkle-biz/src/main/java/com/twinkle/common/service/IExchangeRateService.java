package com.twinkle.common.service;

import java.util.List;

import com.twinkle.common.domain.DTO.ExchangeRateQuery;
import com.twinkle.common.domain.DTO.ExchangeRateDto;
import com.twinkle.common.domain.VO.ExchangeRateVo;

/**
 * 业务汇率Service接口
 *
 * @author twinkle
 * @date 2026-10-26
 */
public interface IExchangeRateService {
    /**
     * 查询业务汇率
     *
     * @param id 业务汇率主键
     * @return 业务汇率
     */
    public ExchangeRateVo selectExchangeRateById(Long id);

    /**
     * 查询业务汇率列表
     *
     * @param exchangeRateQuery 业务汇率
     * @return 业务汇率集合
     */
    public List<ExchangeRateVo> selectExchangeRateList(ExchangeRateQuery exchangeRateQuery);

    /**
     * 新增业务汇率
     *
     * @param exchangeRate 业务汇率
     * @return 结果
     */
    public int insertExchangeRate(ExchangeRateDto exchangeRate);

    /**
     * 修改业务汇率
     *
     * @param exchangeRate 业务汇率
     * @return 结果
     */
    public int updateExchangeRate(ExchangeRateDto exchangeRate);

    /**
     * 批量删除业务汇率
     *
     * @param ids 需要删除的业务汇率主键集合
     * @return 结果
     */
    public int deleteExchangeRateByIds(Long[] ids);

    /**
     * 删除业务汇率信息
     *
     * @param id 业务汇率主键
     * @return 结果
     */
    public int deleteExchangeRateById(Long id);

    /**
     * 查询最新创建时间的汇率
     *
     * @param currency 币种
     * @return 最新汇率
     */
    public Double selectLatestExchangeRateByCurrency(String currency);
}

