package com.twinkle.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.domain.DTO.CommonAttachmentQueryDTO;
import com.twinkle.common.domain.VO.CommonAttachmentVO;
import java.util.List;
import java.util.Map;

/**
 * 描述: 业务通用附件Service接口
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public interface ICommonAttachmentService extends IService<CommonAttachment> {

  /**
   * @param filter 实体条件 @param excludedModels 业务独占模型 @return 旧HTTP可查询关联
   */
  List<CommonAttachment> httpVisible(CommonAttachment filter, List<String> excludedModels);

  public List<CommonAttachmentVO> list(CommonAttachmentQueryDTO commonAttachmentQueryDTO);

  public Map<Long, List<CommonAttachment>> map(List<Long> bizIds, String bizModel);
}
