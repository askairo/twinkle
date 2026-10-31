package com.twinkle.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.system.domain.RequestRecord;
import com.twinkle.system.domain.dto.RequestRecordQueryDTO;
import com.twinkle.system.domain.vo.RequestRecordVO;
import com.twinkle.system.mapper.RequestRecordMapper;
import com.twinkle.system.service.IRequestRecordService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 请求记录Service业务层处理
 *
 * @author twinkle
 * @date 2026-10-26
 */
@Service
public class RequestRecordServiceImpl extends ServiceImpl<RequestRecordMapper, RequestRecord>
    implements IRequestRecordService {

  @Override
  public List<RequestRecordVO> list(RequestRecordQueryDTO requestRecordQueryDTO) {
    return baseMapper.selectRequestRecordVOList(requestRecordQueryDTO);
  }
}
