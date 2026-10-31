package com.twinkle.common.appservice;

import cn.hutool.core.collection.CollUtil;
import com.twinkle.common.domain.CommonAttachment;
import com.twinkle.common.domain.VO.AnnexVO;
import com.twinkle.common.domain.assembler.BizCommonAttachmentAssembler;
import com.twinkle.common.service.ICommonAttachmentService;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 描述: 附件查询
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
@Service
public class CommonAttachmentQueryAppService {
  @Autowired private ICommonAttachmentService commonAttachmentService;

  public List<AnnexVO> getAttachments(Long bizId, String bizModel) {
    return this.getAttachments(List.of(bizId), bizModel)
        .getOrDefault(bizId, Collections.emptyList());
  }

  public Map<Long, List<AnnexVO>> getAttachments(List<Long> bizIds, String bizModel) {
    if (CollUtil.isEmpty(bizIds)) {
      return Collections.emptyMap();
    }
    Map<Long, List<CommonAttachment>> attachmentMap = commonAttachmentService.map(bizIds, bizModel);

    return attachmentMap.entrySet().stream()
        .collect(
            Collectors.toMap(
                Map.Entry::getKey, entry -> BizCommonAttachmentAssembler.toVOs(entry.getValue())));
  }
}
