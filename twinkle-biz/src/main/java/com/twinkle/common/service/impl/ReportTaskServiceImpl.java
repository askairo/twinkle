package com.twinkle.common.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.common.domain.DTO.ReportTaskQueryDTO;
import com.twinkle.common.domain.ReportTask;
import com.twinkle.common.domain.VO.ReportTaskVO;
import com.twinkle.common.mapper.ReportTaskMapper;
import com.twinkle.common.service.IReportTaskService;
import com.twinkle.common.utils.SecurityUtils;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReportTaskServiceImpl extends ServiceImpl<ReportTaskMapper, ReportTask>
    implements IReportTaskService {

  @Override
  public List<ReportTaskVO> list(ReportTaskQueryDTO reportTaskQueryDTO) {
    if (!SecurityUtils.isAdmin()) {
      reportTaskQueryDTO.setCreateId(SecurityUtils.getUserId());
    }
    return baseMapper.list(reportTaskQueryDTO);
  }
}

