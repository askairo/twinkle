package com.twinkle.activiti.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.activiti.domain.ActHiAttachment;
import com.twinkle.activiti.domain.dto.ActHiAttachmentQueryDTO;
import com.twinkle.activiti.domain.vo.ActHiAttachmentVO;

import java.util.List;

/**
 * 描述: 流程审批附件Mapper接口
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public interface ActHiAttachmentMapper extends BaseMapper<ActHiAttachment> {

  public List<ActHiAttachmentVO> list(ActHiAttachmentQueryDTO actHiAttachmentQueryDTO);

  public int batchUpdate(List<ActHiAttachment> actHiAttachments);
}
