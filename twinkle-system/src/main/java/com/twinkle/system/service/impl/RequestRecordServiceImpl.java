package com.twinkle.system.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.system.mapper.RequestRecordMapper;
import com.twinkle.system.domain.RequestRecord;
import com.twinkle.system.service.IRequestRecordService;
import com.twinkle.system.domain.dto.RequestRecordQueryDTO;
import com.twinkle.system.domain.vo.RequestRecordVO;

/**
 * 请求记录Service业务层处理
 * 
 * @author jackyfan
 * @date 2024-11-05
 */
@Service
public class RequestRecordServiceImpl extends ServiceImpl<RequestRecordMapper, RequestRecord> implements IRequestRecordService {

    @Override
    public List<RequestRecordVO> list(RequestRecordQueryDTO requestRecordQueryDTO){
        return baseMapper.selectRequestRecordVOList(requestRecordQueryDTO);
    }

}

