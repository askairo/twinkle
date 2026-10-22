package com.twinkle.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.system.domain.RequestRecord;
import com.twinkle.system.domain.dto.RequestRecordQueryDTO;
import com.twinkle.system.domain.vo.RequestRecordVO;

import java.util.List;

/**
 * 请求记录Mapper接口
 * 
 * @author jackyfan
 * @date 2024-11-05
 */
public interface RequestRecordMapper extends BaseMapper<RequestRecord> {

    /**
     * 查询请求记录列表
     *
     * @param  requestRecordQueryDTO 查询入参
     * @return 请求记录集合
     */
    public List<RequestRecordVO> selectRequestRecordVOList(RequestRecordQueryDTO requestRecordQueryDTO);

    /**
     * 批量修改请求记录
     * 仅根据主键来修改
     *
     * @param requestRecords 请求记录
     * @return 结果
     */
    public int batchUpdateRequestRecord(List<RequestRecord> requestRecords);
}
