package com.twinkle.system.service;

import java.util.List;
import com.twinkle.system.domain.SysCodeRule;

/**
 * 系统编码规则Service接口
 * 
 * @author twinkle
 * @date 2026-10-26
 */
public interface ISysCodeRuleService 
{
    /**
     * 查询系统编码规则
     * 
     * @param id 系统编码规则主键
     * @return 系统编码规则
     */
    public SysCodeRule selectSysCodeRuleById(Long id);

    /**
     * 查询系统编码规则列表
     * 
     * @param sysCodeRule 系统编码规则
     * @return 系统编码规则集合
     */
    public List<SysCodeRule> selectSysCodeRuleList(SysCodeRule sysCodeRule);

    /**
     * 新增系统编码规则
     * 
     * @param sysCodeRule 系统编码规则
     * @return 结果
     */
    public int insertSysCodeRule(SysCodeRule sysCodeRule);

    /**
     * 修改系统编码规则
     * 
     * @param sysCodeRule 系统编码规则
     * @return 结果
     */
    public int updateSysCodeRule(SysCodeRule sysCodeRule);

    /**
     * 删除系统编码规则信息
     * 
     * @param id 系统编码规则主键
     * @return 结果
     */
    public int deleteSysCodeRuleById(Long id);

}

