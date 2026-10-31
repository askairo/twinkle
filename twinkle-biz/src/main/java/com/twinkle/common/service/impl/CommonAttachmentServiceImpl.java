package com.twinkle.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.domain.DTO.CommonAttachmentQueryDTO;
import com.twinkle.common.domain.VO.CommonAttachmentVO;
import com.twinkle.common.mapper.CommonAttachmentMapper;
import com.twinkle.common.service.ICommonAttachmentService;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CommonAttachmentServiceImpl
    extends ServiceImpl<CommonAttachmentMapper, CommonAttachment>
    implements ICommonAttachmentService {

  /**
   * @param filter 实体条件 @param excludedModels 业务独占模型 @return 排除受保护模型的稳定查询
   */
  @Override
  public List<CommonAttachment> httpVisible(CommonAttachment filter, List<String> excludedModels) {
    var query =
        lambdaQuery()
            .eq(filter.getId() != null, CommonAttachment::getId, filter.getId())
            .eq(filter.getBizId() != null, CommonAttachment::getBizId, filter.getBizId())
            .eq(filter.getBizModel() != null, CommonAttachment::getBizModel, filter.getBizModel())
            .eq(filter.getBizType() != null, CommonAttachment::getBizType, filter.getBizType())
            .eq(filter.getFileId() != null, CommonAttachment::getFileId, filter.getFileId())
            .like(filter.getFileName() != null, CommonAttachment::getFileName, filter.getFileName())
            .eq(filter.getFileType() != null, CommonAttachment::getFileType, filter.getFileType());
    if (!excludedModels.isEmpty())
      query.and(
          scope ->
              scope
                  .isNull(CommonAttachment::getBizModel)
                  .or()
                  .notIn(CommonAttachment::getBizModel, excludedModels));
    return query.orderByAsc(CommonAttachment::getId).list();
  }

  @Override
  public List<CommonAttachmentVO> list(CommonAttachmentQueryDTO commonAttachmentQueryDTO) {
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
