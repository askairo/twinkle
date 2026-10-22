package com.twinkle.common.service.impl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.common.mapper.CommonAttachmentMapper;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.service.ICommonAttachmentService;
import com.twinkle.common.domain.DTO.CommonAttachmentQueryDTO;
import com.twinkle.common.domain.VO.CommonAttachmentVO;

@Service
public class CommonAttachmentServiceImpl extends ServiceImpl<CommonAttachmentMapper, CommonAttachment> implements ICommonAttachmentService {

  @Override
  public List<CommonAttachmentVO> list(CommonAttachmentQueryDTO commonAttachmentQueryDTO){
    return baseMapper.list(commonAttachmentQueryDTO);
  }

  @Override
  public Map<Long, List<CommonAttachment>> map(List<Long> bizIds, String bizModel) {
    List<CommonAttachment> attachments =
        this.list(
            new LambdaQueryWrapper<CommonAttachment>()
                .in(CommonAttachment::getBizId, bizIds)
                .eq(CommonAttachment::getBizModel, bizModel));
    return attachments.stream().collect(Collectors.groupingBy(CommonAttachment::getBizId));
  }
}

