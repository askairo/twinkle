package com.twinkle.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.common.utils.DateUtils;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.system.domain.BizOperationLog;
import com.twinkle.system.mapper.BizOperationLogMapper;
import com.twinkle.system.service.IBizOperationLogService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 业务操作日志Service业务层处理
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Service
public class BizOperationLogServiceImpl extends ServiceImpl<BizOperationLogMapper, BizOperationLog> implements IBizOperationLogService{
    @Autowired
    private BizOperationLogMapper bizOperationLogMapper;

    /**
     * 查询业务操作日志
     *
     * @param id 业务操作日志主键
     * @return 业务操作日志
     */
    @Override
    public BizOperationLog selectBizOperationLogById(Long id) {
        return bizOperationLogMapper.selectBizOperationLogById(id);
    }

    /**
     * 查询业务操作日志列表
     *
     * @param bizOperationLog 业务操作日志
     * @return 业务操作日志
     */
    @Override
    public List<BizOperationLog> selectBizOperationLogList(BizOperationLog bizOperationLog) {
        return bizOperationLogMapper.selectBizOperationLogList(bizOperationLog);
    }

    /**
     * 新增业务操作日志
     *
     * @param bizOperationLog 业务操作日志
     * @return 结果
     */
    @Override
    public int insertBizOperationLog(BizOperationLog bizOperationLog) {
        // Shell gap: table column is nullable with no DB default; detail Tab needs operateTime.
        if (bizOperationLog.getOperateTime() == null) {
            bizOperationLog.setOperateTime(DateUtils.getNowDate());
        }
        return bizOperationLogMapper.insertBizOperationLog(bizOperationLog);
    }

    @Override
    public int insertBizOperationLog(String content, Long bizId, Integer bizType, String bizModel) {
        BizOperationLog operationLog = BizOperationLog.builder()
                       .bizModel(bizModel)
                       .bizId(bizId)
                       .operateType(bizType)
                       .operator(SecurityUtils.getUsername())
                       .operatorName(SecurityUtils.getNickName())
                       .operatorId(SecurityUtils.getUserId())
                       .content(content)
                       .build();
        return this.insertBizOperationLog(operationLog);
    }


    /**
     * 批量删除业务操作日志
     *
     * @param ids 需要删除的业务操作日志主键
     * @return 结果
     */
    @Override
    public int deleteBizOperationLogByIds(Long[] ids) {
        return bizOperationLogMapper.deleteBizOperationLogByIds(ids);
    }

}

