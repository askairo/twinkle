package com.twinkle.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.system.domain.CommonLog;
import com.twinkle.system.domain.dto.CommonLogQueryDTO;
import com.twinkle.system.domain.vo.CommonLogVO;

import java.util.List;

/**
 * 描述: 通用日志Mapper接口
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public interface CommonLogMapper extends BaseMapper<CommonLog> {

  public List<CommonLogVO> list(CommonLogQueryDTO commonLogQueryDTO);

  public int batchUpdate(List<CommonLog> commonLogs);
}
