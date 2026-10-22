package com.twinkle.system.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.system.domain.RequestRecord;
import com.twinkle.system.domain.dto.RequestRecordQueryDTO;
import com.twinkle.system.domain.vo.RequestRecordVO;

/**
 * 请求记录Service接口
 * 
 * @author jackyfan
 * @date 2024-11-05
 */
public interface IRequestRecordService extends IService<RequestRecord> {


    /**
     * 查询请求记录列表
     *
     * @param  requestRecordQueryDTO 查询入参
     * @return 请求记录
     */
    public List<RequestRecordVO> list(RequestRecordQueryDTO requestRecordQueryDTO);


}

