package com.twinkle.system.service;

import java.util.List;
import com.twinkle.system.domain.SysCode;

/**
 * 系统编码Service接口
 * 
 * @author twinkle
 * @date 2026-10-26
 */
public interface ISysCodeService 
{
    /**
     * 查询系统编码
     * 
     * @param id 系统编码主键
     * @return 系统编码
     */
    public SysCode selectSysCodeById(Long id);

    /**
     * 查询系统编码列表
     * 
     * @param sysCode 系统编码
     * @return 系统编码集合
     */
    public List<SysCode> selectSysCodeList(SysCode sysCode);

    /**
     * 新增系统编码
     * 
     * @param sysCode 系统编码
     * @return 结果
     */
    public int insertSysCode(SysCode sysCode);

    /**
     * 修改系统编码
     * 
     * @param sysCode 系统编码
     * @return 结果
     */
    public int updateSysCode(SysCode sysCode);

    /**
     * 批量删除系统编码
     * 
     * @param ids 需要删除的系统编码主键集合
     * @return 结果
     */
    public int deleteSysCodeByIds(Long[] ids);

    /**
     * 删除系统编码信息
     * 
     * @param id 系统编码主键
     * @return 结果
     */
    public int deleteSysCodeById(Long id);

    /**
     * 生成编码
     * @param code 编码
     * @return
     */
    public String generateCode(String code);
}

