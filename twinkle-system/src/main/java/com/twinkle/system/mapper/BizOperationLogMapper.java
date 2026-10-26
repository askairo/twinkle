package com.twinkle.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.system.domain.BizOperationLog;

import java.util.List;

/**
 * 业务操作日志Mapper接口
 * 
 * @author twinkle
 * @date 2026-10-26
 */
public interface BizOperationLogMapper extends BaseMapper<BizOperationLog>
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
     * 批量新增业务操作日志
     *
     * @param bizOperationLogs 业务操作日志
     * @return 结果
     */
    public int batchInsertBizOperationLog(List<BizOperationLog> bizOperationLogs);

    /**
     * 修改业务操作日志
     * 
     * @param bizOperationLog 业务操作日志
     * @return 结果
     */
    public int updateBizOperationLog(BizOperationLog bizOperationLog);

    /**
     * 批量修改业务操作日志
     *
     * @param bizOperationLogs 业务操作日志
     * @return 结果
     */
    public int batchUpdateBizOperationLog(List<BizOperationLog> bizOperationLogs);

    /**
     * 删除业务操作日志
     * 
     * @param id 业务操作日志主键
     * @return 结果
     */
    public int deleteBizOperationLogById(Long id);

    /**
     * 批量删除业务操作日志
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteBizOperationLogByIds(Long[] ids);
}

