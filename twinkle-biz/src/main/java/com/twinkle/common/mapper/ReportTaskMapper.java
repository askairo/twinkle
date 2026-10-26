package com.twinkle.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.common.domain.ReportTask;
import com.twinkle.common.domain.DTO.ReportTaskQueryDTO;
import com.twinkle.common.domain.VO.ReportTaskVO;

import java.util.List;

/**
 * 描述: 报告任务Mapper接口
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public interface ReportTaskMapper extends BaseMapper<ReportTask> {

  public List<ReportTaskVO> list(ReportTaskQueryDTO reportTaskQueryDTO);

  public int batchUpdate(List<ReportTask> reportTasks);
}
