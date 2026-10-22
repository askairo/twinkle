package com.twinkle.activiti.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.activiti.domain.ActHiAttachment;
import com.twinkle.activiti.domain.dto.ActHiAttachmentQueryDTO;
import com.twinkle.activiti.domain.vo.ActHiAttachmentVO;

/**
 * 描述: 流程审批附件Service接口
 *
 * <p>创建日期: 2025-06-24
 *
 * @author jacky
 */
public interface IActHiAttachmentService extends IService<ActHiAttachment> {

  public List<ActHiAttachmentVO> list(ActHiAttachmentQueryDTO actHiAttachmentQueryDTO);
}

