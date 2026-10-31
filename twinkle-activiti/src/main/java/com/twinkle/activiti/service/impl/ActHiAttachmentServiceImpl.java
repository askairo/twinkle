package com.twinkle.activiti.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.activiti.domain.ActHiAttachment;
import com.twinkle.activiti.domain.dto.ActHiAttachmentQueryDTO;
import com.twinkle.activiti.domain.vo.ActHiAttachmentVO;
import com.twinkle.activiti.mapper.ActHiAttachmentMapper;
import com.twinkle.activiti.service.IActHiAttachmentService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ActHiAttachmentServiceImpl extends ServiceImpl<ActHiAttachmentMapper, ActHiAttachment>
    implements IActHiAttachmentService {

  @Override
  public List<ActHiAttachmentVO> list(ActHiAttachmentQueryDTO actHiAttachmentQueryDTO) {
    return baseMapper.list(actHiAttachmentQueryDTO);
  }
}
