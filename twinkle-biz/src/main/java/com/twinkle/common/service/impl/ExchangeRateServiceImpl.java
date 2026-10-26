package com.twinkle.common.service.impl;

import java.util.List;

import com.twinkle.common.domain.DTO.ExchangeRateQuery;
import com.twinkle.common.domain.DTO.ExchangeRateDto;
import com.twinkle.common.domain.VO.ExchangeRateVo;
import com.twinkle.common.utils.DateUtils;
import com.twinkle.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.twinkle.common.mapper.ExchangeRateMapper;
import com.twinkle.common.service.IExchangeRateService;

/**
 * 业务汇率Service业务层处理
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Service
public class ExchangeRateServiceImpl implements IExchangeRateService {
    @Autowired
    private ExchangeRateMapper exchangeRateMapper;

    /**
     * 查询业务汇率
     *
     * @param id 业务汇率主键
     * @return 业务汇率
     */
    @Override
    public ExchangeRateVo selectExchangeRateById(Long id) {
        return exchangeRateMapper.selectExchangeRateById(id);
    }

    /**
     * 查询业务汇率列表
     *
     * @param exchangeRateQuery 业务汇率
     * @return 业务汇率
     */
    @Override
    public List<ExchangeRateVo> selectExchangeRateList(ExchangeRateQuery exchangeRateQuery) {
        return exchangeRateMapper.selectExchangeRateList(exchangeRateQuery);
    }

    /**
     * 新增业务汇率
     *
     * @param exchangeRate 业务汇率
     * @return 结果
     */
    @Override
    public int insertExchangeRate(ExchangeRateDto exchangeRate) {
        exchangeRate.setCreateId(SecurityUtils.getUserId());
        exchangeRate.setCreateBy(SecurityUtils.getUsername());
        exchangeRate.setCreateName(SecurityUtils.getNickName());
        exchangeRate.setCreateTime(DateUtils.getNowDate());
        exchangeRate.setUpdateId(SecurityUtils.getUserId());
        exchangeRate.setUpdateBy(SecurityUtils.getUsername());
        exchangeRate.setUpdateName(SecurityUtils.getNickName());
        exchangeRate.setUpdateTime(DateUtils.getNowDate());
        return exchangeRateMapper.insertExchangeRate(exchangeRate);
    }

    /**
     * 修改业务汇率
     *
     * @param exchangeRate 业务汇率
     * @return 结果
     */
    @Override
    public int updateExchangeRate(ExchangeRateDto exchangeRate) {
        exchangeRate.setUpdateId(SecurityUtils.getUserId());
        exchangeRate.setUpdateBy(SecurityUtils.getUsername());
        exchangeRate.setUpdateName(SecurityUtils.getNickName());
        exchangeRate.setUpdateTime(DateUtils.getNowDate());
        return exchangeRateMapper.updateExchangeRate(exchangeRate);
    }

    /**
     * 批量删除业务汇率
     *
     * @param ids 需要删除的业务汇率主键
     * @return 结果
     */
    @Override
    public int deleteExchangeRateByIds(Long[] ids) {
        return exchangeRateMapper.deleteExchangeRateByIds(ids);
    }

    /**
     * 删除业务汇率信息
     *
     * @param id 业务汇率主键
     * @return 结果
     */
    @Override
    public int deleteExchangeRateById(Long id) {
        return exchangeRateMapper.deleteExchangeRateById(id);
    }

    @Override
    public Double selectLatestExchangeRateByCurrency(String currency) {
        ExchangeRateVo exchangeRate = exchangeRateMapper.selectLatestExchangeRateByCurrency(currency);
        if (exchangeRate != null) {
            return exchangeRate.getExchangeRate();
        }
        return null;
    }
}

