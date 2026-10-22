package com.twinkle.common.domain.assembler;

import com.github.pagehelper.Page;
import com.twinkle.common.domain.ReportTask;
import com.twinkle.common.domain.VO.ReportTaskVO;
import com.twinkle.common.domain.DTO.ReportTaskDTO;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;

/**
 * 描述: 报告任务 Assembler
 *
 * <p>创建日期: 2025-11-28
 *
 * @author dingsheng
 */
public class ReportTaskAssembler {

  /**
   * 报告任务Entity TO DTO
   *
   * @param reportTask Entity
   * @return reportTaskDTO DTO
   */
  public static ReportTaskDTO toDTO(ReportTask reportTask) {
    if (reportTask == null) {
      return null;
    }
    ReportTaskDTO reportTaskDTO = new ReportTaskDTO();
    BeanUtils.copyProperties(reportTask, reportTaskDTO);
    return reportTaskDTO;
  }

  /**
   * 报告任务DTO TO Entity
   *
   * @param reportTaskDTO DTO
   * @return reportTask Entity
   */
  public static ReportTask toEntity(ReportTaskDTO reportTaskDTO) {
    if (reportTaskDTO == null) {
      return null;
    }
    ReportTask reportTask = new ReportTask();
    BeanUtils.copyProperties(reportTaskDTO, reportTask);
    return reportTask;
  }

  /**
   * 报告任务Entity TO VO
   *
   * @param reportTask Entity
   * @return reportTaskVO VO
   */
  public static ReportTaskVO toVO(ReportTask reportTask) {
    if (reportTask == null) {
      return null;
    }
    ReportTaskVO reportTaskVO = new ReportTaskVO();
    BeanUtils.copyProperties(reportTask, reportTaskVO);
    return reportTaskVO;
  }

  /**
   * 报告任务Entity TO VO
   *
   * @param reportTasks Entity集合
   * @return reportTaskVOs VO集合
   */
  public static List<ReportTaskVO> toVOs(List<ReportTask> reportTasks) {
    if (CollectionUtils.isEmpty(reportTasks)) {
      return Collections.emptyList();
    }
    List<ReportTaskVO> reportTaskVOs = new ArrayList<ReportTaskVO>(reportTasks.size());
    for (ReportTask entity : reportTasks) {
      reportTaskVOs.add(toVO(entity));
    }
    /*判断是否为“分页”对象，需要将分页信息返回*/
    if (reportTasks instanceof Page) {
      Page tempPage = (Page) reportTasks;
      tempPage.clear();
      tempPage.addAll(reportTaskVOs);
      return tempPage;
    }
    return reportTaskVOs;
  }
}

