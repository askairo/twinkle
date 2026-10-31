package com.twinkle.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.system.domain.CommonLog;
import com.twinkle.system.domain.dto.CommonLogQueryDTO;
import com.twinkle.system.domain.vo.CommonLogVO;
import com.twinkle.system.mapper.CommonLogMapper;
import com.twinkle.system.service.ICommonLogService;
import java.util.List;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class CommonLogServiceImpl extends ServiceImpl<CommonLogMapper, CommonLog>
    implements ICommonLogService {

  @Override
  public List<CommonLogVO> list(CommonLogQueryDTO commonLogQueryDTO) {
    return baseMapper.list(commonLogQueryDTO);
  }

  @Override
  @Async
  public void asyncSave(CommonLog commonLog) {
    this.save(commonLog);
  }
}
