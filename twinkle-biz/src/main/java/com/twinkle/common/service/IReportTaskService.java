package com.twinkle.common.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.common.domain.ReportTask;
import com.twinkle.common.domain.DTO.ReportTaskQueryDTO;
import com.twinkle.common.domain.VO.ReportTaskVO;

/**
 * 描述: 报告任务Service接口
 *
 * <p>创建日期: 2025-11-28
 *
 * @author dingsheng
 */
public interface IReportTaskService extends IService<ReportTask> {

  public List<ReportTaskVO> list(ReportTaskQueryDTO reportTaskQueryDTO);
}

