package com.twinkle.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.system.domain.RequestRecord;
import com.twinkle.system.domain.dto.RequestRecordQueryDTO;
import com.twinkle.system.domain.vo.RequestRecordVO;
import java.util.List;

/**
 * 请求记录Service接口
 *
 * @author twinkle
 * @date 2026-10-26
 */
public interface IRequestRecordService extends IService<RequestRecord> {

  /**
   * 查询请求记录列表
   *
   * @param requestRecordQueryDTO 查询入参
   * @return 请求记录
   */
  public List<RequestRecordVO> list(RequestRecordQueryDTO requestRecordQueryDTO);
}
