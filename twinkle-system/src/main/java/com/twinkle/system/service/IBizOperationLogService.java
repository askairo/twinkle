package com.twinkle.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.system.domain.BizOperationLog;

import java.util.List;

/**
 * 业务操作日志Service接口
 * 
 * @author twinkle
 * @date 2026-10-26
 */
public interface IBizOperationLogService extends IService<BizOperationLog>
{
    /**
     * 查询业务操作日志
     * 
     * @param id 业务操作日志主键
     * @return 业务操作日志
     */
    public BizOperationLog selectBizOperationLogById(Long id);

    /**
     * 查询业务操作日志列表
     * 
     * @param bizOperationLog 业务操作日志
     * @return 业务操作日志集合
     */
    public List<BizOperationLog> selectBizOperationLogList(BizOperationLog bizOperationLog);

    /**
     * 新增业务操作日志
     * 
     * @param bizOperationLog 业务操作日志
     * @return 结果
     */
    public int insertBizOperationLog(BizOperationLog bizOperationLog);


    /**
     * 新增业务操作日志
     *
     * @param content 日志内容
     * @param bizId 业务id
     * @param bizType 业务类型
     * @param bizModel 业务模型
     */
    public int insertBizOperationLog(String content, Long bizId, Integer bizType, String bizModel);


    /**
     * 批量删除业务操作日志
     * 
     * @param ids 需要删除的业务操作日志主键集合
     * @return 结果
     */
    public int deleteBizOperationLogByIds(Long[] ids);
}

