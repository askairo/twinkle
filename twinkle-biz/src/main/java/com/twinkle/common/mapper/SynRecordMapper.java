package com.twinkle.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.common.domain.SynRecord;
import com.twinkle.common.domain.DTO.SynRecordQueryDTO;
import com.twinkle.common.domain.VO.SynRecordVO;

import java.util.List;

/**
 * 描述: 同步记录Mapper接口
 *
 * <p>创建日期: 2025-03-07
 *
 * @author dingsheng
 */
public interface SynRecordMapper extends BaseMapper<SynRecord> {

  public List<SynRecordVO> list(SynRecordQueryDTO synRecordQueryDTO);

  public int batchUpdate(List<SynRecord> synRecords);
}
