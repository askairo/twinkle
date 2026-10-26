package com.twinkle.system.mapper;

import java.util.List;

import com.twinkle.system.domain.SysCodeRule;
import org.apache.ibatis.annotations.Param;

/**
 * 系统编码规则Mapper接口
 *
 * @author twinkle
 * @date 2026-10-26
 */
public interface SysCodeRuleMapper {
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
     * 删除系统编码规则
     *
     * @param id 系统编码规则主键
     * @return 结果
     */
    public int deleteSysCodeRuleById(Long id);

    /**
     * 批量删除系统编码规则
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysCodeRuleByIds(Long[] ids);

    public List<SysCodeRule> selectSysCodeRuleByCodeList(String code);

    public int updateSerialNumber(@Param("id") Long id, @Param("oldSerialNumber") Long oldSerialNumber,
                                  @Param("count") Integer count);

    public int updateCurdate(Long id);

    public int resetSerialNumber(Long id);

    public Long getRandomValue(@Param("length") Integer length, @Param("serialNumber") Long serialNumber);


}

