package com.twinkle.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.domain.DTO.CommonAttachmentQueryDTO;
import com.twinkle.common.domain.VO.CommonAttachmentVO;

import java.util.List;

/**
 * 描述: 业务通用附件Mapper接口
 *
 * <p>创建日期: 2025-06-07
 *
 * @author xukangcong
 */
public interface CommonAttachmentMapper extends BaseMapper<CommonAttachment> {

  public List<CommonAttachmentVO> list(CommonAttachmentQueryDTO commonAttachmentQueryDTO);

  public int batchUpdate(List<CommonAttachment> commonAttachments);
}
