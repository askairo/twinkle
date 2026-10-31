package com.twinkle.activiti.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.activiti.domain.ActHiAttachment;
import com.twinkle.activiti.domain.dto.ActHiAttachmentQueryDTO;
import com.twinkle.activiti.domain.vo.ActHiAttachmentVO;
import java.util.List;

/**
 * 描述: 流程审批附件Service接口
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public interface IActHiAttachmentService extends IService<ActHiAttachment> {

  public List<ActHiAttachmentVO> list(ActHiAttachmentQueryDTO actHiAttachmentQueryDTO);
}
