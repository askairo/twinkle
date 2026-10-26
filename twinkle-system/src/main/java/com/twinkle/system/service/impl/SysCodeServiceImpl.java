package com.twinkle.system.service.impl;

import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;

import cn.hutool.core.lang.Assert;
import com.twinkle.common.utils.DateUtils;
import com.twinkle.system.domain.SysCodeRule;
import com.twinkle.system.mapper.SysCodeRuleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.twinkle.system.mapper.SysCodeMapper;
import com.twinkle.system.domain.SysCode;
import com.twinkle.system.service.ISysCodeService;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static com.twinkle.system.domain.SysCodeRule.Type.*;

/**
 * 系统编码Service业务层处理
 * 
 * @author twinkle
 * @date 2026-10-26
 */
@Service
public class SysCodeServiceImpl implements ISysCodeService 
{
    @Autowired
    private SysCodeMapper sysCodeMapper;

    @Autowired
    private SysCodeRuleMapper sysCodeRuleMapper;

    /**
     * 查询系统编码
     * 
     * @param id 系统编码主键
     * @return 系统编码
     */
    @Override
    public SysCode selectSysCodeById(Long id)
    {
        return sysCodeMapper.selectSysCodeById(id);
    }

    /**
     * 查询系统编码列表
     * 
     * @param sysCode 系统编码
     * @return 系统编码
     */
    @Override
    public List<SysCode> selectSysCodeList(SysCode sysCode)
    {
        return sysCodeMapper.selectSysCodeList(sysCode);
    }

    /**
     * 新增系统编码
     * 
     * @param sysCode 系统编码
     * @return 结果
     */
    @Override
    public int insertSysCode(SysCode sysCode)
    {
        sysCode.setCreateTime(DateUtils.getNowDate());
        return sysCodeMapper.insertSysCode(sysCode);
    }

    /**
     * 修改系统编码
     * 
     * @param sysCode 系统编码
     * @return 结果
     */
    @Override
    public int updateSysCode(SysCode sysCode)
    {
        sysCode.setUpdateTime(DateUtils.getNowDate());
        return sysCodeMapper.updateSysCode(sysCode);
    }

    /**
     * 批量删除系统编码
     * 
     * @param ids 需要删除的系统编码主键
     * @return 结果
     */
    @Override
    public int deleteSysCodeByIds(Long[] ids)
    {
        return sysCodeMapper.deleteSysCodeByIds(ids);
    }

    /**
     * 删除系统编码信息
     * 
     * @param id 系统编码主键
     * @return 结果
     */
    @Override
    public int deleteSysCodeById(Long id)
    {
        return sysCodeMapper.deleteSysCodeById(id);
    }


    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public String generateCode(String code) {
        List<SysCodeRule> rules = sysCodeRuleMapper.selectSysCodeRuleByCodeList(code);
        Assert.notEmpty(rules,"找不到对应的编码规则："+code);
        List<String> segments = new LinkedList<>();
        for (SysCodeRule rule : rules) {
            if (CONSTANT.equals(rule.getType())) {
                segments.add(rule.getTemplate());
            } else if (DATE.equals(rule.getType())) {
                segments.add(rule.dateString());
            } else if (SEQ.equals(rule.getType())) {
                while (true) {/*自旋*/
                    Assert.isFalse(rule.overLength(),"序列号超出长度限制!");
                    Assert.isFalse(isNotNumeric(rule.getTemplate()),"流水号起始值必须为数字!!");
                    //判断根据4种类型判断是否需要清空序列
                    //非空表示需要清空
                    if (rule.getCycle() != null && !rule.getCycle().equals(SysCodeRule.CYCLETYPE.NOT.value())) {
                        //对比当前时间和上次更新时间的间隔
                        cleanByDate(rule);
                    }

                    int updatedCount = sysCodeRuleMapper.updateSerialNumber(rule.getId(), rule.getSerialNumber(), 1);
                    if (updatedCount > 0) {
                        if (rule.randomMode()) {
                            Long randomValue = sysCodeRuleMapper.getRandomValue(rule.getLength(),
                                    rule.getSerialNumber());
                            segments.add(zeroPadding(rule.getZeroPadding(), randomValue, rule.getLength()));
                        } else {
                            segments.add(zeroPadding(rule.getZeroPadding(), rule.getSerialNumber(), rule.getLength()));
                        }
                        break;
                    }
                    rule = sysCodeRuleMapper.selectSysCodeRuleById(rule.getId());
                }
            }
        }
        return String.join("", segments);
    }

    /*
     年月日清零操作判断
    */
    public void cleanByDate(SysCodeRule rule) {
        //获取当前年月日
        Calendar cale = null;
        cale = Calendar.getInstance();
        int year = cale.get(Calendar.YEAR);
        int month = cale.get(Calendar.MONTH) + 1;
        int day = cale.get(Calendar.DATE);

        boolean needClear = false;
        //获取序列的上一次时间为空则默认清空序列
        if (rule.getCurDate() == null) {
            //只更新时间不做其他清零操作
            sysCodeRuleMapper.updateCurdate(rule.getId());
            return;
        }

        Calendar ruleCal = Calendar.getInstance();
        ruleCal.setTime(rule.getCurDate());
        int rYear = ruleCal.get(Calendar.YEAR);
        int rMon = ruleCal.get(Calendar.MONTH) + 1;
        int rDate = ruleCal.get(Calendar.DATE);
        String cycle = rule.getCycle();
        //清零判断
        if (cycle.equals(SysCodeRule.CYCLETYPE.DAY.value())) {
            needClear = (rYear != year) || (rMon != month) || (rDate != day);
        } else if (cycle.equals(SysCodeRule.CYCLETYPE.MON.value())) {
            needClear = (rYear != year) || (rMon != month);
        } else if (cycle.equals(SysCodeRule.CYCLETYPE.YEAR.value())) {
            needClear = (rYear != year);
        }
        //年月日中任何一个对比生效则清空序列
        if (needClear) {
            sysCodeRuleMapper.resetSerialNumber(rule.getId());
        }
    }

    private String zeroPadding(Integer zeroPadding, Long value, Integer length) {
        if (zeroPadding == 0) {
            return value.toString();
        }
        return String.format("%0" + length + "d", value);
    }

    private boolean isNotNumeric(String value) {
        try {
            Double.parseDouble(value);
            return false;
        } catch (Exception ex) {
            return true;
        }
    }
}

