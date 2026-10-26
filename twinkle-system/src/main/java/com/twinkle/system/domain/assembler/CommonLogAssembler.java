package com.twinkle.system.domain.assembler;

import com.github.pagehelper.Page;
import com.twinkle.system.domain.CommonLog;
import com.twinkle.system.domain.dto.CommonLogDTO;
import com.twinkle.system.domain.vo.CommonLogVO;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;

/**
 * 描述: 通用日志 Assembler
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public class CommonLogAssembler {

  /**
   * 通用日志DTO TO Entity
   *
   * @param commonLogDTO DTO
   * @return commonLog Entity
   */
  public static CommonLog toEntity(CommonLogDTO commonLogDTO) {
    if (commonLogDTO == null) {
      return null;
    }
    CommonLog commonLog = new CommonLog();
    BeanUtils.copyProperties(commonLogDTO, commonLog);
    return commonLog;
  }

  /**
   * 通用日志Entity TO VO
   *
   * @param commonLog Entity
   * @return commonLogVO VO
   */
  public static CommonLogVO toVO(CommonLog commonLog) {
    if (commonLog == null) {
      return null;
    }
    CommonLogVO commonLogVO = new CommonLogVO();
    BeanUtils.copyProperties(commonLog, commonLogVO);
    return commonLogVO;
  }

  /**
   * 通用日志Entity TO VO
   *
   * @param commonLogs Entity集合
   * @return commonLogVOs VO集合
   */
  public static List<CommonLogVO> toVOs(List<CommonLog> commonLogs) {
    if (CollectionUtils.isEmpty(commonLogs)) {
      return Collections.emptyList();
    }
    List<CommonLogVO> commonLogVOs = new ArrayList<CommonLogVO>(commonLogs.size());
    for (CommonLog entity : commonLogs) {
      commonLogVOs.add(toVO(entity));
    }
    /*判断是否为“分页”对象，需要将分页信息返回*/
    if (commonLogs instanceof Page) {
      Page tempPage = (Page) commonLogs;
      tempPage.clear();
      tempPage.addAll(commonLogVOs);
      return tempPage;
    }
    return commonLogVOs;
  }
}

