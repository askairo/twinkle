package com.twinkle.system.service.impl;

import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;

import cn.hutool.core.lang.Assert;
import com.twinkle.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.twinkle.system.mapper.SysCodeRuleMapper;
import com.twinkle.system.domain.SysCodeRule;
import com.twinkle.system.service.ISysCodeRuleService;

import static com.twinkle.system.domain.SysCodeRule.Type.*;
import static com.twinkle.system.domain.SysCodeRule.*;

/**
 * 系统编码规则Service业务层处理
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Service
public class SysCodeRuleServiceImpl implements ISysCodeRuleService {
    @Autowired
    private SysCodeRuleMapper sysCodeRuleMapper;

    /**
     * 查询系统编码规则
     *
     * @param id 系统编码规则主键
     * @return 系统编码规则
     */
    @Override
    public SysCodeRule selectSysCodeRuleById(Long id) {
        return sysCodeRuleMapper.selectSysCodeRuleById(id);
    }

    /**
     * 查询系统编码规则列表
     *
     * @param sysCodeRule 系统编码规则
     * @return 系统编码规则
     */
    @Override
    public List<SysCodeRule> selectSysCodeRuleList(SysCodeRule sysCodeRule) {
        return sysCodeRuleMapper.selectSysCodeRuleList(sysCodeRule);
    }

    /**
     * 新增系统编码规则
     *
     * @param sysCodeRule 系统编码规则
     * @return 结果
     */
    @Override
    public int insertSysCodeRule(SysCodeRule sysCodeRule) {
        sysCodeRule.setCreateTime(DateUtils.getNowDate());
        return sysCodeRuleMapper.insertSysCodeRule(sysCodeRule);
    }

    /**
     * 修改系统编码规则
     *
     * @param sysCodeRule 系统编码规则
     * @return 结果
     */
    @Override
    public int updateSysCodeRule(SysCodeRule sysCodeRule) {
        sysCodeRule.setUpdateTime(DateUtils.getNowDate());
        return sysCodeRuleMapper.updateSysCodeRule(sysCodeRule);
    }

    /**
     * 删除系统编码规则信息
     *
     * @param id 系统编码规则主键
     * @return 结果
     */
    @Override
    public int deleteSysCodeRuleById(Long id) {
        return sysCodeRuleMapper.deleteSysCodeRuleById(id);
    }
}

